package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "app_config")
data class AppConfigEntity(
    @PrimaryKey val id: Int = 1,
    val teacherPin: String = "1234",
    val coachingName: String = "Nisha Rawani",
    val isSeeded: Boolean = false,
)

@Entity(
    tableName = "students",
    indices = [Index(value = ["rollNumber"], unique = true)]
)
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val rollNumber: String,
    val batch: String,
    val examPassword: String,
    val parentName: String,
    val parentCode: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "tests")
data class TestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String,
    val description: String,
    val durationMinutes: Int,
    val unlockDateMillis: Long,
    val marksPerQuestion: Double = 4.0,
    val negativeMarks: Double = 1.0,
    val isPublished: Boolean = true,
    val shuffleQuestions: Boolean = true,
    val shuffleOptions: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = TestEntity::class,
            parentColumns = ["id"],
            childColumns = ["testId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("testId")]
)
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val testId: Long,
    val subject: String,
    val topic: String,
    val prompt: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctOptionIndex: Int,
    val explanation: String = "",
) {
    fun optionsList(): List<String> = listOf(optionA, optionB, optionC, optionD)
}

@Entity(
    tableName = "attempts",
    indices = [Index("testId"), Index("studentId")]
)
data class AttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val testId: Long,
    val testTitle: String,
    val subject: String,
    val studentId: Long,
    val studentName: String,
    val rollNumber: String,
    val score: Double,
    val maxScore: Double,
    val correctCount: Int,
    val wrongCount: Int,
    val unattemptedCount: Int,
    val accuracyPercent: Double,
    val timeTakenSeconds: Int,
    val submittedAtMillis: Long = System.currentTimeMillis(),
    val seedUsed: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "attempt_answers",
    foreignKeys = [
        ForeignKey(
            entity = AttemptEntity::class,
            parentColumns = ["id"],
            childColumns = ["attemptId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("attemptId"), Index("questionId")]
)
data class AttemptAnswerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val attemptId: Long,
    val questionId: Long,
    val topic: String,
    val subject: String,
    val selectedOriginalIndex: Int,
    val correctOriginalIndex: Int,
    val isCorrect: Boolean,
)
