package com.yourcompany.depthx.data.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.net.Uri
import android.webkit.MimeTypeMap
import android.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

object FileManager {

    fun getAppDirectory(context: Context): File {
        val wallpapersDir = File(context.filesDir, "wallpapers")
        if (!wallpapersDir.exists()) {
            wallpapersDir.mkdirs()
        }
        return wallpapersDir
    }

    /**
     * Copies and downscales (if larger than maxWidth/maxHeight) the picked image URI
     * to the app's private wallpapers directory, respecting EXIF orientation.
     */
    suspend fun saveImageFromUri(
        context: Context,
        uri: Uri,
        maxWidth: Int,
        maxHeight: Int
    ): String = withContext(Dispatchers.IO) {
        val wallpapersDir = getAppDirectory(context)
        val timestamp = System.currentTimeMillis()
        val mime = context.contentResolver.getType(uri)
        val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)?.let { ".$it" } ?: ".jpg"
        val destFile = File(wallpapersDir, "original_$timestamp$ext")

        // Decode bounds first
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }

        val reqW = if (maxWidth > 0) maxWidth else 2048
        val reqH = if (maxHeight > 0) maxHeight else 2048

        var inSampleSize = 1
        val srcW = boundsOpts.outWidth
        val srcH = boundsOpts.outHeight
        if (srcW > reqW || srcH > reqH) {
            val halfW = srcW / 2
            val halfH = srcH / 2
            while (halfW / inSampleSize >= reqW && halfH / inSampleSize >= reqH) {
                inSampleSize *= 2
            }
        }

        val decodeOpts = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        val rawBitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: throw IllegalStateException("Failed to decode selected image")

        // Fix EXIF rotation if present
        val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
            try {
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } catch (_: Exception) {
                ExifInterface.ORIENTATION_NORMAL
            }
        } ?: ExifInterface.ORIENTATION_NORMAL

        val rotatedBitmap = applyExifOrientation(rawBitmap, orientation)
        if (rotatedBitmap != rawBitmap) {
            rawBitmap.recycle()
        }

        FileOutputStream(destFile).use { out ->
            rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
        }
        rotatedBitmap.recycle()

        destFile.absolutePath
    }

    private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    suspend fun createCenterCroppedCanvas(
        context: Context,
        sourcePath: String,
        targetScreenW: Int,
        targetScreenH: Int
    ): String = withContext(Dispatchers.IO) {
        val src = BitmapFactory.decodeFile(sourcePath) ?: return@withContext sourcePath
        val screenW = targetScreenW.coerceAtLeast(1)
        val screenH = targetScreenH.coerceAtLeast(1)
        val targetAspect = screenW.toFloat() / screenH.toFloat()
        val srcAspect = src.width.toFloat() / src.height.toFloat()

        // If already matching aspect ratio closely, reuse sourcePath
        if (kotlin.math.abs(srcAspect - targetAspect) < 0.01f) {
            src.recycle()
            return@withContext sourcePath
        }

        val srcRect = if (srcAspect > targetAspect) {
            val cropW = (src.height * targetAspect).toInt().coerceIn(1, src.width)
            val left = (src.width - cropW) / 2
            android.graphics.Rect(left, 0, left + cropW, src.height)
        } else {
            val cropH = (src.width / targetAspect).toInt().coerceIn(1, src.height)
            val top = (src.height - cropH) / 2
            android.graphics.Rect(0, top, src.width, top + cropH)
        }

        val outW = screenW.coerceAtMost(1440)
        val outH = (outW * (screenH.toFloat() / screenW.toFloat())).toInt().coerceAtLeast(1)
        val outBitmap = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(outBitmap)
        canvas.drawBitmap(
            src,
            srcRect,
            android.graphics.Rect(0, 0, outW, outH),
            android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)
        )
        src.recycle()

        val saved = saveCroppedBitmap(context, outBitmap)
        outBitmap.recycle()
        saved
    }

    suspend fun saveCroppedBitmap(context: Context, bitmap: Bitmap): String =
        withContext(Dispatchers.IO) {
            val wallpapersDir = getAppDirectory(context)
            val timestamp = System.currentTimeMillis()
            val destFile = File(wallpapersDir, "original_${timestamp}_crop.jpg")
            FileOutputStream(destFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
            destFile.absolutePath
        }

    suspend fun saveForegroundBitmap(context: Context, bitmap: Bitmap, suffix: String = ""): String =
        withContext(Dispatchers.IO) {
            val wallpapersDir = getAppDirectory(context)
            val timestamp = System.currentTimeMillis()
            val name = if (suffix.isNotEmpty()) {
                "foreground_${timestamp}_$suffix.png"
            } else {
                "foreground_$timestamp.png"
            }
            val destFile = File(wallpapersDir, name)
            FileOutputStream(destFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            destFile.absolutePath
        }

    suspend fun saveForegroundBytes(context: Context, bytes: ByteArray, suffix: String = "refined"): String =
        withContext(Dispatchers.IO) {
            val wallpapersDir = getAppDirectory(context)
            val timestamp = System.currentTimeMillis()
            val destFile = File(wallpapersDir, "foreground_${timestamp}_$suffix.png")
            destFile.writeBytes(bytes)
            destFile.absolutePath
        }

    suspend fun saveThumbnail(context: Context, bitmap: Bitmap): String =
        withContext(Dispatchers.IO) {
            val wallpapersDir = getAppDirectory(context)
            val timestamp = System.currentTimeMillis()
            val destFile = File(wallpapersDir, "thumb_$timestamp.png")
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 90, stream)
            destFile.writeBytes(stream.toByteArray())
            destFile.absolutePath
        }

    suspend fun deleteImage(path: String?) = withContext(Dispatchers.IO) {
        if (path.isNullOrEmpty()) return@withContext
        try {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        } catch (_: Exception) {
        }
    }

    suspend fun clearCache(context: Context) = withContext(Dispatchers.IO) {
        try {
            context.cacheDir.deleteRecursively()
        } catch (_: Exception) {
        }
    }

    suspend fun createSampleWallpaper(context: Context): Pair<String, String> =
        withContext(Dispatchers.IO) {
            val w = 1080
            val h = 2400
            val wallpapersDir = getAppDirectory(context)
            val ts = System.currentTimeMillis()
            val bgFile = File(wallpapersDir, "sample_bg_$ts.jpg")
            val fgFile = File(wallpapersDir, "sample_fg_$ts.png")

            // 1. Foreground peak path (rises into clock area around 27%..35% height)
            val peakPath = Path().apply {
                moveTo(0f, h * 0.62f)
                lineTo(w * 0.16f, h * 0.44f)
                lineTo(w * 0.28f, h * 0.49f)
                lineTo(w * 0.50f, h * 0.27f)
                lineTo(w * 0.72f, h * 0.46f)
                lineTo(w * 0.86f, h * 0.39f)
                lineTo(w.toFloat(), h * 0.56f)
                lineTo(w.toFloat(), h.toFloat())
                lineTo(0f, h.toFloat())
                close()
            }

            // 2. Render full background (sky + glow + distant ridge + foreground peak)
            val bgBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val bgCanvas = Canvas(bgBitmap)

            val skyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, h * 0.65f,
                    intArrayOf(
                        Color.parseColor("#0B1026"),
                        Color.parseColor("#1D2B64"),
                        Color.parseColor("#7B4397"),
                        Color.parseColor("#DC6B5A")
                    ),
                    floatArrayOf(0f, 0.38f, 0.72f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            bgCanvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), skyPaint)

            val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    w * 0.50f, h * 0.28f, w * 0.48f,
                    intArrayOf(
                        Color.parseColor("#FFF3B0"),
                        Color.parseColor("#66FF9E80"),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            bgCanvas.drawCircle(w * 0.50f, h * 0.28f, w * 0.48f, orbPaint)

            // Distant misty ridge
            val backRidge = Path().apply {
                moveTo(0f, h * 0.52f)
                lineTo(w * 0.24f, h * 0.38f)
                lineTo(w * 0.54f, h * 0.46f)
                lineTo(w * 0.80f, h * 0.34f)
                lineTo(w.toFloat(), h * 0.48f)
                lineTo(w.toFloat(), h.toFloat())
                lineTo(0f, h.toFloat())
                close()
            }
            val backRidgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#251D44")
            }
            bgCanvas.drawPath(backRidge, backRidgePaint)

            // Foreground peak paint
            val peakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, h * 0.27f, 0f, h.toFloat(),
                    intArrayOf(
                        Color.parseColor("#1E1A36"),
                        Color.parseColor("#0D0B18"),
                        Color.parseColor("#05050A")
                    ),
                    floatArrayOf(0f, 0.38f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            bgCanvas.drawPath(peakPath, peakPaint)

            FileOutputStream(bgFile).use { out ->
                bgBitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
            bgBitmap.recycle()

            // 3. Render transparent foreground cutout PNG (only the foreground peak)
            val fgBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val fgCanvas = Canvas(fgBitmap)
            fgCanvas.drawPath(peakPath, peakPaint)

            FileOutputStream(fgFile).use { out ->
                fgBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            fgBitmap.recycle()

            bgFile.absolutePath to fgFile.absolutePath
        }
}
