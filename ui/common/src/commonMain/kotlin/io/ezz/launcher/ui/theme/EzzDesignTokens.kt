package io.ezz.launcher.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween
import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Centralized monochrome black & white design tokens for Ezz Launcher.
 * Preserves semantic status colors for clear usability and contrast.
 */
object EzzPalette {
    // Dark Neutral Scale
    val Background = Color(0xFF080808)
    val PrimarySurface = Color(0xFF101010)
    val SecondarySurface = Color(0xFF161616)
    val ElevatedSurface = Color(0xFF1C1C1C)
    val HoverSurface = Color(0xFF242424)
    val Border = Color(0xFF292929)
    val BorderSubtle = Color(0xFF1C1C1C)
    val BorderStrong = Color(0xFF3A3A3A)

    // Typography Ink
    val PrimaryText = Color(0xFFF5F5F5)
    val SecondaryText = Color(0xFFA3A3A3)
    val MutedText = Color(0xFF737373)
    val DisabledText = Color(0xFF525252)

    // Monochrome Accent
    val Accent = Color(0xFFFFFFFF)
    val AccentHover = Color(0xFFE5E5E5)
    val AccentPressed = Color(0xFFD4D4D4)
    val OnAccent = Color(0xFF080808)
    val AccentWash = Color(0x14FFFFFF)
    val AccentBorder = Color(0x2EFFFFFF)

    // Semantic Status Colors (tuned for dark neutral backgrounds)
    val Success = Color(0xFF22C55E)
    val SuccessFg = Color(0xFF4ADE80)
    val SuccessBg = Color(0xFF0E2015)
    val SuccessBorder = Color(0xFF1D422B)

    val Warning = Color(0xFFF59E0B)
    val WarningFg = Color(0xFFFBBF24)
    val WarningBg = Color(0xFF241A09)
    val WarningBorder = Color(0xFF4A3410)

    val Danger = Color(0xFFEF4444)
    val DangerFg = Color(0xFFF87171)
    val DangerBg = Color(0xFF240F0F)
    val DangerBorder = Color(0xFF4D1D1D)

    // Backdrop
    val Scrim = Color(0xC8000000)
}

/** Consistent 4px-based spacing scale. */
object EzzSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
    val s40 = 40.dp
    val s48 = 48.dp
}

/** Consistent corner radius scale. */
object EzzRadius {
    val xs = 4.dp
    val sm = 6.dp
    val md = 8.dp
    val lg = 10.dp
    val xl = 12.dp
    val xxl = 16.dp
    val pill = 999.dp
}

/** Consistent icon dimension scale. */
object EzzIconSize {
    val xs = 12.dp
    val sm = 14.dp
    val md = 16.dp
    val lg = 18.dp
    val xl = 20.dp
    val xxl = 24.dp
}

/**
 * Motion timing and easing tokens following desktop interaction guidelines.
 */
object EzzMotion {
    val Standard: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val Entrance: Easing = CubicBezierEasing(0f, 0f, 0.2f, 1f)
    val Exit: Easing = CubicBezierEasing(0.4f, 0f, 1f, 1f)
    val Smooth: Easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

    const val MicroMs = 100
    const val ButtonMs = 140
    const val HoverMs = 150
    const val DropdownMs = 180
    const val ModalMs = 220
    const val PageMs = 240
    const val MajorMs = 300

    fun duration(ms: Int, enabled: Boolean): Int = if (enabled) ms else 0

    fun <T> standardTween(ms: Int, enabled: Boolean = true): TweenSpec<T> =
        tween(durationMillis = duration(ms, enabled), easing = Standard)

    fun <T> entranceTween(ms: Int, enabled: Boolean = true): TweenSpec<T> =
        tween(durationMillis = duration(ms, enabled), easing = Entrance)

    fun <T> exitTween(ms: Int, enabled: Boolean = true): TweenSpec<T> =
        tween(durationMillis = duration(ms, enabled), easing = Exit)
}

/** Refined desktop typography hierarchy using native system sans-serif. */
val EzzTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.1).sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.5.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.7.sp
    )
)
