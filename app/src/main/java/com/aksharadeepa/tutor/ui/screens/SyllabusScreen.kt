package com.aksharadeepa.tutor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aksharadeepa.tutor.data.local.ChapterEntity

@Composable
fun SyllabusScreen(
    chapters: List<ChapterEntity>,
    onBack: () -> Unit,
    onToggle: (Int, Boolean) -> Unit,
    onDashboard: () -> Unit,
    onTests: () -> Unit,
    onAnalytics: () -> Unit,
    onProfile: () -> Unit,
    onQuiz: (Int) -> Unit
) {
    val expanded = remember { mutableStateMapOf<String, Boolean>() }
    val overall = if (chapters.isEmpty()) 0f else chapters.count { it.isCompleted } * 100f / chapters.size
    Scaffold(
        containerColor = SoftBg,
        bottomBar = {
            AppBottomBar(
                selected = "syllabus",
                onDashboard = onDashboard,
                onSyllabus = {},
                onTests = onTests,
                onAnalytics = onAnalytics,
                onProfile = onProfile
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().background(SoftBg).padding(padding).verticalScroll(rememberScrollState())
        ) {
            TopBar(title = "Mission Map", left = "Back", right = "Offline")
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SoftCard(Modifier.fillMaxWidth()) {
                    Text("SSLC Self-Study Roadmap", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Text("Read a compact note, mark progress, then prove mastery with a timed quiz.", color = MutedText, fontSize = 15.sp, lineHeight = 22.sp)
                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { overall / 100f },
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                        color = AppBlue,
                        trackColor = SurfaceVariant
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${overall.toInt()}% completed", color = AppBlue, fontWeight = FontWeight.Bold)
                        Text("${chapters.count { it.isCompleted }}/${chapters.size} chapters", color = MutedText)
                    }
                }

                chapters.groupBy { it.subject }.forEach { (subject, items) ->
                    val isExpanded = expanded[subject] ?: (subject in listOf("Mathematics", "Science"))
                    val completed = items.count { it.isCompleted }
                    val percent = if (items.isEmpty()) 0f else completed * 100f / items.size
                    SoftCard(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.fillMaxWidth().clickable { expanded[subject] = !isExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(subject, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                Text("$completed of ${items.size} missions complete", color = MutedText, fontSize = 13.sp)
                            }
                            Text(if (isExpanded) "Hide" else "Open", color = AppBlue, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { percent / 100f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                            color = if (percent >= 70f) AppGreen else AppBlue,
                            trackColor = SurfaceVariant
                        )
                        if (isExpanded) {
                            Spacer(Modifier.height(10.dp))
                            items.forEachIndexed { index, chapter ->
                                ChapterMissionRow(index, chapter, onToggle, onQuiz)
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = onBack,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AppBlue),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("Back")
                }
            }
        }
    }
}

@Composable
private fun ChapterMissionRow(
    index: Int,
    chapter: ChapterEntity,
    onToggle: (Int, Boolean) -> Unit,
    onQuiz: (Int) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp).clip(RoundedCornerShape(18.dp)).background(RaisedSurface).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Checkbox(
            checked = chapter.isCompleted,
            onCheckedChange = { onToggle(chapter.id, it) },
            colors = CheckboxDefaults.colors(checkedColor = AppGreen, uncheckedColor = MutedText, checkmarkColor = Color(0xFF003915))
        )
        Column(Modifier.weight(1f)) {
            Text("${index + 1}. ${chapter.name}", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text("${chapter.topicCount} concepts • mastery ${chapter.masteryScore.toInt()}%", color = MutedText, fontSize = 12.sp)
        }
        TextButton(onClick = { onQuiz(chapter.id) }) {
            Text("Quiz", color = AppBlue, fontWeight = FontWeight.Bold)
        }
    }
}
