package com.aksharadeepa.tutor.domain

data class SubjectProgress(
    val subject: String,
    val totalChapters: Int,
    val completedChapters: Int,
    val masteryScore: Float
) {
    val completionPercent: Float = if (totalChapters == 0) 0f else completedChapters * 100f / totalChapters
}

data class GapArea(
    val chapterId: Int,
    val chapterName: String,
    val subject: String,
    val masteryScore: Float
)

data class QuizQuestion(
    val id: Int,
    val chapterId: Int,
    val text: String,
    val options: List<String>,
    val correctOption: Int,
    val explanation: String
)

data class ReviewItem(
    val question: QuizQuestion,
    val selectedOption: Int?
) {
    val isCorrect: Boolean = selectedOption == question.correctOption
}

data class UserSettings(
    val studentName: String = "Student",
    val quizDurationMinutes: Int = 5,
    val questionsPerQuiz: Int = 5,
    val dailyTopicGoal: Int = 1,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 0,
    val notificationsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val fontScalePercent: Int = 100,
    val darkTheme: Boolean = false
)

data class DashboardState(
    val studentName: String = "Student",
    val overallProgress: Float = 0f,
    val subjects: List<SubjectProgress> = emptyList(),
    val gapAreas: List<GapArea> = emptyList(),
    val todayGoalComplete: Boolean = false,
    val streakCount: Int = 0,
    val totalQuizzes: Int = 0,
    val averageScore: Float = 0f
)
