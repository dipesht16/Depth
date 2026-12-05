package com.yourcompany.depthx.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourcompany.depthx.ui.theme.AppColors
import io.github.itshedimisawi.vitro.Glass
import io.github.itshedimisawi.vitro.GlassBackdrop
import io.github.itshedimisawi.vitro.glassEffect

val LocalVitroBackdrop = staticCompositionLocalOf<GlassBackdrop?> { null }

@Composable
fun AuroraMeshBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "auroraMesh")
    val drift1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift1"
    )
    val drift2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift2"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.PrimaryBg)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        AppColors.Aurora1.copy(alpha = if (AppColors.IsLight) 0.34f else 0.28f),
                        Color.Transparent
                    ),
                    center = Offset(180f + drift1 * 240f, 320f + drift2 * 220f),
                    radius = 780f
                )
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        AppColors.Aurora2.copy(alpha = if (AppColors.IsLight) 0.28f else 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(860f - drift2 * 260f, 1180f - drift1 * 200f),
                    radius = 820f
                )
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        AppColors.Aurora3.copy(alpha = if (AppColors.IsLight) 0.24f else 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(420f + drift2 * 200f, 1680f - drift1 * 180f),
                    radius = 720f
                )
            )
    )
}

fun Modifier.bitChordGlass(
    backdrop: GlassBackdrop,
    shape: CornerBasedShape,
    useOpticalLens: Boolean,
    surfaceAlpha: Float = 0.24f
): Modifier {
    val tintColor = AppColors.SecondaryBg.copy(alpha = if (AppColors.IsLight) 0.45f else surfaceAlpha)
    val baseGlass = if (useOpticalLens) Glass.Clear else Glass.Regular
    return glassEffect(
        backdrop = backdrop,
        glass = baseGlass.tint(tintColor),
        shape = shape
    )
}

@Composable
fun FrostedActionButton(
    text: String? = null,
    icon: ImageVector,
    backdrop: GlassBackdrop,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: CornerBasedShape = CircleShape,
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
                tint = AppColors.TextPrimary
            )
            if (text != null) {
                Text(
                    text = text,
                    color = AppColors.TextPrimary,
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
    backdrop: GlassBackdrop,
    useOpticalLens: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = AppColors.TextPrimary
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
    backdrop: GlassBackdrop,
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
    backdrop: GlassBackdrop,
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
            color = AppColors.TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
