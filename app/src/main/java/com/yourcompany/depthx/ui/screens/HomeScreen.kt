package com.yourcompany.depthx.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourcompany.depthx.data.model.AppSettings
import com.yourcompany.depthx.data.model.WallpaperProject
import com.yourcompany.depthx.data.repository.ProjectRepository
import androidx.compose.runtime.CompositionLocalProvider
import com.yourcompany.depthx.ui.components.AuroraMeshBackground
import com.yourcompany.depthx.ui.components.LocalVitroBackdrop
import io.github.itshedimisawi.vitro.GlassBackdrop
import io.github.itshedimisawi.vitro.LocalGlassDarkTheme
import io.github.itshedimisawi.vitro.glassBackdrop
import io.github.itshedimisawi.vitro.rememberGlassBackdrop
import com.yourcompany.depthx.ui.components.LiquidGlassAlertDialog
import com.yourcompany.depthx.ui.components.FrostedActionButton
import com.yourcompany.depthx.ui.components.LiquidGlassIconButton
import com.yourcompany.depthx.ui.components.ProjectCard
import com.yourcompany.depthx.ui.theme.AppColors
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    refreshSignal: Int,
    onOpenStudio: (WallpaperProject?) -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val repo = remember { ProjectRepository(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val backdrop = rememberGlassBackdrop()
    val gridState = rememberLazyGridState()

    var projects by remember { mutableStateOf<List<WallpaperProject>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var sortMode by remember { mutableStateOf("recent") } // "recent" | "name"
    var showSortMenu by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<WallpaperProject?>(null) }
    var isFabTucked by remember { mutableStateOf(false) }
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

    LaunchedEffect(gridState) {
        var prevIndex = 0
        var prevOffset = 0
        snapshotFlow { gridState.firstVisibleItemIndex to gridState.firstVisibleItemScrollOffset }
            .distinctUntilChanged()
            .collect { (index, offset) ->
                if (index == 0 && offset == 0) {
                    isFabTucked = false
                } else {
                    val scrollingDown = index > prevIndex || (index == prevIndex && offset > prevOffset + 6)
                    val scrollingUp = index < prevIndex || (index == prevIndex && offset < prevOffset - 6)
                    if (scrollingDown) {
                        isFabTucked = true
                    } else if (scrollingUp) {
                        isFabTucked = false
                    }
                }
                prevIndex = index
                prevOffset = offset
            }
    }

    val fabTranslationY by animateFloatAsState(
        targetValue = if (isFabTucked) with(density) { 88.dp.toPx() } else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "fabTranslationY"
    )
    val fabScale by animateFloatAsState(
        targetValue = if (isFabTucked) 0.85f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "fabScale"
    )

    suspend fun loadProjects() {
        val list = repo.getAllProjects()
        projects = if (sortMode == "name") {
            list.sortedBy { it.name.lowercase() }
        } else {
            list
        }
        isLoading = false
    }

    LaunchedEffect(refreshSignal, sortMode) {
        loadProjects()
    }

    CompositionLocalProvider(
        LocalVitroBackdrop provides backdrop
    ) {
        Scaffold(
            containerColor = AppColors.PrimaryBg,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { _ ->
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Capture ONLY background + grid in layerBackdrop; foreground drawBackdrop buttons must be siblings outside it
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .glassBackdrop(backdrop)
            ) {
                AuroraMeshBackground()

                if (!isLoading && projects.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(top = 64.dp)
                    ) {
                        // Sort Row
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

                        // Project Grid
                        LazyVerticalGrid(
                            state = gridState,
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(projects, key = { _, item -> item.id }) { index, project ->
                                ProjectCard(
                                    project = project,
                                    index = index,
                                    onTap = { onOpenStudio(project) },
                                    onEdit = { onOpenStudio(project) },
                                    onSetWallpaper = {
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
                                    },
                                    onDuplicate = {
                                        scope.launch {
                                            isLoading = true
                                            repo.duplicateProject(project)
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            loadProjects()
                                            snackbarHostState.showSnackbar("Project duplicated")
                                        }
                                    },
                                    onDelete = { deleteTarget = project }
                                )
                            }
                        }
                    }
                }
            }

            // Consistent Liquid Glass Top Header across all screens
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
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

            when {
                isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AppColors.AccentGold)
                    }
                }
                projects.isEmpty() -> {
                    EmptyProjectsState(
                        backdrop = backdrop,
                        useOpticalLens = useOpticalLens,
                        onCreateClick = { onOpenStudio(null) }
                    )
                }
                else -> {
                    // Floating Liquid Glass + Button with scroll-driven tuck/scale
                    FrostedActionButton(
                        icon = Icons.Rounded.Add,
                        backdrop = backdrop,
                        useOpticalLens = useOpticalLens,
                        onClick = { onOpenStudio(null) },
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 16.dp, bottom = 16.dp)
                            .graphicsLayer {
                                translationY = fabTranslationY
                                scaleX = fabScale
                                scaleY = fabScale
                            }
                    )
                }
            }
        }
    }
    }

    deleteTarget?.let { target ->
        LiquidGlassAlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete Project", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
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
}

@Composable
private fun EmptyProjectsState(
    backdrop: GlassBackdrop,
    useOpticalLens: Boolean,
    onCreateClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .shadow(
                    elevation = 24.dp,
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
                modifier = Modifier.size(44.dp)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "No Wallpapers Yet",
            color = AppColors.TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Create your first depth wallpaper\nto get started.",
            color = AppColors.TextSecondary,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        FrostedActionButton(
            text = "Create Wallpaper",
            icon = Icons.Rounded.Add,
            backdrop = backdrop,
            useOpticalLens = useOpticalLens,
            shape = RoundedCornerShape(30.dp),
            onClick = onCreateClick
        )
    }
}
