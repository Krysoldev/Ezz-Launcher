package io.ezz.launcher.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemePreset(val displayName: String) {
    EZZ_BLACK_WHITE("Ezz Black & White (Default)"),
    OBSIDIAN("Obsidian Minimal"),
    FROST_MONO("Frost Monochrome")
}

data class EzzColorScheme(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val surfaceLight: Color,
    val cardBackground: Color,
    val elevatedCard: Color,
    val inputBackground: Color,
    val primary: Color,
    val primaryHover: Color,
    val primaryGlow: Color,
    val secondary: Color,
    val accent: Color,
    val accentHover: Color,
    val accentGlow: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val dangerGlow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val textDisabled: Color,
    val border: Color,
    val borderLight: Color,
    val borderStrong: Color,
    val onPrimary: Color = if (isDark) Color(0xFF080808) else Color(0xFFFFFFFF),
    val hoverSurface: Color = if (isDark) Color(0xFF242424) else Color(0xFFE5E5E5),
    val borderSubtle: Color = if (isDark) Color(0xFF1C1C1C) else Color(0xFFECECEC)
)

object EzzThemePresets {
    // Premium Black & White Monochrome Desktop Theme
    val BlackAndWhite = EzzColorScheme(
        isDark = true,
        background = EzzPalette.Background,           // #080808
        surface = EzzPalette.PrimarySurface,          // #101010
        surfaceVariant = EzzPalette.SecondarySurface, // #161616
        surfaceLight = EzzPalette.ElevatedSurface,    // #1C1C1C
        cardBackground = EzzPalette.PrimarySurface,   // #101010
        elevatedCard = EzzPalette.ElevatedSurface,    // #1C1C1C
        inputBackground = Color(0xFF0C0C0C),
        primary = EzzPalette.Accent,                  // #FFFFFF
        primaryHover = EzzPalette.AccentHover,        // #E5E5E5
        primaryGlow = EzzPalette.AccentWash,
        secondary = EzzPalette.SecondaryText,         // #A3A3A3
        accent = EzzPalette.Accent,                   // #FFFFFF
        accentHover = EzzPalette.AccentHover,         // #E5E5E5
        accentGlow = EzzPalette.AccentWash,
        success = EzzPalette.Success,                 // #22C55E
        warning = EzzPalette.Warning,                 // #F59E0B
        danger = EzzPalette.Danger,                   // #EF4444
        dangerGlow = EzzPalette.DangerBg,
        textPrimary = EzzPalette.PrimaryText,         // #F5F5F5
        textSecondary = EzzPalette.SecondaryText,     // #A3A3A3
        textMuted = EzzPalette.MutedText,             // #737373
        textDisabled = EzzPalette.DisabledText,       // #525252
        border = EzzPalette.Border,                   // #292929
        borderLight = Color(0xFF333333),
        borderStrong = EzzPalette.BorderStrong,       // #3A3A3A
        onPrimary = EzzPalette.OnAccent,              // #080808
        hoverSurface = EzzPalette.HoverSurface,       // #242424
        borderSubtle = EzzPalette.BorderSubtle        // #1C1C1C
    )

    val Obsidian = EzzColorScheme(
        isDark = true,
        background = Color(0xFF050505),
        surface = Color(0xFF0C0C0C),
        surfaceVariant = Color(0xFF121212),
        surfaceLight = Color(0xFF181818),
        cardBackground = Color(0xFF0C0C0C),
        elevatedCard = Color(0xFF181818),
        inputBackground = Color(0xFF080808),
        primary = Color(0xFFF5F5F5),
        primaryHover = Color(0xFFE0E0E0),
        primaryGlow = Color(0x12FFFFFF),
        secondary = Color(0xFFA3A3A3),
        accent = Color(0xFFF5F5F5),
        accentHover = Color(0xFFE0E0E0),
        accentGlow = Color(0x12FFFFFF),
        success = Color(0xFF22C55E),
        warning = Color(0xFFF59E0B),
        danger = Color(0xFFEF4444),
        dangerGlow = Color(0x22EF4444),
        textPrimary = Color(0xFFF5F5F5),
        textSecondary = Color(0xFFA3A3A3),
        textMuted = Color(0xFF737373),
        textDisabled = Color(0xFF525252),
        border = Color(0xFF222222),
        borderLight = Color(0xFF2C2C2C),
        borderStrong = Color(0xFF3D3D3D),
        onPrimary = Color(0xFF050505),
        hoverSurface = Color(0xFF1F1F1F),
        borderSubtle = Color(0xFF181818)
    )

    val FrostMono = EzzColorScheme(
        isDark = false,
        background = Color(0xFFF7F7F7),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFF0F0F0),
        surfaceLight = Color(0xFFE5E5E5),
        cardBackground = Color(0xFFFFFFFF),
        elevatedCard = Color(0xFFFAFAFA),
        inputBackground = Color(0xFFF5F5F5),
        primary = Color(0xFF0A0A0A),
        primaryHover = Color(0xFF262626),
        primaryGlow = Color(0x14000000),
        secondary = Color(0xFF525252),
        accent = Color(0xFF0A0A0A),
        accentHover = Color(0xFF262626),
        accentGlow = Color(0x14000000),
        success = Color(0xFF16A34A),
        warning = Color(0xFFD97706),
        danger = Color(0xFFDC2626),
        dangerGlow = Color(0x1ADC2626),
        textPrimary = Color(0xFF0A0A0A),
        textSecondary = Color(0xFF525252),
        textMuted = Color(0xFF737373),
        textDisabled = Color(0xFFA3A3A3),
        border = Color(0xFFE5E5E5),
        borderLight = Color(0xFFD4D4D4),
        borderStrong = Color(0xFFA3A3A3),
        onPrimary = Color(0xFFFFFFFF),
        hoverSurface = Color(0xFFEBEBEB),
        borderSubtle = Color(0xFFEEEEEE)
    )
}

class ThemeState {
    var preset by mutableStateOf(ThemePreset.EZZ_BLACK_WHITE)
    var cardCornerRadius by mutableStateOf(EzzRadius.md)
    var enableAnimations by mutableStateOf(true)
    var isCompactDensity by mutableStateOf(true)

    val currentColors: EzzColorScheme
        get() {
            return when (preset) {
                ThemePreset.EZZ_BLACK_WHITE -> EzzThemePresets.BlackAndWhite
                ThemePreset.OBSIDIAN -> EzzThemePresets.Obsidian
                ThemePreset.FROST_MONO -> EzzThemePresets.FrostMono
            }
        }
}

val LocalThemeState = staticCompositionLocalOf { ThemeState() }
val LocalEzzColors = staticCompositionLocalOf { EzzThemePresets.BlackAndWhite }

object EzzTheme {
    val colors: EzzColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalEzzColors.current

    val state: ThemeState
        @Composable
        @ReadOnlyComposable
        get() = LocalThemeState.current
}
