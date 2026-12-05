package com.yourcompany.depthx.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourcompany.depthx.data.model.WallpaperConfig
import com.yourcompany.depthx.ui.theme.AppColors
import io.github.itshedimisawi.vitro.Glass
import io.github.itshedimisawi.vitro.glassEffect
import kotlin.math.roundToInt

@Composable
fun Modifier.liquidGlassSurface(
    shape: CornerBasedShape = RoundedCornerShape(14.dp),
    isSelected: Boolean = false
): Modifier {
    val vitroBackdrop = LocalVitroBackdrop.current
    if (vitroBackdrop != null) {
        val glass = if (isSelected) {
            Glass.Regular.tint(AppColors.AccentGold.copy(alpha = 0.22f))
        } else {
            Glass.Clear.tint(Color.White.copy(alpha = 0.05f))
        }
        return this
            .glassEffect(
                backdrop = vitroBackdrop,
                glass = glass,
                shape = shape
            )
            .then(
                if (isSelected) {
                    Modifier.border(
                        width = 1.2.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                AppColors.AccentGold.copy(alpha = 0.85f),
                                Color.White.copy(alpha = 0.22f)
                            )
                        ),
                        shape = shape
                    )
                } else Modifier
            )
    }

    val topSurface = if (AppColors.IsLight) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.10f)
    val bottomSurface = if (AppColors.IsLight) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.04f)
    val topBorder = if (AppColors.IsLight) Color.White.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.28f)
    val bottomBorder = if (AppColors.IsLight) AppColors.BorderDark.copy(alpha = 0.70f) else Color.White.copy(alpha = 0.08f)

    val bgBrush = if (isSelected) {
        Brush.verticalGradient(
            colors = listOf(
                AppColors.AccentGold.copy(alpha = 0.22f),
                AppColors.AccentGold.copy(alpha = 0.09f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(topSurface, bottomSurface)
        )
    }
    val borderBrush = if (isSelected) {
        Brush.verticalGradient(
            colors = listOf(
                AppColors.AccentGold.copy(alpha = 0.85f),
                AppColors.GlassBase.copy(alpha = 0.18f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(topBorder, bottomBorder)
        )
    }
    return this
        .clip(shape)
        .background(bgBrush)
        .border(
            width = if (isSelected) 1.2.dp else 1.dp,
            brush = borderBrush,
            shape = shape
        )
}

@Composable
fun LiquidGlassAlertDialog(
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    text: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null
) {
    Dialog(onDismissRequest = onDismissRequest) {
        val shape = RoundedCornerShape(22.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            AppColors.DialogBg.copy(alpha = if (AppColors.IsLight) 0.88f else 0.76f),
                            AppColors.SecondaryBg.copy(alpha = if (AppColors.IsLight) 0.92f else 0.82f)
                        )
                    )
                )
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (AppColors.IsLight) 0.35f else 0.10f),
                            Color.White.copy(alpha = 0.02f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (AppColors.IsLight) 0.85f else 0.34f),
                            AppColors.BorderDark.copy(alpha = 0.35f)
                        )
                    ),
                    shape = shape
                )
                .padding(22.dp)
        ) {
            title()
            Spacer(modifier = Modifier.height(12.dp))
            text()
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (dismissButton != null) {
                    dismissButton()
                    Spacer(modifier = Modifier.width(8.dp))
                }
                confirmButton()
            }
        }
    }
}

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
    val titleColor = if (isEnabled) AppColors.TextPrimary else AppColors.TextMuted
    val valColor = if (isEnabled) AppColors.AccentGold else Color.Gray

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
                    LiquidGlassResetButton(
                        contentDescription = "Reset $label",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onReset()
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        LiquidGlassSliderTrack(
            value = value,
            min = min,
            max = max,
            isEnabled = isEnabled,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun LiquidGlassSliderTrack(
    value: Float,
    min: Float,
    max: Float,
    isEnabled: Boolean = true,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val clamped = value.coerceIn(min, max)
    val span = (max - min).takeIf { it > 0f } ?: 1f
    val fraction = ((clamped - min) / span).coerceIn(0f, 1f)

    var trackWidthPx by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    val currentValue by rememberUpdatedState(clamped)
    val currentOnValueChange by rememberUpdatedState(onValueChange)

    fun updateFromX(xPx: Float) {
        if (trackWidthPx <= 0f) return
        val newFraction = (xPx / trackWidthPx).coerceIn(0f, 1f)
        val newVal = (min + newFraction * span).coerceIn(min, max)
        val oldPct = (((currentValue - min) / span) * 100f).roundToInt()
        val newPct = (newFraction * 100f).roundToInt()
        if (oldPct != newPct) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        currentOnValueChange(newVal)
    }

    val vitroBackdrop = LocalVitroBackdrop.current
    Box(
        modifier = modifier
            .height(28.dp)
            .alpha(if (isEnabled) 1f else 0.45f)
            .then(
                if (vitroBackdrop != null) {
                    Modifier.glassEffect(
                        backdrop = vitroBackdrop,
                        glass = Glass.Clear.tint(Color.White.copy(alpha = 0.04f)),
                        shape = RoundedCornerShape(50)
                    )
                } else {
                    Modifier.clip(RoundedCornerShape(50))
                }
            )
            .onSizeChanged { trackWidthPx = it.width.toFloat() }
                .pointerInput(isEnabled, min, max) {
                    if (!isEnabled) return@pointerInput
                    detectTapGestures { offset ->
                        updateFromX(offset.x)
                    }
                }
                .pointerInput(isEnabled, min, max) {
                    if (!isEnabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            updateFromX(offset.x)
                        },
                        onDragEnd = { isDragging = false },
                        onDragCancel = { isDragging = false },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            updateFromX(change.position.x)
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val corner = CornerRadius(h / 2f, h / 2f)

                // Outer subtle translucent refractive glass capsule track (no hard gray)
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.04f),
                            Color.White.copy(alpha = 0.08f)
                        )
                    ),
                    cornerRadius = corner
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.26f),
                            Color.White.copy(alpha = 0.08f)
                        )
                    ),
                    cornerRadius = corner,
                    style = Stroke(width = 1.dp.toPx())
                )

                // Active Liquid Glass inner pill
                val minPillW = h
                val pillW = (minPillW + (w - minPillW) * fraction).coerceIn(minPillW, w)
                val pillCorner = CornerRadius(h / 2f, h / 2f)

                // Translucent refractive glass body
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDragging) 0.14f else 0.09f),
                            Color.White.copy(alpha = if (isDragging) 0.24f else 0.17f)
                        ),
                        startX = 0f,
                        endX = pillW
                    ),
                    topLeft = Offset(0f, 0f),
                    size = Size(pillW, h),
                    cornerRadius = pillCorner
                )

                // Subtle cool/gold refraction tint when enabled
                if (isEnabled) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                AppColors.AccentGold.copy(alpha = 0.04f),
                                AppColors.AccentGold.copy(alpha = if (isDragging) 0.18f else 0.11f)
                            ),
                            startX = 0f,
                            endX = pillW
                        ),
                        topLeft = Offset(0f, 0f),
                        size = Size(pillW, h),
                        cornerRadius = pillCorner
                    )
                }

                // Specular top-right catchlight near leading edge of the pill
                val catchCenter = Offset(
                    x = (pillW - h * 0.42f).coerceAtLeast(h * 0.42f),
                    y = h * 0.28f
                )
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDragging) 0.68f else 0.52f),
                            Color(0xFFB8E2FF).copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = catchCenter,
                        radius = h * 0.72f
                    ),
                    topLeft = Offset(0f, 0f),
                    size = Size(pillW, h),
                    cornerRadius = pillCorner
                )

                // Crisp liquid glass rim border around the active pill
                val inset = 0.75.dp.toPx()
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.35f),
                            Color.White.copy(alpha = if (isDragging) 0.88f else 0.70f),
                            Color.White.copy(alpha = 0.20f)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(pillW, h)
                    ),
                    topLeft = Offset(inset, inset),
                    size = Size((pillW - inset * 2f).coerceAtLeast(1f), (h - inset * 2f).coerceAtLeast(1f)),
                    cornerRadius = CornerRadius((h - inset * 2f) / 2f, (h - inset * 2f) / 2f),
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }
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
                color = if (isEnabled) AppColors.TextPrimary else AppColors.TextMuted,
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
        LiquidGlassSwitch(
            checked = checked,
            onCheckedChange = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(it)
            },
            enabled = isEnabled
        )
    }
}

@Composable
fun LiquidGlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val thumbProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "LiquidGlassSwitchThumb"
    )
    val vitroBackdrop = LocalVitroBackdrop.current
    val trackOffColors = if (AppColors.IsLight) {
        listOf(Color.Black.copy(alpha = 0.06f), Color.Black.copy(alpha = 0.11f))
    } else {
        listOf(Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.09f))
    }
    val trackOffBorder = if (AppColors.IsLight) {
        listOf(Color.Black.copy(alpha = 0.18f), Color.Black.copy(alpha = 0.08f))
    } else {
        listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.09f))
    }
    Box(
        modifier = modifier
            .width(50.dp)
            .height(28.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .then(
                if (vitroBackdrop != null) {
                    Modifier.glassEffect(
                        backdrop = vitroBackdrop,
                        glass = if (checked) {
                            Glass.Regular.tint(AppColors.AccentGold.copy(alpha = 0.24f))
                        } else {
                            Glass.Clear.tint(Color.White.copy(alpha = 0.05f))
                        },
                        shape = RoundedCornerShape(50)
                    )
                } else {
                    Modifier.clip(RoundedCornerShape(50))
                }
            )
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val corner = CornerRadius(h / 2f, h / 2f)

            // Translucent glass track
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = if (checked) {
                        listOf(
                            AppColors.AccentGold.copy(alpha = 0.18f),
                            AppColors.AccentGold.copy(alpha = 0.32f)
                        )
                    } else {
                        trackOffColors
                    }
                ),
                cornerRadius = corner
            )
            // Glass rim border on track
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = if (checked) {
                        listOf(
                            AppColors.AccentGold.copy(alpha = 0.72f),
                            AppColors.GlassBase.copy(alpha = 0.20f)
                        )
                    } else {
                        trackOffBorder
                    }
                ),
                cornerRadius = corner,
                style = Stroke(width = 1.dp.toPx())
            )

            // Refractive glass thumb
            val pad = 3.dp.toPx()
            val thumbDiameter = h - pad * 2f
            val travel = w - pad * 2f - thumbDiameter
            val thumbLeft = pad + travel * thumbProgress
            val thumbCenter = Offset(thumbLeft + thumbDiameter / 2f, h / 2f)
            val thumbRadius = thumbDiameter / 2f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (checked) 0.52f else 0.34f),
                        Color.White.copy(alpha = if (checked) 0.22f else 0.14f)
                    ),
                    center = Offset(thumbCenter.x - thumbRadius * 0.25f, thumbCenter.y - thumbRadius * 0.25f),
                    radius = thumbRadius * 1.4f
                ),
                radius = thumbRadius,
                center = thumbCenter
            )
            // Specular catchlight on thumb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.75f),
                        Color.Transparent
                    ),
                    center = Offset(thumbCenter.x - thumbRadius * 0.32f, thumbCenter.y - thumbRadius * 0.32f),
                    radius = thumbRadius * 0.55f
                ),
                radius = thumbRadius,
                center = thumbCenter
            )
            // Crisp rim on thumb
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.80f),
                        Color.White.copy(alpha = 0.20f)
                    ),
                    start = Offset(thumbLeft, pad),
                    end = Offset(thumbLeft + thumbDiameter, pad + thumbDiameter)
                ),
                radius = thumbRadius,
                center = thumbCenter,
                style = Stroke(width = 1.dp.toPx())
            )
        }
    }
}

@Composable
fun LiquidGlassResetButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val vitroBackdrop = LocalVitroBackdrop.current
    Box(
        modifier = modifier
            .size(24.dp)
            .then(
                if (vitroBackdrop != null) {
                    Modifier.glassEffect(
                        backdrop = vitroBackdrop,
                        glass = Glass.Clear.tint(Color.White.copy(alpha = 0.06f)),
                        shape = CircleShape
                    )
                } else {
                    Modifier
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.12f),
                                    Color.White.copy(alpha = 0.05f)
                                )
                            )
                        )
                        .border(
                            width = 0.9.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.36f),
                                    Color.White.copy(alpha = 0.10f)
                                )
                            ),
                            shape = CircleShape
                        )
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Restore,
            contentDescription = contentDescription,
            tint = Color.White.copy(alpha = 0.88f),
            modifier = Modifier.size(14.dp)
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
            color = if (isEnabled) AppColors.TextPrimary else AppColors.TextMuted,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        if (isEnabled && onReset != null) {
            LiquidGlassResetButton(
                contentDescription = "Reset $title",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onReset()
                }
            )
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
                .liquidGlassSurface(shape = RoundedCornerShape(14.dp), isSelected = config.showDate)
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
            LiquidGlassSwitch(
                checked = config.showDate,
                onCheckedChange = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onConfigChanged(config.copy(showDate = it))
                },
                enabled = isEnabled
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
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .liquidGlassSurface(shape = RoundedCornerShape(50), isSelected = isSelected)
                        .clickable(enabled = isEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onConfigChanged(config.copy(dateFormat = value))
                        }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = preview,
                        color = if (isSelected) AppColors.AccentGold else Color.White.copy(alpha = 0.84f),
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
        StudioSectionHeader(title = "Text Style", isEnabled = isEnabled)
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlassSurface(shape = RoundedCornerShape(14.dp))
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
                LiquidGlassSwitch(
                    checked = config.dateAllCaps,
                    onCheckedChange = { onConfigChanged(config.copy(dateAllCaps = it)) },
                    enabled = isEnabled
                )
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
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
                LiquidGlassSwitch(
                    checked = config.dateBold,
                    onCheckedChange = { onConfigChanged(config.copy(dateBold = it)) },
                    enabled = isEnabled
                )
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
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
                LiquidGlassSwitch(
                    checked = removeGlass,
                    onCheckedChange = { shouldRemove ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onConfigChanged(config.copy(dateLiquidGlassEnabled = !shouldRemove))
                    },
                    enabled = isEnabled
                )
            }
        }

        if (!isEnabled) UnlockControlsHint()
    }
}
