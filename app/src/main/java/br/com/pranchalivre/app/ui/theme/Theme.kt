package br.com.pranchalivre.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF2F5D62),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7E8E4),
    onPrimaryContainer = Color(0xFF102A2C),
    secondary = Color(0xFF9A6B00),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE2A6),
    onSecondaryContainer = Color(0xFF2B1D00),
    tertiary = Color(0xFF6B5B3E),
    background = Color(0xFFF7F3EC),
    onBackground = Color(0xFF1F2933),
    surface = Color(0xFFFFFBF5),
    onSurface = Color(0xFF1F2933),
    surfaceVariant = Color(0xFFE9E3D8),
    onSurfaceVariant = Color(0xFF4A5560),
    outline = Color(0xFF7A858F),
    error = Color(0xFFB3261E),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9ED1D6),
    onPrimary = Color(0xFF0B3438),
    primaryContainer = Color(0xFF1D4A4F),
    onPrimaryContainer = Color(0xFFD7E8E4),
    secondary = Color(0xFFF3C46B),
    onSecondary = Color(0xFF3A2A00),
    secondaryContainer = Color(0xFF574200),
    onSecondaryContainer = Color(0xFFFFE2A6),
    tertiary = Color(0xFFD7C39E),
    background = Color(0xFF14191D),
    onBackground = Color(0xFFE7E1D8),
    surface = Color(0xFF1B2227),
    onSurface = Color(0xFFE7E1D8),
    surfaceVariant = Color(0xFF2A333A),
    onSurfaceVariant = Color(0xFFB9C3CB),
    outline = Color(0xFF8B959E),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
)

@Composable
fun PranchaLivreTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
