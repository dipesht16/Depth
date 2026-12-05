package com.yourcompany.depthx.service

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.util.Log
import java.io.File
import kotlin.math.max

object BitmapLoader {
    private const val TAG = "BitmapLoader"

    fun loadOptimizedBitmap(path: String?, targetWidth: Int, targetHeight: Int): Bitmap? {
        if (path.isNullOrEmpty()) return null
        val file = File(path)
        if (!file.exists()) {
            Log.e(TAG, "File does not exist: $path")
            return null
        }

        return try {
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(path, options)

            val srcWidth = options.outWidth
            val srcHeight = options.outHeight

            if (srcWidth <= 0 || srcHeight <= 0) {
                Log.e(TAG, "Invalid image dimensions for: $path")
                return null
            }

            options.inSampleSize = calculateInSampleSize(srcWidth, srcHeight, targetWidth, targetHeight)
            options.inJustDecodeBounds = false
            options.inPreferredConfig = Bitmap.Config.ARGB_8888

            val decodedBitmap = BitmapFactory.decodeFile(path, options) ?: return null

            if (decodedBitmap.width != targetWidth || decodedBitmap.height != targetHeight) {
                val outBitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(outBitmap)
                val scale = max(
                    targetWidth.toFloat() / decodedBitmap.width.toFloat(),
                    targetHeight.toFloat() / decodedBitmap.height.toFloat()
                )
                val dx = (targetWidth - decodedBitmap.width * scale) / 2f
                val dy = (targetHeight - decodedBitmap.height * scale) / 2f
                val matrix = Matrix().apply {
                    setScale(scale, scale)
                    postTranslate(dx, dy)
                }
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                canvas.drawBitmap(decodedBitmap, matrix, paint)
                decodedBitmap.recycle()
                outBitmap
            } else {
                decodedBitmap
            }
        } catch (e: OutOfMemoryError) {
            Log.e(TAG, "OutOfMemoryError loading bitmap: $path", e)
            System.gc()
            null
        } catch (e: Exception) {
            Log.e(TAG, "Error loading bitmap: $path", e)
            null
        }
    }

    private fun calculateInSampleSize(srcWidth: Int, srcHeight: Int, reqWidth: Int, reqHeight: Int): Int {
        var inSampleSize = 1
        if (srcWidth > reqWidth * 2 || srcHeight > reqHeight * 2) {
            val halfWidth = srcWidth / 2
            val halfHeight = srcHeight / 2
            while (halfWidth / inSampleSize >= reqWidth && halfHeight / inSampleSize >= reqHeight) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }
}
