package com.yourcompany.depthx.data.repository

import android.content.Context
import com.yourcompany.depthx.data.model.WallpaperConfig
import com.yourcompany.depthx.data.service.FileManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class RemoteCatalogResponse(
    val version: Int = 1,
    val baseUrl: String = "",
    val wallpapers: List<RemoteWallpaperItem> = emptyList()
)

@Serializable
data class RemoteWallpaperItem(
    val id: String,
    val title: String,
    val category: String = "Featured",
    val thumb: String,
    val bg: String,
    val fg: String? = null,
    val config: RemoteWallpaperConfig = RemoteWallpaperConfig()
) {
    fun resolveUrl(baseUrl: String, path: String): String {
        return if (path.startsWith("http://") || path.startsWith("https://")) {
            path
        } else {
            val cleanBase = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
            cleanBase + path.trimStart('/')
        }
    }
}

@Serializable
data class RemoteWallpaperConfig(
    val fontSize: Float = 0.24f,
    val horizontalPos: Float = 0.48f,
    val verticalPos: Float = 0.24f,
    val clockFormat: String = "HH:MM",
    val is24HourFormat: Boolean = false,
    val fontColor: Int = -1,
    val fontFamily: String = "Roboto",
    val letterSpacing: Float = 0.0f,
    val textOpacity: Float = 1.0f,
    val shadowEnabled: Boolean = true,
    val strokeEnabled: Boolean = false,
    val edgeStrokeEnabled: Boolean = false,
    val atmosphericDepthEnabled: Boolean = false,
    val liquidGlassClockEnabled: Boolean = false,
    val showDate: Boolean = false,
    val dateFontSize: Float = 0.034f,
    val dateHorizontalPos: Float = 0.50f,
    val dateVerticalPos: Float = 0.205f,
    val dateColor: Int = -1,
    val dateFormat: String = "EEE, MMM dd",
    val dateAllCaps: Boolean = true,
    val dateBold: Boolean = false,
    val dateLiquidGlassEnabled: Boolean = true
) {
    fun toWallpaperConfig(): WallpaperConfig = WallpaperConfig(
        fontSize = fontSize,
        horizontalPos = horizontalPos,
        verticalPos = verticalPos,
        clockFormat = clockFormat,
        is24HourFormat = is24HourFormat,
        fontColor = fontColor,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textOpacity = textOpacity,
        shadowEnabled = shadowEnabled,
        strokeEnabled = strokeEnabled,
        edgeStrokeEnabled = edgeStrokeEnabled,
        atmosphericDepthEnabled = atmosphericDepthEnabled,
        liquidGlassClockEnabled = liquidGlassClockEnabled,
        showDate = showDate,
        dateFontSize = dateFontSize,
        dateHorizontalPos = dateHorizontalPos,
        dateVerticalPos = dateVerticalPos,
        dateColor = dateColor,
        dateFormat = dateFormat,
        dateAllCaps = dateAllCaps,
        dateBold = dateBold,
        dateLiquidGlassEnabled = dateLiquidGlassEnabled
    )
}

object RemoteCatalogRepository {
    const val CATALOG_URL =
        "https://raw.githubusercontent.com/dipesht16/Depth-Catalog/main/wallpapers.json"
    private const val CACHE_FILE_NAME = "remote_catalog_cache.json"
    private const val PREFS_NAME = "depthx_remote_catalog_prefs"
    private const val KEY_FAVORITE_IDS = "favorite_remote_wallpapers"

    fun getFavoriteIds(context: Context): Set<String> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_FAVORITE_IDS, emptySet())?.toSet() ?: emptySet()
    }

    fun toggleFavorite(context: Context, wallpaperId: String): Set<String> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = (prefs.getStringSet(KEY_FAVORITE_IDS, emptySet()) ?: emptySet()).toMutableSet()
        if (!current.add(wallpaperId)) {
            current.remove(wallpaperId)
        }
        prefs.edit().putStringSet(KEY_FAVORITE_IDS, current).apply()
        return current.toSet()
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun fetchCatalog(
        context: Context,
        forceRefresh: Boolean = false
    ): RemoteCatalogResponse = withContext(Dispatchers.IO) {
        val cacheFile = File(context.filesDir, CACHE_FILE_NAME)
        val urlStr = if (forceRefresh) {
            "$CATALOG_URL?t=${System.currentTimeMillis()}"
        } else {
            CATALOG_URL
        }

        val rawJson = try {
            downloadText(urlStr)?.also { downloaded ->
                cacheFile.writeText(downloaded)
            }
        } catch (_: Exception) {
            null
        } ?: if (cacheFile.exists()) {
            cacheFile.readText()
        } else {
            throw IllegalStateException("Unable to load wallpaper catalog. Check your internet connection.")
        }

        json.decodeFromString<RemoteCatalogResponse>(rawJson)
    }

    suspend fun downloadWallpaperAssets(
        context: Context,
        baseUrl: String,
        item: RemoteWallpaperItem
    ): Pair<String, String?> = withContext(Dispatchers.IO) {
        val dir = FileManager.getAppDirectory(context)
        val ts = System.currentTimeMillis()

        val bgUrl = item.resolveUrl(baseUrl, item.bg)
        val bgExt = bgUrl.substringAfterLast('.', "jpg").substringBefore('?').take(5).ifBlank { "jpg" }
        val bgFile = File(dir, "preset_${item.id}_bg_$ts.$bgExt")
        downloadBinary(bgUrl, bgFile)

        val fgPath = item.fg?.takeIf { it.isNotBlank() }?.let { fgRel ->
            val fgUrl = item.resolveUrl(baseUrl, fgRel)
            val fgExt = fgUrl.substringAfterLast('.', "png").substringBefore('?').take(5).ifBlank { "png" }
            val fgFile = File(dir, "preset_${item.id}_fg_$ts.$fgExt")
            downloadBinary(fgUrl, fgFile)
            fgFile.absolutePath
        }

        bgFile.absolutePath to fgPath
    }

    suspend fun getOrCachePreviewAssets(
        context: Context,
        baseUrl: String,
        item: RemoteWallpaperItem
    ): Pair<String, String?> = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "remote_previews").apply { mkdirs() }
        val safeId = item.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")

        val bgUrl = item.resolveUrl(baseUrl, item.bg)
        val bgExt = bgUrl.substringAfterLast('.', "jpg").substringBefore('?').take(5).ifBlank { "jpg" }
        val bgFile = File(dir, "${safeId}_bg.$bgExt")
        if (!bgFile.exists() || bgFile.length() == 0L) {
            downloadBinary(bgUrl, bgFile)
        }

        val fgPath = item.fg?.takeIf { it.isNotBlank() }?.let { fgRel ->
            val fgUrl = item.resolveUrl(baseUrl, fgRel)
            val fgExt = fgUrl.substringAfterLast('.', "png").substringBefore('?').take(5).ifBlank { "png" }
            val fgFile = File(dir, "${safeId}_fg.$fgExt")
            if (!fgFile.exists() || fgFile.length() == 0L) {
                downloadBinary(fgUrl, fgFile)
            }
            fgFile.absolutePath
        }

        bgFile.absolutePath to fgPath
    }

    private fun downloadText(urlStr: String): String? {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 8000
            requestMethod = "GET"
            useCaches = false
        }
        return try {
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun downloadBinary(urlStr: String, destFile: File) {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 20000
            requestMethod = "GET"
        }
        try {
            if (conn.responseCode !in 200..299) {
                throw IllegalStateException("HTTP ${conn.responseCode} downloading asset")
            }
            conn.inputStream.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        } finally {
            conn.disconnect()
        }
    }
}
