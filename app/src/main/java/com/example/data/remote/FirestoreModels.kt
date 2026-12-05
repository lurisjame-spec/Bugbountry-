package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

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

@Keep
@IgnoreExtraProperties
data class UserProfileFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val studyHoursGoal: Long = 9L,
    val completedLessonsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LessonProgressFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lessonId: String = "",
    val completed: Boolean = false,
    val bookmarked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PersonalNoteFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lessonId: String = "",
    val title: String = "",
    val content: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BugReportFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val target: String = "",
    val vulnClass: String = "",
    val severity: String = ReportSeverity.Medium.label,
    val stepsToReproduce: String = "",
    val impact: String = "",
    val remediation: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizAttemptFs(
    @DocumentId val id: String = "",
    val userId: String = "",
    val moduleId: String = "",
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
