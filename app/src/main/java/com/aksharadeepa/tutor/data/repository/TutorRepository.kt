package com.aksharadeepa.tutor.data.repository

import com.aksharadeepa.tutor.data.local.ChapterDao
import com.aksharadeepa.tutor.data.local.ChapterEntity
import com.aksharadeepa.tutor.data.local.DailyGoalDao
import com.aksharadeepa.tutor.data.local.DailyGoalEntity
import com.aksharadeepa.tutor.data.local.QuestionDao
import com.aksharadeepa.tutor.data.local.QuestionEntity
import com.aksharadeepa.tutor.data.local.QuizAttemptDao
import com.aksharadeepa.tutor.data.local.QuizAttemptEntity
import com.aksharadeepa.tutor.data.local.SeedData
import com.aksharadeepa.tutor.data.local.UserProgressDao
import com.aksharadeepa.tutor.data.local.UserProgressEntity
import com.aksharadeepa.tutor.domain.DashboardState
import com.aksharadeepa.tutor.domain.GapArea
import com.aksharadeepa.tutor.domain.QuizQuestion
import com.aksharadeepa.tutor.domain.ReviewItem
import com.aksharadeepa.tutor.domain.ScoringEngine
import com.aksharadeepa.tutor.domain.SubjectProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class TutorRepository(
    private val chapterDao: ChapterDao,
    private val questionDao: QuestionDao,
    private val attemptDao: QuizAttemptDao,
    private val userProgressDao: UserProgressDao,
    private val goalDao: DailyGoalDao
) {
    val chapters: Flow<List<ChapterEntity>> = chapterDao.observeChapters()

    suspend fun seedIfNeeded() {
        if (chapterDao.count() == 0) chapterDao.insertAll(SeedData.chapters())
        if (questionDao.count() == 0) questionDao.insertAll(SeedData.questions())
    }

    fun dashboard(studentName: String): Flow<DashboardState> = combine(
        chapterDao.observeChapters(),
        attemptDao.observeAttempts(),
        goalDao.observeGoals()
    ) { chapters, attempts, goals ->
        val subjects = chapters.groupBy { it.subject }.map { (subject, items) ->
            SubjectProgress(
                subject = subject,
                totalChapters = items.size,
                completedChapters = items.count { it.isCompleted },
                masteryScore = ScoringEngine.calculateSubjectMastery(items.map { it.masteryScore })
            )
        }.sortedBy { it.subject }
        val overall = if (chapters.isEmpty()) 0f else chapters.count { it.isCompleted } * 100f / chapters.size
        val gaps = chapters.filter { ScoringEngine.isGapArea(it.masteryScore) }
            .sortedBy { it.masteryScore }
            .take(3)
            .map { GapArea(it.id, it.name, it.subject, it.masteryScore) }
        val today = LocalDate.now().toString()
        val todayGoal = goals.firstOrNull { it.goalDate == today }
        val scores = attempts.map { it.scorePercent }
        DashboardState(
            studentName = studentName,
            overallProgress = overall,
            subjects = subjects,
            gapAreas = gaps,
            todayGoalComplete = todayGoal?.isCompleted ?: false,
            streakCount = todayGoal?.streakCount ?: 0,
            totalQuizzes = attempts.size,
            averageScore = if (scores.isEmpty()) 0f else scores.average().toFloat()
        )
    }

    suspend fun setChapterCompleted(chapterId: Int, complete: Boolean) {
        chapterDao.setCompleted(chapterId, complete, if (complete) System.currentTimeMillis() else null)
        syncUserProgress()
        if (complete) markTopicDoneToday()
    }

    suspend fun getQuizQuestions(chapterId: Int, limit: Int): List<QuizQuestion> =
        questionDao.getRandomForChapter(chapterId, limit).map { it.toDomain() }

    suspend fun getChapter(chapterId: Int): ChapterEntity? = chapterDao.getChapter(chapterId)

    suspend fun submitQuiz(chapterId: Int, selectedAnswers: Map<Int, Int?>, timeTakenSeconds: Long): List<ReviewItem> {
        val questions = questionDao.getByIds(selectedAnswers.keys.toList()).sortedBy { it.id }
        val review = questions.map { entity -> ReviewItem(entity.toDomain(), selectedAnswers[entity.id]) }
        val correct = review.count { it.isCorrect }
        val score = ScoringEngine.calculateQuizScore(correct, review.size)
        attemptDao.insert(
            QuizAttemptEntity(
                chapterId = chapterId,
                attemptDate = System.currentTimeMillis(),
                scorePercent = score,
                timeTakenSeconds = timeTakenSeconds,
                questionsAnswered = selectedAnswers.values.count { it != null }
            )
        )
        val attempts = attemptDao.getAttemptsForChapter(chapterId).map { it.scorePercent }
        chapterDao.updateMastery(chapterId, ScoringEngine.calculateChapterMastery(attempts))
        if (score >= 50f) chapterDao.setCompleted(chapterId, true, System.currentTimeMillis())
        syncUserProgress()
        markTopicDoneToday()
        return review
    }

    suspend fun resetProgress() {
        chapterDao.resetProgress()
        attemptDao.clear()
        userProgressDao.clear()
        goalDao.clear()
    }

    private suspend fun syncUserProgress() {
        val chapters = chapterDao.observeChapters().first()
        chapters.groupBy { it.subject }.forEach { (subject, items) ->
            userProgressDao.upsert(
                UserProgressEntity(
                    subjectName = subject,
                    completionPercentage = if (items.isEmpty()) 0f else items.count { it.isCompleted } * 100f / items.size,
                    masteryScore = ScoringEngine.calculateSubjectMastery(items.map { it.masteryScore }),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    private suspend fun markTopicDoneToday() {
        val today = LocalDate.now().toString()
        val existing = goalDao.get(today)
        goalDao.upsert(
            DailyGoalEntity(
                goalDate = today,
                topicsCompleted = (existing?.topicsCompleted ?: 0) + 1,
                isCompleted = true,
                streakCount = maxOf(existing?.streakCount ?: 0, 1)
            )
        )
    }
}

private fun QuestionEntity.toDomain(): QuizQuestion = QuizQuestion(
    id = id,
    chapterId = chapterId,
    text = text,
    options = listOf(option1, option2, option3, option4),
    correctOption = correctOption,
    explanation = explanation
)
