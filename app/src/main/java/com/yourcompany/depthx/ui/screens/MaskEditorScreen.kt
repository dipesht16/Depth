package com.yourcompany.depthx.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.itshedimisawi.vitro.glassBackdrop
import io.github.itshedimisawi.vitro.rememberGlassBackdrop
import com.yourcompany.depthx.data.model.AppSettings
import com.yourcompany.depthx.ui.components.AuroraMeshBackground
import com.yourcompany.depthx.ui.components.LiquidGlassAlertDialog
import com.yourcompany.depthx.ui.components.LiquidGlassIconButton
import com.yourcompany.depthx.ui.components.LiquidGlassLoadingCard
import com.yourcompany.depthx.ui.components.LiquidGlassPillBar
import com.yourcompany.depthx.ui.components.LiquidGlassSliderTrack
import com.yourcompany.depthx.ui.components.bitChordGlass
import com.yourcompany.depthx.ui.components.liquidGlassSurface
import com.yourcompany.depthx.ui.theme.AppColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.roundToInt

data class DrawingStroke(
    val points: List<Offset>,
    val brushSizePx: Float,
    val isErase: Boolean
)

@Composable
fun MaskEditorScreen(
    originalImagePath: String,
    initialMaskPath: String?,
    onApply: (ByteArray) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val useOpticalLens = remember { AppSettings.load(context).liquidGlassLens }
    val backdrop = rememberGlassBackdrop()

    var originalBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var maskBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isImagesLoaded by remember { mutableStateOf(false) }
    var isGenerating by remember { mutableStateOf(false) }

    val strokes = remember { mutableStateListOf<DrawingStroke>() }
    val redoStrokes = remember { mutableStateListOf<DrawingStroke>() }
    val activePoints = remember { mutableStateListOf<Offset>() }

    var isEraseMode by remember { mutableStateOf(false) }
    var isPanMode by remember { mutableStateOf(false) }
    var brushSizeDp by remember { mutableFloatStateOf(25f) }
    var touchPosition by remember { mutableStateOf<Offset?>(null) }

    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    var canvasWidthPx by remember { mutableFloatStateOf(1f) }
    var canvasHeightPx by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(originalImagePath, initialMaskPath) {
        withContext(Dispatchers.IO) {
            val orig = BitmapFactory.decodeFile(originalImagePath)
            val mask = if (!initialMaskPath.isNullOrEmpty() && File(initialMaskPath).exists()) {
                BitmapFactory.decodeFile(initialMaskPath)
            } else null
            withContext(Dispatchers.Main) {
                originalBitmap = orig
                maskBitmap = mask
                isImagesLoaded = orig != null
            }
        }
    }

    fun handleBack() {
        if (strokes.isNotEmpty()) {
            showDiscardDialog = true
        } else {
            onCancel()
        }
    }

    BackHandler { handleBack() }

    Scaffold(
        containerColor = AppColors.PrimaryBg
    ) { _ ->
        if (!isImagesLoaded) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppColors.AccentGold)
            }
            return@Scaffold
        }

        val orig = originalBitmap!!
        val origImageBitmap = remember(orig) { orig.asImageBitmap() }
        val maskImageBitmap = remember(maskBitmap) { maskBitmap?.asImageBitmap() }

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
                        .padding(top = 64.dp)
                ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Interactive Canvas Container (wrapped in layerBackdrop; glass controls sit outside it)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val maxW = with(density) { maxWidth.toPx() }
                    val maxH = with(density) { maxHeight.toPx() }
                    val imgAspect = orig.width.toFloat() / orig.height.toFloat()

                    var cW = maxW
                    var cH = maxW / imgAspect
                    if (cH > maxH) {
                        cH = maxH
                        cW = maxH * imgAspect
                    }
                    canvasWidthPx = cW
                    canvasHeightPx = cH

                    val cWDp = with(density) { cW.toDp() }
                    val cHDp = with(density) { cH.toDp() }
                    val brushPx = with(density) { brushSizeDp.dp.toPx() }

                    Box(
                        modifier = Modifier
                            .size(cWDp, cHDp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, AppColors.BorderDark, RoundedCornerShape(8.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = zoomScale
                                    scaleY = zoomScale
                                    translationX = panOffset.x
                                    translationY = panOffset.y
                                }
                                .then(
                                    if (isPanMode) {
                                        Modifier.pointerInput(Unit) {
                                            detectTransformGestures { _, pan, zoom, _ ->
                                                zoomScale = (zoomScale * zoom).coerceIn(1f, 6f)
                                                if (zoomScale <= 1.001f) {
                                                    panOffset = Offset.Zero
                                                } else {
                                                    val maxPanX = (cW * (zoomScale - 1f)) / 2f
                                                    val maxPanY = (cH * (zoomScale - 1f)) / 2f
                                                    panOffset = Offset(
                                                        (panOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                                                        (panOffset.y + pan.y).coerceIn(-maxPanY, maxPanY)
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Modifier.pointerInput(isEraseMode, brushPx) {
                                            detectDragGestures(
                                                onDragStart = { offset ->
                                                    redoStrokes.clear()
                                                    activePoints.clear()
                                                    activePoints.add(offset)
                                                    touchPosition = offset
                                                },
                                                onDrag = { change, _ ->
                                                    change.consume()
                                                    activePoints.add(change.position)
                                                    touchPosition = change.position
                                                },
                                                onDragEnd = {
                                                    if (activePoints.isNotEmpty()) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        strokes.add(
                                                            DrawingStroke(
                                                                points = activePoints.toList(),
                                                                brushSizePx = brushPx,
                                                                isErase = isEraseMode
                                                            )
                                                        )
                                                        activePoints.clear()
                                                    }
                                                    touchPosition = null
                                                },
                                                onDragCancel = {
                                                    activePoints.clear()
                                                    touchPosition = null
                                                }
                                            )
                                        }
                                    }
                                )
                        ) {
                            Image(
                                bitmap = origImageBitmap,
                                contentDescription = "Original image",
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Dim unselected background so the depth-selected subject elevates clearly
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.50f))
                            )

                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            ) {
                                // 1. Initial mask
                                maskImageBitmap?.let { mask ->
                                    drawImage(
                                        image = mask,
                                        srcOffset = IntOffset.Zero,
                                        srcSize = IntSize(mask.width, mask.height),
                                        dstOffset = IntOffset.Zero,
                                        dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt())
                                    )
                                }

                                // 2. Committed strokes
                                strokes.forEach { stroke ->
                                    drawStrokePath(stroke.points, stroke.brushSizePx, stroke.isErase)
                                }

                                // 3. Active stroke
                                if (activePoints.isNotEmpty()) {
                                    drawStrokePath(activePoints, brushPx, isEraseMode)
                                }

                                // 4. Restore 100% full-bright subject inside mask so depth portion pops out
                                drawImage(
                                    image = origImageBitmap,
                                    srcOffset = IntOffset.Zero,
                                    srcSize = IntSize(origImageBitmap.width, origImageBitmap.height),
                                    dstOffset = IntOffset.Zero,
                                    dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                                    blendMode = BlendMode.SrcIn
                                )

                                // 5. Subtle coral-red overlay on masked area for crisp stroke visibility
                                drawRect(
                                    color = Color(0x4DFF2D55),
                                    blendMode = BlendMode.SrcAtop
                                )
                            }

                            // Brush cursor indicator (drawn un-tinted)
                            touchPosition?.let { pos ->
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawCircle(
                                        color = Color.White,
                                        radius = brushPx / 2f,
                                        center = pos,
                                        style = Stroke(width = 1.5.dp.toPx())
                                    )
                                    drawCircle(
                                        color = Color.Black,
                                        radius = brushPx / 2f,
                                        center = pos,
                                        style = Stroke(width = 0.5.dp.toPx())
                                    )
                                }
                            }
                        }
                    }
                }

                // Reset Zoom Liquid Glass pill (sibling outside layerBackdrop)
                if (zoomScale > 1.001f) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 12.dp, end = 28.dp)
                            .bitChordGlass(
                                backdrop = backdrop,
                                shape = RoundedCornerShape(20.dp),
                                useOpticalLens = useOpticalLens
                            )
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                zoomScale = 1f
                                panOffset = Offset.Zero
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.ZoomOutMap,
                            contentDescription = null,
                            tint = AppColors.TextPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Reset Zoom",
                            color = AppColors.TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom Liquid Glass Controls Panel
                val panelShape = RoundedCornerShape(24.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .bitChordGlass(
                            backdrop = backdrop,
                            shape = panelShape,
                            useOpticalLens = useOpticalLens
                        )
                        .clip(panelShape)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Circle, contentDescription = null, tint = AppColors.TextSecondary, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        LiquidGlassSliderTrack(
                            value = brushSizeDp,
                            min = 5f,
                            max = 60f,
                            isEnabled = true,
                            onValueChange = { brushSizeDp = it },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "${brushSizeDp.roundToInt()} px",
                            color = AppColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MaskModeButton(
                            icon = Icons.Rounded.Brush,
                            label = "Brush",
                            isActive = !isEraseMode && !isPanMode,
                            modifier = Modifier.weight(1f)
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isEraseMode = false
                            isPanMode = false
                        }
                        MaskModeButton(
                            icon = Icons.Rounded.CleaningServices,
                            label = "Eraser",
                            isActive = isEraseMode && !isPanMode,
                            modifier = Modifier.weight(1f)
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isEraseMode = true
                            isPanMode = false
                        }
                        MaskModeButton(
                            icon = Icons.Rounded.PanTool,
                            label = "Zoom/Pan",
                            isActive = isPanMode,
                            modifier = Modifier.weight(1f)
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isPanMode = true
                        }
                    }
                }
                }
            }

            // Consistent Liquid Glass Header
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
                    onClick = { handleBack() }
                )

                Text(
                    text = "Refine Mask",
                    color = AppColors.TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                LiquidGlassPillBar(
                    backdrop = backdrop,
                    useOpticalLens = useOpticalLens
                ) {
                    IconButton(
                        enabled = strokes.isNotEmpty(),
                        onClick = {
                            if (strokes.isNotEmpty()) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                redoStrokes.add(strokes.removeAt(strokes.lastIndex))
                            }
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = "Undo",
                            tint = if (strokes.isNotEmpty()) AppColors.TextPrimary else AppColors.TextMuted.copy(alpha = 0.45f),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        enabled = redoStrokes.isNotEmpty(),
                        onClick = {
                            if (redoStrokes.isNotEmpty()) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                strokes.add(redoStrokes.removeAt(redoStrokes.lastIndex))
                            }
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Redo,
                            contentDescription = "Redo",
                            tint = if (redoStrokes.isNotEmpty()) AppColors.TextPrimary else AppColors.TextMuted.copy(alpha = 0.45f),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            if (strokes.isNotEmpty() || redoStrokes.isNotEmpty()) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                strokes.clear()
                                redoStrokes.clear()
                            }
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = "Reset Strokes",
                            tint = AppColors.TextPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        enabled = isImagesLoaded && !isGenerating,
                        onClick = {
                            val currentOrig = originalBitmap ?: return@IconButton
                            isGenerating = true
                            scope.launch {
                                val bytes = generateCutoutPng(
                                    original = currentOrig,
                                    initialMask = maskBitmap,
                                    strokes = strokes.toList(),
                                    viewWidth = canvasWidthPx,
                                    viewHeight = canvasHeightPx
                                )
                                isGenerating = false
                                onApply(bytes)
                            }
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = "Apply Refinements",
                            tint = AppColors.AccentGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (isGenerating) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassLoadingCard(
                        message = "Generating refined cutout...",
                        backdrop = backdrop,
                        useOpticalLens = useOpticalLens
                    )
                }
            }
        }
    }

    if (showDiscardDialog) {
        LiquidGlassAlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Discard Changes?", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "You have unsaved refinement strokes. Discard them?",
                    color = AppColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onCancel()
                    }
                ) {
                    Text("Discard", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text("Cancel", color = AppColors.TextSecondary)
                }
            }
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStrokePath(
    points: List<Offset>,
    brushSizePx: Float,
    isErase: Boolean
) {
    if (points.isEmpty()) return
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            lineTo(points[i].x, points[i].y)
        }
    }
    drawPath(
        path = path,
        color = if (isErase) Color.Transparent else Color.White,
        style = Stroke(
            width = brushSizePx,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        ),
        blendMode = if (isErase) BlendMode.Clear else BlendMode.SrcOver
    )
}

@Composable
private fun MaskModeButton(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .liquidGlassSurface(shape = RoundedCornerShape(18.dp), isSelected = isActive)
            .clickable { onClick() }
            .padding(vertical = 11.dp, horizontal = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isActive) AppColors.AccentGold else AppColors.TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = if (isActive) AppColors.AccentGold else AppColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1
        )
    }
}

private suspend fun generateCutoutPng(
    original: Bitmap,
    initialMask: Bitmap?,
    strokes: List<DrawingStroke>,
    viewWidth: Float,
    viewHeight: Float
): ByteArray = withContext(Dispatchers.Default) {
    val w = original.width
    val h = original.height
    val scaleX = w.toFloat() / viewWidth.coerceAtLeast(1f)
    val scaleY = h.toFloat() / viewHeight.coerceAtLeast(1f)

    val resultBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(resultBitmap)

    val layerCount = canvas.saveLayer(0f, 0f, w.toFloat(), h.toFloat(), null)

    if (initialMask != null) {
        canvas.drawBitmap(
            initialMask,
            Rect(0, 0, initialMask.width, initialMask.height),
            Rect(0, 0, w, h),
            null
        )
    }

    for (stroke in strokes) {
        if (stroke.points.isEmpty()) continue
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            strokeWidth = stroke.brushSizePx * scaleX
            if (stroke.isErase) {
                xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
            } else {
                color = android.graphics.Color.WHITE
            }
        }
        val path = AndroidPath().apply {
            moveTo(stroke.points.first().x * scaleX, stroke.points.first().y * scaleY)
            for (i in 1 until stroke.points.size) {
                lineTo(stroke.points[i].x * scaleX, stroke.points[i].y * scaleY)
            }
        }
        canvas.drawPath(path, paint)
    }

    val compositePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
    }
    canvas.drawBitmap(
        original,
        Rect(0, 0, w, h),
        Rect(0, 0, w, h),
        compositePaint
    )

    canvas.restoreToCount(layerCount)

    val out = ByteArrayOutputStream()
    resultBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
    resultBitmap.recycle()
    out.toByteArray()
}
