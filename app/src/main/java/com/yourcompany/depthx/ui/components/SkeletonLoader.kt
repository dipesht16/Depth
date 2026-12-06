package com.yourcompany.depthx.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

@Composable
fun WallpaperSkeletonBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp)
) {
    val transition = rememberInfiniteTransition(label = "wallpaperSkeleton")
    val shimmerProgress by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerProgress"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF14151A),
            Color(0xFF1D1F27),
            Color(0xFF2B2E3A),
            Color(0xFF1D1F27),
            Color(0xFF14151A)
        ),
        start = Offset(shimmerProgress * 600f - 300f, shimmerProgress * 600f - 300f),
        end = Offset(shimmerProgress * 600f + 300f, shimmerProgress * 600f + 300f)
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(shimmerBrush)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.06f),
                        Color.White.copy(alpha = 0.14f)
                    )
                ),
                shape = shape
            )
    )
}

@Composable
fun WallpaperSkeletonCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp)
) {
    WallpaperSkeletonBox(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(9f / 16f),
        shape = shape
    )
}
