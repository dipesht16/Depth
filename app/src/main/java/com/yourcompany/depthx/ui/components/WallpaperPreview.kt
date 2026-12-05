package com.yourcompany.depthx.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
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
                Image(
                    painter = rememberAsyncImagePainter(bgRequest),
                    contentDescription = "Wallpaper background",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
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
                        text = "Tap Gallery Icon",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "to select background image",
                        color = AppColors.TextSecondary,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Layer 2: Positioned & Transformed Clock (only when background is loaded)
            if (data.originalImagePath != null) {
                val clockY = config.verticalPos * heightPx
                val clockFontSizePx = config.fontSize * widthPx
                val clockFontSizeSp = with(density) { clockFontSizePx.toSp() }
                val fontFamily = remember(config.fontFamily) {
                    FontHelper.getComposeFontFamily(context, config.fontFamily)
                }
                val baseStyle = TextStyle(
                    fontSize = clockFontSizeSp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    letterSpacing = with(density) { (config.letterSpacing * clockFontSizePx).toSp() },
                    shadow = if (config.shadowEnabled) {
                        Shadow(
                            color = Color.Black.copy(alpha = 0.5f),
                            offset = Offset(0f, with(density) { 4.dp.toPx() }),
                            blurRadius = with(density) { 8.dp.toPx() }
                        )
                    } else null
                )

                val shiftXPx = ((config.horizontalPos - 0.48f) * widthPx * 2f).roundToInt()

                // Using native Canvas for exact skew + stretch + rotation parity with DepthWallpaperService
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(shiftXPx, clockY.roundToInt()) }
                        .alpha(config.textOpacity),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val hasTransform = config.rotation != 0f ||
                        config.stretch != 1f ||
                        config.horizontalSkew != 0f ||
                        config.verticalSkew != 0f ||
                        config.bottomSkewH != 0f ||
                        config.leftSkew != 0f

                    if (!hasTransform) {
                        Box(contentAlignment = Alignment.Center) {
                            if (config.edgeStrokeEnabled || config.strokeEnabled) {
                                val strokeWidthPx = with(density) {
                                    ((if (config.strokeEnabled) 6f else 0f) +
                                        (if (config.edgeStrokeEnabled) 2f else 0f)).dp.toPx()
                                }
                                Text(
                                    text = "12:30",
                                    textAlign = TextAlign.Center,
                                    style = baseStyle.copy(
                                        color = Color.Black.copy(alpha = 0.87f),
                                        drawStyle = Stroke(width = strokeWidthPx, join = StrokeJoin.Round),
                                        shadow = null
                                    )
                                )
                            }
                            Text(
                                text = "12:30",
                                textAlign = TextAlign.Center,
                                style = baseStyle.copy(color = Color(config.fontColor))
                            )
                        }
                    } else {
                        // Native canvas rendering for exact 2D affine skews, stretch, and rotation
                        val typeface = remember(config.fontFamily) {
                            FontHelper.getTypeface(context, config.fontFamily)
                        }
                        val densityPx = density.density
                        Canvas(modifier = Modifier.fillMaxWidth().height(with(density) { (clockFontSizePx * 1.4f).toDp() })) {
                            drawIntoCanvas { canvas ->
                                val nativeCanvas = canvas.nativeCanvas
                                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                    color = config.fontColor
                                    textSize = clockFontSizePx
                                    textAlign = Paint.Align.CENTER
                                    this.typeface = typeface
                                    letterSpacing = config.letterSpacing / 100f
                                    if (config.shadowEnabled) {
                                        setShadowLayer(8f * densityPx, 0f, 4f * densityPx, android.graphics.Color.BLACK)
                                    }
                                }
                                val fm = paint.fontMetrics
                                val centerX = size.width / 2f
                                val baseY = -fm.ascent
                                val pivotY = (fm.descent - fm.ascent) / 2f

                                nativeCanvas.save()
                                if (config.rotation != 0f) {
                                    nativeCanvas.rotate(config.rotation, centerX, pivotY)
                                }
                                if (config.stretch != 1f) {
                                    nativeCanvas.scale(1f, config.stretch, centerX, pivotY)
                                }
                                val kx = config.horizontalSkew + config.bottomSkewH * 0.5f
                                val ky = config.verticalSkew + config.leftSkew * 0.5f
                                if (kx != 0f || ky != 0f) {
                                    val m = android.graphics.Matrix()
                                    m.setSkew(kx, ky, centerX, pivotY)
                                    nativeCanvas.concat(m)
                                }

                                if (config.edgeStrokeEnabled || config.strokeEnabled) {
                                    val sPaint = Paint(paint).apply {
                                        color = android.graphics.Color.BLACK
                                        style = Paint.Style.STROKE
                                        strokeWidth = ((if (config.strokeEnabled) 6f else 0f) +
                                            (if (config.edgeStrokeEnabled) 2f else 0f)) * densityPx
                                        clearShadowLayer()
                                    }
                                    nativeCanvas.drawText("12:30", centerX, baseY, sPaint)
                                }
                                nativeCanvas.drawText("12:30", centerX, baseY, paint)
                                nativeCanvas.restore()
                            }
                        }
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
                val dateX = (config.dateHorizontalPos * widthPx).roundToInt()
                val dateY = (config.dateVerticalPos * heightPx).roundToInt()
                val dateFontSp = with(density) { (config.dateFontSize * widthPx).toSp() }

                Text(
                    text = dateText,
                    color = Color(config.dateColor),
                    fontSize = dateFontSp,
                    fontWeight = if (config.dateBold) FontWeight.Bold else FontWeight.Normal,
                    style = TextStyle(
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.54f),
                            offset = Offset(0f, with(density) { 2.dp.toPx() }),
                            blurRadius = with(density) { 4.dp.toPx() }
                        )
                    ),
                    modifier = Modifier.offset { IntOffset(dateX, dateY) }
                )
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
        Box(
            modifier = modifier
                .aspectRatio(9f / 19.5f)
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
    if (bgPath != null && File(bgPath).exists()) {
        val bg = BitmapFactory.decodeFile(bgPath)
        if (bg != null) {
            drawCenterCrop(canvas, bg, width, height)
            bg.recycle()
        }
    }

    // Clock
    val density = context.resources.displayMetrics.density
    val clockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = config.fontColor
        textSize = config.fontSize * width
        textAlign = Paint.Align.CENTER
        typeface = FontHelper.getTypeface(context, config.fontFamily)
        alpha = (config.textOpacity * 255).toInt()
        if (config.shadowEnabled) {
            setShadowLayer(4f * density, 0f, 2f * density, android.graphics.Color.BLACK)
        }
    }
    val x = (width / 2f) + (config.horizontalPos - 0.48f) * width * 2f
    val clockY = config.verticalPos * height
    val fm = clockPaint.fontMetrics
    val y = clockY - fm.ascent
    canvas.save()
    val pivotY = clockY + (fm.descent - fm.ascent) / 2f
    if (config.rotation != 0f) canvas.rotate(config.rotation, x, pivotY)
    if (config.stretch != 1f) canvas.scale(1f, config.stretch, x, pivotY)
    val kx = config.horizontalSkew + config.bottomSkewH * 0.5f
    val ky = config.verticalSkew + config.leftSkew * 0.5f
    if (kx != 0f || ky != 0f) {
        val m = android.graphics.Matrix()
        m.setSkew(kx, ky, x, pivotY)
        canvas.concat(m)
    }
    if (config.edgeStrokeEnabled || config.strokeEnabled) {
        val sPaint = Paint(clockPaint).apply {
            color = android.graphics.Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 3f * density
            clearShadowLayer()
        }
        canvas.drawText("12:30", x, y, sPaint)
    }
    canvas.drawText("12:30", x, y, clockPaint)
    canvas.restore()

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
        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = config.dateColor
            textSize = config.dateFontSize * width
            typeface = Typeface.create(
                Typeface.DEFAULT,
                if (config.dateBold) Typeface.BOLD else Typeface.NORMAL
            )
        }
        val dateText = formatPreviewDate(config.dateFormat, config.dateAllCaps)
        canvas.drawText(dateText, config.dateHorizontalPos * width, config.dateVerticalPos * height, datePaint)
    }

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
