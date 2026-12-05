package com.yourcompany.depthx.service

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.util.Log
import android.view.SurfaceHolder
import com.yourcompany.depthx.data.model.WallpaperConfig
import com.yourcompany.depthx.ui.theme.FontHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class DepthWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine {
        return DepthWallpaperEngine()
    }

    inner class DepthWallpaperEngine : Engine(), SharedPreferences.OnSharedPreferenceChangeListener {
        private val TAG = "DepthWallpaperEngine"
        private var backgroundBitmap: Bitmap? = null
        private var foregroundBitmap: Bitmap? = null
        private lateinit var config: WallpaperConfig
        private val clockPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG)

        private var canvasWidth: Int = 0
        private var canvasHeight: Int = 0
        private var isVisible = false

        private val handler = Handler(Looper.getMainLooper())
        private val updateRunnable = object : Runnable {
            override fun run() {
                drawWallpaper()
                if (isVisible) {
                    scheduleNextUpdate()
                }
            }
        }

        private val midnightRunnable = object : Runnable {
            override fun run() {
                drawWallpaper()
                if (isVisible && config.showDate) {
                    handler.postDelayed(this, 24 * 60 * 60 * 1000L)
                }
            }
        }

        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            val prefs = getSharedPreferences(WallpaperConfig.PREFS_NAME, Context.MODE_PRIVATE)
            prefs.registerOnSharedPreferenceChangeListener(this)
            loadConfigAndBitmaps()
        }

        override fun onDestroy() {
            super.onDestroy()
            val prefs = getSharedPreferences(WallpaperConfig.PREFS_NAME, Context.MODE_PRIVATE)
            prefs.unregisterOnSharedPreferenceChangeListener(this)
            handler.removeCallbacks(updateRunnable)
            handler.removeCallbacks(midnightRunnable)
            recycleBitmaps()
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.isVisible = visible
            if (visible) {
                loadConfigAndBitmaps()
                drawWallpaper()
                handler.removeCallbacks(updateRunnable)
                handler.removeCallbacks(midnightRunnable)
                scheduleNextUpdate()
                if (config.showDate) scheduleMidnightUpdate()
            } else {
                handler.removeCallbacks(updateRunnable)
                handler.removeCallbacks(midnightRunnable)
            }
        }

        override fun onSurfaceCreated(holder: SurfaceHolder?) {
            super.onSurfaceCreated(holder)
            val frame = holder?.surfaceFrame
            if (frame != null && frame.width() > 0 && frame.height() > 0) {
                this.canvasWidth = frame.width()
                this.canvasHeight = frame.height()
            }
            loadConfigAndBitmaps()
        }

        override fun onSurfaceChanged(holder: SurfaceHolder?, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            this.canvasWidth = width
            this.canvasHeight = height
            loadConfigAndBitmaps()
            drawWallpaper()
            if (isVisible) {
                handler.removeCallbacks(updateRunnable)
                scheduleNextUpdate()
            }
        }

        override fun onSurfaceRedrawNeeded(holder: SurfaceHolder?) {
            super.onSurfaceRedrawNeeded(holder)
            if (backgroundBitmap == null || backgroundBitmap?.isRecycled == true) {
                loadConfigAndBitmaps()
            }
            drawWallpaper()
        }

        override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences?, key: String?) {
            loadConfigAndBitmaps()
            drawWallpaper()
        }

        private fun loadConfigAndBitmaps() {
            val oldConfig = if (::config.isInitialized) config else null
            config = WallpaperConfig.fromSharedPreferences(this@DepthWallpaperService)

            if (canvasWidth > 0 && canvasHeight > 0) {
                if (backgroundBitmap == null || backgroundBitmap?.isRecycled == true || oldConfig?.backgroundPath != config.backgroundPath) {
                    if (backgroundBitmap?.isRecycled == false) backgroundBitmap?.recycle()
                    backgroundBitmap = BitmapLoader.loadOptimizedBitmap(config.backgroundPath, canvasWidth, canvasHeight)
                }
                if (foregroundBitmap == null || foregroundBitmap?.isRecycled == true || oldConfig?.foregroundPath != config.foregroundPath) {
                    if (foregroundBitmap?.isRecycled == false) foregroundBitmap?.recycle()
                    foregroundBitmap = BitmapLoader.loadOptimizedBitmap(config.foregroundPath, canvasWidth, canvasHeight)
                }
            }
            setupPaints()
        }

        private fun setupPaints() {
            val density = resources.displayMetrics.density

            clockPaint.apply {
                color = config.fontColor
                textSize = config.fontSize * canvasWidth
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
                typeface = FontHelper.getTypeface(this@DepthWallpaperService, config.fontFamily)
                letterSpacing = config.letterSpacing / 100f
                alpha = (config.textOpacity * 255).toInt()

                if (config.shadowEnabled) {
                    setShadowLayer(8f * density, 0f, 4f * density, Color.BLACK)
                } else {
                    clearShadowLayer()
                }
            }

            strokePaint.apply {
                color = Color.BLACK
                textSize = config.fontSize * canvasWidth
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
                style = Paint.Style.STROKE
                val strokeDp = (if (config.strokeEnabled) 6f else 0f) + (if (config.edgeStrokeEnabled) 2f else 0f)
                strokeWidth = strokeDp * density
                typeface = clockPaint.typeface
                letterSpacing = clockPaint.letterSpacing
            }
        }

        private fun recycleBitmaps() {
            backgroundBitmap?.recycle()
            backgroundBitmap = null
            foregroundBitmap?.recycle()
            foregroundBitmap = null
        }

        private fun drawWallpaper() {
            if (!isVisible || canvasWidth <= 0 || canvasHeight <= 0) return

            if (!::config.isInitialized ||
                ((backgroundBitmap == null || backgroundBitmap?.isRecycled == true) && !config.backgroundPath.isNullOrEmpty()) ||
                ((foregroundBitmap == null || foregroundBitmap?.isRecycled == true) && !config.foregroundPath.isNullOrEmpty())
            ) {
                loadConfigAndBitmaps()
            }

            val canvas = try {
                surfaceHolder.lockHardwareCanvas()
            } catch (_: Exception) {
                surfaceHolder.lockCanvas()
            } ?: return
            try {
                drawBackground(canvas)
                drawClock(canvas)
                drawForeground(canvas)
                if (::config.isInitialized && config.showDate) {
                    drawDate(canvas)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error drawing wallpaper", e)
            } finally {
                surfaceHolder.unlockCanvasAndPost(canvas)
            }
        }

        private fun drawBackground(canvas: Canvas) {
            val bg = backgroundBitmap
            if (bg != null) {
                val destRect = Rect(0, 0, canvasWidth, canvasHeight)
                canvas.drawBitmap(bg, null, destRect, null)
            } else {
                canvas.drawColor(Color.parseColor("#121212"))
            }
        }

        private fun drawClock(canvas: Canvas) {
            val time = getCurrentTime()
            val density = resources.displayMetrics.density
            ClockGlassRenderer.drawClockLayer(
                canvas = canvas,
                canvasWidth = canvasWidth,
                canvasHeight = canvasHeight,
                density = density,
                timeText = time,
                config = config,
                typeface = FontHelper.getTypeface(this@DepthWallpaperService, config.fontFamily),
                backgroundBitmap = backgroundBitmap
            )
        }

        private fun applyTransformations(canvas: Canvas, pivotX: Float, pivotY: Float) {
            if (config.rotation != 0f) {
                canvas.rotate(config.rotation, pivotX, pivotY)
            }
            if (config.stretch != 1f) {
                canvas.scale(1f, config.stretch, pivotX, pivotY)
            }
            val kx = config.horizontalSkew + config.bottomSkewH * 0.5f
            val ky = config.verticalSkew + config.leftSkew * 0.5f
            if (kx != 0f || ky != 0f) {
                val skewMatrix = Matrix()
                skewMatrix.setSkew(kx, ky, pivotX, pivotY)
                canvas.concat(skewMatrix)
            }
        }

        private fun drawForeground(canvas: Canvas) {
            val fg = foregroundBitmap
            if (fg != null) {
                val destRect = Rect(0, 0, canvasWidth, canvasHeight)
                canvas.drawBitmap(fg, null, destRect, null)
            }
        }

        private fun getCurrentTime(): String {
            val hourToken = if (config.is24HourFormat) "HH" else "hh"
            val pattern = when (config.clockFormat) {
                "HH:MM:SS" -> "$hourToken:mm:ss"
                "HH.MM" -> "$hourToken.mm"
                "HH/MM" -> "$hourToken/mm"
                else -> "$hourToken:mm"
            }
            return SimpleDateFormat(pattern, Locale.getDefault()).format(Date())
        }

        private fun scheduleNextUpdate() {
            if (!isVisible) return
            val intervalMs = getUpdateInterval()
            if (intervalMs == 1000L) {
                handler.postDelayed(updateRunnable, 1000L)
            } else {
                val now = Calendar.getInstance()
                val seconds = now.get(Calendar.SECOND)
                val milliseconds = now.get(Calendar.MILLISECOND)
                val delayToNextMinute = ((60 - seconds) * 1000 - milliseconds).toLong()
                val safeDelay = if (delayToNextMinute < 100L) 60000L else delayToNextMinute
                handler.postDelayed(updateRunnable, safeDelay)
            }
        }

        private fun getUpdateInterval(): Long {
            return if (::config.isInitialized && config.clockFormat.contains("SS")) {
                1000L
            } else {
                60000L
            }
        }

        private fun drawDate(canvas: Canvas) {
            var dateText = getFormattedDate()
            if (config.dateAllCaps) dateText = dateText.uppercase()

            ClockGlassRenderer.drawDateLayer(
                canvas = canvas,
                canvasWidth = canvasWidth,
                canvasHeight = canvasHeight,
                density = resources.displayMetrics.density,
                dateText = dateText,
                config = config,
                backgroundBitmap = backgroundBitmap,
                alignTop = true
            )
        }

        private fun getFormattedDate(): String {
            return try {
                val pattern = when (config.dateFormat) {
                    "MMM dd, yyyy" -> "MMM dd, yyyy"
                    "dd/MM/yyyy" -> "dd/MM/yyyy"
                    "MM-dd-yyyy" -> "MM-dd-yyyy"
                    "EEEE, MMMM dd" -> "EEEE, MMMM dd"
                    else -> "EEE, MMM dd"
                }
                SimpleDateFormat(pattern, Locale.getDefault()).format(Date())
            } catch (_: Exception) {
                SimpleDateFormat("EEE, MMM dd", Locale.getDefault()).format(Date())
            }
        }

        private fun scheduleMidnightUpdate() {
            if (!isVisible || !::config.isInitialized || !config.showDate) return
            val now = Calendar.getInstance()
            val tomorrow = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val delayToMidnight = tomorrow.timeInMillis - now.timeInMillis
            handler.postDelayed(midnightRunnable, delayToMidnight)
        }
    }
}
