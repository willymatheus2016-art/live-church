package com.ogh.shared.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** High-contrast accents and surfaces for controls placed over the camera. */
object OghColors {
    val Blue = Color(0xFF78B9FF)
    val BlueLight = Color(0xFFCBE6FF)
    val BlueDark = Color(0xFF164274)
    val SurfaceContainerHigh = Color(0xFF17253B)
    val SurfaceContainerHighest = Color(0xFF26364F)
    val OnSurface = Color(0xFFF0F5FF)
    val OnSurfaceMuted = Color(0xFFACBCD2)
    val Warning = Color(0xFFFFC56A)
    val Live = Color(0xFFFF8B8F)
    val Stop = Color(0xFFB3253B)
    val Outline = Color(0xFF8291AA)
}

val OghBrandGradient = listOf(Color(0xFF00708A), Color(0xFF105BC9), Color(0xFF6737CB))

val LiveChurchLightColorScheme = lightColorScheme(
    primary = Color(0xFF175CC0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDAE9FF),
    onPrimaryContainer = Color(0xFF103869),
    secondary = Color(0xFF6240AD),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFECE2FF),
    onSecondaryContainer = Color(0xFF422078),
    tertiary = Color(0xFF00677D),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFB9F0FF),
    onTertiaryContainer = Color(0xFF004959),
    background = Color(0xFFF6F8FD),
    onBackground = Color(0xFF172337),
    surface = Color(0xFFFCFCFF),
    onSurface = Color(0xFF172337),
    surfaceVariant = Color(0xFFEAF0F9),
    onSurfaceVariant = Color(0xFF445268),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F5FB),
    surfaceContainer = Color(0xFFEBF0F8),
    surfaceContainerHigh = Color(0xFFE4EBF5),
    surfaceContainerHighest = Color(0xFFDBE4F1),
    outline = Color(0xFF6B788E),
    outlineVariant = Color(0xFFC6D1E0),
    surfaceTint = Color(0xFF175CC0),
    inverseSurface = Color(0xFF29364B),
    inverseOnSurface = Color(0xFFEFF3FA),
    inversePrimary = Color(0xFFA9CCFF),
    error = Color(0xFFB3253B),
    onError = Color(0xFFFFFFFF),
)

val OghDarkColorScheme = darkColorScheme(
    primary = Color(0xFF91C3FF),
    onPrimary = Color(0xFF002E5E),
    primaryContainer = Color(0xFF173C68),
    onPrimaryContainer = Color(0xFFD8E9FF),
    secondary = Color(0xFFD0B7FF),
    onSecondary = Color(0xFF371668),
    secondaryContainer = Color(0xFF493075),
    onSecondaryContainer = Color(0xFFF0E4FF),
    tertiary = Color(0xFF7CDBF2),
    onTertiary = Color(0xFF003640),
    tertiaryContainer = Color(0xFF004F60),
    onTertiaryContainer = Color(0xFFA9F0FF),
    background = Color(0xFF0A101F),
    onBackground = Color(0xFFE8F0FF),
    surface = Color(0xFF0E1728),
    onSurface = Color(0xFFE8F0FF),
    surfaceVariant = Color(0xFF1F2D44),
    onSurfaceVariant = Color(0xFFBECCE0),
    surfaceContainerLowest = Color(0xFF080E19),
    surfaceContainerLow = Color(0xFF111C2F),
    surfaceContainer = Color(0xFF17253B),
    surfaceContainerHigh = Color(0xFF1E2D45),
    surfaceContainerHighest = Color(0xFF26364F),
    outline = Color(0xFF8C9CB5),
    outlineVariant = Color(0xFF374960),
    surfaceTint = Color(0xFF91C3FF),
    inverseSurface = Color(0xFFDEE7F7),
    inverseOnSurface = Color(0xFF172337),
    inversePrimary = Color(0xFF175CC0),
    error = Color(0xFFFFB3B8),
    onError = Color(0xFF65061B),
)

/** Compact spacing scale for screen layouts. */
object OghSpacing {
    val ExtraSmall = 4.dp
    val Small = 8.dp
    val Medium = 12.dp
    val Large = 16.dp
}

val OghShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

/**
 * Ogh typography.
 */
val OghTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp,
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp,
    ),
)

/**
 * Ogh application theme.
 *
 * Wraps Material 3 with custom dark colors and typography.
 */
@Composable
fun OghTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) OghDarkColorScheme else LiveChurchLightColorScheme,
        typography = OghTypography,
        shapes = OghShapes,
        content = content,
    )
}
