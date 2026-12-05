package com.yourcompany.depthx.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourcompany.depthx.ui.theme.AppColors
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.Shadow

fun Modifier.bitChordGlass(
    backdrop: Backdrop,
    shape: Shape,
    useOpticalLens: Boolean,
    surfaceAlpha: Float = 0.40f
): Modifier {
    val surfaceTint = Color(0xFF121212).copy(alpha = surfaceAlpha)
    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            colorControls(saturation = 1.5f)
            if (useOpticalLens) {
                blur(8f.dp.toPx())
                lens(
                    refractionHeight = 24f.dp.toPx(),
                    refractionAmount = 24f.dp.toPx(),
                    depthEffect = true,
                    chromaticAberration = true
                )
            } else {
                blur(16f.dp.toPx())
            }
        },
        highlight = { Highlight.Default },
        shadow = { Shadow.Default },
        onDrawSurface = {
            drawRect(color = surfaceTint, size = size)
        }
    )
}

@Composable
fun FrostedActionButton(
    text: String? = null,
    icon: ImageVector,
    backdrop: Backdrop,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    useOpticalLens: Boolean = false
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .bitChordGlass(backdrop = backdrop, shape = shape, useOpticalLens = useOpticalLens)
            .clip(shape)
            .clickable(onClick = onClick)
            .then(
                if (text != null) {
                    Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
                } else {
                    Modifier.size(58.dp)
                }
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text ?: "Add Wallpaper",
                tint = Color.White
            )
            if (text != null) {
                Text(
                    text = text,
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * Circular Liquid Glass icon button (matching reference circular Back button).
 */
@Composable
fun LiquidGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    backdrop: Backdrop,
    useOpticalLens: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = Color.White
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(44.dp)
            .bitChordGlass(backdrop = backdrop, shape = CircleShape, useOpticalLens = useOpticalLens)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else tint.copy(alpha = 0.35f),
            modifier = Modifier.size(21.dp)
        )
    }
}

/**
 * Pill-shaped Liquid Glass bar for grouping 2-3 header/canvas actions (matching reference pill bar).
 */
@Composable
fun LiquidGlassPillBar(
    backdrop: Backdrop,
    useOpticalLens: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .height(44.dp)
            .bitChordGlass(backdrop = backdrop, shape = CircleShape, useOpticalLens = useOpticalLens)
            .clip(CircleShape)
            .padding(horizontal = 8.dp),
        content = content
    )
}

/**
 * Liquid Glass loading card for async operations (cropping, segmentation, saving).
 */
@Composable
fun LiquidGlassLoadingCard(
    message: String,
    backdrop: Backdrop,
    useOpticalLens: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .bitChordGlass(
                backdrop = backdrop,
                shape = shape,
                useOpticalLens = useOpticalLens,
                surfaceAlpha = 0.50f
            )
            .clip(shape)
            .padding(horizontal = 28.dp, vertical = 22.dp)
    ) {
        CircularProgressIndicator(
            color = AppColors.AccentGold,
            strokeWidth = 3.dp,
            modifier = Modifier.size(34.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = message,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
