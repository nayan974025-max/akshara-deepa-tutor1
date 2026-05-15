package com.aksharadeepa.tutor.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aksharadeepa.tutor.domain.DashboardState
import com.aksharadeepa.tutor.domain.UserSettings

@Composable
fun SettingsScreen(
    settings: UserSettings,
    dashboard: DashboardState,
    onBack: () -> Unit,
    onDashboard: () -> Unit,
    onSyllabus: () -> Unit,
    onTests: () -> Unit,
    onAnalytics: () -> Unit,
    onSave: (UserSettings) -> Unit,
    onReset: () -> Unit
) {
    var draft by remember(settings) { mutableStateOf(settings) }
    Scaffold(
        bottomBar = {
            AppBottomBar(
                selected = "profile",
                onDashboard = onDashboard,
                onSyllabus = onSyllabus,
                onTests = onTests,
                onAnalytics = onAnalytics,
                onProfile = {}
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().background(SoftBg).padding(padding).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TopBar(title = "Profile", left = "<", right = "Save")
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SoftCard(Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = draft.studentName,
                    onValueChange = { draft = draft.copy(studentName = it) },
                    label = { Text("Student name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Quizzes taken: ${dashboard.totalQuizzes}")
                Text("Average score: ${dashboard.averageScore.toInt()}%")
            }
            SettingSlider("Quiz duration", draft.quizDurationMinutes, 3..10) {
                draft = draft.copy(quizDurationMinutes = it)
            }
            SettingSlider("Questions per quiz", draft.questionsPerQuiz, 5..15) {
                draft = draft.copy(questionsPerQuiz = it)
            }
            SettingSlider("Daily topic goal", draft.dailyTopicGoal, 1..5) {
                draft = draft.copy(dailyTopicGoal = it)
            }
            SettingSlider("Reminder hour", draft.reminderHour, 0..23) {
                draft = draft.copy(reminderHour = it)
            }
            SettingSlider("Font size", draft.fontScalePercent, 85..130) {
                draft = draft.copy(fontScalePercent = it)
            }
            SoftCard(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Daily reminders")
                        Switch(
                            checked = draft.notificationsEnabled,
                            onCheckedChange = { draft = draft.copy(notificationsEnabled = it) }
                        )
                    }
                    Text("Reminder time: ${draft.reminderHour.toString().padStart(2, '0')}:${draft.reminderMinute.toString().padStart(2, '0')}")
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Notification sound")
                        Switch(
                            checked = draft.soundEnabled,
                            onCheckedChange = { draft = draft.copy(soundEnabled = it) }
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dark theme")
                        Switch(checked = draft.darkTheme, onCheckedChange = { draft = draft.copy(darkTheme = it) })
                    }
                }
            }
            SoftCard(Modifier.fillMaxWidth()) {
                Text("Data Management", fontWeight = FontWeight.Bold)
                Text("Offline storage: Room database, DataStore preferences, bundled seed data")
                Text("All learning progress works without internet.")
            }
            SoftCard(Modifier.fillMaxWidth()) {
                Text("About", fontWeight = FontWeight.Bold)
                Text("Akshara-Deepa SSLC Companion")
                Text("Version 1.0.0")
            }
            Button(onClick = { onSave(draft) }, modifier = Modifier.fillMaxWidth()) { Text("Save settings") }
            OutlinedButton(onClick = onReset, modifier = Modifier.fillMaxWidth()) { Text("Reset progress") }
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back") }
            }
        }
    }
}

@Composable
private fun SettingSlider(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit) {
    SoftCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("$label: $value")
            Slider(
                value = value.toFloat(),
                onValueChange = { onChange(it.toInt().coerceIn(range)) },
                valueRange = range.first.toFloat()..range.last.toFloat(),
                steps = (range.last - range.first - 1).coerceAtLeast(0)
            )
        }
    }
}
