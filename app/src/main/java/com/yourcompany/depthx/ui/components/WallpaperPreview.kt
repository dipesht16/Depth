package com.yourcompany.depthx.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import com.yourcompany.depthx.service.BitmapLoader
import com.yourcompany.depthx.service.ClockGlassRenderer
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.yourcompany.depthx.data.model.WallpaperConfig
import com.yourcompany.depthx.data.model.WallpaperData
import com.yourcompany.depthx.ui.theme.AppColors
import com.yourcompany.depthx.ui.theme.FontHelper
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun WallpaperPreview(
    data: WallpaperData,
    config: WallpaperConfig,
    modifier: Modifier = Modifier,
    showFrame: Boolean = true,
    showGrid: Boolean = false
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    val previewContent: @Composable () -> Unit = {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.SecondaryBg)
        ) {
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }

            // Layer 1: Background Image or Placeholder
            if (data.originalImagePath != null && File(data.originalImagePath).exists()) {
                val bgRequest = remember(data.originalImagePath, widthPx) {
                    ImageRequest.Builder(context)
                        .data(File(data.originalImagePath))
                        .size((widthPx * 2f).roundToInt().coerceAtLeast(100))
                        .crossfade(false)
                        .build()
                }
                val bgPainter = rememberAsyncImagePainter(bgRequest)
                Image(
                    painter = bgPainter,
                    contentDescription = "Wallpaper background",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (bgPainter.state is AsyncImagePainter.State.Loading) {
                    WallpaperSkeletonBox(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(0.dp)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wallpaper,
                        contentDescription = null,
                        tint = AppColors.AccentGold.copy(alpha = 0.6f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Tap to Choose Photo",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Select background image from gallery",
                        color = AppColors.TextSecondary,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            val bgForClock = remember(data.originalImagePath, config.liquidGlassClockEnabled, widthPx, heightPx) {
                if (data.originalImagePath != null &&
                    config.liquidGlassClockEnabled &&
                    widthPx > 1f &&
                    heightPx > 1f
                ) {
                    BitmapLoader.loadOptimizedBitmap(
                        data.originalImagePath,
                        widthPx.roundToInt().coerceAtLeast(1),
                        heightPx.roundToInt().coerceAtLeast(1)
                    )
                } else null
            }

            // Layer 2: Positioned & Transformed Clock (only when background is loaded)
            if (data.originalImagePath != null) {
                val typeface = remember(config.fontFamily) {
                    FontHelper.getTypeface(context, config.fontFamily)
                }
                val timeText = remember(config.clockFormat, config.is24HourFormat) {
                    formatPreviewClock(config.clockFormat, config.is24HourFormat)
                }
                val densityPx = density.density
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIntoCanvas { canvas ->
                        ClockGlassRenderer.drawClockLayer(
                            canvas = canvas.nativeCanvas,
                            canvasWidth = size.width.roundToInt(),
                            canvasHeight = size.height.roundToInt(),
                            density = densityPx,
                            timeText = timeText,
                            config = config,
                            typeface = typeface,
                            backgroundBitmap = bgForClock
                        )
                    }
                }
            }

            // Layer 3: Foreground transparent cutout subject
            if (data.originalImagePath != null &&
                data.foregroundImagePath != null &&
                File(data.foregroundImagePath).exists()
            ) {
                val fgRequest = remember(data.foregroundImagePath, widthPx) {
                    ImageRequest.Builder(context)
                        .data(File(data.foregroundImagePath))
                        .size((widthPx * 2f).roundToInt().coerceAtLeast(100))
                        .crossfade(false)
                        .build()
                }
                Image(
                    painter = rememberAsyncImagePainter(fgRequest),
                    contentDescription = "Foreground subject",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Layer 4: Date widget (HUD element on top)
            if (config.showDate) {
                val dateText = remember(config.dateFormat, config.dateAllCaps) {
                    formatPreviewDate(config.dateFormat, config.dateAllCaps)
                }
                if (config.liquidGlassClockEnabled && config.dateLiquidGlassEnabled) {
                    val densityPx = density.density
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawIntoCanvas { canvas ->
                            ClockGlassRenderer.drawDateLayer(
                                canvas = canvas.nativeCanvas,
                                canvasWidth = size.width.roundToInt(),
                                canvasHeight = size.height.roundToInt(),
                                density = densityPx,
                                dateText = dateText,
                                config = config,
                                backgroundBitmap = bgForClock,
                                alignTop = true
                            )
                        }
                    }
                } else {
                    val dateOffsetX = ((config.dateHorizontalPos - 0.5f) * widthPx).roundToInt()
                    val dateY = (config.dateVerticalPos * heightPx).roundToInt()
                    val dateFontSp = with(density) { (config.dateFontSize * widthPx).toSp() }

                    Text(
                        text = dateText,
                        color = Color(config.dateColor),
                        fontSize = dateFontSp,
                        fontWeight = if (config.dateBold) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.54f),
                                offset = Offset(0f, with(density) { 2.dp.toPx() }),
                                blurRadius = with(density) { 4.dp.toPx() }
                            )
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset { IntOffset(dateOffsetX, dateY) }
                    )
                }
            }

            // Optional 3x3 alignment grid overlay (from AppSettings.showGrid)
            if (showGrid && data.originalImagePath != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val gridColor = Color.White.copy(alpha = 0.25f)
                    val w = size.width
                    val h = size.height
                    drawLine(gridColor, Offset(w / 3f, 0f), Offset(w / 3f, h), strokeWidth = 1f)
                    drawLine(gridColor, Offset(2f * w / 3f, 0f), Offset(2f * w / 3f, h), strokeWidth = 1f)
                    drawLine(gridColor, Offset(0f, h / 3f), Offset(w, h / 3f), strokeWidth = 1f)
                    drawLine(gridColor, Offset(0f, 2f * h / 3f), Offset(w, 2f * h / 3f), strokeWidth = 1f)
                }
            }
        }
    }

    if (showFrame) {
        val screenAspectRatio = remember(context) {
            getRealScreenAspectRatio(context)
        }
        Box(
            modifier = modifier
                .aspectRatio(screenAspectRatio)
                .shadow(10.dp, RoundedCornerShape(24.dp))
                .background(AppColors.SecondaryBg, RoundedCornerShape(24.dp))
                .border(2.dp, AppColors.InactiveColor, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(22.dp))
        ) {
            previewContent()
        }
    } else {
        Box(modifier = modifier.fillMaxSize()) {
            previewContent()
        }
    }
}

fun formatPreviewClock(clockFormat: String, is24Hour: Boolean): String {
    val hourToken = if (is24Hour) "HH" else "hh"
    val pattern = when (clockFormat) {
        "HH:MM:SS" -> "$hourToken:mm:ss"
        "HH.MM" -> "$hourToken.mm"
        "HH/MM" -> "$hourToken/mm"
        else -> "$hourToken:mm"
    }
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date())
}

fun formatPreviewDate(format: String, allCaps: Boolean): String {
    val raw = try {
        SimpleDateFormat(format, Locale.getDefault()).format(Date())
    } catch (_: Exception) {
        SimpleDateFormat("EEE, MMM dd", Locale.getDefault()).format(Date())
    }
    return if (allCaps) raw.uppercase(Locale.getDefault()) else raw
}

/**
 * Renders a 360x780 thumbnail bitmap offscreen for saving project cards.
 */
fun renderProjectThumbnail(
    context: Context,
    data: WallpaperData,
    config: WallpaperConfig
): Bitmap? {
    val width = 360
    val height = 780
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.parseColor("#121212"))

    val bgPath = data.originalImagePath
    val bgForClock = if (bgPath != null && File(bgPath).exists()) {
        val bg = BitmapFactory.decodeFile(bgPath)
        if (bg != null) {
            drawCenterCrop(canvas, bg, width, height)
            bg.recycle()
        }
        bitmap.copy(Bitmap.Config.ARGB_8888, false)
    } else null

    // Clock
    val density = context.resources.displayMetrics.density
    ClockGlassRenderer.drawClockLayer(
        canvas = canvas,
        canvasWidth = width,
        canvasHeight = height,
        density = density,
        timeText = formatPreviewClock(config.clockFormat, config.is24HourFormat),
        config = config,
        typeface = FontHelper.getTypeface(context, config.fontFamily),
        backgroundBitmap = bgForClock
    )
    // Foreground
    val fgPath = data.foregroundImagePath
    if (fgPath != null && File(fgPath).exists()) {
        val fg = BitmapFactory.decodeFile(fgPath)
        if (fg != null) {
            drawCenterCrop(canvas, fg, width, height)
            fg.recycle()
        }
    }

    // Date
    if (config.showDate) {
        val dateText = formatPreviewDate(config.dateFormat, config.dateAllCaps)
        ClockGlassRenderer.drawDateLayer(
            canvas = canvas,
            canvasWidth = width,
            canvasHeight = height,
            density = density,
            dateText = dateText,
            config = config,
            backgroundBitmap = bgForClock,
            alignTop = true
        )
    }
    bgForClock?.recycle()

    return bitmap
}

private fun drawCenterCrop(canvas: android.graphics.Canvas, src: Bitmap, dstW: Int, dstH: Int) {
    val srcRatio = src.width.toFloat() / src.height.toFloat()
    val dstRatio = dstW.toFloat() / dstH.toFloat()
    val srcRect = if (srcRatio > dstRatio) {
        val newW = (src.height * dstRatio).roundToInt()
        val left = (src.width - newW) / 2
        Rect(left, 0, left + newW, src.height)
    } else {
        val newH = (src.width / dstRatio).roundToInt()
        val top = (src.height - newH) / 2
        Rect(0, top, src.width, top + newH)
    }
    canvas.drawBitmap(src, srcRect, Rect(0, 0, dstW, dstH), null)
}

private fun getRealScreenAspectRatio(context: Context): Float {
    return try {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? android.view.WindowManager
        if (wm != null) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                val bounds = wm.maximumWindowMetrics.bounds
                val w = minOf(bounds.width(), bounds.height()).toFloat()
                val h = maxOf(bounds.width(), bounds.height()).toFloat()
                if (w > 0f && h > 0f) return w / h
            } else {
                val dm = android.util.DisplayMetrics()
                @Suppress("DEPRECATION")
                wm.defaultDisplay.getRealMetrics(dm)
                val w = minOf(dm.widthPixels, dm.heightPixels).toFloat()
                val h = maxOf(dm.widthPixels, dm.heightPixels).toFloat()
                if (w > 0f && h > 0f) return w / h
            }
        }
        9f / 19.5f
    } catch (_: Exception) {
        9f / 19.5f
    }
}
