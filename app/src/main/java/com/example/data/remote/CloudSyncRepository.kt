package com.example.data.remote

import android.content.Context
import androidx.room.withTransaction
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.BugReportEntity
import com.example.data.local.LabCompletionEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.PersonalNoteEntity
import com.example.data.local.QuizAttemptEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.tasks.await
import java.util.UUID

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val localDb: AppDatabase,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        localDb = AppDatabase.getInstance(context.applicationContext)
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing cloud storage.")
        }
        return uid
    }

    suspend fun ensureUserProfile(userId: String, displayName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName.trim().ifEmpty { "Bug Hunter" }.take(80)
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "studyHoursGoal" to 9L,
                        "completedLessonsCount" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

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

    fun observeCloudLessonProgress(userId: String): Flow<List<LessonProgressFs>> = flow {
        if (auth.currentUser?.uid != userId || userId.isBlank()) return@flow
        val path = "users/$userId/lesson_progress"
        emitAll(
            db.collection("users").document(userId).collection("lesson_progress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        LessonProgressFs::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .onEach { cloudItems ->
                    val entities = cloudItems.map { item ->
                        LessonProgressEntity(
                            lessonId = item.lessonId.ifBlank { item.id },
                            completed = item.completed,
                            bookmarked = item.bookmarked,
                            updatedAtMillis = item.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                        )
                    }
                    if (entities.isNotEmpty()) {
                        localDb.lessonProgressDao().upsertAll(entities)
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCloudNotes(userId: String): Flow<List<PersonalNoteFs>> = flow {
        if (auth.currentUser?.uid != userId || userId.isBlank()) return@flow
        val path = "users/$userId/notes"
        emitAll(
            db.collection("users").document(userId).collection("notes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        PersonalNoteFs::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .onEach { cloudItems ->
                    localDb.withTransaction {
                        cloudItems.forEach { item ->
                            localDb.personalNoteDao().upsert(
                                PersonalNoteEntity(
                                    id = item.id,
                                    lessonId = item.lessonId,
                                    title = item.title,
                                    content = item.content,
                                    createdAtMillis = item.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                                    updatedAtMillis = item.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                                )
                            )
                        }
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCloudBugReports(userId: String): Flow<List<BugReportFs>> = flow {
        if (auth.currentUser?.uid != userId || userId.isBlank()) return@flow
        val path = "users/$userId/bug_reports"
        emitAll(
            db.collection("users").document(userId).collection("bug_reports")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        BugReportFs::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .onEach { cloudItems ->
                    localDb.withTransaction {
                        cloudItems.forEach { item ->
                            localDb.bugReportDao().upsert(
                                BugReportEntity(
                                    id = item.id,
                                    title = item.title,
                                    target = item.target,
                                    vulnClass = item.vulnClass,
                                    severity = ReportSeverity.fromString(item.severity).label,
                                    stepsToReproduce = item.stepsToReproduce,
                                    impact = item.impact,
                                    remediation = item.remediation,
                                    createdAtMillis = item.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                                    updatedAtMillis = item.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                                )
                            )
                        }
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCloudQuizAttempts(userId: String): Flow<List<QuizAttemptFs>> = flow {
        if (auth.currentUser?.uid != userId || userId.isBlank()) return@flow
        val path = "users/$userId/quiz_attempts"
        emitAll(
            db.collection("users").document(userId).collection("quiz_attempts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        QuizAttemptFs::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .onEach { cloudItems ->
                    val entities = cloudItems.map { item ->
                        QuizAttemptEntity(
                            id = item.id,
                            moduleId = item.moduleId,
                            score = item.score.toInt(),
                            totalQuestions = item.totalQuestions.toInt().coerceAtLeast(1),
                            completedAtMillis = item.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                        )
                    }
                    if (entities.isNotEmpty()) {
                        localDb.quizAttemptDao().upsertAll(entities)
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun toggleLessonProgress(
        lessonId: String,
        completed: Boolean? = null,
        bookmarked: Boolean? = null
    ): Result<Unit> {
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

        var path = "users/unknown/lesson_progress/$lessonId"
        return try {
            val uid = requireUserId()
            require(lessonId.isNotBlank() && lessonId.length <= 64) { "Invalid lesson ID" }
            val docRef = db.collection("users").document(uid)
                .collection("lesson_progress").document(lessonId)
            path = docRef.path
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                docRef.update(
                    mapOf(
                        "completed" to newCompleted,
                        "bookmarked" to newBookmarked,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "lessonId" to lessonId,
                        "completed" to newCompleted,
                        "bookmarked" to newBookmarked,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun savePersonalNote(
        existingId: String?,
        lessonId: String,
        title: String,
        content: String
    ): Result<Unit> {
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

        var path = "users/unknown/notes/$noteId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("notes").document(noteId)
            path = docRef.path
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "lessonId" to safeLessonId,
                        "title" to safeTitle,
                        "content" to safeContent,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "lessonId" to safeLessonId,
                        "title" to safeTitle,
                        "content" to safeContent,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePersonalNote(noteId: String): Result<Unit> {
        localDb.personalNoteDao().deleteById(noteId)
        var path = "users/unknown/notes/$noteId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("notes").document(noteId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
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
    ): Result<Unit> {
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

        var path = "users/unknown/bug_reports/$reportId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("bug_reports").document(reportId)
            path = docRef.path
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "title" to safeTitle,
                        "target" to safeTarget,
                        "vulnClass" to safeVulnClass,
                        "severity" to severity.label,
                        "stepsToReproduce" to safeSteps,
                        "impact" to safeImpact,
                        "remediation" to safeRemediation,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to safeTitle,
                        "target" to safeTarget,
                        "vulnClass" to safeVulnClass,
                        "severity" to severity.label,
                        "stepsToReproduce" to safeSteps,
                        "impact" to safeImpact,
                        "remediation" to safeRemediation,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteBugReport(reportId: String): Result<Unit> {
        localDb.bugReportDao().deleteById(reportId)
        var path = "users/unknown/bug_reports/$reportId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("bug_reports").document(reportId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun recordQuizAttempt(
        moduleId: String,
        score: Int,
        totalQuestions: Int
    ): Result<Unit> {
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

        var path = "users/unknown/quiz_attempts/$attemptId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("quiz_attempts").document(attemptId)
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "moduleId" to safeModuleId,
                    "score" to safeScore.toLong(),
                    "totalQuestions" to safeTotal.toLong(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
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
