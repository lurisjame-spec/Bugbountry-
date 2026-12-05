package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val completed: Boolean = false,
    val bookmarked: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "personal_notes")
data class PersonalNoteEntity(
    @PrimaryKey val id: String,
    val lessonId: String,
    val title: String,
    val content: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "bug_reports")
data class BugReportEntity(
    @PrimaryKey val id: String,
    val title: String,
    val target: String,
    val vulnClass: String,
    val severity: String,
    val stepsToReproduce: String,
    val impact: String,
    val remediation: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey val id: String,
    val moduleId: String,
    val score: Int,
    val totalQuestions: Int,
    val completedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "lab_completions")
data class LabCompletionEntity(
    @PrimaryKey val labId: String,
    val completed: Boolean,
    val userPayload: String,
    val completedAtMillis: Long = System.currentTimeMillis()
)

@Dao
interface LessonProgressDao {
    @Query("SELECT * FROM lesson_progress")
    fun observeAll(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId LIMIT 1")
    suspend fun getById(lessonId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: LessonProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<LessonProgressEntity>)
}

@Dao
interface PersonalNoteDao {
    @Query("SELECT * FROM personal_notes ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<PersonalNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: PersonalNoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<PersonalNoteEntity>)

    @Query("DELETE FROM personal_notes WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface BugReportDao {
    @Query("SELECT * FROM bug_reports ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<BugReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: BugReportEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<BugReportEntity>)

    @Query("DELETE FROM bug_reports WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface QuizAttemptDao {
    @Query("SELECT * FROM quiz_attempts ORDER BY completedAtMillis DESC")
    fun observeAll(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: QuizAttemptEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<QuizAttemptEntity>)
}

@Dao
interface LabCompletionDao {
    @Query("SELECT * FROM lab_completions")
    fun observeAll(): Flow<List<LabCompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: LabCompletionEntity)
}

@Database(
    entities = [
        LessonProgressEntity::class,
        PersonalNoteEntity::class,
        BugReportEntity::class,
        QuizAttemptEntity::class,
        LabCompletionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lessonProgressDao(): LessonProgressDao
    abstract fun personalNoteDao(): PersonalNoteDao
    abstract fun bugReportDao(): BugReportDao
    abstract fun quizAttemptDao(): QuizAttemptDao
    abstract fun labCompletionDao(): LabCompletionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bug_bounty_assistant.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
