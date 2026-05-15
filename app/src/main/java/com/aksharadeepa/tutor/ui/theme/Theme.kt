package com.aksharadeepa.tutor.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF1B4332),
    secondary = Color(0xFFF7B801),
    tertiary = Color(0xFF2D6A4F),
    background = Color(0xFFF8FAF7),
    surface = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF95D5B2),
    secondary = Color(0xFFFFD166),
    tertiary = Color(0xFF74C69D),
    background = Color(0xFF111814),
    surface = Color(0xFF18221D)
)

@Composable
fun AksharaDeepaTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, content = content)
}
