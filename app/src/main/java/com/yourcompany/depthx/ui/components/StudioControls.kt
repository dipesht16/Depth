package com.yourcompany.depthx.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourcompany.depthx.data.model.WallpaperConfig
import com.yourcompany.depthx.ui.theme.AppColors
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DepthSliderRow(
    label: String,
    valueText: String,
    value: Float,
    min: Float,
    max: Float,
    isEnabled: Boolean,
    onValueChange: (Float) -> Unit,
    onReset: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val titleColor = if (isEnabled) Color.White else Color.Gray
    val valColor = if (isEnabled) AppColors.AccentGold else Color.Gray
    val interactionSource = remember { MutableInteractionSource() }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = titleColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = valueText,
                    color = valColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                if (isEnabled && onReset != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onReset()
                            }
                            .padding(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Restore,
                            contentDescription = "Reset $label",
                            tint = AppColors.AccentGold,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Slider(
            value = value.coerceIn(min, max),
            onValueChange = { newVal ->
                val oldPct = (((value - min) / (max - min)) * 100f).roundToInt()
                val newPct = (((newVal - min) / (max - min)) * 100f).roundToInt()
                if (oldPct != newPct) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onValueChange(newVal)
            },
            valueRange = min..max,
            enabled = isEnabled,
            interactionSource = interactionSource,
            colors = SliderDefaults.colors(
                thumbColor = AppColors.AccentGold,
                activeTrackColor = AppColors.AccentGold,
                inactiveTrackColor = AppColors.BorderDark,
                disabledThumbColor = Color.Gray,
                disabledActiveTrackColor = Color.DarkGray,
                disabledInactiveTrackColor = Color(0xFF1A1A1A)
            ),
            thumb = {
                // Custom donut-shaped gold thumb matching Flutter's CustomSliderThumbShape
                Canvas(modifier = Modifier.size(20.dp)) {
                    drawCircle(
                        color = if (isEnabled) AppColors.AccentGold else Color.Gray,
                        radius = 9.dp.toPx()
                    )
                    drawCircle(
                        color = AppColors.SecondaryBg,
                        radius = 4.dp.toPx()
                    )
                }
            }
        )
    }
}

@Composable
fun StudioToggleRow(
    label: String,
    subtitle: String,
    checked: Boolean,
    isEnabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = label,
                color = if (isEnabled) Color.White else Color.Gray,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = if (isEnabled) AppColors.TextSecondary else Color.DarkGray,
                fontSize = 11.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(it)
            },
            enabled = isEnabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AppColors.AccentGold,
                checkedTrackColor = AppColors.AccentGold.copy(alpha = 0.4f),
                uncheckedThumbColor = Color.LightGray,
                uncheckedTrackColor = AppColors.BorderDark
            )
        )
    }
}

@Composable
fun StudioSectionHeader(
    title: String,
    isEnabled: Boolean,
    onReset: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = if (isEnabled) Color.White else Color.Gray,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        if (isEnabled && onReset != null) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onReset()
                    }
                    .padding(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Restore,
                    contentDescription = "Reset $title",
                    tint = AppColors.AccentGold,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
fun UnlockControlsHint() {
    Column {
        Spacer(modifier = Modifier.height(32.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                text = "Please select an image to unlock controls",
                color = AppColors.AccentGold.copy(alpha = 0.6f),
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic
            )
        }
    }
}

@Composable
fun DateTabContent(
    config: WallpaperConfig,
    isEnabled: Boolean,
    onConfigChanged: (WallpaperConfig) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.DialogBg, RoundedCornerShape(12.dp))
                .clickable(enabled = isEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onConfigChanged(config.copy(showDate = !config.showDate))
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Show Date",
                    color = if (isEnabled) Color.White else Color.Gray,
                    fontSize = 16.sp
                )
                Text(
                    text = "Display date below the clock",
                    color = if (isEnabled) AppColors.TextMuted else Color.DarkGray,
                    fontSize = 13.sp
                )
            }
            Switch(
                checked = config.showDate,
                onCheckedChange = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onConfigChanged(config.copy(showDate = it))
                },
                enabled = isEnabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = AppColors.AccentGold,
                    checkedTrackColor = AppColors.AccentGold.copy(alpha = 0.4f)
                )
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        val slidersEnabled = config.showDate && isEnabled
        Column(modifier = Modifier.alpha(if (slidersEnabled) 1f else 0.35f)) {
            DepthSliderRow(
                label = "Font Size",
                valueText = String.format("%.1f%%", config.dateFontSize * 100f),
                value = config.dateFontSize,
                min = 0.01f,
                max = 0.1f,
                isEnabled = slidersEnabled,
                onValueChange = { onConfigChanged(config.copy(dateFontSize = it)) }
            )
            Spacer(modifier = Modifier.height(20.dp))
            DepthSliderRow(
                label = "Horizontal Position",
                valueText = "${(config.dateHorizontalPos * 100f).roundToInt()}%",
                value = config.dateHorizontalPos,
                min = 0f,
                max = 1f,
                isEnabled = slidersEnabled,
                onValueChange = { onConfigChanged(config.copy(dateHorizontalPos = it)) }
            )
            Spacer(modifier = Modifier.height(20.dp))
            DepthSliderRow(
                label = "Vertical Position",
                valueText = "${(config.dateVerticalPos * 100f).roundToInt()}%",
                value = config.dateVerticalPos,
                min = 0f,
                max = 1f,
                isEnabled = slidersEnabled,
                onValueChange = { onConfigChanged(config.copy(dateVerticalPos = it)) }
            )
        }

        if (!isEnabled) UnlockControlsHint()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DateSettingsTabContent(
    config: WallpaperConfig,
    isEnabled: Boolean,
    onConfigChanged: (WallpaperConfig) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val swatches = remember {
        listOf(
            Color.White,
            Color(0xFFFFD700),
            Color(0xFF64B5F6),
            Color(0xFFA5D6A7),
            Color(0xFFEF9A9A),
            Color(0xFFCE93D8),
            Color(0xFFFFCC80),
            Color(0xFF80DEEA)
        )
    }
    val formats = remember {
        listOf(
            "EEE, MMM dd" to "Mon, Jan 15",
            "MMM dd, yyyy" to "Jan 15, 2024",
            "dd/MM/yyyy" to "15/01/2024",
            "MM-dd-yyyy" to "01-15-2024",
            "EEEE, MMMM dd" to "Monday, January 15"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        StudioSectionHeader(
            title = "Font Color",
            isEnabled = isEnabled,
            onReset = { onConfigChanged(config.copy(dateColor = -1)) }
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.alpha(if (isEnabled) 1f else 0.5f),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            swatches.forEach { color ->
                val isSelected = config.dateColor == color.toArgb()
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (isSelected) 3.dp else 0.dp,
                            color = if (isSelected) AppColors.AccentGold else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable(enabled = isEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onConfigChanged(config.copy(dateColor = color.toArgb()))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
        StudioSectionHeader(
            title = "Date Format",
            isEnabled = isEnabled,
            onReset = { onConfigChanged(config.copy(dateFormat = "EEE, MMM dd")) }
        )
        Spacer(modifier = Modifier.height(12.dp))
        FlowRow(
            modifier = Modifier.alpha(if (isEnabled) 1f else 0.5f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            formats.forEach { (value, preview) ->
                val isSelected = config.dateFormat == value
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        if (isEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onConfigChanged(config.copy(dateFormat = value))
                        }
                    },
                    label = {
                        Text(
                            text = preview,
                            color = if (isSelected) Color.Black else AppColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AppColors.AccentGold,
                        containerColor = AppColors.BorderDark
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = AppColors.InactiveColor,
                        selectedBorderColor = AppColors.AccentGold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
        StudioSectionHeader(title = "Text Style", isEnabled = isEnabled)
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.DialogBg, RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = isEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onConfigChanged(config.copy(dateAllCaps = !config.dateAllCaps))
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("All Caps", color = if (isEnabled) Color.White else Color.Gray, fontSize = 15.sp)
                    Text("MON, JAN 15", color = AppColors.TextMuted, fontSize = 12.sp)
                }
                Switch(
                    checked = config.dateAllCaps,
                    onCheckedChange = { onConfigChanged(config.copy(dateAllCaps = it)) },
                    enabled = isEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = AppColors.AccentGold,
                        checkedTrackColor = AppColors.AccentGold.copy(alpha = 0.4f)
                    )
                )
            }
            HorizontalDivider(color = AppColors.BorderDark)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = isEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onConfigChanged(config.copy(dateBold = !config.dateBold))
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Bold Text", color = if (isEnabled) Color.White else Color.Gray, fontSize = 15.sp)
                    Text("Heavier font weight", color = AppColors.TextMuted, fontSize = 12.sp)
                }
                Switch(
                    checked = config.dateBold,
                    onCheckedChange = { onConfigChanged(config.copy(dateBold = it)) },
                    enabled = isEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = AppColors.AccentGold,
                        checkedTrackColor = AppColors.AccentGold.copy(alpha = 0.4f)
                    )
                )
            }
            HorizontalDivider(color = AppColors.BorderDark)
            val removeGlass = !config.dateLiquidGlassEnabled
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = isEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onConfigChanged(config.copy(dateLiquidGlassEnabled = !config.dateLiquidGlassEnabled))
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Remove Glass Style",
                        color = if (isEnabled) Color.White else Color.Gray,
                        fontSize = 15.sp
                    )
                    Text(
                        "Keep date solid when Liquid Glass is active",
                        color = AppColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = removeGlass,
                    onCheckedChange = { shouldRemove ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onConfigChanged(config.copy(dateLiquidGlassEnabled = !shouldRemove))
                    },
                    enabled = isEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = AppColors.AccentGold,
                        checkedTrackColor = AppColors.AccentGold.copy(alpha = 0.4f)
                    )
                )
            }
        }

        if (!isEnabled) UnlockControlsHint()
    }
}
