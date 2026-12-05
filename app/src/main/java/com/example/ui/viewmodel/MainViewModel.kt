package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.DifficultyLevel
import com.example.data.local.BugReportEntity
import com.example.data.local.LabCompletionEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.PersonalNoteEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.remote.CloudSyncRepository
import com.example.data.remote.ReportSeverity
import com.example.security.AppPreferencesState
import com.example.security.GeminiAuthMode
import com.example.security.GeminiKeyTier
import com.example.security.SecureApiKeyStore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SyncBannerState {
    data object Idle : SyncBannerState
    data class Message(val text: String, val isError: Boolean = false) : SyncBannerState
}

data class DashboardUiState(
    val progressMap: Map<String, LessonProgressEntity> = emptyMap(),
    val notes: List<PersonalNoteEntity> = emptyList(),
    val bugReports: List<BugReportEntity> = emptyList(),
    val quizAttempts: List<QuizAttemptEntity> = emptyList(),
    val labCompletions: Map<String, LabCompletionEntity> = emptyMap(),
    val preferences: AppPreferencesState = AppPreferencesState(),
    val selectedDifficultyFilter: DifficultyLevel? = null,
    val cloudSyncError: String? = null
) {
    val totalLessons: Int get() = CurriculumCatalog.lessons.size
    val completedCount: Int get() = progressMap.values.count { it.completed }
    val bookmarkedCount: Int get() = progressMap.values.count { it.bookmarked }
    val completedLabsCount: Int get() = labCompletions.values.count { it.completed }
}

class MainViewModel(
    private val syncRepository: CloudSyncRepository,
    private val keyStore: SecureApiKeyStore,
    private val currentUserId: String,
    private val displayName: String
) : ViewModel() {

    private val _difficultyFilter = MutableStateFlow<DifficultyLevel?>(null)
    private val _cloudSyncError = MutableStateFlow<String?>(null)
    private val _bannerState = MutableStateFlow<SyncBannerState>(SyncBannerState.Idle)
    val bannerState: StateFlow<SyncBannerState> = _bannerState.asStateFlow()

    val uiState: StateFlow<DashboardUiState> = combine(
        syncRepository.observeLocalLessonProgress(),
        syncRepository.observeLocalNotes(),
        syncRepository.observeLocalBugReports(),
        syncRepository.observeLocalQuizAttempts(),
        syncRepository.observeLocalLabCompletions()
    ) { progressList, notesList, reportsList, quizList, labList ->
        DashboardUiState(
            progressMap = progressList.associateBy { it.lessonId },
            notes = notesList,
            bugReports = reportsList,
            quizAttempts = quizList,
            labCompletions = labList.associateBy { it.labId }
        )
    }.combine(keyStore.preferencesFlow) { state, prefs ->
        state.copy(preferences = prefs)
    }.combine(_difficultyFilter) { state, diff ->
        state.copy(selectedDifficultyFilter = diff)
    }.combine(_cloudSyncError) { state, err ->
        state.copy(cloudSyncError = err)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = DashboardUiState()
    )

    init {
        if (currentUserId.isNotBlank()) {
            viewModelScope.launch {
                syncRepository.ensureUserProfile(currentUserId, displayName)
            }
            observeCloudStreams()
        }
    }

    private fun observeCloudStreams() {
        viewModelScope.launch {
            syncRepository.observeCloudLessonProgress(currentUserId)
                .catch { error -> handleStreamError("lesson progress", error) }
                .collect { _cloudSyncError.value = null }
        }
        viewModelScope.launch {
            syncRepository.observeCloudNotes(currentUserId)
                .catch { error -> handleStreamError("notes", error) }
                .collect { _cloudSyncError.value = null }
        }
        viewModelScope.launch {
            syncRepository.observeCloudBugReports(currentUserId)
                .catch { error -> handleStreamError("bug reports", error) }
                .collect { _cloudSyncError.value = null }
        }
        viewModelScope.launch {
            syncRepository.observeCloudQuizAttempts(currentUserId)
                .catch { error -> handleStreamError("quiz attempts", error) }
                .collect { _cloudSyncError.value = null }
        }
    }

    private fun handleStreamError(streamName: String, error: Throwable) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.w(TAG, "Cloud stream warning ($streamName): ${root.message}", root)
        _cloudSyncError.value = root.localizedMessage ?: "Cloud sync unavailable (offline mode active)."
    }

    fun setDifficultyFilter(level: DifficultyLevel?) {
        _difficultyFilter.value = level
    }

    fun toggleLessonCompleted(lessonId: String) {
        viewModelScope.launch {
            val current = uiState.value.progressMap[lessonId]?.completed ?: false
            val res = syncRepository.toggleLessonProgress(lessonId = lessonId, completed = !current)
            if (res.isFailure) {
                _bannerState.value = SyncBannerState.Message("Saved offline; cloud sync pending.", isError = false)
            }
        }
    }

    fun toggleLessonBookmarked(lessonId: String) {
        viewModelScope.launch {
            val current = uiState.value.progressMap[lessonId]?.bookmarked ?: false
            val res = syncRepository.toggleLessonProgress(lessonId = lessonId, bookmarked = !current)
            if (res.isFailure) {
                _bannerState.value = SyncBannerState.Message("Bookmark saved offline.", isError = false)
            }
        }
    }

    fun saveNote(existingId: String?, lessonId: String, title: String, content: String) {
        viewModelScope.launch {
            if (title.isBlank()) {
                _bannerState.value = SyncBannerState.Message("Note title cannot be empty.", isError = true)
                return@launch
            }
            val res = syncRepository.savePersonalNote(existingId, lessonId, title, content)
            _bannerState.value = res.fold(
                onSuccess = { SyncBannerState.Message("Note saved & synced to Cloud Firestore.") },
                onFailure = { SyncBannerState.Message("Note saved offline (${it.localizedMessage ?: "offline"}).") }
            )
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            syncRepository.deletePersonalNote(noteId)
            _bannerState.value = SyncBannerState.Message("Note deleted.")
        }
    }

    fun saveBugReport(
        existingId: String?,
        title: String,
        target: String,
        vulnClass: String,
        severity: ReportSeverity,
        stepsToReproduce: String,
        impact: String,
        remediation: String
    ) {
        viewModelScope.launch {
            if (title.isBlank()) {
                _bannerState.value = SyncBannerState.Message("Bug report title cannot be empty.", isError = true)
                return@launch
            }
            val res = syncRepository.saveBugReport(
                existingId = existingId,
                title = title,
                target = target,
                vulnClass = vulnClass,
                severity = severity,
                stepsToReproduce = stepsToReproduce,
                impact = impact,
                remediation = remediation
            )
            _bannerState.value = res.fold(
                onSuccess = { SyncBannerState.Message("Bug Report saved & synced.") },
                onFailure = { SyncBannerState.Message("Bug Report saved offline.") }
            )
        }
    }

    fun deleteBugReport(reportId: String) {
        viewModelScope.launch {
            syncRepository.deleteBugReport(reportId)
            _bannerState.value = SyncBannerState.Message("Bug report deleted.")
        }
    }

    fun recordQuizAttempt(moduleId: String, score: Int, totalQuestions: Int) {
        viewModelScope.launch {
            syncRepository.recordQuizAttempt(moduleId, score, totalQuestions)
        }
    }

    fun markLabCompleted(labId: String, payload: String) {
        viewModelScope.launch {
            syncRepository.markLabCompleted(labId, payload)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { keyStore.setDarkMode(enabled) }
    }

    fun setAuthMode(mode: GeminiAuthMode) {
        viewModelScope.launch { keyStore.setAuthMode(mode) }
    }

    fun setKeyTier(tier: GeminiKeyTier) {
        viewModelScope.launch { keyStore.setKeyTier(tier) }
    }

    fun setModelId(modelId: String) {
        viewModelScope.launch { keyStore.setModelId(modelId) }
    }

    fun saveApiKey(rawKey: String, tier: GeminiKeyTier) {
        viewModelScope.launch {
            runCatching { keyStore.saveApiKey(rawKey, tier) }
                .onSuccess {
                    _bannerState.value = SyncBannerState.Message("API key encrypted & saved in Android Keystore.")
                }
                .onFailure {
                    _bannerState.value = SyncBannerState.Message(it.localizedMessage ?: "Invalid API key.", isError = true)
                }
        }
    }

    fun clearApiKey() {
        viewModelScope.launch {
            keyStore.clearApiKey()
            _bannerState.value = SyncBannerState.Message("Personal API key cleared; switched to Firebase AI Logic.")
        }
    }

    fun clearBanner() {
        _bannerState.value = SyncBannerState.Idle
    }

    private companion object {
        const val TAG = "MainViewModel"
    }
}
