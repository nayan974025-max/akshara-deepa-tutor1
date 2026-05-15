package com.aksharadeepa.tutor.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoringEngineTest {
    @Test
    fun quizScoreHandlesNormalAndEmptyInput() {
        assertEquals(80f, ScoringEngine.calculateQuizScore(4, 5), 0.01f)
        assertEquals(0f, ScoringEngine.calculateQuizScore(1, 0), 0.01f)
    }

    @Test
    fun chapterMasteryWeightsLatestAttempt() {
        assertEquals(80f, ScoringEngine.calculateChapterMastery(listOf(80f)), 0.01f)
        assertEquals(70f, ScoringEngine.calculateChapterMastery(listOf(80f, 50f, 60f)), 0.01f)
    }

    @Test
    fun subjectMasteryAveragesChapters() {
        assertEquals(50f, ScoringEngine.calculateSubjectMastery(listOf(25f, 75f)), 0.01f)
    }

    @Test
    fun gapAreaUsesBelowFiftyThresholdAfterAttempt() {
        assertTrue(ScoringEngine.isGapArea(49.9f))
        assertFalse(ScoringEngine.isGapArea(0f))
        assertFalse(ScoringEngine.isGapArea(50f))
    }

    @Test
    fun streakCountsConsecutiveDaysFromToday() {
        assertEquals(
            3,
            ScoringEngine.calculateStreak(
                listOf("2026-05-05", "2026-05-04", "2026-05-03"),
                "2026-05-05"
            )
        )
    }
}
