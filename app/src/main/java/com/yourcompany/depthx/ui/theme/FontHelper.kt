package com.yourcompany.depthx.ui.theme

import android.content.Context
import android.graphics.Typeface
import android.util.LruCache
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.yourcompany.depthx.R

enum class FontCategory(val label: String) {
    ALL("All"),
    FAVORITES("Favorites"),
    TALL("Tall Font"),
    APPLE("Apple / SF"),
    FAMILIES("Multi-Style"),
    DISPLAY("Display"),
    SYSTEM("System & Google")
}

data class FontVariant(
    val id: String,
    val label: String,
    val assetPath: String?
)

data class FontFamilyGroup(
    val familyName: String,
    val category: FontCategory,
    val variants: List<FontVariant>
) {
    val defaultVariant: FontVariant get() = variants.first()
}

object FontHelper {

    private val legacyAssetMap = mapOf(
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

    private val legacyIdByAssetPath: Map<String, String> =
        legacyAssetMap.entries.associate { (k, v) -> v to k }

    private val googleFontNames = listOf(
        "Roboto",
        "Outfit",
        "Inter",
        "Lilita One",
        "Rubik"
    )

    private val googleFontProvider by lazy {
        GoogleFont.Provider(
            providerAuthority = "com.google.android.gms.fonts",
            providerPackage = "com.google.android.gms",
            certificates = R.array.com_google_android_gms_fonts_certs
        )
    }

    private const val PREFS_NAME = "depthx_font_prefs"
    private const val KEY_FAVORITE_FONTS = "favorite_fonts"

    fun getFavoriteFontIds(context: Context): Set<String> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_FAVORITE_FONTS, emptySet())?.toSet() ?: emptySet()
    }

    fun toggleFavoriteFamily(
        context: Context,
        family: FontFamilyGroup,
        activeVariantId: String
    ): Set<String> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = (prefs.getStringSet(KEY_FAVORITE_FONTS, emptySet()) ?: emptySet()).toMutableSet()
        val familyVariantIds = family.variants.map { it.id }.toSet()
        val alreadyFavorited = current.any { it in familyVariantIds }
        if (alreadyFavorited) {
            current.removeAll(familyVariantIds)
        } else {
            current.add(activeVariantId)
        }
        prefs.edit().putStringSet(KEY_FAVORITE_FONTS, current).apply()
        return current.toSet()
    }

    private val typefaceCache = LruCache<String, Typeface>(48)
    private val composeFontCache = LruCache<String, FontFamily>(48)

    @Volatile
    private var cachedCatalog: List<FontFamilyGroup>? = null

    fun getFontCatalog(context: Context): List<FontFamilyGroup> {
        cachedCatalog?.let { return it }
        synchronized(this) {
            cachedCatalog?.let { return it }
            val built = buildCatalog(context.applicationContext)
            cachedCatalog = built
            return built
        }
    }

    fun findFamilyForFontId(context: Context, fontId: String): FontFamilyGroup? {
        val catalog = getFontCatalog(context)
        return catalog.firstOrNull { group ->
            group.variants.any { it.id == fontId }
        }
    }

    private fun buildCatalog(context: Context): List<FontFamilyGroup> {
        val assetFiles = collectFontAssets(context, "fonts")
            .sortedBy { it.lowercase() }

        val grouped = linkedMapOf<String, MutableList<Pair<String, String>>>()
        val tallGrouped = linkedMapOf<String, MutableList<Pair<String, String>>>()

        for (assetPath in assetFiles) {
            val fileName = assetPath.substringAfterLast('/')
            val (family, variant) = classifyFontFile(fileName)
            if (assetPath.startsWith("fonts/tall/", ignoreCase = true)) {
                tallGrouped.getOrPut(family) { mutableListOf() }.add(variant to assetPath)
            } else {
                grouped.getOrPut(family) { mutableListOf() }.add(variant to assetPath)
            }
        }

        val groups = mutableListOf<FontFamilyGroup>()

        // 1. System / Google fonts first
        for (name in googleFontNames) {
            groups.add(
                FontFamilyGroup(
                    familyName = name,
                    category = FontCategory.SYSTEM,
                    variants = listOf(FontVariant(id = name, label = "Bold", assetPath = null))
                )
            )
        }

        // 2. Apple / SF families next
        val appleFamilies = listOf("New York", "SF Pro", "SF Mono")
        for (appleName in appleFamilies) {
            val items = grouped.remove(appleName) ?: continue
            groups.add(
                FontFamilyGroup(
                    familyName = appleName,
                    category = FontCategory.APPLE,
                    variants = items.toVariants()
                )
            )
        }

        // 3. Multi-style families, then single-style display fonts
        val multiStyleGroups = mutableListOf<FontFamilyGroup>()
        val singleStyleGroups = mutableListOf<FontFamilyGroup>()

        for ((family, items) in grouped) {
            val variants = items.toVariants()
            if (variants.size > 1) {
                multiStyleGroups.add(
                    FontFamilyGroup(
                        familyName = family,
                        category = FontCategory.FAMILIES,
                        variants = variants
                    )
                )
            } else {
                singleStyleGroups.add(
                    FontFamilyGroup(
                        familyName = family,
                        category = FontCategory.DISPLAY,
                        variants = variants
                    )
                )
            }
        }

        groups.addAll(multiStyleGroups.sortedBy { it.familyName.lowercase() })
        groups.addAll(singleStyleGroups.sortedBy { it.familyName.lowercase() })

        // 4. Tall Font subfamily (from assets/fonts/tall/)
        val tallGroups = tallGrouped.entries.map { (family, items) ->
            FontFamilyGroup(
                familyName = family,
                category = FontCategory.TALL,
                variants = items.toVariants(dedupeByLabel = true)
            )
        }.sortedBy { it.familyName.lowercase() }
        groups.addAll(tallGroups)

        return groups
    }

    private fun List<Pair<String, String>>.toVariants(dedupeByLabel: Boolean = false): List<FontVariant> {
        val sorted = if (dedupeByLabel) {
            // Prefer .otf over .ttf when both exist for the same variant label
            sortedBy { if (it.second.endsWith(".otf", ignoreCase = true)) 0 else 1 }
                .distinctBy { it.first.lowercase() }
        } else {
            this
        }
        return sorted.map { (variantLabel, assetPath) ->
            val id = legacyIdByAssetPath[assetPath] ?: assetPath
            FontVariant(id = id, label = variantLabel, assetPath = assetPath)
        }.distinctBy { it.id }
    }

    private fun collectFontAssets(context: Context, dir: String): List<String> {
        val result = mutableListOf<String>()
        val entries = try {
            context.assets.list(dir) ?: emptyArray()
        } catch (_: Exception) {
            emptyArray()
        }
        for (entry in entries) {
            val fullPath = "$dir/$entry"
            val lower = entry.lowercase()
            if (lower.endsWith(".otf") || lower.endsWith(".ttf")) {
                result.add(fullPath)
            } else if (!entry.contains('.')) {
                result.addAll(collectFontAssets(context, fullPath))
            }
        }
        return result
    }

    private fun classifyFontFile(fileName: String): Pair<String, String> {
        val base = fileName.substringBeforeLast('.')

        // Known multi-variant families
        return when {
            base.startsWith("SFProDisplay-", ignoreCase = true) ->
                "SF Pro" to base.substringAfter('-').ifBlank { "Regular" }
            base.startsWith("SFPro-Semibold-", ignoreCase = true) ->
                "SF Pro" to base.substringAfterLast('-')
            base.equals("SFPro-Semibold", ignoreCase = true) ->
                "SF Pro" to "Semibold"
            base.startsWith("SFMono-", ignoreCase = true) ->
                "SF Mono" to base.substringAfter('-')
            base.startsWith("NewYork-", ignoreCase = true) ->
                "New York" to base.substringAfter('-')
            base.startsWith("SamsungSans-", ignoreCase = true) ->
                "Samsung Sans" to base.substringAfter('-')
            base.startsWith("NeueRemanGt-", ignoreCase = true) ->
                "Neue Reman Gt" to formatCamelVariant(base.substringAfter('-'))
            base.startsWith("Drover", ignoreCase = true) -> {
                val withoutRandom = stripRandomSuffix(base)
                val suffix = withoutRandom.removePrefix("Drover").trim('-', ' ')
                "Drover" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Philosopher", ignoreCase = true) -> {
                val suffix = base.removePrefix("Philosopher").trim('-', ' ')
                "Philosopher" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Classic")
            }
            base.startsWith("Besonda ", ignoreCase = true) ->
                "Besonda" to base.substringAfter(' ')
            base.startsWith("Bohme", ignoreCase = true) -> {
                val suffix = base.removePrefix("Bohme").trim('-', ' ')
                "Bohme" to (suffix.ifBlank { "Regular" })
            }
            base.startsWith("Delphine", ignoreCase = true) ->
                "Delphine" to base.substringAfterLast('-').trim().ifBlank { "Regular" }
            base.startsWith("ForTheWorld", ignoreCase = true) -> {
                val withoutRandom = stripRandomSuffix(base)
                val suffix = withoutRandom.removePrefix("ForTheWorld").trim('-', ' ')
                "For The World" to (suffix.ifBlank { "Regular" })
            }
            base.startsWith("friz-quadrata-", ignoreCase = true) -> {
                val variant = if (base.contains("bold-italic", ignoreCase = true)) "Bold Italic" else "Regular"
                "Friz Quadrata" to variant
            }
            base.startsWith("ZtChintzy", ignoreCase = true) -> {
                val withoutRandom = stripRandomSuffix(base)
                val suffix = withoutRandom.removePrefix("ZtChintzy").trim('-', ' ')
                "Zt Chintzy" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Heavy")
            }
            // Tall font multi-variant families
            base.startsWith("AlienLeagueIi", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("AlienLeagueIi").trim('-', ' ')
                "Alien League II" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("AlienLeague", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("AlienLeague").trim('-', ' ')
                "Alien League" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Bignoodletitling", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Bignoodletitling").trim('-', ' ')
                "Big Noodle Titling" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Brande", ignoreCase = true) && !base.startsWith("Brandel", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Brande").trim('-', ' ')
                "Brande" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Caledo", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Caledo").trim('-', ' ')
                "Caledo" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("CondeSans", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("CondeSans").trim('-', ' ')
                "Conde Sans" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Delirium", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Delirium").trim('-', ' ')
                "Delirium" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("GwGearly", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base)
                    .removePrefix("GwGearly")
                    .removeSuffix("Trial")
                    .trim('-', ' ')
                "Gw Gearly" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Happygraduation", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Happygraduation").trim('-', ' ')
                "Happy Graduation" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Ignotum", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Ignotum").trim('-', ' ')
                "Ignotum" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Northway", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Northway").trim('-', ' ')
                "Northway" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Scantype", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base)
                    .removePrefix("Scantype")
                    .removeSuffix("PersonalUse")
                    .trim('-', ' ')
                "Scantype" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Skyrange", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Skyrange").trim('-', ' ')
                "Skyrange" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Twinster", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Twinster").trim('-', ' ')
                "Twinster" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            base.startsWith("Zurich", ignoreCase = true) -> {
                val suffix = stripRandomSuffix(base).removePrefix("Zurich").trim('-', ' ')
                "Zurich" to (suffix.takeIf { it.isNotBlank() }?.let(::formatCamelVariant) ?: "Regular")
            }
            else -> {
                val cleaned = cleanDisplayName(base)
                cleaned to "Regular"
            }
        }
    }

    private fun stripRandomSuffix(name: String): String {
        // Many font files from marketplaces have a 5-char random hash suffix like "-j9Z5y" or "-6Rejg"
        val dashIdx = name.lastIndexOf('-')
        if (dashIdx > 0) {
            val tail = name.substring(dashIdx + 1)
            val isHash = tail.length in 4..6 && tail.any { it.isDigit() } && tail.any { it.isLetter() }
            if (isHash) {
                return name.substring(0, dashIdx)
            }
        }
        return name
    }

    private fun formatCamelVariant(raw: String): String {
        return raw
            .replace(Regex("([a-z])([A-Z])"), "$1 $2")
            .replace(Regex("([0-9])([A-Z])"), "$1 $2")
            .replace('_', ' ')
            .replace('-', ' ')
            .trim()
    }

    private fun cleanDisplayName(raw: String): String {
        val noHash = stripRandomSuffix(raw)
        return formatCamelVariant(noHash)
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun getTypeface(context: Context, fontName: String): Typeface {
        typefaceCache.get(fontName)?.let { return it }
        val tf = try {
            val assetPath = when {
                legacyAssetMap.containsKey(fontName) -> legacyAssetMap[fontName]
                fontName.startsWith("fonts/") -> fontName
                else -> null
            }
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
        typefaceCache.put(fontName, tf)
        return tf
    }

    fun getComposeFontFamily(context: Context, fontName: String): FontFamily {
        composeFontCache.get(fontName)?.let { return it }
        val family = try {
            if (legacyAssetMap.containsKey(fontName) || fontName.startsWith("fonts/")) {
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
        composeFontCache.put(fontName, family)
        return family
    }
}
