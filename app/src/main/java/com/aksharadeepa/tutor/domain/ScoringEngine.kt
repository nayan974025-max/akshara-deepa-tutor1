package com.aksharadeepa.tutor.domain

import java.time.LocalDate

object ScoringEngine {
    fun calculateQuizScore(correctAnswers: Int, totalQuestions: Int): Float {
        if (totalQuestions <= 0) return 0f
        return (correctAnswers * 100f / totalQuestions).coerceIn(0f, 100f)
    }

    fun calculateChapterMastery(scoresNewestFirst: List<Float>): Float {
        if (scoresNewestFirst.isEmpty()) return 0f
        val recent = scoresNewestFirst.first().coerceIn(0f, 100f)
        val older = scoresNewestFirst.drop(1)
        if (older.isEmpty()) return recent
        val olderAverage = older.average().toFloat().coerceIn(0f, 100f)
        return (recent * 0.6f) + (olderAverage * 0.4f)
    }

    fun calculateSubjectMastery(chapterMasteries: List<Float>): Float {
        if (chapterMasteries.isEmpty()) return 0f
        return chapterMasteries.average().toFloat().coerceIn(0f, 100f)
    }

    fun isGapArea(masteryScore: Float): Boolean = masteryScore > 0f && masteryScore < 50f

    fun calculateStreak(completedIsoDatesNewestFirst: List<String>, today: String): Int {
        val completed = completedIsoDatesNewestFirst.toSet()
        var streak = 0
        var cursor = LocalDate.parse(today)
        while (completed.contains(cursor.toString())) {
            streak += 1
            cursor = cursor.minusDays(1)
        }
        return streak
    }
}
