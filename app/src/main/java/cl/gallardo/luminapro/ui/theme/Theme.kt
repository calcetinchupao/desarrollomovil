package cl.gallardo.luminapro.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF4A90E2),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE9F9),
    onPrimaryContainer = Color(0xFF001F3F),
    secondary = Color(0xFF03A9F4),
    onSecondary = Color.White,
    surface = Color(0xFFF9FAFB),
    onSurface = Color(0xFF212121),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF2196F3),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = Color(0xFFDCE9F9),
    surface = Color(0xFF121212),
    onSurface = Color(0xFFE0E0E0),
)

@Composable
fun LuminaProTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}