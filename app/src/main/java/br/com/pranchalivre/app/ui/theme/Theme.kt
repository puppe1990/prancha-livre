package br.com.pranchalivre.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import br.com.pranchalivre.app.R

object PranchaColors {
    val Ink = Color(0xFF0E2A28)
    val InkRaised = Color(0xFF183B38)
    val Paper = Color(0xFFF6F1E6)
    val Cream = Color(0xFFFFFBF2)
    val CreamMuted = Color(0xFFEDE6D8)
    val InkSecondary = Color(0xFF4E5E5A)
    val InkMuted = Color(0xFF7A8884)
    val Hairline = Color(0x1F0E2A28)
    val Marigold = Color(0xFFF2B33D)
    val MarigoldDeep = Color(0xFFC48A1C)
    val Clay = Color(0xFFB9583B)
    val Sage = Color(0xFF4E7A63)
    val Error = Color(0xFFB4452D)
}

val FrauncesFamily = FontFamily(
    Font(R.font.fraunces_semibold, weight = FontWeight.Normal),
    Font(R.font.fraunces_semibold, weight = FontWeight.Medium),
    Font(R.font.fraunces_semibold, weight = FontWeight.SemiBold),
    Font(R.font.fraunces_semibold, weight = FontWeight.Bold),
)

val AtkinsonFamily = FontFamily(
    Font(R.font.atkinson_regular, weight = FontWeight.Normal),
    Font(R.font.atkinson_regular, weight = FontWeight.Medium),
    Font(R.font.atkinson_bold, weight = FontWeight.SemiBold),
    Font(R.font.atkinson_bold, weight = FontWeight.Bold),
)

private val PranchaTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FrauncesFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 52.sp,
        lineHeight = 56.sp,
    ),
    displayMedium = TextStyle(
        fontFamily = FrauncesFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 44.sp,
        lineHeight = 48.sp,
    ),
    displaySmall = TextStyle(
        fontFamily = FrauncesFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 38.sp,
        lineHeight = 42.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = FrauncesFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 34.sp,
        lineHeight = 38.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FrauncesFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 34.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FrauncesFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 30.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FrauncesFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = AtkinsonFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = AtkinsonFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = AtkinsonFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = AtkinsonFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = AtkinsonFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = AtkinsonFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = AtkinsonFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = AtkinsonFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
)

private val LightColors = lightColorScheme(
    primary = PranchaColors.Ink,
    onPrimary = PranchaColors.Cream,
    primaryContainer = PranchaColors.CreamMuted,
    onPrimaryContainer = PranchaColors.Ink,
    secondary = PranchaColors.Marigold,
    onSecondary = PranchaColors.Ink,
    secondaryContainer = Color(0xFFFBE6B7),
    onSecondaryContainer = PranchaColors.Ink,
    tertiary = PranchaColors.Clay,
    onTertiary = PranchaColors.Cream,
    background = PranchaColors.Paper,
    onBackground = PranchaColors.Ink,
    surface = PranchaColors.Cream,
    onSurface = PranchaColors.Ink,
    surfaceVariant = PranchaColors.CreamMuted,
    onSurfaceVariant = PranchaColors.InkSecondary,
    outline = PranchaColors.InkMuted,
    outlineVariant = PranchaColors.Hairline,
    error = PranchaColors.Error,
    onError = PranchaColors.Cream,
)

private val DarkColors = darkColorScheme(
    primary = PranchaColors.Marigold,
    onPrimary = PranchaColors.Ink,
    primaryContainer = PranchaColors.InkRaised,
    onPrimaryContainer = PranchaColors.Cream,
    secondary = PranchaColors.Marigold,
    onSecondary = PranchaColors.Ink,
    secondaryContainer = PranchaColors.InkRaised,
    onSecondaryContainer = PranchaColors.Cream,
    tertiary = PranchaColors.Sage,
    onTertiary = PranchaColors.Cream,
    background = PranchaColors.Ink,
    onBackground = PranchaColors.Cream,
    surface = PranchaColors.InkRaised,
    onSurface = PranchaColors.Cream,
    surfaceVariant = Color(0xFF214743),
    onSurfaceVariant = Color(0xFFBBCAC5),
    outline = Color(0xFF78908A),
    outlineVariant = Color(0x33FFFBF2),
    error = Color(0xFFF0A28F),
    onError = PranchaColors.Ink,
)

@Composable
fun PranchaLivreTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = PranchaTypography,
        content = content,
    )
}
