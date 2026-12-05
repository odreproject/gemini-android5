package com.odregemini.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.odregemini.app.model.ThemeMode

val GeminiBlue = Color(0xFF4285F4)
val GeminiPurple = Color(0xFF9B72CB)
val GeminiPink = Color(0xFFD96570)
val GeminiCyan = Color(0xFF4FD1C5)

val GeminiGradientBrush = Brush.linearGradient(
    colors = listOf(GeminiBlue, GeminiPurple, GeminiPink)
)

private val GeminiDarkColors = darkColorScheme(
    primary = Color(0xFFA8C7FA),
    onPrimary = Color(0xFF062E6F),
    secondary = Color(0xFFC2E7FF),
    background = Color(0xFF131314),
    onBackground = Color(0xFFE3E3E3),
    surface = Color(0xFF1E1F20),
    onSurface = Color(0xFFE3E3E3),
    surfaceVariant = Color(0xFF282A2C),
    onSurfaceVariant = Color(0xFFC4C7C5),
    outline = Color(0xFF444746),
    error = Color(0xFFF2B8B5)
)

private val GeminiLightColors = lightColorScheme(
    primary = Color(0xFF0B57D0),
    onPrimary = Color.White,
    secondary = Color(0xFF00639B),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF1F1F1F),
    surface = Color(0xFFF0F4F9),
    onSurface = Color(0xFF1F1F1F),
    surfaceVariant = Color(0xFFE9EEF6),
    onSurfaceVariant = Color(0xFF444746),
    outline = Color(0xFFC4C7C5),
    error = Color(0xFFB3261E)
)

@Composable
fun GeminiAndroid5Theme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (useDark) GeminiDarkColors else GeminiLightColors,
        content = content
    )
}
