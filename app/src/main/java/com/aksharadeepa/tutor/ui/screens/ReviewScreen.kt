package com.aksharadeepa.tutor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aksharadeepa.tutor.viewmodel.QuizUiState

@Composable
fun ReviewScreen(state: QuizUiState, onHome: () -> Unit, onRetake: () -> Unit) {
    val percent = if (state.reviewItems.isEmpty()) 0 else state.score * 100 / state.reviewItems.size
    Column(Modifier.fillMaxSize().background(SoftBg)) {
        TopBar(title = "Quiz Review & Mastery", left = "<", right = "Done")
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SoftCard(Modifier.fillMaxWidth()) {
                Text("Your Score", fontSize = 24.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Text("$percent%", color = AppGreen, fontSize = 64.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Text("${state.score}/${state.reviewItems.size} Questions Mastered", fontSize = 22.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Text("Keep practicing to eliminate gaps!", fontSize = 22.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
            state.reviewItems.forEachIndexed { index, item ->
                SoftCard(Modifier.fillMaxWidth()) {
                    Text("Question ${index + 1}: ${item.question.text}", fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                    val selected = item.selectedOption?.let { item.question.options[it - 1] } ?: "Not answered"
                    AnswerBand(
                        text = if (item.isCorrect) "A. $selected" else "Your Answer: $selected",
                        label = if (item.isCorrect) "Correct" else "Incorrect",
                        color = if (item.isCorrect) AppGreen else AppRed
                    )
                    if (!item.isCorrect) {
                        AnswerBand(
                            text = "Correct Answer: ${item.question.options[item.question.correctOption - 1]}",
                            label = "",
                            color = AppGreen
                        )
                    }
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFFF0F1F5)).padding(14.dp)
                    ) {
                        Text("Explanation", fontWeight = FontWeight.Bold, fontSize = 21.sp)
                        Text(item.question.explanation, fontSize = 20.sp)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().background(Color.White).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            OutlinedButton(onClick = onRetake, modifier = Modifier.weight(1f).height(58.dp)) { Text("Review Missed", fontSize = 21.sp) }
            Button(onClick = onHome, colors = ButtonDefaults.buttonColors(containerColor = AppBlue), modifier = Modifier.weight(1f).height(58.dp)) {
                Text("Back to Syllabus", fontSize = 21.sp)
            }
        }
    }
}

@Composable
private fun AnswerBand(text: String, label: String, color: Color) {
    Row(
        Modifier.fillMaxWidth()
            .padding(top = 12.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text, fontSize = 20.sp)
        if (label.isNotBlank()) Text(label, color = color, fontSize = 20.sp)
    }
}
