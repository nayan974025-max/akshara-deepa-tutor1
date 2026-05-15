package com.aksharadeepa.tutor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.aksharadeepa.tutor.data.local.ChapterEntity
import com.aksharadeepa.tutor.data.preferences.UserPreferences
import com.aksharadeepa.tutor.data.repository.TutorRepository
import com.aksharadeepa.tutor.domain.DashboardState
import com.aksharadeepa.tutor.domain.QuizQuestion
import com.aksharadeepa.tutor.domain.ReviewItem
import com.aksharadeepa.tutor.domain.UserSettings
import com.aksharadeepa.tutor.worker.DailyReminderScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(
    private val repository: TutorRepository,
    private val preferences: UserPreferences,
    private val reminderScheduler: DailyReminderScheduler
) : ViewModel() {
    val settings: StateFlow<UserSettings> = preferences.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())

    val chapters: StateFlow<List<ChapterEntity>> = repository.chapters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val dashboard: StateFlow<DashboardState> = settings
        .flatMapLatest { repository.dashboard(it.studentName) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardState())

    private val _quiz = MutableStateFlow(QuizUiState())
    val quiz: StateFlow<QuizUiState> = _quiz
    private var timerJob: Job? = null

    init {
        viewModelScope.launch { repository.seedIfNeeded() }
    }

    fun saveSettings(settings: UserSettings) = viewModelScope.launch {
        preferences.save(settings)
        if (settings.notificationsEnabled) {
            reminderScheduler.schedule(settings.reminderHour, settings.reminderMinute)
        } else {
            reminderScheduler.cancel()
        }
    }

    fun toggleChapter(chapterId: Int, complete: Boolean) = viewModelScope.launch {
        repository.setChapterCompleted(chapterId, complete)
    }

    fun startQuiz(chapterId: Int) = viewModelScope.launch {
        val activeSettings = settings.value
        val chapter = repository.getChapter(chapterId)
        val questions = repository.getQuizQuestions(chapterId, activeSettings.questionsPerQuiz)
        val totalSeconds = activeSettings.quizDurationMinutes * 60
        _quiz.value = QuizUiState(
            chapterId = chapterId,
            chapterName = chapter?.name ?: "Quiz",
            questions = questions,
            selectedAnswers = emptyMap(),
            currentIndex = 0,
            secondsRemaining = totalSeconds,
            totalSeconds = totalSeconds,
            reviewItems = emptyList(),
            submitted = false
        )
        startTimer()
    }

    fun selectAnswer(questionId: Int, option: Int) {
        val current = _quiz.value
        _quiz.value = current.copy(selectedAnswers = current.selectedAnswers + (questionId to option))
    }

    fun nextQuestion() {
        val current = _quiz.value
        _quiz.value = current.copy(currentIndex = (current.currentIndex + 1).coerceAtMost(current.questions.lastIndex))
    }

    fun previousQuestion() {
        val current = _quiz.value
        _quiz.value = current.copy(currentIndex = (current.currentIndex - 1).coerceAtLeast(0))
    }

    fun submitQuiz() = viewModelScope.launch {
        val current = _quiz.value
        if (current.submitted || current.questions.isEmpty()) return@launch
        timerJob?.cancel()
        val answers = current.questions.associate { it.id to current.selectedAnswers[it.id] }
        val timeTaken = (current.totalSeconds - current.secondsRemaining).toLong()
        val review = repository.submitQuiz(current.chapterId, answers, timeTaken)
        _quiz.value = current.copy(reviewItems = review, submitted = true)
    }

    fun resetProgress() = viewModelScope.launch {
        repository.resetProgress()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_quiz.value.secondsRemaining > 0 && !_quiz.value.submitted) {
                delay(1_000)
                _quiz.value = _quiz.value.copy(secondsRemaining = _quiz.value.secondsRemaining - 1)
            }
            if (!_quiz.value.submitted) submitQuiz()
        }
    }
}

data class QuizUiState(
    val chapterId: Int = 0,
    val chapterName: String = "Quiz",
    val questions: List<QuizQuestion> = emptyList(),
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val currentIndex: Int = 0,
    val secondsRemaining: Int = 0,
    val totalSeconds: Int = 0,
    val reviewItems: List<ReviewItem> = emptyList(),
    val submitted: Boolean = false
) {
    val currentQuestion: QuizQuestion? = questions.getOrNull(currentIndex)
    val score: Int = reviewItems.count { it.isCorrect }
}

class AppViewModelFactory(
    private val repository: TutorRepository,
    private val preferences: UserPreferences,
    private val reminderScheduler: DailyReminderScheduler
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return AppViewModel(repository, preferences, reminderScheduler) as T
    }
}
