package com.yourcompany.depthx.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.yourcompany.depthx.data.model.WallpaperData
import com.yourcompany.depthx.data.model.WallpaperProject
import com.yourcompany.depthx.ui.theme.AppColors
import java.io.File

@Composable
fun ProjectCard(
    project: WallpaperProject,
    index: Int,
    onTap: () -> Unit,
    onOpenMenu: (Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var anchorBottomRight by remember { mutableStateOf(Offset.Zero) }
    var menuPop by remember { mutableStateOf(false) }
    val menuScale by animateFloatAsState(
        targetValue = if (menuPop) 1.25f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 520f),
        finishedListener = { menuPop = false },
        label = "projectMenuPopScale"
    )

    val shape = RoundedCornerShape(18.dp)
    val wpData = remember(project.originalImagePath, project.foregroundImagePath) {
        WallpaperData(
            originalImagePath = project.originalImagePath,
            sourceImagePath = project.originalImagePath,
            foregroundImagePath = project.foregroundImagePath
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(9f / 16f)
            .then(
                if (project.isActive) {
                    Modifier.shadow(
                        elevation = 12.dp,
                        shape = shape,
                        ambientColor = AppColors.AccentGold.copy(alpha = 0.25f),
                        spotColor = AppColors.AccentGold.copy(alpha = 0.25f)
                    )
                } else Modifier
            )
            .liquidGlassSurface(shape = shape, isSelected = project.isActive)
            .clip(shape)
            .clickable { onTap() }
    ) {
        if (project.originalImagePath != null && File(project.originalImagePath).exists()) {
            WallpaperPreview(
                data = wpData,
                config = project.config,
                showFrame = false,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val thumbFile = project.thumbnailPath?.let { File(it) }
            if (thumbFile != null && thumbFile.exists()) {
                Image(
                    painter = rememberAsyncImagePainter(thumbFile),
                    contentDescription = project.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AppColors.SecondaryBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wallpaper,
                        contentDescription = null,
                        tint = AppColors.AccentGold.copy(alpha = 0.4f),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        if (project.isActive) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .background(AppColors.AccentGold, RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "ACTIVE",
                    color = Color.Black,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }
        }

        // Liquid Glass 3-dot button matching heart icon style
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .size(34.dp)
                .onGloballyPositioned { coords ->
                    anchorBottomRight = coords.positionInRoot() + Offset(
                        coords.size.width.toFloat(),
                        coords.size.height.toFloat()
                    )
                }
                .scale(menuScale)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF1A1B20).copy(alpha = 0.58f),
                            Color(0xFF2C2E35).copy(alpha = 0.42f),
                            Color.White.copy(alpha = 0.16f)
                        )
                    )
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.88f),
                            Color.White.copy(alpha = 0.20f),
                            Color.White.copy(alpha = 0.15f),
                            Color.White.copy(alpha = 0.72f)
                        )
                    ),
                    shape = CircleShape
                )
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    menuPop = true
                    onOpenMenu(anchorBottomRight)
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "Options",
                tint = Color.White,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}
