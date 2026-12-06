package com.yourcompany.depthx.service

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import androidx.annotation.RequiresApi
import com.yourcompany.depthx.data.model.WallpaperConfig
import kotlin.math.roundToInt

/**
 * Shared Canvas renderer for the clock layer (both standard and AGSL 3D Liquid Glass clock modes)
 * used by WallpaperPreview, thumbnail generation, and DepthWallpaperService.
 */
object ClockGlassRenderer {

    private const val LIQUID_GLASS_CLOCK_AGSL = """
        uniform shader bgShader;
        uniform shader maskShader;
        uniform shader edgeMaskShader;
        uniform float2 resolution;
        uniform float refractionStrength;
        uniform float stepPx;
        uniform float atmosphericOpacity;
        uniform float atmosphericLuma;
        uniform float edgeLuma;
        uniform float edgeEnabled;
        uniform float overallAlpha;

        half4 main(float2 fragCoord) {
            float alpha = maskShader.eval(fragCoord).a;
            float edgeAlpha = edgeMaskShader.eval(fragCoord).a;
            if (alpha <= 0.004 && edgeAlpha <= 0.004) {
                return half4(0.0);
            }

            // Compute surface normal from blurred glyph alpha field (gives smooth 3D bevels)
            float aL = edgeMaskShader.eval(fragCoord - float2(stepPx, 0.0)).a;
            float aR = edgeMaskShader.eval(fragCoord + float2(stepPx, 0.0)).a;
            float aU = edgeMaskShader.eval(fragCoord - float2(0.0, stepPx)).a;
            float aD = edgeMaskShader.eval(fragCoord + float2(0.0, stepPx)).a;

            float2 grad = float2(aL - aR, aU - aD);
            float gradLen = length(grad);
            float2 normal = gradLen > 0.001 ? grad / gradLen : float2(0.0, 0.0);

            // Edge factor: 1.0 near glyph boundary, 0.0 deep inside
            float edgeFactor = clamp(gradLen * 1.8, 0.0, 1.0);

            // Refract background UV along surface normal (no synthetic RGB chromatic split)
            float2 refractOffset = normal * refractionStrength * edgeFactor;
            float2 uv = clamp(fragCoord + refractOffset, float2(0.0), resolution - float2(1.0));
            half3 refracted = bgShader.eval(uv).rgb;

            // Apply atmospheric luma & neutral subtle glass tint
            half3 glassInterior = clamp(refracted * half(atmosphericLuma) + half3(0.04), half3(0.0), half3(1.0));

            // Directional specular rim lighting (top-left primary catchlight + bottom-right bounce)
            float2 lightDir1 = normalize(float2(-0.65, -0.76));
            float2 lightDir2 = normalize(float2(0.65, 0.76));
            float spec1 = pow(clamp(dot(normal, lightDir1), 0.0, 1.0), 1.6);
            float spec2 = pow(clamp(dot(normal, lightDir2), 0.0, 1.0), 2.2) * 0.55;

            // Adaptive rim color tinted by local refracted background + edgeLuma
            half3 rimBase = clamp(refracted * half(edgeLuma) + half3(0.45), half3(0.35), half3(1.0));
            float rimMask = clamp(edgeFactor * (0.35 + spec1 * 1.15 + spec2), 0.0, 1.0) * edgeEnabled;

            half3 finalRgb = mix(glassInterior, rimBase, half(rimMask * 0.78));
            // Crisp outer top-left white catchlight
            finalRgb += half3(1.0) * half(spec1 * edgeFactor * 0.42 * edgeEnabled);
            finalRgb = clamp(finalRgb, half3(0.0), half3(1.0));

            float outAlpha = max(alpha * atmosphericOpacity, edgeAlpha * edgeEnabled * 0.85) * overallAlpha;
            return half4(finalRgb * outAlpha, outAlpha);
        }
    """

    fun drawClockLayer(
        canvas: Canvas,
        canvasWidth: Int,
        canvasHeight: Int,
        density: Float,
        timeText: String,
        config: WallpaperConfig,
        typeface: Typeface,
        backgroundBitmap: Bitmap?
    ) {
        if (canvasWidth <= 0 || canvasHeight <= 0) return

        val x = (canvasWidth / 2f) + (config.horizontalPos - 0.48f) * canvasWidth * 2f
        val clockY = config.verticalPos * canvasHeight

        val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = config.fontColor
            textSize = config.fontSize * canvasWidth
            textAlign = Paint.Align.CENTER
            this.typeface = typeface
            letterSpacing = config.letterSpacing / 100f
            alpha = (config.textOpacity * 255).roundToInt().coerceIn(0, 255)
        }

        val fm = basePaint.fontMetrics
        val y = clockY - fm.ascent
        val pivotY = clockY + (fm.descent - fm.ascent) / 2f

        val transformMatrix = Matrix().apply {
            if (config.rotation != 0f) {
                postRotate(config.rotation, x, pivotY)
            }
            if (config.stretch != 1f) {
                postScale(1f, config.stretch, x, pivotY)
            }
            val kx = config.horizontalSkew + config.bottomSkewH * 0.5f
            val ky = config.verticalSkew + config.leftSkew * 0.5f
            if (kx != 0f || ky != 0f) {
                postSkew(kx, ky, x, pivotY)
            }
        }

        if (!config.liquidGlassClockEnabled) {
            canvas.save()
            canvas.concat(transformMatrix)
            if (config.shadowEnabled) {
                basePaint.setShadowLayer(8f * density, 0f, 4f * density, Color.BLACK)
            }
            if (config.edgeStrokeEnabled || config.strokeEnabled) {
                val strokePaint = Paint(basePaint).apply {
                    color = Color.BLACK
                    style = Paint.Style.STROKE
                    val strokeDp = (if (config.strokeEnabled) 6f else 0f) +
                        (if (config.edgeStrokeEnabled) config.edgeWidth.coerceAtMost(8f) else 0f)
                    strokeWidth = strokeDp * density
                    clearShadowLayer()
                }
                canvas.drawText(timeText, x, y, strokePaint)
            }
            canvas.drawText(timeText, x, y, basePaint)
            canvas.restore()
            return
        }

        val widthScale = (canvasWidth / 360f).coerceAtLeast(0.5f)
        val overallAlpha = config.textOpacity.coerceIn(0f, 1f)
        if (overallAlpha <= 0.01f) return

        // Subtle shadow behind the sculpted glass digits
        if (config.shadowEnabled) {
            canvas.save()
            canvas.concat(transformMatrix)
            val shadowPaint = Paint(basePaint).apply {
                color = Color.argb((overallAlpha * 95f).roundToInt(), 0, 0, 0)
                setShadowLayer(14f * widthScale, 0f, 6f * widthScale, Color.argb(170, 0, 0, 0))
            }
            canvas.drawText(timeText, x, y, shadowPaint)
            canvas.restore()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            canvas.isHardwareAccelerated &&
            backgroundBitmap != null
        ) {
            drawAgslLiquidGlassClock(
                canvas = canvas,
                canvasWidth = canvasWidth,
                canvasHeight = canvasHeight,
                density = density,
                timeText = timeText,
                x = x,
                y = y,
                transformMatrix = transformMatrix,
                basePaint = basePaint,
                config = config,
                backgroundBitmap = backgroundBitmap,
                overallAlpha = overallAlpha,
                bevelScale = 1f
            )
        } else {
            drawFallbackLiquidGlassClock(
                canvas = canvas,
                canvasWidth = canvasWidth,
                canvasHeight = canvasHeight,
                density = density,
                timeText = timeText,
                x = x,
                y = y,
                transformMatrix = transformMatrix,
                basePaint = basePaint,
                config = config,
                backgroundBitmap = backgroundBitmap,
                overallAlpha = (overallAlpha * 255).roundToInt()
            )
        }
    }

    fun drawDateLayer(
        canvas: Canvas,
        canvasWidth: Int,
        canvasHeight: Int,
        density: Float,
        dateText: String,
        config: WallpaperConfig,
        backgroundBitmap: Bitmap?,
        alignTop: Boolean = false
    ) {
        if (canvasWidth <= 0 || canvasHeight <= 0 || dateText.isEmpty()) return

        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = config.dateColor
            textSize = config.dateFontSize * canvasWidth
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(
                Typeface.DEFAULT,
                if (config.dateBold) Typeface.BOLD else Typeface.NORMAL
            )
        }

        val x = config.dateHorizontalPos * canvasWidth
        val rawY = config.dateVerticalPos * canvasHeight
        val y = if (alignTop) rawY - datePaint.fontMetrics.ascent else rawY
        val identityMatrix = Matrix()

        if (!config.liquidGlassClockEnabled || !config.dateLiquidGlassEnabled) {
            datePaint.setShadowLayer(4f * density, 0f, 2f * density, Color.argb(138, 0, 0, 0))
            canvas.drawText(dateText, x, y, datePaint)
            return
        }

        val widthScale = (canvasWidth / 360f).coerceAtLeast(0.5f)
        val shadowPaint = Paint(datePaint).apply {
            color = Color.argb(95, 0, 0, 0)
            setShadowLayer(6f * widthScale, 0f, 3f * widthScale, Color.argb(160, 0, 0, 0))
        }
        canvas.drawText(dateText, x, y, shadowPaint)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            canvas.isHardwareAccelerated &&
            backgroundBitmap != null
        ) {
            drawAgslLiquidGlassClock(
                canvas = canvas,
                canvasWidth = canvasWidth,
                canvasHeight = canvasHeight,
                density = density,
                timeText = dateText,
                x = x,
                y = y,
                transformMatrix = identityMatrix,
                basePaint = datePaint,
                config = config,
                backgroundBitmap = backgroundBitmap,
                overallAlpha = 1f,
                bevelScale = 0.45f
            )
        } else {
            drawFallbackLiquidGlassClock(
                canvas = canvas,
                canvasWidth = canvasWidth,
                canvasHeight = canvasHeight,
                density = density,
                timeText = dateText,
                x = x,
                y = y,
                transformMatrix = identityMatrix,
                basePaint = datePaint,
                config = config,
                backgroundBitmap = backgroundBitmap,
                overallAlpha = 255
            )
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun drawAgslLiquidGlassClock(
        canvas: Canvas,
        canvasWidth: Int,
        canvasHeight: Int,
        density: Float,
        timeText: String,
        x: Float,
        y: Float,
        transformMatrix: Matrix,
        basePaint: Paint,
        config: WallpaperConfig,
        backgroundBitmap: Bitmap,
        overallAlpha: Float,
        bevelScale: Float = 1f
    ) {
        // 1. Render crisp glyph mask bitmap
        val maskBitmap = Bitmap.createBitmap(canvasWidth, canvasHeight, Bitmap.Config.ALPHA_8)
        val maskCanvas = Canvas(maskBitmap)
        maskCanvas.concat(transformMatrix)
        val maskPaint = Paint(basePaint).apply {
            color = Color.WHITE
            alpha = 255
        }
        maskCanvas.drawText(timeText, x, y, maskPaint)

        // 2. Render slightly blurred edge field bitmap for smooth 3D bevel normals
        val edgeBitmap = Bitmap.createBitmap(canvasWidth, canvasHeight, Bitmap.Config.ALPHA_8)
        val edgeCanvas = Canvas(edgeBitmap)
        edgeCanvas.concat(transformMatrix)
        // Scale bevel/refraction relative to canvasWidth (360dp reference) so preview and live wallpaper match 1:1
        val widthScale = (canvasWidth / 360f).coerceAtLeast(0.5f)
        val bevelBlurPx = ((config.edgeWidth / 4f).coerceIn(1.5f, 8f) * widthScale * bevelScale).coerceAtLeast(1f)
        val edgePaint = Paint(maskPaint).apply {
            maskFilter = BlurMaskFilter(bevelBlurPx, BlurMaskFilter.Blur.NORMAL)
        }
        edgeCanvas.drawText(timeText, x, y, edgePaint)

        // 3. Prepare lightly-frosted background bitmap (keeps refracted shapes crisp like iOS 26!)
        val amount = if (config.atmosphericDepthEnabled) config.atmosphericAmount.coerceIn(0f, 1f) else 0.35f
        val scaleDown = (1f + amount * 5f).roundToInt().coerceAtLeast(1)
        val smallW = (canvasWidth / scaleDown).coerceAtLeast(32)
        val smallH = (canvasHeight / scaleDown).coerceAtLeast(32)
        val downsampled = Bitmap.createScaledBitmap(backgroundBitmap, smallW, smallH, true)
        val frostedBg = Bitmap.createScaledBitmap(downsampled, canvasWidth, canvasHeight, true)
        if (downsampled != frostedBg) downsampled.recycle()

        val shader = RuntimeShader(LIQUID_GLASS_CLOCK_AGSL).apply {
            setInputShader("bgShader", BitmapShader(frostedBg, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP))
            setInputShader("maskShader", BitmapShader(maskBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP))
            setInputShader("edgeMaskShader", BitmapShader(edgeBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP))
            setFloatUniform("resolution", canvasWidth.toFloat(), canvasHeight.toFloat())
            setFloatUniform("refractionStrength", (12f + config.edgeWidth * 0.9f) * widthScale * bevelScale)
            setFloatUniform("stepPx", (widthScale * bevelScale).coerceAtLeast(1.2f))
            setFloatUniform(
                "atmosphericOpacity",
                if (config.atmosphericDepthEnabled) config.atmosphericOpacity.coerceIn(0f, 1f) else 0.85f
            )
            setFloatUniform(
                "atmosphericLuma",
                if (config.atmosphericDepthEnabled) config.atmosphericLuma.coerceIn(0.5f, 4f) else 1.25f
            )
            setFloatUniform("edgeLuma", config.edgeLuma.coerceIn(0.5f, 4f))
            setFloatUniform("edgeEnabled", if (config.edgeStrokeEnabled) 1f else 0f)
            setFloatUniform("overallAlpha", overallAlpha)
        }

        val shaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.shader = shader
        }
        canvas.drawRect(0f, 0f, canvasWidth.toFloat(), canvasHeight.toFloat(), shaderPaint)

        // Optional outer glow halo when edgeGlowIntensity > 0
        if (config.edgeStrokeEnabled && config.edgeGlowIntensity > 0.1f) {
            canvas.save()
            canvas.concat(transformMatrix)
            val glowPaint = Paint(basePaint).apply {
                style = Paint.Style.STROKE
                strokeWidth = (1.5f * density)
                color = Color.argb((overallAlpha * (config.edgeGlowIntensity * 55f).coerceAtMost(140f)).roundToInt(), 255, 255, 255)
                maskFilter = BlurMaskFilter(config.edgeGlowIntensity * 5f * density, BlurMaskFilter.Blur.OUTER)
            }
            canvas.drawText(timeText, x, y, glowPaint)
            canvas.restore()
        }

        frostedBg.recycle()
        maskBitmap.recycle()
        edgeBitmap.recycle()
    }

    private fun drawFallbackLiquidGlassClock(
        canvas: Canvas,
        canvasWidth: Int,
        canvasHeight: Int,
        density: Float,
        timeText: String,
        x: Float,
        y: Float,
        transformMatrix: Matrix,
        basePaint: Paint,
        config: WallpaperConfig,
        backgroundBitmap: Bitmap?,
        overallAlpha: Int
    ) {
        val interiorLayer = canvas.saveLayer(0f, 0f, canvasWidth.toFloat(), canvasHeight.toFloat(), null)
        canvas.save()
        canvas.concat(transformMatrix)
        val maskPaint = Paint(basePaint).apply {
            color = Color.WHITE
            alpha = overallAlpha
        }
        canvas.drawText(timeText, x, y, maskPaint)
        canvas.restore()

        val srcInPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        }

        if (backgroundBitmap != null) {
            val amount = if (config.atmosphericDepthEnabled) config.atmosphericAmount.coerceIn(0f, 1f) else 0.35f
            val atmosOpacity = if (config.atmosphericDepthEnabled) config.atmosphericOpacity.coerceIn(0f, 1f) else 0.8f
            val luma = if (config.atmosphericDepthEnabled) config.atmosphericLuma.coerceIn(0.5f, 4f) else 1.25f

            val blurFactor = (1f + amount * 5f).roundToInt().coerceAtLeast(1)
            val smallW = (canvasWidth / blurFactor).coerceAtLeast(32)
            val smallH = (canvasHeight / blurFactor).coerceAtLeast(32)
            val blurredBg = Bitmap.createScaledBitmap(backgroundBitmap, smallW, smallH, true)

            srcInPaint.colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setScale(luma, luma, luma, 1f) })
            srcInPaint.alpha = (atmosOpacity * overallAlpha).roundToInt().coerceIn(0, 255)
            canvas.drawBitmap(blurredBg, Rect(0, 0, blurredBg.width, blurredBg.height), Rect(0, 0, canvasWidth, canvasHeight), srcInPaint)
            blurredBg.recycle()
        } else {
            srcInPaint.color = Color.argb((overallAlpha * 0.3f).roundToInt(), 255, 255, 255)
            canvas.drawRect(0f, 0f, canvasWidth.toFloat(), canvasHeight.toFloat(), srcInPaint)
        }
        canvas.restoreToCount(interiorLayer)

        if (config.edgeStrokeEnabled) {
            canvas.save()
            canvas.concat(transformMatrix)
            val rimPaint = Paint(basePaint).apply {
                style = Paint.Style.STROKE
                strokeWidth = (1.4f * density)
                strokeJoin = Paint.Join.ROUND
                color = Color.argb((overallAlpha * 0.85f).roundToInt(), 255, 255, 255)
            }
            canvas.drawText(timeText, x, y, rimPaint)
            canvas.restore()
        }
    }
}
