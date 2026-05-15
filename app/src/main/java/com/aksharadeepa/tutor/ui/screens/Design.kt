package com.aksharadeepa.tutor.ui.screens

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

val AppBlue = Color(0xFF38BDF8)
val AppGreen = Color(0xFF52E87C)
val AppOrange = Color(0xFFF59E0B)
val AppPurple = Color(0xFFA78BFA)
val AppCyan = Color(0xFF8ED5FF)
val AppRed = Color(0xFFFFB4AB)
val SoftBg = Color(0xFF0B1326)
val PaperBg = Color(0xFF131B2E)
val MutedText = Color(0xFFBDC8D1)
val DeepSurface = Color(0xFF171F33)
val RaisedSurface = Color(0xFF222A3D)
val SurfaceVariant = Color(0xFF2D3449)
val Ink = Color(0xFFDAE2FD)
val Midnight = Color(0xFF060E20)

@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = DeepSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        content = { Column(Modifier.padding(if (compact) 14.dp else 20.dp), content = content) }
    )
}

@Composable
fun TopBar(title: String, left: String = "", right: String = "", modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().background(DeepSurface.copy(alpha = 0.92f)).padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(left, color = AppBlue, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Text(title, color = AppCyan, fontWeight = FontWeight.Bold, fontSize = 24.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(3f))
        Text(right, color = AppGreen, fontSize = 13.sp, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
    }
}

@Composable
fun SubjectProgressRow(
    name: String,
    percent: Float,
    subtitle: String? = null,
    color: Color,
    iconText: String,
    modifier: Modifier = Modifier
) {
    SoftCard(modifier = modifier.fillMaxWidth(), compact = true) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(color.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(iconText, color = color, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(name, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text("${percent.toInt()}%", color = color, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                subtitle?.let { Text(it, color = MutedText, fontSize = 13.sp) }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { percent.coerceIn(0f, 100f) / 100f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = color,
                    trackColor = SurfaceVariant,
                    strokeCap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun AppBottomBar(
    selected: String,
    onDashboard: () -> Unit,
    onSyllabus: () -> Unit,
    onTests: () -> Unit,
    onAnalytics: () -> Unit,
    onProfile: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth()
            .background(DeepSurface.copy(alpha = 0.96f))
            .border(1.dp, Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomItem("Mission", "⌂", selected == "dashboard", onDashboard)
        BottomItem("Syllabus", "☰", selected == "syllabus", onSyllabus)
        BottomItem("Quiz", "?", selected == "tests", onTests)
        BottomItem("Analysis", "◇", selected == "analytics", onAnalytics)
        BottomItem("Profile", "○", selected == "profile", onProfile)
    }
}

@Composable
private fun BottomItem(label: String, icon: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) AppBlue else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(icon, color = if (selected) Color(0xFF00354A) else MutedText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, color = if (selected) Color(0xFF00354A) else MutedText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun CircularProgressBadge(percent: Float, label: String, modifier: Modifier = Modifier) {
    Box(modifier.size(132.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(132.dp)) {
            drawCircle(SurfaceVariant, style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round))
            drawArc(
                brush = Brush.sweepGradient(listOf(AppBlue, AppGreen, AppCyan, AppBlue)),
                startAngle = -90f,
                sweepAngle = 360f * (percent.coerceIn(0f, 100f) / 100f),
                useCenter = false,
                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${percent.toInt()}%", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = AppBlue)
            Text(label, fontSize = 12.sp, color = MutedText, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun RadarChart(
    labels: List<String>,
    values: List<Float>,
    modifier: Modifier = Modifier,
    fillColor: Color = AppBlue
) {
    Canvas(modifier) {
        val count = min(labels.size, values.size)
        if (count < 3) return@Canvas
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = min(size.width, size.height) * 0.32f
        val paint = Paint().apply {
            color = android.graphics.Color.rgb(189, 200, 209)
            textSize = 11.sp.toPx()
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        repeat(4) { ring ->
            val r = radius * (ring + 1) / 4f
            val path = Path()
            repeat(count) { i ->
                val p = polar(center, r, i, count)
                if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            }
            path.close()
            drawPath(path, color = AppCyan.copy(alpha = 0.13f), style = Stroke(width = 1.dp.toPx()))
        }
        repeat(count) { i ->
            val end = polar(center, radius, i, count)
            drawLine(AppCyan.copy(alpha = 0.13f), center, end, strokeWidth = 1.dp.toPx())
            val labelPoint = polar(center, radius * 1.28f, i, count)
            drawContext.canvas.nativeCanvas.drawText(labels[i], labelPoint.x, labelPoint.y, paint)
        }
        val valuePath = Path()
        repeat(count) { i ->
            val p = polar(center, radius * (values[i].coerceIn(0f, 100f) / 100f), i, count)
            if (i == 0) valuePath.moveTo(p.x, p.y) else valuePath.lineTo(p.x, p.y)
        }
        valuePath.close()
        drawPath(valuePath, color = fillColor.copy(alpha = 0.25f))
        drawPath(valuePath, color = fillColor, style = Stroke(width = 3.dp.toPx()))
        repeat(count) { i ->
            val p = polar(center, radius * (values[i].coerceIn(0f, 100f) / 100f), i, count)
            drawCircle(Midnight, radius = 6.dp.toPx(), center = p)
            drawCircle(fillColor, radius = 4.dp.toPx(), center = p)
        }
    }
}

private fun polar(center: Offset, radius: Float, index: Int, count: Int): Offset {
    val angle = (-PI / 2.0) + (2.0 * PI * index / count)
    return Offset(
        x = center.x + radius * cos(angle).toFloat(),
        y = center.y + radius * sin(angle).toFloat()
    )
}

@Composable
fun SectionTitle(text: String) {
    Text(text, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
}

@Composable
fun Pill(text: String, color: Color) {
    Text(
        text = text,
        color = color,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.border(1.dp, color.copy(alpha = 0.45f), CircleShape)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.10f))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}
