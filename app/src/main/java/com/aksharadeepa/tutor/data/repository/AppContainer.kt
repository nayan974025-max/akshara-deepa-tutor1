package com.aksharadeepa.tutor.data.repository

import android.content.Context
import com.aksharadeepa.tutor.data.local.AppDatabase
import com.aksharadeepa.tutor.data.preferences.UserPreferences
import com.aksharadeepa.tutor.worker.DailyReminderScheduler

class AppContainer(context: Context) {
    private val db = AppDatabase.get(context)
    val preferences = UserPreferences(context)
    val reminderScheduler = DailyReminderScheduler(context)
    val repository = TutorRepository(
        db.chapterDao(),
        db.questionDao(),
        db.quizAttemptDao(),
        db.userProgressDao(),
        db.dailyGoalDao()
    )
}
