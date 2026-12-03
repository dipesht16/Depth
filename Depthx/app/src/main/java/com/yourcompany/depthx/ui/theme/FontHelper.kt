package com.yourcompany.depthx.ui.theme

import android.content.Context
import android.graphics.Typeface
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.yourcompany.depthx.R

object FontHelper {

    val allFonts = listOf(
        "Roboto",
        "Outfit",
        "Inter",
        "Lilita One",
        "Rubik",
        "New York Heavy",
        "New York Semibold",
        "SF Pro Semibold",
        "SF Pro Display",
        "SF Pro Rounded",
        "SF Pro Soft",
        "SF Pro Stencil",
        "SF Pro Rails",
        "SF Pro Mono"
    )

    private val localAssetMap = mapOf(
        "New York Heavy" to "fonts/NewYork-Heavy.otf",
        "New York Semibold" to "fonts/NewYork-Semibold.otf",
        "SF Pro Rails" to "fonts/SFPro-Semibold-Rails.otf",
        "SF Pro Rounded" to "fonts/SFPro-Semibold-Rounded.otf",
        "SF Pro Soft" to "fonts/SFPro-Semibold-Soft.otf",
        "SF Pro Stencil" to "fonts/SFPro-Semibold-Stencil.otf",
        "SF Pro Semibold" to "fonts/SFPro-Semibold.otf",
        "SF Pro Display" to "fonts/SFProDisplay-Bold.otf",
        "SF Pro Mono" to "fonts/SFMono-Bold.otf"
    )

    private val googleFontProvider by lazy {
        GoogleFont.Provider(
            providerAuthority = "com.google.android.gms.fonts",
            providerPackage = "com.google.android.gms",
            certificates = R.array.com_google_android_gms_fonts_certs
        )
    }

    private val typefaceCache = mutableMapOf<String, Typeface>()
    private val composeFontCache = mutableMapOf<String, FontFamily>()

    fun getTypeface(context: Context, fontName: String): Typeface {
        typefaceCache[fontName]?.let { return it }
        val tf = try {
            val assetPath = localAssetMap[fontName]
            if (assetPath != null) {
                Typeface.createFromAsset(context.applicationContext.assets, assetPath)
            } else {
                when (fontName) {
                    "Default", "Roboto", "Outfit" -> Typeface.create("sans-serif", Typeface.BOLD)
                    "Inter" -> Typeface.create("sans-serif-condensed", Typeface.BOLD)
                    "Lilita One" -> Typeface.create("sans-serif-black", Typeface.BOLD)
                    "Rubik" -> Typeface.create("sans-serif-medium", Typeface.BOLD)
                    else -> Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
            }
        } catch (_: Exception) {
            Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        typefaceCache[fontName] = tf
        return tf
    }

    fun getComposeFontFamily(context: Context, fontName: String): FontFamily {
        composeFontCache[fontName]?.let { return it }
        val family = try {
            if (localAssetMap.containsKey(fontName)) {
                FontFamily(getTypeface(context, fontName))
            } else if (fontName == "Roboto") {
                FontFamily.Default
            } else {
                val googleFont = GoogleFont(fontName)
                FontFamily(
                    Font(googleFont = googleFont, fontProvider = googleFontProvider, weight = FontWeight.Bold),
                    Font(googleFont = googleFont, fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
                    Font(googleFont = googleFont, fontProvider = googleFontProvider, weight = FontWeight.Normal)
                )
            }
        } catch (_: Exception) {
            FontFamily(getTypeface(context, fontName))
        }
        composeFontCache[fontName] = family
        return family
    }
}
