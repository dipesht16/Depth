
package com.yourcompany.depthx

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.yourcompany.depthx.data.model.AppSettings
import com.yourcompany.depthx.data.model.WallpaperConfig
import com.yourcompany.depthx.data.model.WallpaperData
import com.yourcompany.depthx.data.model.WallpaperProject
import com.yourcompany.depthx.data.service.FileManager
import com.yourcompany.depthx.data.service.SegmentationService
import com.yourcompany.depthx.ui.screens.CropScreen
import com.yourcompany.depthx.ui.screens.HomeScreen
import com.yourcompany.depthx.ui.screens.MaskEditorScreen
import com.yourcompany.depthx.ui.screens.PreviewScreen
import com.yourcompany.depthx.ui.screens.SettingsScreen
import com.yourcompany.depthx.ui.screens.StudioScreen
import com.yourcompany.depthx.ui.theme.DepthXTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                } else {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        }
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        setContent {
            val initialTheme = remember { AppSettings.load(this).appTheme }
            var currentTheme by remember { mutableStateOf(initialTheme) }
            DepthXTheme(themeId = currentTheme) {
                DepthXApp(onThemeChanged = { currentTheme = it })
            }
        }
    }
}

private object Routes {
    const val HOME = "home"
    const val STUDIO = "studio"
    const val PREVIEW = "preview"
    const val CROP = "crop"
    const val MASK_EDITOR = "mask_editor"
    const val SETTINGS = "settings"
}

@Composable
private fun DepthXApp(onThemeChanged: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()
    val startDestination = Routes.HOME

    var homeRefreshSignal by remember { mutableIntStateOf(0) }

    // Shared active studio session state
    var editingProject by remember { mutableStateOf<WallpaperProject?>(null) }
    var studioData by remember { mutableStateOf(WallpaperData()) }
    var studioConfig by remember { mutableStateOf(WallpaperConfig()) }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300))
        }
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                refreshSignal = homeRefreshSignal,
                onOpenStudio = { project ->
                    editingProject = project
                    if (project != null) {
                        studioConfig = project.config
                        studioData = WallpaperData(
                            originalImagePath = project.originalImagePath,
                            foregroundImagePath = project.foregroundImagePath
                        )
                    } else {
                        studioConfig = WallpaperConfig()
                        studioData = WallpaperData()
                    }
                    navController.navigate(Routes.STUDIO)
                },
                onOpenRemoteWallpaper = { bgPath, fgPath, presetConfig ->
                    editingProject = null
                    studioConfig = presetConfig
                    studioData = WallpaperData(
                        originalImagePath = bgPath,
                        sourceImagePath = bgPath,
                        foregroundImagePath = fgPath
                    )
                    navController.navigate(Routes.STUDIO)
                },
                onOpenSettings = {
                    navController.navigate(Routes.SETTINGS)
                }
            )
        }

        composable(Routes.STUDIO) {
            StudioScreen(
                existingProject = editingProject,
                wallpaperData = studioData,
                wallpaperConfig = studioConfig,
                onDataChanged = { studioData = it },
                onConfigChanged = { studioConfig = it },
                onOpenPreview = { navController.navigate(Routes.PREVIEW) },
                onOpenCrop = { navController.navigate(Routes.CROP) },
                onOpenMaskEditor = { navController.navigate(Routes.MASK_EDITOR) },
                onBack = {
                    homeRefreshSignal++
                    navController.popBackStack()
                },
                onProjectSaved = {
                    homeRefreshSignal++
                }
            )
        }

        composable(Routes.PREVIEW) {
            PreviewScreen(
                data = studioData,
                config = studioConfig,
                onClose = { navController.popBackStack() }
            )
        }

        composable(Routes.CROP) {
            val cropSourcePath = studioData.sourceImagePath ?: studioData.originalImagePath
            if (cropSourcePath != null) {
                CropScreen(
                    imagePath = cropSourcePath,
                    onApplyCrop = { croppedBitmap ->
                        val newOrigPath = FileManager.saveCroppedBitmap(context, croppedBitmap)
                        croppedBitmap.recycle()
                        val newMaskPath = SegmentationService.segmentSubject(context, newOrigPath)
                        if (editingProject == null) {
                            if (studioData.originalImagePath != cropSourcePath) {
                                FileManager.deleteImage(studioData.originalImagePath)
                            }
                            FileManager.deleteImage(studioData.foregroundImagePath)
                        }
                        studioData = studioData.copy(
                            originalImagePath = newOrigPath,
                            sourceImagePath = cropSourcePath,
                            foregroundImagePath = newMaskPath
                        )
                        navController.popBackStack()
                    },
                    onCancel = { navController.popBackStack() }
                )
            }
        }

        composable(Routes.MASK_EDITOR) {
            val origPath = studioData.originalImagePath
            if (origPath != null) {
                MaskEditorScreen(
                    originalImagePath = origPath,
                    initialMaskPath = studioData.foregroundImagePath,
                    onApply = { refinedBytes ->
                        scope.launch {
                            val newMaskPath = FileManager.saveForegroundBytes(context, refinedBytes, "refined")
                            if (editingProject == null) {
                                FileManager.deleteImage(studioData.foregroundImagePath)
                            }
                            studioData = studioData.copy(foregroundImagePath = newMaskPath)
                            navController.popBackStack()
                        }
                    },
                    onCancel = { navController.popBackStack() }
                )
            }
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onThemeChanged = onThemeChanged
            )
        }
    }
}
