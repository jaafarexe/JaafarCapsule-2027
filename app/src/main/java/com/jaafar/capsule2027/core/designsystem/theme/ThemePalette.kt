package com.jaafar.capsule2027.core.designsystem.theme

import androidx.compose.ui.graphics.Color

enum class ThemeCategory(val arabicLabel: String) {
    MODERN("عصري"),
    ARABIC("عربي"),
    WESTERN("غربي"),
    EASTERN("شرقي"),
    DIVINE("إلاهي")
}

enum class AppearanceMode(val id: String, val arabicLabel: String) {
    DARK("DARK", "داكن"),
    LIGHT("LIGHT", "نهاري"),
    SYSTEM("SYSTEM", "تلقائي");

    companion object {
        fun fromId(id: String): AppearanceMode = entries.firstOrNull { it.id == id } ?: DARK
    }
}

enum class BlackSurfaceMode(val id: String, val arabicLabel: String) {
    STANDARD("STANDARD", "أسود عادي"),
    OLED("OLED", "أوليد OLED"),
    MATTE_DEAD("MATTE_DEAD", "أسود ميت");

    companion object {
        fun fromId(id: String): BlackSurfaceMode = entries.firstOrNull { it.id == id } ?: MATTE_DEAD
    }
}

/**
 * Pure Kotlin ARGB definitions so WCAG contrast can be verified in plain JVM unit tests
 * across all 15 palettes × (3 dark black modes + 1 warm pearl light mode) = 60 combinations.
 */
data class PaletteSeed(
    val id: String,
    val arabicName: String,
    val category: ThemeCategory,
    // Primary metal/gemstone accent for dark surfaces (high contrast, restrained luxury)
    val accentDarkHex: Long,
    val onAccentDarkHex: Long,
    // Primary accent for light warm pearl surfaces (deepened for WCAG ≥ 4.5:1 legibility)
    val accentLightHex: Long,
    val onAccentLightHex: Long,
    // Secondary subtle orb / shimmer tint
    val orbPrimaryHex: Long,
    val orbSecondaryHex: Long,
    // Subtle cultural hue tint for Standard Dark background
    val standardDarkStartHex: Long,
    val standardDarkMidHex: Long,
    val standardDarkEndHex: Long,
    // Subtle warm alabaster-pearl background (2-4% hue tint) for Light mode
    val lightStartHex: Long,
    val lightMidHex: Long,
    val lightEndHex: Long
)

data class CapsuleColorTokens(
    val paletteId: String,
    val isDark: Boolean,
    val blackSurfaceMode: BlackSurfaceMode,
    val bgStart: Color,
    val bgMiddle: Color,
    val bgEnd: Color,
    val glowOrbPrimary: Color,
    val glowOrbSecondary: Color,
    val glassTint: Color,
    val glassTintFallback: Color,
    val glassElevated: Color,
    val borderHighlight: Color,
    val borderShadow: Color,
    val primaryAccent: Color,
    val onPrimaryAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val lockedBadgeFill: Color,
    val dangerColor: Color,
    val successColor: Color,
    val cardBorderAlpha: Float,
    val orbAlphaScale: Float,
    val isMatteFlat: Boolean,
    val isOled: Boolean
)

object ThemeCatalog {
    val palettes: List<PaletteSeed> = listOf(
        // 1. Modern (عصري)
        PaletteSeed(
            id = "OBSIDIAN",
            arabicName = "تيتانيوم أوبسيديان",
            category = ThemeCategory.MODERN,
            accentDarkHex = 0xFF8FD8E8,
            onAccentDarkHex = 0xFF061317,
            accentLightHex = 0xFF0F2C38,
            onAccentLightHex = 0xFFF8FAFC,
            orbPrimaryHex = 0xFF5D8AA0,
            orbSecondaryHex = 0xFF7B8594,
            standardDarkStartHex = 0xFF0A0C10,
            standardDarkMidHex = 0xFF101319,
            standardDarkEndHex = 0xFF171B24,
            lightStartHex = 0xFFF5F7FA,
            lightMidHex = 0xFFECEFF4,
            lightEndHex = 0xFFE2E7EE
        ),
        PaletteSeed(
            id = "TITANIUM",
            arabicName = "فضة فولاذية",
            category = ThemeCategory.MODERN,
            accentDarkHex = 0xFFD9DEE6,
            onAccentDarkHex = 0xFF0D0F12,
            accentLightHex = 0xFF1E242E,
            onAccentLightHex = 0xFFF8FAFC,
            orbPrimaryHex = 0xFF94A3B8,
            orbSecondaryHex = 0xFF64748B,
            standardDarkStartHex = 0xFF0D0F12,
            standardDarkMidHex = 0xFF14171D,
            standardDarkEndHex = 0xFF1C2029,
            lightStartHex = 0xFFF7F8FA,
            lightMidHex = 0xFFEEF0F4,
            lightEndHex = 0xFFE4E7ED
        ),
        PaletteSeed(
            id = "GRAPHITE",
            arabicName = "غرافيت بلاتيني",
            category = ThemeCategory.MODERN,
            accentDarkHex = 0xFFCBD5E1,
            onAccentDarkHex = 0xFF0B0D10,
            accentLightHex = 0xFF27303F,
            onAccentLightHex = 0xFFF8FAFC,
            orbPrimaryHex = 0xFF6B7280,
            orbSecondaryHex = 0xFF475569,
            standardDarkStartHex = 0xFF0E0F12,
            standardDarkMidHex = 0xFF15171C,
            standardDarkEndHex = 0xFF1D2027,
            lightStartHex = 0xFFF6F6F7,
            lightMidHex = 0xFFEDEDEF,
            lightEndHex = 0xFFE3E4E8
        ),

        // 2. Arabic (عربي)
        PaletteSeed(
            id = "DAMASCUS_GOLD",
            arabicName = "ذهب دمشقي",
            category = ThemeCategory.ARABIC,
            accentDarkHex = 0xFFE3BE72,
            onAccentDarkHex = 0xFF171104,
            accentLightHex = 0xFF7A5612,
            onAccentLightHex = 0xFFFFFBEB,
            orbPrimaryHex = 0xFFD4A24C,
            orbSecondaryHex = 0xFF8C6B30,
            standardDarkStartHex = 0xFF120E08,
            standardDarkMidHex = 0xFF1A140B,
            standardDarkEndHex = 0xFF231B0E,
            lightStartHex = 0xFFFAF7F0,
            lightMidHex = 0xFFF4EDE0,
            lightEndHex = 0xFFECE2D0
        ),
        PaletteSeed(
            id = "DAMASK_ROSE",
            arabicName = "وردة الشام",
            category = ThemeCategory.ARABIC,
            accentDarkHex = 0xFFE5A3B3,
            onAccentDarkHex = 0xFF1C0A10,
            accentLightHex = 0xFF87364A,
            onAccentLightHex = 0xFFFFF5F7,
            orbPrimaryHex = 0xFFBE647B,
            orbSecondaryHex = 0xFF8E5B69,
            standardDarkStartHex = 0xFF140B0E,
            standardDarkMidHex = 0xFF1D1015,
            standardDarkEndHex = 0xFF26161C,
            lightStartHex = 0xFFFBF5F6,
            lightMidHex = 0xFFF4E9EC,
            lightEndHex = 0xFFEBDBE0
        ),
        PaletteSeed(
            id = "OUD_AMBER",
            arabicName = "عود عنبري",
            category = ThemeCategory.ARABIC,
            accentDarkHex = 0xFFDFA065,
            onAccentDarkHex = 0xFF190E05,
            accentLightHex = 0xFF7F4716,
            onAccentLightHex = 0xFFFFF7ED,
            orbPrimaryHex = 0xFFC2783A,
            orbSecondaryHex = 0xFF7B4A23,
            standardDarkStartHex = 0xFF120C07,
            standardDarkMidHex = 0xFF1B120A,
            standardDarkEndHex = 0xFF25190E,
            lightStartHex = 0xFFFAF5EF,
            lightMidHex = 0xFFF3E9DE,
            lightEndHex = 0xFFEADCCE
        ),

        // 3. Western (غربي)
        PaletteSeed(
            id = "SAPPHIRE",
            arabicName = "ياقوت الأطلسي",
            category = ThemeCategory.WESTERN,
            accentDarkHex = 0xFF7AB2F7,
            onAccentDarkHex = 0xFF06101F,
            accentLightHex = 0xFF1A4B8A,
            onAccentLightHex = 0xFFF0F6FF,
            orbPrimaryHex = 0xFF3A73C9,
            orbSecondaryHex = 0xFF5A65B8,
            standardDarkStartHex = 0xFF070C18,
            standardDarkMidHex = 0xFF0D1528,
            standardDarkEndHex = 0xFF131E38,
            lightStartHex = 0xFFF4F7FC,
            lightMidHex = 0xFFE9EFF8,
            lightEndHex = 0xFFDDE6F4
        ),
        PaletteSeed(
            id = "BORDEAUX",
            arabicName = "بوردو باريسي",
            category = ThemeCategory.WESTERN,
            accentDarkHex = 0xFFD8949E,
            onAccentDarkHex = 0xFF1A080C,
            accentLightHex = 0xFF6E2433,
            onAccentLightHex = 0xFFFFF1F3,
            orbPrimaryHex = 0xFF8F3448,
            orbSecondaryHex = 0xFF6D3D47,
            standardDarkStartHex = 0xFF14090C,
            standardDarkMidHex = 0xFF1E0E13,
            standardDarkEndHex = 0xFF28141A,
            lightStartHex = 0xFFFAF4F5,
            lightMidHex = 0xFFF2E8EA,
            lightEndHex = 0xFFE8DADF
        ),
        PaletteSeed(
            id = "NORDIC_SLATE",
            arabicName = "أردواز إسكندنافي",
            category = ThemeCategory.WESTERN,
            accentDarkHex = 0xFFA3C1D4,
            onAccentDarkHex = 0xFF091218,
            accentLightHex = 0xFF2C4D61,
            onAccentLightHex = 0xFFF4F8FB,
            orbPrimaryHex = 0xFF5B7D92,
            orbSecondaryHex = 0xFF708290,
            standardDarkStartHex = 0xFF0A1014,
            standardDarkMidHex = 0xFF111A21,
            standardDarkEndHex = 0xFF18242E,
            lightStartHex = 0xFFF4F7F9,
            lightMidHex = 0xFFE9EFF3,
            lightEndHex = 0xFFDDE6EC
        ),

        // 4. Eastern (شرقي)
        PaletteSeed(
            id = "KYOTO_JADE",
            arabicName = "يشْب كيوتو",
            category = ThemeCategory.EASTERN,
            accentDarkHex = 0xFF80CBB2,
            onAccentDarkHex = 0xFF051510,
            accentLightHex = 0xFF1D5E49,
            onAccentLightHex = 0xFFECFDF5,
            orbPrimaryHex = 0xFF3F9478,
            orbSecondaryHex = 0xFF4A7B73,
            standardDarkStartHex = 0xFF06120E,
            standardDarkMidHex = 0xFF0C1D17,
            standardDarkEndHex = 0xFF122820,
            lightStartHex = 0xFFF3F8F6,
            lightMidHex = 0xFFE7F1ED,
            lightEndHex = 0xFFDBE9E3
        ),
        PaletteSeed(
            id = "VERMILION",
            arabicName = "قرمزي إمبراطوري",
            category = ThemeCategory.EASTERN,
            accentDarkHex = 0xFFE88F82,
            onAccentDarkHex = 0xFF1D0906,
            accentLightHex = 0xFF8A2B1F,
            onAccentLightHex = 0xFFFFF3F1,
            orbPrimaryHex = 0xFFC24F40,
            orbSecondaryHex = 0xFF945345,
            standardDarkStartHex = 0xFF140A08,
            standardDarkMidHex = 0xFF1E0F0C,
            standardDarkEndHex = 0xFF281511,
            lightStartHex = 0xFFFAF5F3,
            lightMidHex = 0xFFF4E9E5,
            lightEndHex = 0xFFEBDCD7
        ),
        PaletteSeed(
            id = "SUMI_INDIGO",
            arabicName = "نيلي الخزف",
            category = ThemeCategory.EASTERN,
            accentDarkHex = 0xFF96AEE0,
            onAccentDarkHex = 0xFF080E1C,
            accentLightHex = 0xFF263B6E,
            onAccentLightHex = 0xFFF2F5FC,
            orbPrimaryHex = 0xFF4A6299,
            orbSecondaryHex = 0xFF606C8A,
            standardDarkStartHex = 0xFF080C15,
            standardDarkMidHex = 0xFF0E1422,
            standardDarkEndHex = 0xFF151E30,
            lightStartHex = 0xFFF4F6FA,
            lightMidHex = 0xFFE8EDF5,
            lightEndHex = 0xFFDCE3EE
        ),

        // 5. Divine / Celestial (إلاهي)
        PaletteSeed(
            id = "CELESTIAL_NUR",
            arabicName = "نور سماوي",
            category = ThemeCategory.DIVINE,
            accentDarkHex = 0xFFF2D99B,
            onAccentDarkHex = 0xFF1A1405,
            accentLightHex = 0xFF6E5314,
            onAccentLightHex = 0xFFFFFCF2,
            orbPrimaryHex = 0xFFE0BE6E,
            orbSecondaryHex = 0xFFA6B4CC,
            standardDarkStartHex = 0xFF0D0D12,
            standardDarkMidHex = 0xFF15141B,
            standardDarkEndHex = 0xFF1E1C25,
            lightStartHex = 0xFFFBF9F3,
            lightMidHex = 0xFFF5F0E3,
            lightEndHex = 0xFFECE5D3
        ),
        PaletteSeed(
            id = "AURORA",
            arabicName = "شفق قدسي",
            category = ThemeCategory.DIVINE,
            accentDarkHex = 0xFFC7A4F5,
            onAccentDarkHex = 0xFF12081F,
            accentLightHex = 0xFF5A338C,
            onAccentLightHex = 0xFFFAF5FF,
            orbPrimaryHex = 0xFF8C5CC9,
            orbSecondaryHex = 0xFFB85C8F,
            standardDarkStartHex = 0xFF0E0817,
            standardDarkMidHex = 0xFF160E24,
            standardDarkEndHex = 0xFF211435,
            lightStartHex = 0xFFF7F4FB,
            lightMidHex = 0xFFEEE8F6,
            lightEndHex = 0xFFE4DCF0
        ),
        PaletteSeed(
            id = "EDEN_EMERALD",
            arabicName = "زمرد الفردوس",
            category = ThemeCategory.DIVINE,
            accentDarkHex = 0xFF6EE0BA,
            onAccentDarkHex = 0xFF04150F,
            accentLightHex = 0xFF115E46,
            onAccentLightHex = 0xFFECFDF5,
            orbPrimaryHex = 0xFF1AA87D,
            orbSecondaryHex = 0xFF2EB8A6,
            standardDarkStartHex = 0xFF04130E,
            standardDarkMidHex = 0xFF082018,
            standardDarkEndHex = 0xFF0D2B21,
            lightStartHex = 0xFFF2F9F6,
            lightMidHex = 0xFFE6F3EE,
            lightEndHex = 0xFFD9EBE4
        )
    )

    val defaultPalette: PaletteSeed = palettes.first()

    fun byId(id: String): PaletteSeed = palettes.firstOrNull { it.id == id } ?: defaultPalette

    fun byCategory(category: ThemeCategory): List<PaletteSeed> = palettes.filter { it.category == category }

    fun resolveTokens(
        paletteId: String,
        isDark: Boolean,
        blackSurfaceMode: BlackSurfaceMode
    ): CapsuleColorTokens {
        val seed = byId(paletteId)
        val accentDark = Color(seed.accentDarkHex)
        val orb1 = Color(seed.orbPrimaryHex)
        val orb2 = Color(seed.orbSecondaryHex)

        if (!isDark) {
            return CapsuleColorTokens(
                paletteId = seed.id,
                isDark = false,
                blackSurfaceMode = blackSurfaceMode,
                bgStart = Color(seed.lightStartHex),
                bgMiddle = Color(seed.lightMidHex),
                bgEnd = Color(seed.lightEndHex),
                glowOrbPrimary = orb1.copy(alpha = 0.14f),
                glowOrbSecondary = orb2.copy(alpha = 0.10f),
                glassTint = Color.White.copy(alpha = 0.72f),
                glassTintFallback = Color.White.copy(alpha = 0.90f),
                glassElevated = Color.White.copy(alpha = 0.84f),
                borderHighlight = Color.White.copy(alpha = 0.95f),
                borderShadow = Color(0xFF0F172A).copy(alpha = 0.10f),
                primaryAccent = Color(seed.accentLightHex),
                onPrimaryAccent = Color(seed.onAccentLightHex),
                textPrimary = Color(0xFF111318),
                textSecondary = Color(0xFF3E4452),
                lockedBadgeFill = Color(seed.accentLightHex).copy(alpha = 0.10f),
                dangerColor = Color(0xFFB91C1C),
                successColor = Color(0xFF0F6B4E),
                cardBorderAlpha = 0.95f,
                orbAlphaScale = 1f,
                isMatteFlat = false,
                isOled = false
            )
        }

        return when (blackSurfaceMode) {
            BlackSurfaceMode.OLED -> CapsuleColorTokens(
                paletteId = seed.id,
                isDark = true,
                blackSurfaceMode = BlackSurfaceMode.OLED,
                bgStart = Color(0xFF000000),
                bgMiddle = Color(0xFF000000),
                bgEnd = Color(0xFF000000),
                glowOrbPrimary = orb1.copy(alpha = 0.06f),
                glowOrbSecondary = orb2.copy(alpha = 0.04f),
                glassTint = Color(0xFF0B0C0E).copy(alpha = 0.86f),
                glassTintFallback = Color(0xFF0B0C0E).copy(alpha = 0.94f),
                glassElevated = Color(0xFF111215),
                borderHighlight = Color.White.copy(alpha = 0.16f),
                borderShadow = Color.White.copy(alpha = 0.06f),
                primaryAccent = accentDark,
                onPrimaryAccent = Color(seed.onAccentDarkHex),
                textPrimary = Color(0xFFF5F6F8),
                textSecondary = Color(0xFF9EA5B2),
                lockedBadgeFill = accentDark.copy(alpha = 0.14f),
                dangerColor = Color(0xFFF87171),
                successColor = Color(0xFF34D399),
                cardBorderAlpha = 0.14f,
                orbAlphaScale = 0.25f,
                isMatteFlat = false,
                isOled = true
            )

            BlackSurfaceMode.MATTE_DEAD -> CapsuleColorTokens(
                paletteId = seed.id,
                isDark = true,
                blackSurfaceMode = BlackSurfaceMode.MATTE_DEAD,
                // Signature "Dead Matte Carbon" — Linear / Apple Pro / Leica quiet flat luxury
                bgStart = Color(0xFF0B0B0C),
                bgMiddle = Color(0xFF0B0B0C),
                bgEnd = Color(0xFF0D0D0F),
                glowOrbPrimary = orb1.copy(alpha = 0.035f),
                glowOrbSecondary = orb2.copy(alpha = 0.02f),
                glassTint = Color(0xFF131316).copy(alpha = 0.90f),
                glassTintFallback = Color(0xFF131316).copy(alpha = 0.96f),
                glassElevated = Color(0xFF17171B),
                borderHighlight = Color.White.copy(alpha = 0.09f),
                borderShadow = Color.White.copy(alpha = 0.04f),
                primaryAccent = accentDark,
                onPrimaryAccent = Color(seed.onAccentDarkHex),
                textPrimary = Color(0xFFEDEDEF),
                textSecondary = Color(0xFF9498A1),
                lockedBadgeFill = Color.White.copy(alpha = 0.07f),
                dangerColor = Color(0xFFF27979),
                successColor = Color(0xFF56C99E),
                cardBorderAlpha = 0.08f,
                orbAlphaScale = 0.12f,
                isMatteFlat = true,
                isOled = false
            )

            BlackSurfaceMode.STANDARD -> CapsuleColorTokens(
                paletteId = seed.id,
                isDark = true,
                blackSurfaceMode = BlackSurfaceMode.STANDARD,
                bgStart = Color(seed.standardDarkStartHex),
                bgMiddle = Color(seed.standardDarkMidHex),
                bgEnd = Color(seed.standardDarkEndHex),
                glowOrbPrimary = orb1.copy(alpha = 0.24f),
                glowOrbSecondary = orb2.copy(alpha = 0.15f),
                glassTint = Color.White.copy(alpha = 0.07f),
                glassTintFallback = Color(seed.standardDarkEndHex).copy(alpha = 0.86f),
                glassElevated = Color.White.copy(alpha = 0.10f),
                borderHighlight = accentDark.copy(alpha = 0.26f),
                borderShadow = Color.White.copy(alpha = 0.06f),
                primaryAccent = accentDark,
                onPrimaryAccent = Color(seed.onAccentDarkHex),
                textPrimary = Color(0xFFF6F8FC),
                textSecondary = Color(0xFFB4BDCB),
                lockedBadgeFill = accentDark.copy(alpha = 0.15f),
                dangerColor = Color(0xFFFB7185),
                successColor = Color(0xFF34D399),
                cardBorderAlpha = 0.24f,
                orbAlphaScale = 1f,
                isMatteFlat = false,
                isOled = false
            )
        }
    }
}
