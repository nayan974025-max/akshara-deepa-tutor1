package com.aksharadeepa.tutor.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aksharadeepa.tutor.domain.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsStore by preferencesDataStore("user_settings")

class UserPreferences(private val context: Context) {
    private object Keys {
        val name = stringPreferencesKey("student_name")
        val duration = intPreferencesKey("quiz_duration")
        val count = intPreferencesKey("question_count")
        val goal = intPreferencesKey("daily_goal")
        val reminderHour = intPreferencesKey("reminder_hour")
        val reminderMinute = intPreferencesKey("reminder_minute")
        val notifications = booleanPreferencesKey("notifications_enabled")
        val sound = booleanPreferencesKey("notification_sound")
        val fontScale = intPreferencesKey("font_scale")
        val dark = booleanPreferencesKey("dark_theme")
    }

    val settings: Flow<UserSettings> = context.settingsStore.data.map { prefs ->
        UserSettings(
            studentName = prefs[Keys.name] ?: "Student",
            quizDurationMinutes = prefs[Keys.duration] ?: 5,
            questionsPerQuiz = prefs[Keys.count] ?: 5,
            dailyTopicGoal = prefs[Keys.goal] ?: 1,
            reminderHour = prefs[Keys.reminderHour] ?: 19,
            reminderMinute = prefs[Keys.reminderMinute] ?: 0,
            notificationsEnabled = prefs[Keys.notifications] ?: true,
            soundEnabled = prefs[Keys.sound] ?: true,
            fontScalePercent = prefs[Keys.fontScale] ?: 100,
            darkTheme = prefs[Keys.dark] ?: false
        )
    }

    suspend fun save(settings: UserSettings) {
        context.settingsStore.edit { prefs ->
            prefs[Keys.name] = settings.studentName.ifBlank { "Student" }
            prefs[Keys.duration] = settings.quizDurationMinutes.coerceIn(3, 10)
            prefs[Keys.count] = settings.questionsPerQuiz.coerceIn(5, 15)
            prefs[Keys.goal] = settings.dailyTopicGoal.coerceIn(1, 5)
            prefs[Keys.reminderHour] = settings.reminderHour.coerceIn(0, 23)
            prefs[Keys.reminderMinute] = settings.reminderMinute.coerceIn(0, 59)
            prefs[Keys.notifications] = settings.notificationsEnabled
            prefs[Keys.sound] = settings.soundEnabled
            prefs[Keys.fontScale] = settings.fontScalePercent.coerceIn(85, 130)
            prefs[Keys.dark] = settings.darkTheme
        }
    }
}
