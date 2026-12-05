package com.yourcompany.depthx.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect

@Composable
fun FrostedActionButton(
    text: String? = null,
    icon: ImageVector,
    hazeState: HazeState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape
) {
    // Crystal-clear Liquid Glass: ultra-subtle sheen over live blur + crisp specular rim
    val glassFill = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.04f),
            Color.Black.copy(alpha = 0.18f)
        )
    )
    val specularBorder = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.42f),
            Color.White.copy(alpha = 0.10f),
            Color.White.copy(alpha = 0.22f)
        )
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(shape)
            .hazeEffect(state = hazeState) {
                backgroundColor = Color.Black.copy(alpha = 0.25f)
                blurRadius = 20.dp
            }
            .background(brush = glassFill, shape = shape)
            .border(width = 0.8.dp, brush = specularBorder, shape = shape)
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
