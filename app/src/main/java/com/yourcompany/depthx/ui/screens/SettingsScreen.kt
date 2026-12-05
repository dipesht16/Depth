package com.yourcompany.depthx.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.yourcompany.depthx.data.model.AppSettings
import com.yourcompany.depthx.data.service.FileManager
import com.yourcompany.depthx.ui.components.LiquidGlassIconButton
import com.yourcompany.depthx.ui.theme.AppColors
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val backdrop = rememberLayerBackdrop()

    var settings by remember { mutableStateOf(AppSettings.load(context)) }
    var showClearCacheDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    fun updateSettings(updated: AppSettings) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        updated.save(context)
        settings = updated
    }

    Scaffold(
        containerColor = AppColors.PrimaryBg,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop)
                    .background(AppColors.PrimaryBg)
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(top = 68.dp, bottom = 16.dp)
            ) {
            SectionTitle("Performance")
            QualityPresetCard(
                selected = settings.qualityPreset,
                onSelect = { updateSettings(settings.copy(qualityPreset = it)) }
            )

            SectionTitle("Clock Updates")
            SettingsSwitchCard(
                title = "Update Every Minute",
                subtitle = "Clock redraws every 60 seconds",
                checked = settings.updateEveryMinute,
                onCheckedChange = { updateSettings(settings.copy(updateEveryMinute = it)) }
            )

            SectionTitle("Display")
            SettingsSwitchCard(
                title = "Show Grid in Preview",
                subtitle = "Overlay 3×3 grid for positioning",
                checked = settings.showGrid,
                onCheckedChange = { updateSettings(settings.copy(showGrid = it)) }
            )
            val supportsLens = remember { AppSettings.supportsOpticalLens() }
            SettingsSwitchCard(
                title = "Liquid Glass Lens Effect",
                subtitle = if (supportsLens) {
                    "Optical refraction & chromatic aberration"
                } else {
                    "Requires Android 13 or higher"
                },
                checked = settings.liquidGlassLens && supportsLens,
                enabled = supportsLens,
                onCheckedChange = { updateSettings(settings.copy(liquidGlassLens = it)) }
            )

            SectionTitle("Data & Storage")
            SettingsActionCard(
                icon = Icons.Rounded.DeleteSweep,
                title = "Clear Cache",
                subtitle = "Remove temporary files",
                onClick = { showClearCacheDialog = true }
            )
            SettingsActionCard(
                icon = Icons.Rounded.RestartAlt,
                title = "Reset All Settings",
                subtitle = "Restore defaults",
                isDestructive = true,
                onClick = { showResetDialog = true }
            )

            SectionTitle("About")
            SettingsInfoCard("Version", "1.0.0")
            SettingsInfoCard("Package", context.packageName)

            Spacer(modifier = Modifier.height(40.dp))
            }

            // Consistent Liquid Glass Header
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                LiquidGlassIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    backdrop = backdrop,
                    useOpticalLens = settings.liquidGlassLens,
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
                Text(
                    text = "Settings",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }

    if (showClearCacheDialog) {
        AlertDialog(
            onDismissRequest = { showClearCacheDialog = false },
            containerColor = AppColors.DialogBg,
            title = { Text("Clear Cache", color = Color.White) },
            text = { Text("This will remove temporary cached files.", color = AppColors.TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearCacheDialog = false
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        scope.launch {
                            FileManager.clearCache(context)
                            snackbarHostState.showSnackbar("Cache cleared")
                        }
                    }
                ) {
                    Text("Clear", color = AppColors.AccentGold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearCacheDialog = false }) {
                    Text("Cancel", color = AppColors.TextSecondary)
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = AppColors.DialogBg,
            title = { Text("Reset Settings", color = Color.White) },
            text = { Text("All customizations will be lost.", color = AppColors.TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        updateSettings(AppSettings(hasSeenOnboarding = true))
                    }
                ) {
                    Text("Reset", color = Color(0xFFFF5252))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = AppColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title.uppercase(),
        color = AppColors.AccentGold,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 6.dp)
    )
}

@Composable
private fun QualityPresetCard(selected: String, onSelect: (String) -> Unit) {
    val options = listOf(
        Triple("high", "High Quality", "4K rendering, higher battery"),
        Triple("balanced", "Balanced", "1080p rendering (recommended)"),
        Triple("battery_saver", "Battery Saver", "720p, minimal updates")
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AppColors.CardBg)
    ) {
        options.forEach { (key, title, subtitle) ->
            val isSelected = selected == key
            val fillColor by animateColorAsState(
                targetValue = if (isSelected) AppColors.AccentGold else Color.Transparent,
                animationSpec = tween(200),
                label = "presetFill"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(key) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(fillColor)
                        .border(
                            width = 2.dp,
                            color = if (isSelected) AppColors.AccentGold else AppColors.InactiveColor,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = title,
                        color = if (isSelected) Color.White else AppColors.TextSecondary,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 15.sp
                    )
                    Text(
                        text = subtitle,
                        color = AppColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AppColors.CardBg)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (enabled) Color.White else AppColors.TextMuted,
                fontSize = 15.sp
            )
            Text(subtitle, color = AppColors.TextMuted, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AppColors.AccentGold,
                checkedTrackColor = AppColors.AccentGold.copy(alpha = 0.3f)
            )
        )
    }
}

@Composable
private fun SettingsActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    val color = if (isDestructive) Color(0xFFFF5252) else Color.White
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AppColors.CardBg)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, color = color, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = AppColors.TextMuted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun SettingsInfoCard(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AppColors.CardBg)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontSize = 15.sp)
        Text(value, color = AppColors.TextMuted, fontSize = 13.sp)
    }
}
