package com.yourcompany.depthx.data.model

data class WallpaperData(
    val originalImagePath: String? = null,
    val sourceImagePath: String? = null,
    val backgroundImagePath: String? = null,
    val foregroundImagePath: String? = null
) {
    fun clear(): WallpaperData = WallpaperData()
}
