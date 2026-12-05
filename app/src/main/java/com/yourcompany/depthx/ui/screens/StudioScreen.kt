package com.yourcompany.depthx.ui.screens

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.roundToInt
import com.yourcompany.depthx.data.model.AppSettings
import com.yourcompany.depthx.data.model.WallpaperConfig
import com.yourcompany.depthx.data.model.WallpaperData
import com.yourcompany.depthx.data.model.WallpaperProject
import com.yourcompany.depthx.data.repository.ProjectRepository
import com.yourcompany.depthx.data.service.FileManager
import com.yourcompany.depthx.data.service.SegmentationService
import com.yourcompany.depthx.service.DepthWallpaperService
import com.yourcompany.depthx.ui.components.DateSettingsTabContent
import com.yourcompany.depthx.ui.components.DateTabContent
import com.yourcompany.depthx.ui.components.DepthSliderRow
import com.yourcompany.depthx.ui.components.StudioSectionHeader
import com.yourcompany.depthx.ui.components.StudioToggleRow
import com.yourcompany.depthx.ui.components.UnlockControlsHint
import com.yourcompany.depthx.ui.components.WallpaperPreview
import com.yourcompany.depthx.ui.components.renderProjectThumbnail
import com.yourcompany.depthx.ui.theme.AppColors
import com.yourcompany.depthx.ui.theme.FontHelper
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.UUID
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioScreen(
    existingProject: WallpaperProject?,
    wallpaperData: WallpaperData,
    wallpaperConfig: WallpaperConfig,
    onDataChanged: (WallpaperData) -> Unit,
    onConfigChanged: (WallpaperConfig) -> Unit,
    onOpenPreview: () -> Unit,
    onOpenMaskEditor: () -> Unit,
    onBack: () -> Unit,
    onProjectSaved: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val repo = remember { ProjectRepository(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val appSettings = remember { AppSettings.load(context) }

    var isLoading by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var loadingText by remember { mutableStateOf("Loading image...") }
    var showNoSubjectDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val hazeState = remember { HazeState() }
    val tabScrollState = rememberScrollState()
    val tabBounds = remember { mutableStateMapOf<Int, Pair<Float, Float>>() }
    val density = LocalDensity.current

    var isDraggingPill by remember { mutableStateOf(false) }
    var dragPillCenterX by remember { mutableFloatStateOf(0f) }
    var tabViewportWidthPx by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(selectedTabIndex, tabBounds[selectedTabIndex]) {
        val bounds = tabBounds[selectedTabIndex] ?: return@LaunchedEffect
        if (!isDraggingPill) {
            val targetScroll = (bounds.first - 140f).roundToInt().coerceAtLeast(0)
            tabScrollState.animateScrollTo(targetScroll)
        }
    }

    val tabs = remember {
        listOf("Basics", "Typography", "Effects", "Transform", "Date", "Date Settings")
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isLoading = true
            loadingText = "Loading image..."
            try {
                val metrics = context.resources.displayMetrics
                val savedPath = FileManager.saveImageFromUri(
                    context = context,
                    uri = uri,
                    maxWidth = metrics.widthPixels,
                    maxHeight = metrics.heightPixels
                )
                loadingText = "Detecting subject..."
                val maskPath = SegmentationService.segmentSubject(context, savedPath)

                // Clean up previous images only if not belonging to an existing saved project
                if (existingProject == null) {
                    FileManager.deleteImage(wallpaperData.originalImagePath)
                    FileManager.deleteImage(wallpaperData.foregroundImagePath)
                }

                onDataChanged(
                    wallpaperData.copy(
                        originalImagePath = savedPath,
                        foregroundImagePath = maskPath
                    )
                )
                isLoading = false
                if (maskPath != null) {
                    snackbarHostState.showSnackbar("Subject isolated and loaded successfully!")
                } else {
                    showNoSubjectDialog = true
                }
            } catch (e: Exception) {
                isLoading = false
                snackbarHostState.showSnackbar("Could not load image: ${e.message}")
            }
        }
    }

    val hasImage = wallpaperData.originalImagePath != null

    Scaffold(
        containerColor = AppColors.PrimaryBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = AppColors.PrimaryBg),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                title = {
                    Text(
                        text = if (existingProject != null) "Edit Project" else "Studio",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(
                        enabled = !isLoading,
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Select Image", tint = Color.White)
                    }
                    IconButton(
                        enabled = !isLoading,
                        onClick = {
                            if (!hasImage) {
                                scope.launch { snackbarHostState.showSnackbar("No image is currently selected.") }
                            } else {
                                showResetDialog = true
                            }
                        }
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset Settings", tint = Color.White)
                    }
                    if (hasImage) {
                        IconButton(
                            enabled = !isLoading,
                            onClick = onOpenMaskEditor
                        ) {
                            Icon(Icons.Rounded.Brush, contentDescription = "Refine Depth Object", tint = Color.White)
                        }
                    }
                    IconButton(
                        enabled = !isLoading && !isSaving && hasImage,
                        onClick = {
                            scope.launch {
                                isSaving = true
                                try {
                                    val thumbPath = withContext(Dispatchers.Default) {
                                        val bmp = renderProjectThumbnail(context, wallpaperData, wallpaperConfig)
                                        bmp?.let {
                                            val path = FileManager.saveThumbnail(context, it)
                                            it.recycle()
                                            path
                                        }
                                    }
                                    val now = System.currentTimeMillis()
                                    val cal = Calendar.getInstance()
                                    val defaultName = "Wallpaper ${cal.get(Calendar.DAY_OF_MONTH)}/${cal.get(Calendar.MONTH) + 1}"
                                    val project = WallpaperProject(
                                        id = existingProject?.id ?: UUID.randomUUID().toString(),
                                        name = existingProject?.name ?: defaultName,
                                        createdAtMillis = existingProject?.createdAtMillis ?: now,
                                        modifiedAtMillis = now,
                                        thumbnailPath = thumbPath ?: existingProject?.thumbnailPath,
                                        isActive = existingProject?.isActive ?: false,
                                        originalImagePath = wallpaperData.originalImagePath,
                                        foregroundImagePath = wallpaperData.foregroundImagePath,
                                        configJson = WallpaperProject.encodeConfig(wallpaperConfig)
                                    )
                                    repo.saveProject(project)
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    isSaving = false
                                    onProjectSaved()
                                    snackbarHostState.showSnackbar("✓  Project saved")
                                    delay(500)
                                    onBack()
                                } catch (e: Exception) {
                                    isSaving = false
                                    snackbarHostState.showSnackbar("Save failed: ${e.message}")
                                }
                            }
                        }
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                color = AppColors.AccentGold,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                Icons.Rounded.Save,
                                contentDescription = "Save Project",
                                tint = if (hasImage) Color.White else Color.Gray
                            )
                        }
                    }
                    IconButton(
                        enabled = !isLoading && hasImage,
                        onClick = {
                            scope.launch {
                                isLoading = true
                                loadingText = "Applying wallpaper..."
                                wallpaperConfig.saveToSharedPreferences(
                                    context = context,
                                    backgroundImagePath = wallpaperData.originalImagePath,
                                    foregroundImagePath = wallpaperData.foregroundImagePath
                                )
                                val launched = try {
                                    val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                                        putExtra(
                                            WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                                            ComponentName(context, DepthWallpaperService::class.java)
                                        )
                                    }
                                    context.startActivity(intent)
                                    true
                                } catch (_: Exception) {
                                    try {
                                        context.startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER))
                                        true
                                    } catch (_: Exception) {
                                        false
                                    }
                                }
                                isLoading = false
                                if (launched) {
                                    snackbarHostState.showSnackbar("Wallpaper config saved! Select \"Depth Wallpaper\" in the system picker.")
                                } else {
                                    snackbarHostState.showSnackbar("Failed to launch wallpaper picker")
                                }
                            }
                        }
                    ) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = "Apply Wallpaper",
                            tint = if (hasImage) Color.White else Color.Gray
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Subtle dark atmospheric backdrop behind Studio controls for realistic glass refraction
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = hazeState)
                    .background(AppColors.PrimaryBg)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF283593).copy(alpha = 0.18f),
                                Color.Transparent
                            ),
                            center = Offset(200f, 1100f),
                            radius = 650f
                        )
                    )
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF6A1B9A).copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = Offset(850f, 1500f),
                            radius = 700f
                        )
                    )
            )

            Column(modifier = Modifier.fillMaxSize()) {
                Spacer(modifier = Modifier.height(12.dp))

                // Section 1: Phone Preview Area
                Box(
                    modifier = Modifier
                        .height(380.dp)
                        .align(Alignment.CenterHorizontally)
                        .clickable(enabled = !isLoading) { onOpenPreview() },
                    contentAlignment = Alignment.Center
                ) {
                    WallpaperPreview(
                        data = wallpaperData,
                        config = wallpaperConfig,
                        showFrame = true,
                        showGrid = appSettings.showGrid
                    )

                    if (hasImage) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp)
                                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Fullscreen, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tap to Preview", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (isLoading) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = AppColors.AccentGold)
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(loadingText, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Outer Rounded Crystal-Clear Glass Container with 2 nested boxes (Tab Bar + Settings)
                val outerShape = RoundedCornerShape(28.dp)
                val innerShape = RoundedCornerShape(20.dp)
                val outerBorder = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.34f),
                        Color.White.copy(alpha = 0.10f),
                        Color.White.copy(alpha = 0.18f)
                    )
                )
                val innerBorder = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.28f),
                        Color.White.copy(alpha = 0.08f)
                    )
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                        .clip(outerShape)
                        .hazeEffect(state = hazeState) {
                            backgroundColor = Color.Black.copy(alpha = 0.01f)
                            blurRadius = 24.dp
                        }
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.05f),
                                    Color.White.copy(alpha = 0.02f)
                                )
                            ),
                            outerShape
                        )
                        .border(width = 0.8.dp, brush = outerBorder, shape = outerShape)
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Top Nested Rounded Box: Crystal-Clear Draggable Glass Tab Bar
                    val activeBounds = tabBounds[selectedTabIndex] ?: (0f to 0f)
                    val pillTargetX = if (isDraggingPill) {
                        (dragPillCenterX - activeBounds.second / 2f)
                            .coerceIn(0f, (tabBounds.values.maxOfOrNull { it.first + it.second } ?: 0f) - activeBounds.second)
                    } else {
                        activeBounds.first
                    }
                    val animatedPillX by animateFloatAsState(
                        targetValue = pillTargetX,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "pillX"
                    )
                    val animatedPillWidth by animateFloatAsState(
                        targetValue = activeBounds.second,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "pillWidth"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(innerShape)
                            .background(Color.White.copy(alpha = 0.03f), innerShape)
                            .border(width = 0.8.dp, brush = innerBorder, shape = innerShape)
                            .onPlaced { tabViewportWidthPx = it.size.width.toFloat() }
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            .drawWithContent {
                                drawContent()
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        0f to Color.Transparent,
                                        0.04f to Color.Black,
                                        0.96f to Color.Black,
                                        1f to Color.Transparent
                                    ),
                                    blendMode = BlendMode.DstIn
                                )
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(tabScrollState)
                                .pointerInput(tabs.size) {
                                    val edgeThresholdPx = with(density) { 28.dp.toPx() }
                                    val edgeScrollStepPx = with(density) { 10.dp.toPx() }
                                    detectHorizontalDragGestures(
                                        onDragStart = { startOffset ->
                                            isDraggingPill = true
                                            dragPillCenterX = startOffset.x
                                        },
                                        onHorizontalDrag = { change, _ ->
                                            change.consume()
                                            dragPillCenterX = change.position.x
                                            val nearest = tabBounds.entries.minByOrNull { (_, bounds) ->
                                                val center = bounds.first + bounds.second / 2f
                                                abs(center - dragPillCenterX)
                                            }?.key
                                            if (nearest != null && nearest != selectedTabIndex) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedTabIndex = nearest
                                            }
                                            // Only scroll the tab bar when the dragged pill reaches the visible edges
                                            if (tabViewportWidthPx > 0f) {
                                                val visibleStart = tabScrollState.value.toFloat()
                                                val visibleEnd = visibleStart + tabViewportWidthPx
                                                if (dragPillCenterX > visibleEnd - edgeThresholdPx && tabScrollState.value < tabScrollState.maxValue) {
                                                    scope.launch {
                                                        tabScrollState.scrollTo(
                                                            (tabScrollState.value + edgeScrollStepPx.roundToInt())
                                                                .coerceAtMost(tabScrollState.maxValue)
                                                        )
                                                    }
                                                } else if (dragPillCenterX < visibleStart + edgeThresholdPx && tabScrollState.value > 0) {
                                                    scope.launch {
                                                        tabScrollState.scrollTo(
                                                            (tabScrollState.value - edgeScrollStepPx.roundToInt())
                                                                .coerceAtLeast(0)
                                                        )
                                                    }
                                                }
                                            }
                                        },
                                        onDragEnd = { isDraggingPill = false },
                                        onDragCancel = { isDraggingPill = false }
                                    )
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            // Sliding Liquid Glass Active Pill
                            if (animatedPillWidth > 0f) {
                                val displayX = if (isDraggingPill) pillTargetX else animatedPillX
                                Box(
                                    modifier = Modifier
                                        .offset { IntOffset(displayX.roundToInt(), 0) }
                                        .width(with(density) { animatedPillWidth.toDp() })
                                        .height(34.dp)
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.White.copy(alpha = 0.20f),
                                                    Color.White.copy(alpha = 0.08f)
                                                )
                                            ),
                                            RoundedCornerShape(15.dp)
                                        )
                                        .border(
                                            width = 0.8.dp,
                                            brush = Brush.verticalGradient(
                                                listOf(
                                                    Color.White.copy(alpha = 0.45f),
                                                    Color.White.copy(alpha = 0.14f)
                                                )
                                            ),
                                            shape = RoundedCornerShape(15.dp)
                                        )
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                tabs.forEachIndexed { index, title ->
                                    val selected = selectedTabIndex == index
                                    Box(
                                        modifier = Modifier
                                            .height(34.dp)
                                            .onPlaced { coords ->
                                                tabBounds[index] =
                                                    coords.positionInParent().x to coords.size.width.toFloat()
                                            }
                                            .clip(RoundedCornerShape(15.dp))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedTabIndex = index
                                            }
                                            .padding(horizontal = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = title,
                                            color = if (selected) Color.White else Color.White.copy(alpha = 0.65f),
                                            fontSize = 13.sp,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Nested Rounded Box: Crystal-Clear Settings Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(innerShape)
                            .background(Color.White.copy(alpha = 0.03f), innerShape)
                            .border(width = 0.8.dp, brush = innerBorder, shape = innerShape)
                    ) {
                        when (selectedTabIndex) {
                            0 -> BasicsTabContent(wallpaperConfig, hasImage, onConfigChanged)
                            1 -> TypographyTabContent(wallpaperConfig, hasImage, onConfigChanged)
                            2 -> EffectsTabContent(wallpaperConfig, hasImage, onConfigChanged)
                            3 -> TransformTabContent(wallpaperConfig, hasImage, onConfigChanged)
                            4 -> DateTabContent(wallpaperConfig, hasImage, onConfigChanged)
                            5 -> DateSettingsTabContent(wallpaperConfig, hasImage, onConfigChanged)
                        }
                    }
                }
            }
        }
    }

    if (showNoSubjectDialog) {
        AlertDialog(
            onDismissRequest = { showNoSubjectDialog = false },
            containerColor = AppColors.SecondaryBg,
            title = { Text("No Subject Detected", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "ML Kit could not detect a clear foreground subject in this photo. " +
                        "You can still use it as a standard wallpaper, but the depth effect will not be available. " +
                        "Try selecting an image with a person, animal, or prominent object.",
                    color = AppColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showNoSubjectDialog = false }) {
                    Text("OK", color = AppColors.AccentGold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = AppColors.SecondaryBg,
            title = { Text("Reset Studio", color = Color.White) },
            text = {
                Text(
                    "Are you sure you want to reset and clear the selected image?",
                    color = AppColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        scope.launch {
                            isLoading = true
                            loadingText = "Resetting..."
                            if (existingProject == null) {
                                FileManager.deleteImage(wallpaperData.originalImagePath)
                                FileManager.deleteImage(wallpaperData.foregroundImagePath)
                            }
                            onDataChanged(wallpaperData.clear())
                            onConfigChanged(WallpaperConfig())
                            isLoading = false
                            snackbarHostState.showSnackbar("Workspace reset completed.")
                        }
                    }
                ) {
                    Text("Reset", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = AppColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun BasicsTabContent(
    config: WallpaperConfig,
    isEnabled: Boolean,
    onConfigChanged: (WallpaperConfig) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        DepthSliderRow(
            label = "Font Size",
            valueText = "${(config.fontSize * 100f).roundToInt()}%",
            value = config.fontSize,
            min = 0.1f,
            max = 0.5f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(fontSize = it)) },
            onReset = { onConfigChanged(config.copy(fontSize = 0.24f)) }
        )
        Spacer(modifier = Modifier.height(20.dp))
        DepthSliderRow(
            label = "Horizontal Position",
            valueText = "${(config.horizontalPos * 100f).roundToInt()}%",
            value = config.horizontalPos,
            min = 0f,
            max = 1f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(horizontalPos = it)) },
            onReset = { onConfigChanged(config.copy(horizontalPos = 0.48f)) }
        )
        Spacer(modifier = Modifier.height(20.dp))
        DepthSliderRow(
            label = "Vertical Position",
            valueText = "${(config.verticalPos * 100f).roundToInt()}%",
            value = config.verticalPos,
            min = 0f,
            max = 1f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(verticalPos = it)) },
            onReset = { onConfigChanged(config.copy(verticalPos = 0.24f)) }
        )
        if (!isEnabled) UnlockControlsHint()
    }
}

@Composable
private fun TypographyTabContent(
    config: WallpaperConfig,
    isEnabled: Boolean,
    onConfigChanged: (WallpaperConfig) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val fonts = remember { FontHelper.allFonts }
    val swatches = remember {
        listOf(
            "Pure White" to Color.White,
            "Cream" to Color(0xFFFFFDD0),
            "Warm Amber" to Color(0xFFFFB300),
            "Pastel Mint" to Color(0xFFA8E6CF),
            "Soft Sky Blue" to Color(0xFF95D8EB),
            "Rose Pink" to Color(0xFFFFB7B2),
            "Lavender" to Color(0xFFE8D7FF),
            "Highlight Yellow" to Color(0xFFFFF176)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        StudioSectionHeader(
            title = "Font Family",
            isEnabled = isEnabled,
            onReset = { onConfigChanged(config.copy(fontFamily = "Roboto")) }
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(fonts) { fontName ->
                val isSelected = config.fontFamily == fontName
                val fontFamily = remember(fontName) { FontHelper.getComposeFontFamily(context, fontName) }
                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(70.dp)
                        .alpha(if (isEnabled) 1f else 0.5f)
                        .then(
                            if (isSelected) {
                                Modifier.shadow(
                                    elevation = 8.dp,
                                    shape = RoundedCornerShape(12.dp),
                                    ambientColor = AppColors.AccentGold.copy(alpha = 0.25f),
                                    spotColor = AppColors.AccentGold.copy(alpha = 0.25f)
                                )
                            } else Modifier
                        )
                        .background(
                            if (isSelected) AppColors.DialogBg else AppColors.CardBg,
                            RoundedCornerShape(12.dp)
                        )
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) AppColors.AccentGold else AppColors.BorderDark,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = isEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onConfigChanged(config.copy(fontFamily = fontName))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = fontName,
                        color = if (isSelected) AppColors.AccentGold else Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = fontFamily,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
        StudioSectionHeader(
            title = "Font Color",
            isEnabled = isEnabled,
            onReset = { onConfigChanged(config.copy(fontColor = -1)) }
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(swatches) { (_, color) ->
                val isSelected = config.fontColor == color.toArgb()
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .alpha(if (isEnabled) 1f else 0.5f)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) AppColors.AccentGold else Color.White.copy(alpha = 0.15f),
                            shape = CircleShape
                        )
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(color)
                        .clickable(enabled = isEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onConfigChanged(config.copy(fontColor = color.toArgb()))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.Black.copy(alpha = 0.87f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (!isEnabled) UnlockControlsHint()
    }
}

@Composable
private fun EffectsTabContent(
    config: WallpaperConfig,
    isEnabled: Boolean,
    onConfigChanged: (WallpaperConfig) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        DepthSliderRow(
            label = "Text Opacity",
            valueText = "${(config.textOpacity * 100f).roundToInt()}%",
            value = config.textOpacity,
            min = 0f,
            max = 1f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(textOpacity = it)) },
            onReset = { onConfigChanged(config.copy(textOpacity = 1f)) }
        )
        Spacer(modifier = Modifier.height(16.dp))
        StudioToggleRow(
            label = "Enable Edge Stroke",
            subtitle = "Adds outline to text for better visibility",
            checked = config.edgeStrokeEnabled,
            isEnabled = isEnabled,
            onCheckedChange = { onConfigChanged(config.copy(edgeStrokeEnabled = it)) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        StudioToggleRow(
            label = "Enable Shadow",
            subtitle = "Applies drop shadow behind clock",
            checked = config.shadowEnabled,
            isEnabled = isEnabled,
            onCheckedChange = { onConfigChanged(config.copy(shadowEnabled = it)) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        StudioToggleRow(
            label = "Enable Stroke",
            subtitle = "Different from edge stroke - filled outline effect",
            checked = config.strokeEnabled,
            isEnabled = isEnabled,
            onCheckedChange = { onConfigChanged(config.copy(strokeEnabled = it)) }
        )
        if (!isEnabled) UnlockControlsHint()
    }
}

@Composable
private fun TransformTabContent(
    config: WallpaperConfig,
    isEnabled: Boolean,
    onConfigChanged: (WallpaperConfig) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        DepthSliderRow(
            label = "Rotation",
            valueText = "${config.rotation.roundToInt()}°",
            value = config.rotation,
            min = -180f,
            max = 180f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(rotation = it)) },
            onReset = { onConfigChanged(config.copy(rotation = 0f)) }
        )
        Spacer(modifier = Modifier.height(20.dp))
        DepthSliderRow(
            label = "Stretch",
            valueText = String.format("%.2f", config.stretch),
            value = config.stretch,
            min = 0.5f,
            max = 2.0f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(stretch = it)) },
            onReset = { onConfigChanged(config.copy(stretch = 1f)) }
        )
        Spacer(modifier = Modifier.height(20.dp))
        DepthSliderRow(
            label = "Horizontal Skew",
            valueText = String.format("%.2f", config.horizontalSkew),
            value = config.horizontalSkew,
            min = -1.0f,
            max = 1.0f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(horizontalSkew = it)) },
            onReset = { onConfigChanged(config.copy(horizontalSkew = 0f)) }
        )
        Spacer(modifier = Modifier.height(20.dp))
        DepthSliderRow(
            label = "Vertical Skew",
            valueText = String.format("%.2f", config.verticalSkew),
            value = config.verticalSkew,
            min = -1.0f,
            max = 1.0f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(verticalSkew = it)) },
            onReset = { onConfigChanged(config.copy(verticalSkew = 0f)) }
        )
        Spacer(modifier = Modifier.height(20.dp))
        DepthSliderRow(
            label = "Bottom Skew H",
            valueText = String.format("%.2f", config.bottomSkewH),
            value = config.bottomSkewH,
            min = -1.0f,
            max = 1.0f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(bottomSkewH = it)) },
            onReset = { onConfigChanged(config.copy(bottomSkewH = 0f)) }
        )
        Spacer(modifier = Modifier.height(20.dp))
        DepthSliderRow(
            label = "Left Skew",
            valueText = String.format("%.2f", config.leftSkew),
            value = config.leftSkew,
            min = -1.0f,
            max = 1.0f,
            isEnabled = isEnabled,
            onValueChange = { onConfigChanged(config.copy(leftSkew = it)) },
            onReset = { onConfigChanged(config.copy(leftSkew = 0f)) }
        )
        if (!isEnabled) UnlockControlsHint()
    }
}
