package com.yourcompany.depthx.ui.screens

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.yourcompany.depthx.BuildConfig
import com.yourcompany.depthx.data.model.AppSettings
import com.yourcompany.depthx.data.model.WallpaperConfig
import com.yourcompany.depthx.data.model.WallpaperData
import com.yourcompany.depthx.data.model.WallpaperProject
import com.yourcompany.depthx.data.repository.GitHubCatalogPublisher
import com.yourcompany.depthx.data.repository.ProjectRepository
import com.yourcompany.depthx.data.repository.RemoteCatalogRepository
import com.yourcompany.depthx.data.repository.RemoteCatalogResponse
import com.yourcompany.depthx.data.repository.RemoteWallpaperItem
import com.yourcompany.depthx.service.DepthWallpaperService
import com.yourcompany.depthx.ui.components.AuroraMeshBackground
import com.yourcompany.depthx.ui.components.FrostedActionButton
import com.yourcompany.depthx.ui.components.LiquidGlassAlertDialog
import com.yourcompany.depthx.ui.components.LiquidGlassIconButton
import com.yourcompany.depthx.ui.components.LiquidGlassLoadingCard
import com.yourcompany.depthx.ui.components.LocalVitroBackdrop
import com.yourcompany.depthx.ui.components.ProjectCard
import com.yourcompany.depthx.ui.components.WallpaperPreview
import com.yourcompany.depthx.ui.components.WallpaperSkeletonCard
import com.yourcompany.depthx.ui.components.bitChordGlass
import com.yourcompany.depthx.ui.components.formatPreviewClock
import com.yourcompany.depthx.ui.components.liquidGlassSurface
import com.yourcompany.depthx.ui.theme.AppColors
import com.yourcompany.depthx.ui.theme.FontHelper
import io.github.itshedimisawi.vitro.glassBackdrop
import io.github.itshedimisawi.vitro.rememberGlassBackdrop
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    refreshSignal: Int,
    onOpenStudio: (WallpaperProject?) -> Unit,
    onOpenRemoteWallpaper: (String, String?, WallpaperConfig) -> Unit = { _, _, _ -> },
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val repo = remember { ProjectRepository(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val backdrop = rememberGlassBackdrop()

    val exploreGridState = rememberLazyGridState()
    val collectionGridState = rememberLazyGridState()
    val favoritesGridState = rememberLazyGridState()
    val savedGridState = rememberLazyGridState()

    var projects by remember { mutableStateOf<List<WallpaperProject>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var homeTab by rememberSaveable { mutableIntStateOf(0) } // 0=Explore, 1=Collection, 2=Favorites, 3=My Wallpapers
    var openedCollection by rememberSaveable { mutableStateOf<String?>(null) }

    val activeGridState: LazyGridState = when (homeTab) {
        0 -> exploreGridState
        1 -> collectionGridState
        2 -> favoritesGridState
        else -> savedGridState
    }
    val isNavCollapsed by remember(homeTab) {
        derivedStateOf {
            activeGridState.firstVisibleItemIndex > 0 || activeGridState.firstVisibleItemScrollOffset > 36
        }
    }

    var catalogResponse by remember { mutableStateOf<RemoteCatalogResponse?>(null) }
    var isLoadingCatalog by remember { mutableStateOf(true) }
    var catalogError by remember { mutableStateOf<String?>(null) }
    var favoriteRemoteIds by remember { mutableStateOf(RemoteCatalogRepository.getFavoriteIds(context)) }
    var downloadingPresetName by remember { mutableStateOf<String?>(null) }
    var previewSheetState by remember { mutableStateOf<Triple<RemoteWallpaperItem, WallpaperData, WallpaperConfig>?>(null) }
    var sortMode by remember { mutableStateOf("recent") } // "recent" | "name"
    var showSortMenu by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<WallpaperProject?>(null) }
    var projectMenuTarget by remember { mutableStateOf<Pair<WallpaperProject, Offset>?>(null) }
    var publishTarget by remember { mutableStateOf<WallpaperProject?>(null) }
    var publishingStatus by remember { mutableStateOf<String?>(null) }
    var useOpticalLens by remember { mutableStateOf(AppSettings.load(context).liquidGlassLens) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                useOpticalLens = AppSettings.load(context).liquidGlassLens
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    suspend fun loadProjects() {
        val list = repo.getAllProjects()
        projects = if (sortMode == "name") {
            list.sortedBy { it.name.lowercase() }
        } else {
            list
        }
        isLoading = false
    }

    suspend fun loadCatalog(forceRefresh: Boolean = false) {
        isLoadingCatalog = true
        catalogError = null
        try {
            catalogResponse = RemoteCatalogRepository.fetchCatalog(context, forceRefresh = forceRefresh)
        } catch (e: Exception) {
            catalogError = e.message ?: "Failed to load catalog"
        }
        isLoadingCatalog = false
    }

    LaunchedEffect(refreshSignal, sortMode) {
        loadProjects()
    }

    LaunchedEffect(Unit) {
        loadCatalog(forceRefresh = false)
    }

    fun openRemoteItem(item: RemoteWallpaperItem) {
        if (downloadingPresetName != null) return
        val baseUrl = catalogResponse?.baseUrl.orEmpty()
        downloadingPresetName = item.title
        scope.launch {
            try {
                val (bgPath, fgPath) = RemoteCatalogRepository.getOrCachePreviewAssets(
                    context = context,
                    baseUrl = baseUrl,
                    item = item
                )
                downloadingPresetName = null
                previewSheetState = Triple(
                    item,
                    WallpaperData(
                        originalImagePath = bgPath,
                        sourceImagePath = bgPath,
                        foregroundImagePath = fgPath
                    ),
                    item.config.toWallpaperConfig()
                )
            } catch (e: Exception) {
                downloadingPresetName = null
                snackbarHostState.showSnackbar("Download failed: ${e.message}")
            }
        }
    }

    CompositionLocalProvider(LocalVitroBackdrop provides backdrop) {
        Scaffold(
            containerColor = AppColors.PrimaryBg,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { _ ->
            Box(modifier = Modifier.fillMaxSize()) {
                // Capture background + grids in glassBackdrop; floating glass bars sit outside it
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .glassBackdrop(backdrop)
                ) {
                    AuroraMeshBackground()

                    val allWallpapers = catalogResponse?.wallpapers.orEmpty()
                    val baseUrl = catalogResponse?.baseUrl.orEmpty()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .displayCutoutPadding()
                            .statusBarsPadding()
                            .padding(top = 64.dp)
                    ) {
                        when (homeTab) {
                            0 -> {
                                // Explore Tab
                                RemoteGridContent(
                                    items = allWallpapers,
                                    gridState = exploreGridState,
                                    isLoading = isLoadingCatalog && allWallpapers.isEmpty(),
                                    error = if (allWallpapers.isEmpty()) catalogError else null,
                                    baseUrl = baseUrl,
                                    favoriteIds = favoriteRemoteIds,
                                    onRetry = { scope.launch { loadCatalog(forceRefresh = true) } },
                                    onToggleFav = { id ->
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        favoriteRemoteIds = RemoteCatalogRepository.toggleFavorite(context, id)
                                    },
                                    onClickItem = ::openRemoteItem
                                )
                            }

                            1 -> {
                                // Collection Tab: group wallpapers of the same category
                                val grouped = remember(allWallpapers) {
                                    allWallpapers.groupBy { it.category }.entries.toList()
                                }
                                val activeCollection = openedCollection
                                if (activeCollection == null) {
                                    when {
                                        isLoadingCatalog && grouped.isEmpty() -> {
                                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                CircularProgressIndicator(color = AppColors.AccentGold)
                                            }
                                        }
                                        grouped.isEmpty() -> {
                                            CenteredEmptyText(
                                                title = "No Collections Yet",
                                                subtitle = "Collections appear automatically from your catalog categories."
                                            )
                                        }
                                        else -> {
                                            LazyVerticalGrid(
                                                state = collectionGridState,
                                                columns = GridCells.Fixed(2),
                                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 110.dp),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                items(grouped, key = { it.key }) { (category, list) ->
                                                    CollectionGroupCard(
                                                        category = category,
                                                        items = list,
                                                        baseUrl = baseUrl,
                                                        onClick = {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            openedCollection = category
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    val collectionItems = remember(allWallpapers, activeCollection) {
                                        allWallpapers.filter { it.category == activeCollection }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .height(34.dp)
                                                .liquidGlassSurface(shape = RoundedCornerShape(50))
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    openedCollection = null
                                                }
                                                .padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                                contentDescription = "All Collections",
                                                tint = AppColors.TextPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = activeCollection,
                                                color = AppColors.TextPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Text(
                                            text = "${collectionItems.size} wallpapers",
                                            color = AppColors.TextMuted,
                                            fontSize = 12.sp
                                        )
                                    }
                                    RemoteGridContent(
                                        items = collectionItems,
                                        gridState = collectionGridState,
                                        isLoading = false,
                                        error = null,
                                        baseUrl = baseUrl,
                                        favoriteIds = favoriteRemoteIds,
                                        onRetry = {},
                                        onToggleFav = { id ->
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            favoriteRemoteIds = RemoteCatalogRepository.toggleFavorite(context, id)
                                        },
                                        onClickItem = ::openRemoteItem
                                    )
                                }
                            }

                            2 -> {
                                // Favorites Tab
                                val favWallpapers = remember(allWallpapers, favoriteRemoteIds) {
                                    allWallpapers.filter { it.id in favoriteRemoteIds }
                                }
                                if (favWallpapers.isEmpty()) {
                                    CenteredEmptyText(
                                        title = "No Favorites Yet",
                                        subtitle = "Tap the heart on any wallpaper in Explore or Collection to save it here."
                                    )
                                } else {
                                    RemoteGridContent(
                                        items = favWallpapers,
                                        gridState = favoritesGridState,
                                        isLoading = false,
                                        error = null,
                                        baseUrl = baseUrl,
                                        favoriteIds = favoriteRemoteIds,
                                        onRetry = {},
                                        onToggleFav = { id ->
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            favoriteRemoteIds = RemoteCatalogRepository.toggleFavorite(context, id)
                                        },
                                        onClickItem = ::openRemoteItem
                                    )
                                }
                            }

                            else -> {
                                // My Wallpapers Tab
                                when {
                                    isLoading -> {
                                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            CircularProgressIndicator(color = AppColors.AccentGold)
                                        }
                                    }
                                    projects.isEmpty() -> {
                                        EmptyProjectsState()
                                    }
                                    else -> {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "My Wallpapers (${projects.size})",
                                                color = AppColors.TextSecondary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Box {
                                                IconButton(onClick = { showSortMenu = true }) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                                                        contentDescription = "Sort",
                                                        tint = AppColors.TextSecondary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                DropdownMenu(
                                                    expanded = showSortMenu,
                                                    onDismissRequest = { showSortMenu = false },
                                                    containerColor = AppColors.DialogBg
                                                ) {
                                                    DropdownMenuItem(
                                                        text = { Text("Recent", color = AppColors.TextPrimary) },
                                                        onClick = {
                                                            sortMode = "recent"
                                                            showSortMenu = false
                                                        }
                                                    )
                                                    DropdownMenuItem(
                                                        text = { Text("Name", color = AppColors.TextPrimary) },
                                                        onClick = {
                                                            sortMode = "name"
                                                            showSortMenu = false
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        LazyVerticalGrid(
                                            state = savedGridState,
                                            columns = GridCells.Fixed(2),
                                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 172.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            itemsIndexed(projects, key = { _, item -> item.id }) { index, project ->
                                                ProjectCard(
                                                    project = project,
                                                    index = index,
                                                    onTap = { onOpenStudio(project) },
                                                    onOpenMenu = { anchor ->
                                                        projectMenuTarget = project to anchor
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Consistent Liquid Glass Top Header
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .displayCutoutPadding()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = null,
                            tint = AppColors.AccentGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Depth Wallpaper",
                            color = AppColors.TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp
                        )
                    }
                    LiquidGlassIconButton(
                        icon = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        backdrop = backdrop,
                        useOpticalLens = useOpticalLens,
                        onClick = onOpenSettings
                    )
                }

                // Floating Create Wallpaper CTA above the Nav Bar on My Wallpapers screen
                AnimatedVisibility(
                    visible = homeTab == 3,
                    enter = fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.92f, animationSpec = tween(260, easing = FastOutSlowInEasing)),
                    exit = fadeOut(tween(180, easing = FastOutSlowInEasing)) +
                        scaleOut(targetScale = 0.92f, animationSpec = tween(180, easing = FastOutSlowInEasing)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 88.dp)
                ) {
                    FrostedActionButton(
                        text = "Create Wallpaper",
                        icon = Icons.Rounded.Add,
                        backdrop = backdrop,
                        useOpticalLens = true,
                        shape = CircleShape,
                        onClick = { onOpenStudio(null) }
                    )
                }

                // Floating 4-Tab Vitro Liquid Glass Bottom Navigation Bar
                val navItems = remember {
                    listOf(
                        Triple(0, Icons.Rounded.GridView, "Explore"),
                        Triple(1, Icons.Rounded.CollectionsBookmark, "Collection"),
                        Triple(2, Icons.Rounded.Favorite, "Favorites"),
                        Triple(3, Icons.Rounded.PhotoLibrary, "My Wallpapers")
                    )
                }

                AnimatedContent(
                    targetState = isNavCollapsed,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    label = "LiquidGlassNavBar"
                ) { collapsed ->
                    val navDensity = LocalDensity.current
                    val tabBounds = remember(collapsed) { mutableStateMapOf<Int, Pair<Float, Float>>() }
                    var isDraggingPill by remember(collapsed) { mutableStateOf(false) }
                    var dragPillCenterX by remember(collapsed) { mutableFloatStateOf(0f) }
                    var hasMeasuredBounds by remember(collapsed) { mutableStateOf(false) }
                    var previousTab by remember(collapsed) { mutableIntStateOf(homeTab) }

                    val activeBounds = tabBounds[homeTab] ?: (0f to 0f)
                    LaunchedEffect(activeBounds) {
                        if (!hasMeasuredBounds && activeBounds.second > 0f) {
                            hasMeasuredBounds = true
                        }
                    }

                    val pillTargetX = if (isDraggingPill && activeBounds.second > 0f) {
                        val minX = tabBounds.values.minOfOrNull { it.first } ?: 0f
                        val maxX = tabBounds.values.maxOfOrNull { it.first + it.second } ?: activeBounds.second
                        (dragPillCenterX - activeBounds.second / 2f).coerceIn(
                            minX,
                            (maxX - activeBounds.second).coerceAtLeast(minX)
                        )
                    } else {
                        activeBounds.first
                    }
                    val animatedPillX by animateFloatAsState(
                        targetValue = pillTargetX,
                        animationSpec = if (!hasMeasuredBounds) {
                            androidx.compose.animation.core.snap()
                        } else {
                            spring(
                                dampingRatio = 0.76f,
                                stiffness = 190f
                            )
                        },
                        label = "navPillX"
                    )
                    val animatedPillWidth by animateFloatAsState(
                        targetValue = activeBounds.second,
                        animationSpec = if (!hasMeasuredBounds) {
                            androidx.compose.animation.core.snap()
                        } else {
                            spring(
                                dampingRatio = 0.76f,
                                stiffness = 190f
                            )
                        },
                        label = "navPillWidth"
                    )
                    var pillJump by remember(collapsed) { mutableStateOf(false) }
                    LaunchedEffect(homeTab) {
                        if (homeTab != previousTab) {
                            previousTab = homeTab
                            if (!isDraggingPill) {
                                pillJump = true
                            }
                        }
                    }
                    val pillScale by animateFloatAsState(
                        targetValue = when {
                            isDraggingPill -> 1.05f
                            pillJump -> 1.08f
                            else -> 1f
                        },
                        animationSpec = spring(
                            dampingRatio = 0.70f,
                            stiffness = 180f
                        ),
                        finishedListener = { pillJump = false },
                        label = "navPillScale"
                    )
                    val pillHopY by animateFloatAsState(
                        targetValue = if (pillJump && !isDraggingPill) with(navDensity) { -2.dp.toPx() } else 0f,
                        animationSpec = spring(
                            dampingRatio = 0.70f,
                            stiffness = 180f
                        ),
                        label = "navPillHopY"
                    )

                    if (!collapsed) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .bitChordGlass(
                                    backdrop = backdrop,
                                    shape = RoundedCornerShape(50),
                                    useOpticalLens = true,
                                    surfaceAlpha = 0.16f
                                )
                                .clip(RoundedCornerShape(50))
                                .pointerInput(navItems.size) {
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
                                            if (nearest != null && nearest != homeTab) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                if (nearest != 1) openedCollection = null
                                                homeTab = nearest
                                            }
                                        },
                                        onDragEnd = { isDraggingPill = false },
                                        onDragCancel = { isDraggingPill = false }
                                    )
                                }
                                .padding(5.dp)
                        ) {
                            if (animatedPillWidth > 0f) {
                                val displayX = if (isDraggingPill) pillTargetX else animatedPillX
                                Box(
                                    modifier = Modifier
                                        .offset { IntOffset(displayX.roundToInt(), pillHopY.roundToInt()) }
                                        .width(with(navDensity) { animatedPillWidth.toDp() })
                                        .fillMaxHeight()
                                        .scale(pillScale)
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.White.copy(alpha = 0.24f),
                                                    Color.White.copy(alpha = 0.09f)
                                                )
                                            ),
                                            RoundedCornerShape(50)
                                        )
                                        .border(
                                            width = 1.dp,
                                            brush = Brush.verticalGradient(
                                                listOf(
                                                    Color.White.copy(alpha = 0.55f),
                                                    Color.White.copy(alpha = 0.15f)
                                                )
                                            ),
                                            shape = RoundedCornerShape(50)
                                        )
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                navItems.forEach { (idx, icon, label) ->
                                    val selected = homeTab == idx
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .onPlaced { coords ->
                                                tabBounds[idx] = coords.positionInParent().x to coords.size.width.toFloat()
                                            }
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                if (idx != 1) openedCollection = null
                                                homeTab = idx
                                            },
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = label,
                                            tint = if (selected) AppColors.TextPrimary else AppColors.TextSecondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = label,
                                            color = if (selected) AppColors.TextPrimary else AppColors.TextSecondary,
                                            fontSize = 10.sp,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Compact Scrolled Nav Bar + Instant Scroll-To-Top Up Arrow on the side
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(54.dp)
                                    .bitChordGlass(
                                        backdrop = backdrop,
                                        shape = RoundedCornerShape(50),
                                        useOpticalLens = true,
                                        surfaceAlpha = 0.16f
                                    )
                                    .clip(RoundedCornerShape(50))
                                    .pointerInput(navItems.size) {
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
                                                if (nearest != null && nearest != homeTab) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    if (nearest != 1) openedCollection = null
                                                    homeTab = nearest
                                                }
                                            },
                                            onDragEnd = { isDraggingPill = false },
                                            onDragCancel = { isDraggingPill = false }
                                        )
                                    }
                                    .padding(5.dp)
                            ) {
                                if (animatedPillWidth > 0f) {
                                    val displayX = if (isDraggingPill) pillTargetX else animatedPillX
                                    Box(
                                        modifier = Modifier
                                            .offset { IntOffset(displayX.roundToInt(), pillHopY.roundToInt()) }
                                            .width(with(navDensity) { animatedPillWidth.toDp() })
                                            .fillMaxHeight()
                                            .scale(pillScale)
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color.White.copy(alpha = 0.24f),
                                                        Color.White.copy(alpha = 0.09f)
                                                    )
                                                ),
                                                CircleShape
                                            )
                                            .border(
                                                width = 1.dp,
                                                brush = Brush.verticalGradient(
                                                    listOf(
                                                        Color.White.copy(alpha = 0.55f),
                                                        Color.White.copy(alpha = 0.15f)
                                                    )
                                                ),
                                                shape = CircleShape
                                            )
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    navItems.forEach { (idx, icon, label) ->
                                        val selected = homeTab == idx
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .onPlaced { coords ->
                                                    tabBounds[idx] = coords.positionInParent().x to coords.size.width.toFloat()
                                                }
                                                .clip(CircleShape)
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    if (idx != 1) openedCollection = null
                                                    homeTab = idx
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = label,
                                                tint = if (selected) AppColors.TextPrimary else AppColors.TextSecondary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Instant Scroll-To-Top Up Arrow
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(54.dp)
                                    .bitChordGlass(
                                        backdrop = backdrop,
                                        shape = CircleShape,
                                        useOpticalLens = true,
                                        surfaceAlpha = 0.16f
                                    )
                                    .clip(CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        scope.launch { activeGridState.scrollToItem(0) }
                                    }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowUp,
                                    contentDescription = "Scroll to top",
                                    tint = AppColors.TextPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }

                val activeLoadingMessage = publishingStatus ?: downloadingPresetName?.let { "Loading $it..." }
                if (activeLoadingMessage != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        LiquidGlassLoadingCard(
                            message = activeLoadingMessage,
                            backdrop = backdrop,
                            useOpticalLens = useOpticalLens
                        )
                    }
                }

                var lastMenuTarget by remember { mutableStateOf<Pair<WallpaperProject, Offset>?>(null) }
                if (projectMenuTarget != null) {
                    lastMenuTarget = projectMenuTarget
                }
                AnimatedVisibility(
                    visible = projectMenuTarget != null,
                    enter = fadeIn(tween(260, easing = FastOutSlowInEasing)),
                    exit = fadeOut(tween(200, easing = FastOutSlowInEasing))
                ) {
                    val activeTarget = lastMenuTarget
                    if (activeTarget != null) {
                        val (project, anchor) = activeTarget
                        BackHandler(enabled = projectMenuTarget != null) { projectMenuTarget = null }
                        val menuDensity = LocalDensity.current
                        val menuShape = RoundedCornerShape(20.dp)
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.28f))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { projectMenuTarget = null }
                        ) {
                            val menuWidthPx = with(menuDensity) { 210.dp.toPx() }
                            val menuHeightPx = with(menuDensity) { 210.dp.toPx() }
                            val marginPx = with(menuDensity) { 12.dp.toPx() }
                            val gapPx = with(menuDensity) { 6.dp.toPx() }
                            val maxW = constraints.maxWidth.toFloat()
                            val maxH = constraints.maxHeight.toFloat()
                            val posX = (anchor.x - menuWidthPx).coerceIn(
                                marginPx,
                                (maxW - menuWidthPx - marginPx).coerceAtLeast(marginPx)
                            )
                            val posY = (anchor.y + gapPx).coerceIn(
                                marginPx,
                                (maxH - menuHeightPx - marginPx).coerceAtLeast(marginPx)
                            )

                            Box(
                                modifier = Modifier
                                    .offset { IntOffset(posX.roundToInt(), posY.roundToInt()) }
                                    .width(210.dp)
                                    .animateEnterExit(
                                        enter = fadeIn(tween(280, easing = FastOutSlowInEasing)) +
                                            expandVertically(
                                                animationSpec = tween(340, easing = FastOutSlowInEasing),
                                                expandFrom = Alignment.Top
                                            ) +
                                            scaleIn(
                                                initialScale = 0.92f,
                                                transformOrigin = TransformOrigin(0.9f, 0f),
                                                animationSpec = tween(320, easing = FastOutSlowInEasing)
                                            ),
                                        exit = fadeOut(tween(200, easing = FastOutSlowInEasing)) +
                                            shrinkVertically(
                                                animationSpec = tween(220, easing = FastOutSlowInEasing),
                                                shrinkTowards = Alignment.Top
                                            ) +
                                            scaleOut(
                                                targetScale = 0.94f,
                                                transformOrigin = TransformOrigin(0.9f, 0f),
                                                animationSpec = tween(200, easing = FastOutSlowInEasing)
                                            )
                                    )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(
                                            elevation = 18.dp,
                                            shape = menuShape,
                                            ambientColor = Color.Black.copy(alpha = 0.45f),
                                            spotColor = Color.Black.copy(alpha = 0.45f)
                                        )
                                        .bitChordGlass(
                                            backdrop = backdrop,
                                            shape = menuShape,
                                            useOpticalLens = false,
                                            surfaceAlpha = 0.72f
                                        )
                                        .background(
                                            color = Color(0xFF0D0E14).copy(alpha = 0.46f),
                                            shape = menuShape
                                        )
                                        .border(
                                            width = 1.2.dp,
                                            brush = Brush.linearGradient(
                                                colors = listOf(
                                                    Color.White.copy(alpha = 0.78f),
                                                    Color.White.copy(alpha = 0.18f),
                                                    Color.White.copy(alpha = 0.14f),
                                                    Color.White.copy(alpha = 0.55f)
                                                )
                                            ),
                                            shape = menuShape
                                        )
                                        .clip(menuShape)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {}
                                        .padding(vertical = 6.dp)
                                ) {
                            ProjectDropdownItem(
                                label = "Edit",
                                icon = Icons.Rounded.Edit
                            ) {
                                projectMenuTarget = null
                                onOpenStudio(project)
                            }
                            ProjectDropdownItem(
                                label = "Set as Wallpaper",
                                icon = Icons.Rounded.Wallpaper
                            ) {
                                projectMenuTarget = null
                                scope.launch {
                                    repo.setActive(project.id)
                                    project.config.saveToSharedPreferences(
                                        context = context,
                                        backgroundImagePath = project.originalImagePath,
                                        foregroundImagePath = project.foregroundImagePath
                                    )
                                    loadProjects()
                                    snackbarHostState.showSnackbar("\"${project.name}\" marked as active wallpaper")
                                }
                            }
                            ProjectDropdownItem(
                                label = "Duplicate",
                                icon = Icons.Rounded.ContentCopy
                            ) {
                                projectMenuTarget = null
                                scope.launch {
                                    isLoading = true
                                    repo.duplicateProject(project)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    loadProjects()
                                    snackbarHostState.showSnackbar("Project duplicated")
                                }
                            }
                            if (BuildConfig.DEBUG && GitHubCatalogPublisher.isAllowed(context)) {
                                ProjectDropdownItem(
                                    label = "Publish to Catalog",
                                    icon = Icons.Rounded.CloudUpload
                                ) {
                                    projectMenuTarget = null
                                    publishTarget = project
                                }
                            }
                            HorizontalDivider(
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                            )
                            ProjectDropdownItem(
                                label = "Delete",
                                icon = Icons.Rounded.DeleteOutline,
                                isDestructive = true
                            ) {
                                projectMenuTarget = null
                                deleteTarget = project
                            }
                        }
                            }
                        }
                    }
                }
            }
        }
    }

    previewSheetState?.let { (item, wpData, wpConfig) ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val isFavSheet = favoriteRemoteIds.contains(item.id)
        var sheetFavPop by remember(item.id) { mutableStateOf(false) }
        val sheetFavScale by animateFloatAsState(
            targetValue = if (sheetFavPop) 1.22f else 1f,
            animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f),
            finishedListener = { sheetFavPop = false },
            label = "sheetFavScale"
        )

        ModalBottomSheet(
            onDismissRequest = { previewSheetState = null },
            sheetState = sheetState,
            containerColor = Color(0xFF0E0E12),
            scrimColor = Color.Black.copy(alpha = 0.68f),
            dragHandle = null,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            CompositionLocalProvider(LocalVitroBackdrop provides null) {
                Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.title,
                        color = AppColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .liquidGlassSurface(shape = CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                previewSheetState = null
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = AppColors.TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                WallpaperPreview(
                    data = wpData,
                    config = wpConfig,
                    showFrame = true,
                    modifier = Modifier.height(350.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassHeartButton(
                        isFavorite = isFavSheet,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            favoriteRemoteIds = RemoteCatalogRepository.toggleFavorite(context, item.id)
                        },
                        size = 52.dp,
                        iconSize = 22.dp
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .liquidGlassSurface(
                                shape = RoundedCornerShape(50),
                                isSelected = false
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.60f),
                                        Color.White.copy(alpha = 0.16f),
                                        Color.White.copy(alpha = 0.45f)
                                    )
                                ),
                                shape = RoundedCornerShape(50)
                            )
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                wpConfig.saveToSharedPreferences(
                                    context,
                                    wpData.originalImagePath,
                                    wpData.foregroundImagePath
                                )
                                previewSheetState = null
                                val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                                    putExtra(
                                        WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                                        ComponentName(context, DepthWallpaperService::class.java)
                                    )
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                    try {
                                        context.startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER))
                                    } catch (e: Exception) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Unable to open wallpaper picker: ${e.message}")
                                        }
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Apply Wallpaper",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            }
        }
    }

    deleteTarget?.let { target ->
        LiquidGlassAlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete Project", color = AppColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Delete \"${target.name}\"?\nThis cannot be undone.",
                    color = AppColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteTarget = null
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        scope.launch {
                            repo.deleteProject(target.id)
                            loadProjects()
                            snackbarHostState.showSnackbar("Project deleted")
                        }
                    }
                ) {
                    Text("Delete", color = Color(0xFFFF5252))
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Cancel", color = AppColors.TextSecondary)
                }
            }
        )
    }

    if (BuildConfig.DEBUG && GitHubCatalogPublisher.isAllowed(context)) {
        publishTarget?.let { target ->
            var titleInput by remember(target.id) { mutableStateOf(target.name) }
            var categoryInput by remember(target.id) { mutableStateOf("Featured") }
            var tokenInput by remember(target.id) {
                mutableStateOf(GitHubCatalogPublisher.getSavedToken(context))
            }
            val quickCategories = listOf("Featured", "Nature", "Minimal", "Abstract", "AMOLED")

            LiquidGlassAlertDialog(
                onDismissRequest = { publishTarget = null },
                title = {
                    Text(
                        "Publish to GitHub Catalog",
                        color = AppColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Debug-only: uploads assets & updates Depth-Catalog/wallpapers.json.",
                            color = AppColors.TextMuted,
                            fontSize = 12.sp
                        )
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
                            label = { Text("Title") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = AppColors.TextPrimary,
                                unfocusedTextColor = AppColors.TextPrimary,
                                focusedBorderColor = AppColors.AccentGold,
                                unfocusedBorderColor = AppColors.BorderDark
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = categoryInput,
                            onValueChange = { categoryInput = it },
                            label = { Text("Category") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = AppColors.TextPrimary,
                                unfocusedTextColor = AppColors.TextPrimary,
                                focusedBorderColor = AppColors.AccentGold,
                                unfocusedBorderColor = AppColors.BorderDark
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(quickCategories) { cat ->
                                val selected = categoryInput.equals(cat, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (selected) AppColors.AccentGold.copy(alpha = 0.24f)
                                            else Color.White.copy(alpha = 0.08f)
                                        )
                                        .clickable { categoryInput = cat }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = cat,
                                        color = if (selected) AppColors.AccentGold else AppColors.TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = tokenInput,
                            onValueChange = { tokenInput = it },
                            label = { Text("GitHub PAT (repo scope)") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = AppColors.TextPrimary,
                                unfocusedTextColor = AppColors.TextPrimary,
                                focusedBorderColor = AppColors.AccentGold,
                                unfocusedBorderColor = AppColors.BorderDark
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = tokenInput.isNotBlank() && titleInput.isNotBlank(),
                        onClick = {
                            val token = tokenInput.trim()
                            val title = titleInput.trim()
                            val category = categoryInput.trim().ifBlank { "Featured" }
                            GitHubCatalogPublisher.saveToken(context, token)
                            publishTarget = null
                            scope.launch {
                                try {
                                    publishingStatus = "Preparing upload..."
                                    GitHubCatalogPublisher.publishProject(
                                        context = context,
                                        token = token,
                                        project = target,
                                        title = title,
                                        category = category,
                                        onStatus = { status -> publishingStatus = status }
                                    )
                                    publishingStatus = null
                                    snackbarHostState.showSnackbar("Published \"$title\" to Depth-Catalog!")
                                    loadCatalog(forceRefresh = true)
                                } catch (e: Exception) {
                                    publishingStatus = null
                                    snackbarHostState.showSnackbar("Publish failed: ${e.message}")
                                }
                            }
                        }
                    ) {
                        Text("Publish", color = AppColors.AccentGold, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { publishTarget = null }) {
                        Text("Cancel", color = AppColors.TextSecondary)
                    }
                }
            )
        }
    }
}

@Composable
private fun RemoteGridContent(
    items: List<RemoteWallpaperItem>,
    gridState: LazyGridState,
    isLoading: Boolean,
    error: String?,
    baseUrl: String,
    favoriteIds: Set<String>,
    onRetry: () -> Unit,
    onToggleFav: (String) -> Unit,
    onClickItem: (RemoteWallpaperItem) -> Unit
) {
    when {
        isLoading -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize(),
                userScrollEnabled = false
            ) {
                items(6) {
                    WallpaperSkeletonCard(shape = RoundedCornerShape(18.dp))
                }
            }
        }
        error != null -> {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = error,
                    color = AppColors.TextSecondary,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .liquidGlassSurface(shape = RoundedCornerShape(50), isSelected = true)
                        .clickable(onClick = onRetry)
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text("Retry", color = AppColors.AccentGold, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        else -> {
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 110.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items, key = { it.id }) { item ->
                    RemoteWallpaperCard(
                        item = item,
                        baseUrl = baseUrl,
                        isFavorite = item.id in favoriteIds,
                        onToggleFavorite = { onToggleFav(item.id) },
                        onClick = { onClickItem(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CollectionGroupCard(
    category: String,
    items: List<RemoteWallpaperItem>,
    baseUrl: String,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val coverUrl = remember(items, baseUrl) {
        items.firstOrNull()?.let { it.resolveUrl(baseUrl, it.thumb) }
    }
    val shape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = shape)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(9f / 14f)
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
        ) {
            if (coverUrl != null) {
                AsyncImage(
                    model = ImageRequest.Builder(context).data(coverUrl).crossfade(true).build(),
                    contentDescription = category,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "${items.size} items",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = category,
                color = AppColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Tap to explore collection",
                color = AppColors.TextMuted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun EmptyProjectsState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp)
            .padding(bottom = 120.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = CircleShape,
                    ambientColor = AppColors.AccentGold.copy(alpha = 0.2f),
                    spotColor = AppColors.AccentGold.copy(alpha = 0.2f)
                )
                .background(AppColors.SecondaryBg, CircleShape)
                .border(2.dp, AppColors.AccentGold.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Wallpaper,
                contentDescription = null,
                tint = AppColors.AccentGold,
                modifier = Modifier.size(40.dp)
            )
        }
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "No Wallpapers Yet",
            color = AppColors.TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Tap Create Wallpaper below to build your first depth composition.",
            color = AppColors.TextSecondary,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CenteredEmptyText(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 36.dp)
            .padding(bottom = 90.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = AppColors.TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            color = AppColors.TextSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LiquidGlassHeartButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 34.dp,
    iconSize: androidx.compose.ui.unit.Dp = 17.dp
) {
    var pop by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pop) 1.25f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 520f),
        finishedListener = { pop = false },
        label = "heartPopScale"
    )

    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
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
                pop = true
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun RemoteWallpaperCard(
    item: RemoteWallpaperItem,
    baseUrl: String,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val thumbUrl = remember(item.thumb, baseUrl) { item.resolveUrl(baseUrl, item.thumb) }
    val shape = RoundedCornerShape(18.dp)
    val wpConfig = remember(item.config) { item.config.toWallpaperConfig() }
    var previewData by remember(item.id, baseUrl) { mutableStateOf<WallpaperData?>(null) }

    LaunchedEffect(item.id, baseUrl) {
        val (bgPath, fgPath) = try {
            RemoteCatalogRepository.getOrCachePreviewAssets(context, baseUrl, item)
        } catch (_: Exception) {
            return@LaunchedEffect
        }
        previewData = WallpaperData(
            originalImagePath = bgPath,
            sourceImagePath = bgPath,
            foregroundImagePath = fgPath
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(9f / 16f)
            .liquidGlassSurface(shape = shape)
            .clip(shape)
            .clickable(onClick = onClick)
    ) {
        val loaded = previewData
        if (loaded != null) {
            WallpaperPreview(
                data = loaded,
                config = wpConfig,
                showFrame = false,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            WallpaperSkeletonCard(
                modifier = Modifier.fillMaxSize(),
                shape = shape
            )
        }

        LiquidGlassHeartButton(
            isFavorite = isFavorite,
            onClick = onToggleFavorite,
            size = 34.dp,
            iconSize = 17.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
        )
    }
}

@Composable
private fun ProjectDropdownItem(
    label: String,
    icon: ImageVector,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val color = if (isDestructive) Color(0xFFFF5C5C) else Color.White
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 11.dp)
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
    }
}
