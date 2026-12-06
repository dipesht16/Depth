package com.yourcompany.depthx.data.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.yourcompany.depthx.BuildConfig
import com.yourcompany.depthx.data.model.WallpaperConfig
import com.yourcompany.depthx.data.model.WallpaperProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Creator-only publisher for uploading Studio projects directly to the Depth-Catalog GitHub repo.
 * Strictly gated to debug builds (`BuildConfig.DEBUG` + `FLAG_DEBUGGABLE`).
 */
object GitHubCatalogPublisher {
    private const val OWNER = "dipesht16"
    private const val REPO = "Depth-Catalog"
    private const val BRANCH = "main"
    private const val BASE_CDN_URL = "https://cdn.jsdelivr.net/gh/$OWNER/$REPO@$BRANCH/"
    private const val PREFS_NAME = "depthx_debug_publisher_prefs"
    private const val KEY_GITHUB_TOKEN = "github_pat"

    private val prettyJson = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun isAllowed(context: Context): Boolean {
        return BuildConfig.DEBUG &&
            (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    }

    fun getSavedToken(context: Context): String {
        if (!isAllowed(context)) return ""
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_GITHUB_TOKEN, "") ?: ""
    }

    fun saveToken(context: Context, token: String) {
        if (!isAllowed(context)) return
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_GITHUB_TOKEN, token.trim())
            .apply()
    }

    suspend fun publishProject(
        context: Context,
        token: String,
        project: WallpaperProject,
        title: String,
        category: String,
        onStatus: (String) -> Unit
    ): RemoteWallpaperItem = withContext(Dispatchers.IO) {
        if (!isAllowed(context)) {
            throw SecurityException("Publish is only available in debug builds.")
        }
        val cleanToken = token.trim()
        require(cleanToken.isNotEmpty()) { "GitHub token is required." }

        val bgPath = project.originalImagePath
            ?: throw IllegalStateException("Project has no background image.")
        val bgFile = File(bgPath)
        require(bgFile.exists()) { "Background image file not found." }

        val cleanTitle = title.trim().ifBlank { project.name }
        val cleanCategory = category.trim().ifBlank { "Featured" }
        val slug = cleanTitle.lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "wallpaper" }
        val id = "$slug-${System.currentTimeMillis() / 1000L}"

        // 1. Upload background image
        onStatus("Uploading background...")
        val bgExt = bgFile.extension.lowercase().ifBlank { "jpg" }
        val bgRelPath = "wallpapers/$id/bg.$bgExt"
        putFileToGitHub(
            token = cleanToken,
            repoPath = bgRelPath,
            bytes = bgFile.readBytes(),
            commitMessage = "Add $cleanTitle background"
        )

        // 2. Upload foreground depth cutout (if present)
        val fgRelPath = project.foregroundImagePath
            ?.let(::File)
            ?.takeIf { it.exists() }
            ?.let { fgFile ->
                onStatus("Uploading depth cutout...")
                val fgExt = fgFile.extension.lowercase().ifBlank { "png" }
                val rel = "wallpapers/$id/fg.$fgExt"
                putFileToGitHub(
                    token = cleanToken,
                    repoPath = rel,
                    bytes = fgFile.readBytes(),
                    commitMessage = "Add $cleanTitle foreground"
                )
                rel
            }

        // 3. Upload compressed thumbnail
        onStatus("Uploading thumbnail...")
        val thumbRelPath = "wallpapers/$id/thumb.jpg"
        val thumbBytes = buildThumbnailBytes(project.thumbnailPath, bgFile)
        putFileToGitHub(
            token = cleanToken,
            repoPath = thumbRelPath,
            bytes = thumbBytes,
            commitMessage = "Add $cleanTitle thumbnail"
        )

        // 4. Fetch existing wallpapers.json (or create a fresh catalog)
        onStatus("Updating wallpapers.json...")
        val existing = fetchRepoFile(cleanToken, "wallpapers.json")
        val currentCatalog = if (existing != null) {
            prettyJson.decodeFromString<RemoteCatalogResponse>(existing.second)
        } else {
            RemoteCatalogResponse(
                version = 1,
                baseUrl = BASE_CDN_URL,
                wallpapers = emptyList()
            )
        }

        val newItem = RemoteWallpaperItem(
            id = id,
            title = cleanTitle,
            category = cleanCategory,
            thumb = thumbRelPath,
            bg = bgRelPath,
            fg = fgRelPath,
            config = project.config.toRemoteConfig()
        )

        val updatedCatalog = currentCatalog.copy(
            baseUrl = currentCatalog.baseUrl.ifBlank { BASE_CDN_URL },
            wallpapers = listOf(newItem) + currentCatalog.wallpapers.filterNot { it.id == id }
        )

        putFileToGitHub(
            token = cleanToken,
            repoPath = "wallpapers.json",
            bytes = prettyJson.encodeToString(RemoteCatalogResponse.serializer(), updatedCatalog)
                .toByteArray(Charsets.UTF_8),
            commitMessage = "Publish $cleanTitle to catalog",
            existingSha = existing?.first
        )

        // Best-effort purge jsDelivr cache
        runCatching {
            val purgeUrl = URL("https://purge.jsdelivr.net/gh/$OWNER/$REPO@$BRANCH/wallpapers.json")
            (purgeUrl.openConnection() as HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
                requestMethod = "GET"
            }.inputStream.close()
        }

        newItem
    }

    private fun buildThumbnailBytes(thumbnailPath: String?, bgFile: File): ByteArray {
        val thumbFile = thumbnailPath?.let(::File)?.takeIf { it.exists() } ?: bgFile
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(thumbFile.absolutePath, opts)
        var sample = 1
        while (opts.outWidth / sample > 720) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = BitmapFactory.decodeFile(thumbFile.absolutePath, decodeOpts)
            ?: return thumbFile.readBytes()
        return ByteArrayOutputStream().use { out ->
            bmp.compress(Bitmap.CompressFormat.JPEG, 86, out)
            bmp.recycle()
            out.toByteArray()
        }
    }

    private fun fetchRepoFile(token: String, repoPath: String): Pair<String, String>? {
        val url = URL("https://api.github.com/repos/$OWNER/$REPO/contents/$repoPath?ref=$BRANCH")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10000
            readTimeout = 10000
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        }
        return try {
            if (conn.responseCode == 404) return null
            if (conn.responseCode !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("GitHub GET failed (${conn.responseCode}): $err")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val obj = Json.parseToJsonElement(body).jsonObject
            val sha = obj["sha"]?.jsonPrimitive?.content ?: return null
            val contentB64 = obj["content"]?.jsonPrimitive?.content
                ?.replace("\n", "")
                ?.replace("\r", "")
                ?: return null
            val decoded = String(Base64.decode(contentB64, Base64.DEFAULT), Charsets.UTF_8)
            sha to decoded
        } finally {
            conn.disconnect()
        }
    }

    private fun putFileToGitHub(
        token: String,
        repoPath: String,
        bytes: ByteArray,
        commitMessage: String,
        existingSha: String? = null
    ) {
        val url = URL("https://api.github.com/repos/$OWNER/$REPO/contents/$repoPath")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "PUT"
            doOutput = true
            connectTimeout = 20000
            readTimeout = 20000
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
        }
        val payload = JSONObject().apply {
            put("message", commitMessage)
            put("content", Base64.encodeToString(bytes, Base64.NO_WRAP))
            put("branch", BRANCH)
            if (existingSha != null) {
                put("sha", existingSha)
            }
        }.toString()

        try {
            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("GitHub upload failed for $repoPath (${conn.responseCode}): $err")
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun WallpaperConfig.toRemoteConfig(): RemoteWallpaperConfig = RemoteWallpaperConfig(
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
