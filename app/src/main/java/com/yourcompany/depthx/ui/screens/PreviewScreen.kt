package com.yourcompany.depthx.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.itshedimisawi.vitro.glassBackdrop
import io.github.itshedimisawi.vitro.rememberGlassBackdrop
import com.yourcompany.depthx.data.model.AppSettings
import com.yourcompany.depthx.data.model.WallpaperConfig
import com.yourcompany.depthx.data.model.WallpaperData
import com.yourcompany.depthx.ui.components.LiquidGlassIconButton
import com.yourcompany.depthx.ui.components.WallpaperPreview
import com.yourcompany.depthx.ui.theme.AppColors

@Composable
fun PreviewScreen(
    data: WallpaperData,
    config: WallpaperConfig,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val useOpticalLens = remember { AppSettings.load(context).liquidGlassLens }
    val backdrop = rememberGlassBackdrop()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.PrimaryBg)
            .safeDrawingPadding()
    ) {
        WallpaperPreview(
            data = data,
            config = config,
            showFrame = false,
            modifier = Modifier
                .fillMaxSize()
                .glassBackdrop(backdrop)
        )

        // Consistent Liquid Glass Close button top-right
        LiquidGlassIconButton(
            icon = Icons.Rounded.Close,
            contentDescription = "Close Preview",
            backdrop = backdrop,
            useOpticalLens = useOpticalLens,
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        )

        // Simulated Home Indicator
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
                .width(134.dp)
                .height(5.dp)
                .background(Color.White.copy(alpha = 0.3f), RoundedCornerShape(2.5.dp))
        )
    }
}
