package com.example.data.local

import android.content.Context
import kotlinx.coroutines.flow.Flow
import java.util.UUID

enum class ReportSeverity(val label: String) {
    Critical("Critical"),
    High("High"),
    Medium("Medium"),
    Low("Low"),
    Info("Info");

    companion object {
        fun fromString(raw: String?): ReportSeverity =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: Medium
    }
}

class LocalRepository(
    private val localDb: AppDatabase
) {
    constructor(context: Context) : this(AppDatabase.getInstance(context.applicationContext))

    fun observeLocalLessonProgress(): Flow<List<LessonProgressEntity>> =
        localDb.lessonProgressDao().observeAll()

    fun observeLocalNotes(): Flow<List<PersonalNoteEntity>> =
        localDb.personalNoteDao().observeAll()

    fun observeLocalBugReports(): Flow<List<BugReportEntity>> =
        localDb.bugReportDao().observeAll()

    fun observeLocalQuizAttempts(): Flow<List<QuizAttemptEntity>> =
        localDb.quizAttemptDao().observeAll()

    fun observeLocalLabCompletions(): Flow<List<LabCompletionEntity>> =
        localDb.labCompletionDao().observeAll()

    suspend fun toggleLessonProgress(
        lessonId: String,
        completed: Boolean? = null,
        bookmarked: Boolean? = null
    ) {
        val current = localDb.lessonProgressDao().getById(lessonId)
        val newCompleted = completed ?: current?.completed ?: false
        val newBookmarked = bookmarked ?: current?.bookmarked ?: false
        localDb.lessonProgressDao().upsert(
            LessonProgressEntity(
                lessonId = lessonId,
                completed = newCompleted,
                bookmarked = newBookmarked,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun savePersonalNote(
        existingId: String?,
        lessonId: String,
        title: String,
        content: String
    ) {
        val safeTitle = title.trim().take(200)
        val safeContent = content.trim().take(10000)
        val safeLessonId = lessonId.trim().take(64)
        require(safeTitle.isNotEmpty()) { "Note title cannot be empty." }

        val noteId = existingId?.takeIf { it.isNotBlank() } ?: "note_${UUID.randomUUID()}"
        val now = System.currentTimeMillis()
        localDb.personalNoteDao().upsert(
            PersonalNoteEntity(
                id = noteId,
                lessonId = safeLessonId,
                title = safeTitle,
                content = safeContent,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
    }

    suspend fun deletePersonalNote(noteId: String) {
        localDb.personalNoteDao().deleteById(noteId)
    }

    suspend fun saveBugReport(
        existingId: String?,
        title: String,
        target: String,
        vulnClass: String,
        severity: ReportSeverity,
        stepsToReproduce: String,
        impact: String,
        remediation: String
    ) {
        val safeTitle = title.trim().take(200)
        val safeTarget = target.trim().take(300)
        val safeVulnClass = vulnClass.trim().ifEmpty { "General" }.take(80)
        val safeSteps = stepsToReproduce.trim().take(10000)
        val safeImpact = impact.trim().take(4000)
        val safeRemediation = remediation.trim().take(4000)
        require(safeTitle.isNotEmpty()) { "Bug report title cannot be empty." }

        val reportId = existingId?.takeIf { it.isNotBlank() } ?: "rep_${UUID.randomUUID()}"
        val now = System.currentTimeMillis()
        localDb.bugReportDao().upsert(
            BugReportEntity(
                id = reportId,
                title = safeTitle,
                target = safeTarget,
                vulnClass = safeVulnClass,
                severity = severity.label,
                stepsToReproduce = safeSteps,
                impact = safeImpact,
                remediation = safeRemediation,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
    }

    suspend fun deleteBugReport(reportId: String) {
        localDb.bugReportDao().deleteById(reportId)
    }

    suspend fun recordQuizAttempt(
        moduleId: String,
        score: Int,
        totalQuestions: Int
    ) {
        val safeModuleId = moduleId.trim().ifEmpty { "all" }.take(64)
        val safeTotal = totalQuestions.coerceIn(1, 100)
        val safeScore = score.coerceIn(0, safeTotal)
        val attemptId = "qa_${UUID.randomUUID()}"

        localDb.quizAttemptDao().upsert(
            QuizAttemptEntity(
                id = attemptId,
                moduleId = safeModuleId,
                score = safeScore,
                totalQuestions = safeTotal,
                completedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun markLabCompleted(labId: String, userPayload: String) {
        localDb.labCompletionDao().upsert(
            LabCompletionEntity(
                labId = labId,
                completed = true,
                userPayload = userPayload,
                completedAtMillis = System.currentTimeMillis()
            )
        )
    }
}
