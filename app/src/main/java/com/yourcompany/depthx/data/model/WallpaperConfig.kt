package com.yourcompany.depthx.data.model

import android.content.Context
import kotlinx.serialization.Serializable

/**
 * Configuration for the depth wallpaper clock, effects, transforms, and date widget.
 * Also persisted to SharedPreferences ("wallpaper_config") for the Live Wallpaper Service.
 */
@Serializable
data class WallpaperConfig(
    // Basics
    val fontSize: Float = 0.24f,
    val horizontalPos: Float = 0.48f,
    val verticalPos: Float = 0.24f,

    // Typography
    val clockFormat: String = "HH:MM",
    val is24HourFormat: Boolean = false,
    val fontColor: Int = -1, // 0xFFFFFFFF in signed ARGB Int
    val fontFamily: String = "Roboto",
    val letterSpacing: Float = 0.0f,
    val secondaryColor: Int? = null,

    // Effects
    val textOpacity: Float = 1.0f,
    val shadowEnabled: Boolean = true,
    val strokeEnabled: Boolean = false,
    val edgeStrokeEnabled: Boolean = false,
    val atmosphericDepthEnabled: Boolean = false,
    val liquidGlassClockEnabled: Boolean = false,
    val edgeWidth: Float = 8.0f,
    val edgeGlowIntensity: Float = 0.5f,
    val edgeLuma: Float = 2.5f,
    val atmosphericOpacity: Float = 1.0f,
    val atmosphericAmount: Float = 1.0f,
    val atmosphericLuma: Float = 2.0f,
    val depthMode: String = "Standard",

    // Transform
    val rotation: Float = 0.0f,
    val stretch: Float = 1.0f,
    val horizontalSkew: Float = 0.0f,
    val verticalSkew: Float = 0.0f,
    val bottomSkewH: Float = 0.0f,
    val leftSkew: Float = 0.0f,

    // File paths (populated when saved to Live Wallpaper prefs)
    val backgroundPath: String? = null,
    val foregroundPath: String? = null,

    // Date Widget
    val showDate: Boolean = false,
    val dateFontSize: Float = 0.034f,
    val dateHorizontalPos: Float = 0.50f,
    val dateVerticalPos: Float = 0.205f,
    val dateColor: Int = -1, // 0xFFFFFFFF
    val dateFormat: String = "EEE, MMM dd",
    val dateAllCaps: Boolean = true,
    val dateBold: Boolean = false,
    val dateLiquidGlassEnabled: Boolean = true
) {
    fun saveToSharedPreferences(
        context: Context,
        backgroundImagePath: String? = backgroundPath,
        foregroundImagePath: String? = foregroundPath
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putFloat("fontSize", fontSize)
            putFloat("horizontalPos", horizontalPos)
            putFloat("verticalPos", verticalPos)

            putString("clockFormat", clockFormat)
            putBoolean("is24HourFormat", is24HourFormat)
            putString("fontFamily", fontFamily)
            putInt("fontColor", fontColor)

            putFloat("letterSpacing", letterSpacing)
            putFloat("textOpacity", textOpacity)

            putBoolean("shadowEnabled", shadowEnabled)
            putBoolean("strokeEnabled", strokeEnabled)
            putBoolean("edgeStrokeEnabled", edgeStrokeEnabled)
            putBoolean("atmosphericDepthEnabled", atmosphericDepthEnabled)
            putBoolean("liquidGlassClockEnabled", liquidGlassClockEnabled)
            putFloat("edgeWidth", edgeWidth)
            putFloat("edgeGlowIntensity", edgeGlowIntensity)
            putFloat("edgeLuma", edgeLuma)
            putFloat("atmosphericOpacity", atmosphericOpacity)
            putFloat("atmosphericAmount", atmosphericAmount)
            putFloat("atmosphericLuma", atmosphericLuma)

            putFloat("rotation", rotation)
            putFloat("stretch", stretch)
            putFloat("horizontalSkew", horizontalSkew)
            putFloat("verticalSkew", verticalSkew)
            putFloat("bottomSkewH", bottomSkewH)
            putFloat("leftSkew", leftSkew)

            putString("backgroundPath", backgroundImagePath)
            putString("foregroundPath", foregroundImagePath)

            putBoolean("showDate", showDate)
            putFloat("dateFontSize", dateFontSize)
            putFloat("dateHorizontalPos", dateHorizontalPos)
            putFloat("dateVerticalPos", dateVerticalPos)
            putInt("dateColor", dateColor)
            putString("dateFormat", dateFormat)
            putBoolean("dateAllCaps", dateAllCaps)
            putBoolean("dateBold", dateBold)
            putBoolean("dateLiquidGlassEnabled", dateLiquidGlassEnabled)

            commit()
        }
    }

    companion object {
        const val PREFS_NAME = "wallpaper_config"

        fun fromSharedPreferences(context: Context): WallpaperConfig {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return WallpaperConfig(
                fontSize = prefs.getFloat("fontSize", 0.24f),
                horizontalPos = prefs.getFloat("horizontalPos", 0.48f),
                verticalPos = prefs.getFloat("verticalPos", 0.24f),
                clockFormat = prefs.getString("clockFormat", "HH:MM") ?: "HH:MM",
                is24HourFormat = prefs.getBoolean("is24HourFormat", false),
                fontFamily = prefs.getString("fontFamily", "Roboto") ?: "Roboto",
                fontColor = prefs.getInt("fontColor", -1),
                letterSpacing = prefs.getFloat("letterSpacing", 0.0f),
                textOpacity = prefs.getFloat("textOpacity", 1.0f),
                shadowEnabled = prefs.getBoolean("shadowEnabled", true),
                strokeEnabled = prefs.getBoolean("strokeEnabled", false),
                edgeStrokeEnabled = prefs.getBoolean("edgeStrokeEnabled", false),
                atmosphericDepthEnabled = prefs.getBoolean("atmosphericDepthEnabled", false),
                liquidGlassClockEnabled = prefs.getBoolean("liquidGlassClockEnabled", false),
                edgeWidth = prefs.getFloat("edgeWidth", 8.0f),
                edgeGlowIntensity = prefs.getFloat("edgeGlowIntensity", 0.5f),
                edgeLuma = prefs.getFloat("edgeLuma", 2.5f),
                atmosphericOpacity = prefs.getFloat("atmosphericOpacity", 1.0f),
                atmosphericAmount = prefs.getFloat("atmosphericAmount", 1.0f),
                atmosphericLuma = prefs.getFloat("atmosphericLuma", 2.0f),
                rotation = prefs.getFloat("rotation", 0.0f),
                stretch = prefs.getFloat("stretch", 1.0f),
                horizontalSkew = prefs.getFloat("horizontalSkew", 0.0f),
                verticalSkew = prefs.getFloat("verticalSkew", 0.0f),
                bottomSkewH = prefs.getFloat("bottomSkewH", 0.0f),
                leftSkew = prefs.getFloat("leftSkew", 0.0f),
                backgroundPath = prefs.getString("backgroundPath", null),
                foregroundPath = prefs.getString("foregroundPath", null),
                showDate = prefs.getBoolean("showDate", false),
                dateFontSize = prefs.getFloat("dateFontSize", 0.034f),
                dateHorizontalPos = prefs.getFloat("dateHorizontalPos", 0.50f),
                dateVerticalPos = prefs.getFloat("dateVerticalPos", 0.205f),
                dateColor = prefs.getInt("dateColor", -1),
                dateFormat = prefs.getString("dateFormat", "EEE, MMM dd") ?: "EEE, MMM dd",
                dateAllCaps = prefs.getBoolean("dateAllCaps", true),
                dateBold = prefs.getBoolean("dateBold", false),
                dateLiquidGlassEnabled = prefs.getBoolean("dateLiquidGlassEnabled", true)
            )
        }
    }
}
