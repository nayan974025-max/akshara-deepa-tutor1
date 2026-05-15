package com.aksharadeepa.tutor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aksharadeepa.tutor.data.local.ChapterEntity
import com.aksharadeepa.tutor.domain.DashboardState

@Composable
fun HomeScreen(
    state: DashboardState,
    chapters: List<ChapterEntity>,
    onSyllabus: () -> Unit,
    onSettings: () -> Unit,
    onAnalytics: () -> Unit,
    onQuiz: (Int) -> Unit
) {
    Scaffold(
        containerColor = SoftBg,
        bottomBar = {
            AppBottomBar(
                selected = "dashboard",
                onDashboard = {},
                onSyllabus = onSyllabus,
                onTests = { chapters.firstOrNull()?.let { onQuiz(it.id) } },
                onAnalytics = onAnalytics,
                onProfile = onSettings
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize()
                .background(SoftBg)
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            TopBar(title = "Akshara-Deepa", left = "SSLC", right = "Offline")
            Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                HeroMissionCard(state = state, onSyllabus = onSyllabus)
                StudyAndQuizWorkspace(chapters = chapters, onQuiz = onQuiz, onSyllabus = onSyllabus)
                ProgressStrip(state = state)
                AnalyticsPreview(state = state, chapters = chapters, onQuiz = onQuiz, onAnalytics = onAnalytics)
            }
        }
    }
}

@Composable
private fun HeroMissionCard(state: DashboardState, onSyllabus: () -> Unit) {
    SoftCard(
        Modifier.fillMaxWidth().background(
            Brush.horizontalGradient(listOf(DeepSurface, Color(0xFF102B45))),
            RoundedCornerShape(24.dp)
        )
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            CircularProgressBadge(state.overallProgress, "Mission")
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Good evening, ${state.studentName}", color = MutedText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text("Turn today's topic into exam confidence.", color = Ink, fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("${state.streakCount.coerceAtLeast(if (state.todayGoalComplete) 1 else 0)} day streak", AppGreen)
                    Pill("${state.totalQuizzes} quizzes", AppBlue)
                }
                Button(
                    onClick = onSyllabus,
                    colors = ButtonDefaults.buttonColors(containerColor = AppBlue, contentColor = Color(0xFF00354A)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Text("Continue Mission Map", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StudyAndQuizWorkspace(
    chapters: List<ChapterEntity>,
    onQuiz: (Int) -> Unit,
    onSyllabus: () -> Unit
) {
    val current = chapters.firstOrNull { !it.isCompleted } ?: chapters.firstOrNull()
    BoxWithConstraints {
        val wide = maxWidth >= 620.dp
        if (wide) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                NotesPane(current, Modifier.weight(1f), onSyllabus)
                QuizPane(current, Modifier.weight(1f), onQuiz)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                NotesPane(current, Modifier.fillMaxWidth(), onSyllabus)
                QuizPane(current, Modifier.fillMaxWidth(), onQuiz)
            }
        }
    }
}

@Composable
private fun NotesPane(chapter: ChapterEntity?, modifier: Modifier, onSyllabus: () -> Unit) {
    SoftCard(modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Short Notes", color = AppCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(chapter?.name ?: "Choose a chapter", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.size(44.dp).clip(CircleShape).background(AppBlue.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                Text("Aa", color = AppBlue, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(14.dp))
        listOf(
            "Read the core definition first, then solve one example.",
            "Mark formulae and key dates as revision cards.",
            "After reading, attempt the 5-question micro quiz immediately."
        ).forEach { point ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("•", color = AppGreen, fontSize = 20.sp)
                Text(point, color = MutedText, fontSize = 16.sp, lineHeight = 23.sp, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = onSyllabus,
            colors = ButtonDefaults.buttonColors(containerColor = RaisedSurface, contentColor = Ink),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Open Notes Library")
        }
    }
}

@Composable
private fun QuizPane(chapter: ChapterEntity?, modifier: Modifier, onQuiz: (Int) -> Unit) {
    SoftCard(modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Timed Quiz", color = AppOrange, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("5 MCQs • 5 min", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(AppOrange.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                Text("15", color = AppOrange, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            chapter?.let { "${it.subject}: ${it.name}" } ?: "Pick a chapter from the Mission Map.",
            color = MutedText,
            fontSize = 16.sp,
            lineHeight = 23.sp
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuizMetric("Gap", if ((chapter?.masteryScore ?: 0f) < 50f) "High" else "Low", AppRed, Modifier.weight(1f))
            QuizMetric("Mastery", "${(chapter?.masteryScore ?: 0f).toInt()}%", AppBlue, Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { chapter?.let { onQuiz(it.id) } },
            enabled = chapter != null,
            colors = ButtonDefaults.buttonColors(containerColor = AppBlue, contentColor = Color(0xFF00354A)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) {
            Text("Start Quiz", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun QuizMetric(label: String, value: String, color: Color, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(color.copy(alpha = 0.10f)).padding(12.dp)) {
        Text(label, color = MutedText, fontSize = 12.sp)
        Text(value, color = color, fontSize = 19.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ProgressStrip(state: DashboardState) {
    SoftCard(Modifier.fillMaxWidth(), compact = true) {
        Text("Subject Velocity", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        state.subjects.take(4).forEachIndexed { index, subject ->
            val colors = listOf(AppBlue, AppGreen, AppOrange, AppPurple)
            SubjectProgressRow(
                name = subject.subject,
                percent = if (subject.masteryScore == 0f) subject.completionPercent else subject.masteryScore,
                subtitle = "${subject.completedChapters}/${subject.totalChapters} chapters completed",
                color = colors[index % colors.size],
                iconText = subject.subject.take(1),
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }
    }
}

@Composable
private fun AnalyticsPreview(
    state: DashboardState,
    chapters: List<ChapterEntity>,
    onQuiz: (Int) -> Unit,
    onAnalytics: () -> Unit
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        SoftCard(Modifier.weight(1f).height(260.dp).clickable(onClick = onAnalytics), compact = true) {
            Text("Strength Map", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            RadarChart(
                labels = state.subjects.map { it.subject.take(5).uppercase() }.ifEmpty { listOf("MATH", "SCI", "SOC") },
                values = state.subjects.map { if (it.masteryScore == 0f) it.completionPercent else it.masteryScore }.ifEmpty { listOf(65f, 40f, 75f) },
                modifier = Modifier.fillMaxWidth().weight(1f),
                fillColor = AppBlue
            )
        }
        SoftCard(Modifier.weight(1f).height(260.dp), compact = true) {
            Text("Gap Areas", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            val gaps = state.gapAreas.take(3)
            if (gaps.isEmpty()) {
                Text("No weak chapters yet. Take quizzes to reveal your map.", color = MutedText, fontSize = 14.sp)
            } else {
                gaps.forEach { gap ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(AppRed.copy(alpha = 0.10f)).clickable { onQuiz(gap.chapterId) }.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(gap.chapterName, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(gap.subject, color = MutedText, fontSize = 12.sp)
                        }
                        Text("${gap.masteryScore.toInt()}%", color = AppRed, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
            if (gaps.isEmpty() && chapters.isNotEmpty()) {
                Button(
                    onClick = { onQuiz(chapters.first().id) },
                    colors = ButtonDefaults.buttonColors(containerColor = AppBlue, contentColor = Color(0xFF00354A)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Create Baseline")
                }
            }
        }
    }
}
