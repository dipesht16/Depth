package com.yourcompany.depthx.data.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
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
}
