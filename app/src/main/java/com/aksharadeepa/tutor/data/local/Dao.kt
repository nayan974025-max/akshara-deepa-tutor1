package com.aksharadeepa.tutor.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapters ORDER BY subject, id")
    fun observeChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE id = :id")
    suspend fun getChapter(id: Int): ChapterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(chapters: List<ChapterEntity>)

    @Query("UPDATE chapters SET isCompleted = :complete, completionDate = :completionDate WHERE id = :chapterId")
    suspend fun setCompleted(chapterId: Int, complete: Boolean, completionDate: Long?)

    @Query("UPDATE chapters SET masteryScore = :score WHERE id = :chapterId")
    suspend fun updateMastery(chapterId: Int, score: Float)

    @Query("UPDATE chapters SET isCompleted = 0, completionDate = NULL, masteryScore = 0")
    suspend fun resetProgress()

    @Query("SELECT COUNT(*) FROM chapters")
    suspend fun count(): Int
}

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions WHERE chapterId = :chapterId ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomForChapter(chapterId: Int, limit: Int): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Int>): List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<QuestionEntity>)

    @Query("SELECT COUNT(*) FROM questions")
    suspend fun count(): Int
}

@Dao
interface QuizAttemptDao {
    @Query("SELECT * FROM quiz_attempts WHERE chapterId = :chapterId ORDER BY attemptDate DESC")
    suspend fun getAttemptsForChapter(chapterId: Int): List<QuizAttemptEntity>

    @Query("SELECT * FROM quiz_attempts ORDER BY attemptDate DESC")
    fun observeAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert
    suspend fun insert(attempt: QuizAttemptEntity)

    @Query("DELETE FROM quiz_attempts")
    suspend fun clear()
}

@Dao
interface UserProgressDao {
    @Query("SELECT * FROM user_progress ORDER BY subjectName")
    fun observeProgress(): Flow<List<UserProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: UserProgressEntity)

    @Query("DELETE FROM user_progress")
    suspend fun clear()
}

@Dao
interface DailyGoalDao {
    @Query("SELECT * FROM daily_goals ORDER BY goalDate DESC")
    fun observeGoals(): Flow<List<DailyGoalEntity>>

    @Query("SELECT * FROM daily_goals WHERE goalDate = :date")
    suspend fun get(date: String): DailyGoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(goal: DailyGoalEntity)

    @Query("DELETE FROM daily_goals")
    suspend fun clear()
}
