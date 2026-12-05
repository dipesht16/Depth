package com.yourcompany.depthx.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.itshedimisawi.vitro.glassBackdrop
import io.github.itshedimisawi.vitro.rememberGlassBackdrop
import com.yourcompany.depthx.data.model.AppSettings
import com.yourcompany.depthx.ui.components.AuroraMeshBackground
import com.yourcompany.depthx.ui.components.LiquidGlassIconButton
import com.yourcompany.depthx.ui.components.LiquidGlassLoadingCard
import com.yourcompany.depthx.ui.components.LiquidGlassPillBar
import com.yourcompany.depthx.ui.theme.AppColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun CropScreen(
    imagePath: String,
    onApplyCrop: suspend (Bitmap) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val useOpticalLens = remember { AppSettings.load(context).liquidGlassLens }
    val backdrop = rememberGlassBackdrop()

    // Exact device physical screen dimensions for 1:1 wallpaper crop aspect ratio
    val displayMetrics = remember { context.resources.displayMetrics }
    val screenW = displayMetrics.widthPixels.coerceAtLeast(1)
    val screenH = displayMetrics.heightPixels.coerceAtLeast(1)
    val deviceAspect = screenW.toFloat() / screenH.toFloat()

    var sourceBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isCropping by remember { mutableStateOf(false) }

    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    var cropBoxWidthPx by remember { mutableFloatStateOf(1f) }
    var cropBoxHeightPx by remember { mutableFloatStateOf(1f) }
    var baseImgWidthPx by remember { mutableFloatStateOf(1f) }
    var baseImgHeightPx by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(imagePath) {
        withContext(Dispatchers.IO) {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(imagePath, opts)
            var sample = 1
            while (opts.outWidth / sample > 2160 || opts.outHeight / sample > 2160) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val bmp = BitmapFactory.decodeFile(imagePath, decodeOpts)
            withContext(Dispatchers.Main) {
                sourceBitmap = bmp
            }
        }
    }

    Scaffold(containerColor = AppColors.PrimaryBg) { _ ->
        val bmp = sourceBitmap
        if (bmp == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppColors.AccentGold)
            }
            return@Scaffold
        }

        val imageBitmap = remember(bmp) { bmp.asImageBitmap() }

        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .glassBackdrop(backdrop)
            ) {
                AuroraMeshBackground()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(top = 68.dp, bottom = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .clipToBounds(),
                    contentAlignment = Alignment.Center
                ) {
                    val maxW = with(density) { maxWidth.toPx() }
                    val maxH = with(density) { maxHeight.toPx() }

                    // Phone-screen-proportioned crop window inside available area
                    var frameW = maxW * 0.86f
                    var frameH = frameW / deviceAspect
                    if (frameH > maxH * 0.92f) {
                        frameH = maxH * 0.92f
                        frameW = frameH * deviceAspect
                    }
                    cropBoxWidthPx = frameW
                    cropBoxHeightPx = frameH

                    // Original photo aspect ratio preserved 100% — sized to cover the crop window at zoom = 1
                    val imgAspect = bmp.width.toFloat() / bmp.height.toFloat()
                    val baseW: Float
                    val baseH: Float
                    if (imgAspect > deviceAspect) {
                        baseH = frameH
                        baseW = frameH * imgAspect
                    } else {
                        baseW = frameW
                        baseH = frameW / imgAspect
                    }
                    baseImgWidthPx = baseW
                    baseImgHeightPx = baseH

                    val frameWDp = with(density) { frameW.toDp() }
                    val frameHDp = with(density) { frameH.toDp() }
                    val baseWDp = with(density) { baseW.toDp() }
                    val baseHDp = with(density) { baseH.toDp() }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(baseW, baseH, frameW, frameH) {
                                detectTapGestures(
                                    onDoubleTap = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (zoomScale > 1.05f) {
                                            zoomScale = 1f
                                            panOffset = Offset.Zero
                                        } else {
                                            zoomScale = 2f
                                        }
                                    }
                                )
                            }
                            .pointerInput(baseW, baseH, frameW, frameH) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val newZoom = (zoomScale * zoom).coerceIn(1f, 5f)
                                    zoomScale = newZoom
                                    val scaledW = baseW * newZoom
                                    val scaledH = baseH * newZoom
                                    val maxPanX = max(0f, (scaledW - frameW) / 2f)
                                    val maxPanY = max(0f, (scaledH - frameH) / 2f)
                                    panOffset = Offset(
                                        x = (panOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                                        y = (panOffset.y + pan.y).coerceIn(-maxPanY, maxPanY)
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        // Layer 1: Full original photo (dimmed outside the phone crop window so user sees whole photo)
                        Image(
                            bitmap = imageBitmap,
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                .requiredSize(baseWDp, baseHDp)
                                .graphicsLayer {
                                    scaleX = zoomScale
                                    scaleY = zoomScale
                                    translationX = panOffset.x
                                    translationY = panOffset.y
                                }
                                .alpha(0.30f)
                        )

                        // Layer 2: Exact phone-screen crop window showing bright, un-dimmed framed area
                        Box(
                            modifier = Modifier
                                .size(frameWDp, frameHDp)
                                .clip(RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = imageBitmap,
                                contentDescription = "Crop preview",
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier
                                    .requiredSize(baseWDp, baseHDp)
                                    .graphicsLayer {
                                        scaleX = zoomScale
                                        scaleY = zoomScale
                                        translationX = panOffset.x
                                        translationY = panOffset.y
                                    }
                            )

                            // 3x3 Rule-of-Thirds crop grid
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val gridColor = Color.White.copy(alpha = 0.30f)
                                val w = size.width
                                val h = size.height
                                drawLine(gridColor, Offset(w / 3f, 0f), Offset(w / 3f, h), strokeWidth = 1f)
                                drawLine(gridColor, Offset(2f * w / 3f, 0f), Offset(2f * w / 3f, h), strokeWidth = 1f)
                                drawLine(gridColor, Offset(0f, h / 3f), Offset(w, h / 3f), strokeWidth = 1f)
                                drawLine(gridColor, Offset(0f, 2f * h / 3f), Offset(w, 2f * h / 3f), strokeWidth = 1f)
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .border(
                                        1.5.dp,
                                        if (AppColors.IsLight) AppColors.TextPrimary.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.85f),
                                        RoundedCornerShape(24.dp)
                                    )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Screen ${screenW}×${screenH} • Drag, pinch, or double-tap to zoom",
                    color = AppColors.TextSecondary,
                    fontSize = 12.sp
                )
                }
            }

            // Consistent Liquid Glass Top Header
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LiquidGlassIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    backdrop = backdrop,
                    useOpticalLens = useOpticalLens,
                    onClick = onCancel
                )

                Text(
                    text = "Crop Photo",
                    color = AppColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                LiquidGlassPillBar(
                    backdrop = backdrop,
                    useOpticalLens = useOpticalLens
                ) {
                    IconButton(
                        enabled = !isCropping,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            zoomScale = 1f
                            panOffset = Offset.Zero
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = "Reset Crop",
                            tint = AppColors.TextPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        enabled = !isCropping,
                        onClick = {
                            isCropping = true
                            scope.launch {
                                isCropping = true
                                try {
                                    val cropped = performBitmapCrop(
                                        source = bmp,
                                        baseW = baseImgWidthPx,
                                        baseH = baseImgHeightPx,
                                        frameW = cropBoxWidthPx,
                                        frameH = cropBoxHeightPx,
                                        zoom = zoomScale,
                                        pan = panOffset,
                                        targetScreenW = screenW,
                                        targetScreenH = screenH
                                    )
                                    onApplyCrop(cropped)
                                } finally {
                                    isCropping = false
                                }
                            }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = "Apply Crop",
                            tint = AppColors.AccentGold,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            if (isCropping) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassLoadingCard(
                        message = "Cropping & isolating subject...",
                        backdrop = backdrop,
                        useOpticalLens = useOpticalLens
                    )
                }
            }
        }
    }
}

private suspend fun performBitmapCrop(
    source: Bitmap,
    baseW: Float,
    baseH: Float,
    frameW: Float,
    frameH: Float,
    zoom: Float,
    pan: Offset,
    targetScreenW: Int,
    targetScreenH: Int
): Bitmap = withContext(Dispatchers.Default) {
    val scaledW = baseW * zoom
    val scaledH = baseH * zoom

    val cropLeftPx = (scaledW - frameW) / 2f - pan.x
    val cropTopPx = (scaledH - frameH) / 2f - pan.y

    val scaleToSrcX = source.width.toFloat() / scaledW
    val scaleToSrcY = source.height.toFloat() / scaledH

    val srcLeft = (cropLeftPx * scaleToSrcX).roundToInt().coerceIn(0, source.width - 1)
    val srcTop = (cropTopPx * scaleToSrcY).roundToInt().coerceIn(0, source.height - 1)
    val srcW = (frameW * scaleToSrcX).roundToInt().coerceIn(1, source.width - srcLeft)
    val srcH = (frameH * scaleToSrcY).roundToInt().coerceIn(1, source.height - srcTop)

    // Output matches user's exact screen aspect ratio, capped at 1440px width
    val outW = targetScreenW.coerceAtMost(1440)
    val outH = (outW * (targetScreenH.toFloat() / targetScreenW.toFloat())).roundToInt().coerceAtLeast(1)

    val outBitmap = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(outBitmap)
    canvas.drawBitmap(
        source,
        Rect(srcLeft, srcTop, srcLeft + srcW, srcTop + srcH),
        Rect(0, 0, outW, outH),
        android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)
    )
    outBitmap
}
