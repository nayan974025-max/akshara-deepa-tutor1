package com.aksharadeepa.tutor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aksharadeepa.tutor.data.local.ChapterEntity
import com.aksharadeepa.tutor.domain.DashboardState

@Composable
fun AnalyticsScreen(
    dashboard: DashboardState,
    chapters: List<ChapterEntity>,
    onBack: () -> Unit,
    onDashboard: () -> Unit,
    onSyllabus: () -> Unit,
    onTests: () -> Unit,
    onProfile: () -> Unit
) {
    val labels = dashboard.subjects.map { it.subject }.ifEmpty { listOf("Maths", "Science", "Social") }
    val values = dashboard.subjects.map { if (it.masteryScore == 0f) it.completionPercent else it.masteryScore }.ifEmpty { listOf(65f, 40f, 75f) }
    Scaffold(
        bottomBar = {
            AppBottomBar(
                selected = "analytics",
                onDashboard = onDashboard,
                onSyllabus = onSyllabus,
                onTests = onTests,
                onAnalytics = {},
                onProfile = onProfile
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().background(SoftBg).padding(padding).verticalScroll(rememberScrollState())) {
            TopBar(title = "Strength Map & Analytics", left = "<", right = "")
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SoftCard(Modifier.fillMaxWidth()) {
                    Text("Radar Chart", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    RadarChart(labels = labels, values = values, modifier = Modifier.fillMaxWidth().height(360.dp), fillColor = AppBlue)
                    Row(Modifier.fillMaxWidth()) {
                        androidx.compose.material3.Button(onClick = {}, modifier = Modifier.weight(1f)) { Text("Current View") }
                        OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) { Text("Progress Over Time") }
                    }
                }
                SectionTitle("Gap Areas (Mastery < 50%)")
                SoftCard(Modifier.fillMaxWidth()) {
                    val gaps = chapters.filter { it.masteryScore > 0f && it.masteryScore < 50f }.sortedBy { it.masteryScore }
                    if (gaps.isEmpty()) Text("No gap areas yet. Complete a quiz to reveal weak topics.", fontSize = 20.sp)
                    gaps.take(4).forEach {
                        AnalyticsProgress("${it.subject} - ${it.name} (${it.masteryScore.toInt()}%)", it.masteryScore, AppRed)
                    }
                }
                SectionTitle("Strengths")
                SoftCard(Modifier.fillMaxWidth()) {
                    val strengths = chapters.filter { it.masteryScore >= 75f }.sortedByDescending { it.masteryScore }
                    if (strengths.isEmpty()) Text("Strong chapters will appear here after high quiz scores.", fontSize = 20.sp)
                    strengths.take(4).forEach {
                        AnalyticsProgress("${it.subject} - ${it.name} (${it.masteryScore.toInt()}%)", it.masteryScore, AppGreen)
                    }
                }
                OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back") }
            }
        }
    }
}

@Composable
private fun AnalyticsProgress(label: String, percent: Float, color: androidx.compose.ui.graphics.Color) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(label, fontSize = 21.sp)
        LinearProgressIndicator(
            progress = { percent / 100f },
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
            color = color,
            trackColor = androidx.compose.ui.graphics.Color(0xFFE1E3E8)
        )
    }
}
