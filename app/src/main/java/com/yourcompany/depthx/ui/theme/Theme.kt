package com.yourcompany.depthx.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import io.github.itshedimisawi.vitro.LocalGlassDarkTheme

enum class AppThemeMode(val id: String, val label: String) {
    SYSTEM("system", "System Default"),
    MIDNIGHT("midnight", "Midnight"),
    LIGHT_GLASS("light_glass", "Light Glass"),
    AMBER_GLASS("amber_glass", "Amber Glass"),
    DRACULA_GLASS("dracula_glass", "Dracula Glass");

    companion object {
        fun fromId(id: String): AppThemeMode =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

data class AppPalette(
    val isLight: Boolean,
    val primaryBg: Color,
    val secondaryBg: Color,
    val cardBg: Color,
    val dialogBg: Color,
    val accent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val borderColor: Color,
    val inactiveColor: Color,
    val aurora1: Color,
    val aurora2: Color,
    val aurora3: Color
)

private val MidnightPalette = AppPalette(
    isLight = false,
    primaryBg = Color(0xFF000000),
    secondaryBg = Color(0xFF121212),
    cardBg = Color(0xFF1A1A1A),
    dialogBg = Color(0xFF1E1E1E),
    accent = Color(0xFFFFD700),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFB0B0B0),
    textMuted = Color(0xFF757575),
    borderColor = Color(0xFF2C2C2C),
    inactiveColor = Color(0xFF424242),
    aurora1 = Color(0xFF283593),
    aurora2 = Color(0xFF6A1B9A),
    aurora3 = Color(0xFF00695C)
)

private val LightGlassPalette = AppPalette(
    isLight = true,
    primaryBg = Color(0xFFEFF4FB),
    secondaryBg = Color(0xFFFFFFFF),
    cardBg = Color(0xFFE2ECF8),
    dialogBg = Color(0xFFF6F9FE),
    accent = Color(0xFF0A84FF),
    textPrimary = Color(0xFF0E2A4D),
    textSecondary = Color(0xFF2F4F78),
    textMuted = Color(0xFF5D7A9E),
    borderColor = Color(0xFFC9D9EC),
    inactiveColor = Color(0xFFA7BCD6),
    aurora1 = Color(0xFF90CAF9),
    aurora2 = Color(0xFFCE93D8),
    aurora3 = Color(0xFF80CBC4)
)

private val AmberGlassPalette = AppPalette(
    isLight = false,
    primaryBg = Color(0xFF0E0905),
    secondaryBg = Color(0xFF18110A),
    cardBg = Color(0xFF24180E),
    dialogBg = Color(0xFF2A1C10),
    accent = Color(0xFFFFB300),
    textPrimary = Color(0xFFFFF6EA),
    textSecondary = Color(0xFFD7C0A3),
    textMuted = Color(0xFF9E8466),
    borderColor = Color(0xFF3E2B19),
    inactiveColor = Color(0xFF5A422B),
    aurora1 = Color(0xFFE65100),
    aurora2 = Color(0xFFFF8F00),
    aurora3 = Color(0xFFBF360C)
)

private val DraculaGlassPalette = AppPalette(
    isLight = false,
    primaryBg = Color(0xFF110F1A),
    secondaryBg = Color(0xFF1A1726),
    cardBg = Color(0xFF242034),
    dialogBg = Color(0xFF28243A),
    accent = Color(0xFFBD93F9),
    textPrimary = Color(0xFFF8F8F2),
    textSecondary = Color(0xFFC8C2E0),
    textMuted = Color(0xFF8C84A8),
    borderColor = Color(0xFF3A3452),
    inactiveColor = Color(0xFF50496E),
    aurora1 = Color(0xFF7C4DFF),
    aurora2 = Color(0xFFFF79C6),
    aurora3 = Color(0xFF50FA7B)
)

object AppColors {
    var IsLight by mutableStateOf(MidnightPalette.isLight)
        private set
    var PrimaryBg by mutableStateOf(MidnightPalette.primaryBg)
        private set
    var SecondaryBg by mutableStateOf(MidnightPalette.secondaryBg)
        private set
    var CardBg by mutableStateOf(MidnightPalette.cardBg)
        private set
    var DialogBg by mutableStateOf(MidnightPalette.dialogBg)
        private set
    var AccentGold by mutableStateOf(MidnightPalette.accent)
        private set
    var TextPrimary by mutableStateOf(MidnightPalette.textPrimary)
        private set
    var TextSecondary by mutableStateOf(MidnightPalette.textSecondary)
        private set
    var TextMuted by mutableStateOf(MidnightPalette.textMuted)
        private set
    var BorderDark by mutableStateOf(MidnightPalette.borderColor)
        private set
    var InactiveColor by mutableStateOf(MidnightPalette.inactiveColor)
        private set
    var Aurora1 by mutableStateOf(MidnightPalette.aurora1)
        private set
    var Aurora2 by mutableStateOf(MidnightPalette.aurora2)
        private set
    var Aurora3 by mutableStateOf(MidnightPalette.aurora3)
        private set

    val GlassBase: Color
        get() = if (IsLight) Color.Black else Color.White

    fun applyPalette(palette: AppPalette) {
        IsLight = palette.isLight
        PrimaryBg = palette.primaryBg
        SecondaryBg = palette.secondaryBg
        CardBg = palette.cardBg
        DialogBg = palette.dialogBg
        AccentGold = palette.accent
        TextPrimary = palette.textPrimary
        TextSecondary = palette.textSecondary
        TextMuted = palette.textMuted
        BorderDark = palette.borderColor
        InactiveColor = palette.inactiveColor
        Aurora1 = palette.aurora1
        Aurora2 = palette.aurora2
        Aurora3 = palette.aurora3
    }
}

@Composable
fun DepthXTheme(
    themeId: String = AppThemeMode.SYSTEM.id,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val palette = when (AppThemeMode.fromId(themeId)) {
        AppThemeMode.SYSTEM -> if (systemDark) MidnightPalette else LightGlassPalette
        AppThemeMode.MIDNIGHT -> MidnightPalette
        AppThemeMode.LIGHT_GLASS -> LightGlassPalette
        AppThemeMode.AMBER_GLASS -> AmberGlassPalette
        AppThemeMode.DRACULA_GLASS -> DraculaGlassPalette
    }
    AppColors.applyPalette(palette)

    val colorScheme = if (palette.isLight) {
        lightColorScheme(
            primary = palette.accent,
            secondary = palette.accent,
            background = palette.primaryBg,
            surface = palette.secondaryBg,
            surfaceVariant = palette.cardBg,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary,
            error = Color(0xFFD32F2F)
        )
    } else {
        darkColorScheme(
            primary = palette.accent,
            secondary = palette.accent,
            background = palette.primaryBg,
            surface = palette.secondaryBg,
            surfaceVariant = palette.cardBg,
            onPrimary = palette.primaryBg,
            onSecondary = palette.primaryBg,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary,
            error = Color(0xFFFF5252)
        )
    }

    CompositionLocalProvider(LocalGlassDarkTheme provides !palette.isLight) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
