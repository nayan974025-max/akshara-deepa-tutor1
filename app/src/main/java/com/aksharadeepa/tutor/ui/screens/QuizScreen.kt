package com.aksharadeepa.tutor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aksharadeepa.tutor.viewmodel.QuizUiState

@Composable
fun QuizScreen(
    state: QuizUiState,
    onBack: () -> Unit,
    onSelect: (Int, Int) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSubmit: () -> Unit
) {
    val question = state.currentQuestion
    val progress = if (state.questions.isEmpty()) 0f else (state.currentIndex + 1f) / state.questions.size
    Column(
        Modifier.fillMaxSize().background(SoftBg).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("Back", color = AppBlue, fontWeight = FontWeight.Bold) }
            TimerChip(state.secondsRemaining)
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(state.chapterName, color = AppCyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("Quiz Engine", color = Ink, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = AppBlue,
                trackColor = SurfaceVariant
            )
            Text("Question ${state.currentIndex + 1} of ${state.questions.size}", color = MutedText, fontSize = 13.sp)
        }

        SoftCard(Modifier.fillMaxWidth().weight(1f)) {
            if (question == null) {
                Text("No questions found for this chapter yet.", color = Ink, fontSize = 22.sp)
            } else {
                Text(question.text, color = Ink, fontSize = 23.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(20.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    question.options.forEachIndexed { index, option ->
                        val optionNumber = index + 1
                        val selected = state.selectedAnswers[question.id] == optionNumber
                        QuizOption(
                            letter = ('A' + index).toString(),
                            text = option,
                            selected = selected,
                            onClick = { onSelect(question.id, optionNumber) }
                        )
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onPrevious,
                enabled = state.currentIndex > 0,
                colors = ButtonDefaults.buttonColors(containerColor = RaisedSurface, contentColor = Ink),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).height(50.dp)
            ) { Text("Previous") }
            Button(
                onClick = onNext,
                enabled = state.currentIndex < state.questions.lastIndex,
                colors = ButtonDefaults.buttonColors(containerColor = RaisedSurface, contentColor = Ink),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).height(50.dp)
            ) { Text("Next") }
        }
        Button(
            onClick = onSubmit,
            enabled = state.questions.isNotEmpty() && !state.submitted,
            colors = ButtonDefaults.buttonColors(containerColor = AppBlue, contentColor = Color(0xFF00354A)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().height(58.dp).testTag("submit_quiz")
        ) {
            Text(if (state.submitted) "Submitted" else "Submit Quiz", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TimerChip(seconds: Int) {
    val urgent = seconds <= 60
    Row(
        Modifier.clip(CircleShape)
            .background(if (urgent) AppRed.copy(alpha = 0.16f) else RaisedSurface)
            .border(1.dp, if (urgent) AppRed.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.08f), CircleShape)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(Modifier.size(9.dp).clip(CircleShape).background(if (urgent) AppRed else AppGreen))
        Text("${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}", color = if (urgent) AppRed else AppBlue, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun QuizOption(letter: String, text: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) AppBlue.copy(alpha = 0.16f) else RaisedSurface)
            .border(1.dp, if (selected) AppBlue else Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(if (selected) AppBlue else SurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(letter, color = if (selected) Color(0xFF00354A) else AppCyan, fontWeight = FontWeight.Bold)
        }
        Text(text, color = if (selected) Ink else MutedText, fontSize = 16.sp, lineHeight = 22.sp, modifier = Modifier.weight(1f))
    }
}
