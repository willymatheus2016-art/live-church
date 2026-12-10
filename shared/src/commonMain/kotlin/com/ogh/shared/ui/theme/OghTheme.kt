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

/**
 * Ogh brand colors.
 *
 * Small high-contrast palette shared by the UI and adaptive icon.
 */
object OghColors {
    val Violet = Color(0xFFFFFFFF)
    val VioletLight = Color(0xFFFFFFFF)
    val VioletDark = Color(0xFF444444)
    val Pink = Color(0xFFDDDDDD)
    val PinkLight = Color(0xFFEEEEEE)

    val SurfaceDark = Color(0xFF000000)
    val SurfaceContainer = Color(0xFF141414)
    val SurfaceContainerHigh = Color(0xFF202020)
    val SurfaceContainerHighest = Color(0xFF303030)

    val OnSurface = Color(0xFFFFFFFF)
    val OnSurfaceVariant = Color(0xFFBBBBBB)
    val OnSurfaceMuted = Color(0xFF999999)

    val Success = Color(0xFF10B981)
    val Warning = Color(0xFFF59E0B)
    val Error = Color(0xFFEF4444)

    val Outline = Color(0xFF666666)
    val OutlineVariant = Color(0xFF333333)
}

/**
 * Ogh dark color scheme.
 */
val OghDarkColorScheme = darkColorScheme(
    primary = OghColors.Violet,
    onPrimary = Color.Black,
    primaryContainer = OghColors.VioletDark,
    onPrimaryContainer = Color.White,
    secondary = OghColors.Pink,
    onSecondary = Color.Black,
    secondaryContainer = OghColors.SurfaceContainerHighest,
    onSecondaryContainer = OghColors.PinkLight,
    background = OghColors.SurfaceDark,
    onBackground = OghColors.OnSurface,
    surface = OghColors.SurfaceDark,
    onSurface = OghColors.OnSurface,
    surfaceVariant = OghColors.SurfaceContainer,
    onSurfaceVariant = OghColors.OnSurfaceVariant,
    error = OghColors.Error,
    onError = Color.White,
    outline = OghColors.Outline,
    outlineVariant = OghColors.OutlineVariant,
    surfaceContainerLow = OghColors.SurfaceContainer,
    surfaceContainer = OghColors.SurfaceContainerHigh,
    surfaceContainerHigh = OghColors.SurfaceContainerHighest,
)

/** Compact spacing scale for screen layouts. */
object OghSpacing {
    val ExtraSmall = 4.dp
    val Small = 8.dp
    val Medium = 12.dp
    val Large = 16.dp
}

/** Gradient shared by the brand mark and the primary Go Live action. */
val OghBrandGradient = listOf(OghColors.Pink, Color(0xFF888888))

val LiveChurchLightColorScheme = lightColorScheme(primary = Color.Black, onPrimary = Color.White, secondary = Color(0xFF444444), onSecondary = Color.White, primaryContainer = Color(0xFFE5E5E5), onPrimaryContainer = Color.Black, secondaryContainer = Color(0xFFE5E5E5), onSecondaryContainer = Color.Black, background = Color.White, onBackground = Color.Black, surface = Color.White, onSurface = Color.Black, surfaceVariant = Color(0xFFF2F2F2), onSurfaceVariant = Color(0xFF444444), outline = Color(0xFF777777), outlineVariant = Color(0xFFCCCCCC), surfaceContainerLow = Color(0xFFF8F8F8), surfaceContainer = Color(0xFFF0F0F0), surfaceContainerHigh = Color(0xFFE8E8E8))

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
