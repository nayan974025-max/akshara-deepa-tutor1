package com.aksharadeepa.tutor.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "chapters", indices = [Index(value = ["subject"])])
data class ChapterEntity(
    @PrimaryKey val id: Int,
    val subject: String,
    val name: String,
    val topicCount: Int,
    val isCompleted: Boolean = false,
    val completionDate: Long? = null,
    val masteryScore: Float = 0f
)

@Entity(tableName = "user_progress", indices = [Index(value = ["subjectName"], unique = true)])
data class UserProgressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectName: String,
    val completionPercentage: Float,
    val masteryScore: Float,
    val updatedAt: Long
)

@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["chapterId"])]
)
data class QuestionEntity(
    @PrimaryKey val id: Int,
    val chapterId: Int,
    val text: String,
    val option1: String,
    val option2: String,
    val option3: String,
    val option4: String,
    val correctOption: Int,
    val explanation: String
)

@Entity(
    tableName = "quiz_attempts",
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["chapterId"]), Index(value = ["attemptDate"])]
)
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chapterId: Int,
    val attemptDate: Long,
    val scorePercent: Float,
    val timeTakenSeconds: Long,
    val questionsAnswered: Int
)

@Entity(tableName = "daily_goals")
data class DailyGoalEntity(
    @PrimaryKey val goalDate: String,
    val topicsCompleted: Int,
    val isCompleted: Boolean,
    val streakCount: Int
)
