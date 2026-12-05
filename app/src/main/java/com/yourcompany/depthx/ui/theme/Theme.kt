package com.yourcompany.depthx.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object AppColors {
    val PrimaryBg = Color(0xFF000000)       // Pure Black
    val SecondaryBg = Color(0xFF121212)     // Dark Gray
    val CardBg = Color(0xFF1A1A1A)          // Card Surface
    val DialogBg = Color(0xFF1E1E1E)        // Dialog / Sheet Surface
    val AccentGold = Color(0xFFFFD700)      // Yellow / Gold
    val TextPrimary = Color(0xFFFFFFFF)     // White
    val TextSecondary = Color(0xFFB0B0B0)   // Light Gray
    val TextMuted = Color(0xFF757575)       // Muted Gray
    val BorderDark = Color(0xFF2C2C2C)      // Subtle Border
    val InactiveColor = Color(0xFF424242)   // Darker Gray
}

private val DepthDarkColorScheme = darkColorScheme(
    primary = AppColors.AccentGold,
    secondary = AppColors.AccentGold,
    background = AppColors.PrimaryBg,
    surface = AppColors.SecondaryBg,
    surfaceVariant = AppColors.CardBg,
    onPrimary = AppColors.PrimaryBg,
    onSecondary = AppColors.PrimaryBg,
    onBackground = AppColors.TextPrimary,
    onSurface = AppColors.TextPrimary,
    onSurfaceVariant = AppColors.TextSecondary,
    error = Color(0xFFFF5252)
)

@Composable
fun DepthXTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DepthDarkColorScheme,
        content = content
    )
}
