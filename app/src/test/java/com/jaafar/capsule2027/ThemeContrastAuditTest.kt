package com.jaafar.capsule2027

import com.jaafar.capsule2027.core.designsystem.theme.BlackSurfaceMode
import com.jaafar.capsule2027.core.designsystem.theme.ContrastUtils
import com.jaafar.capsule2027.core.designsystem.theme.ThemeCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies WCAG 2.1 >= 4.5:1 contrast across ALL 60 theme combinations:
 * 15 cultural palettes × (STANDARD dark + OLED dark + MATTE_DEAD dark + warm pearl LIGHT).
 */
class ThemeContrastAuditTest {

    private fun androidx.compose.ui.graphics.Color.toArgbLong(): Long {
        val a = (alpha * 255f + 0.5f).toLong().coerceIn(0, 255)
        val r = (red * 255f + 0.5f).toLong().coerceIn(0, 255)
        val g = (green * 255f + 0.5f).toLong().coerceIn(0, 255)
        val b = (blue * 255f + 0.5f).toLong().coerceIn(0, 255)
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    @Test
    fun hasExactly15PalettesAcross5Categories() {
        assertEquals(15, ThemeCatalog.palettes.size)
        val grouped = ThemeCatalog.palettes.groupBy { it.category }
        assertEquals(5, grouped.size)
        grouped.values.forEach { assertEquals(3, it.size) }
    }

    @Test
    fun all60ThemeCombinationsMeetWcagContrastForTextAndButtons() {
        for (seed in ThemeCatalog.palettes) {
            val cases = listOf(
                ThemeCatalog.resolveTokens(seed.id, isDark = false, BlackSurfaceMode.STANDARD),
                ThemeCatalog.resolveTokens(seed.id, isDark = true, BlackSurfaceMode.STANDARD),
                ThemeCatalog.resolveTokens(seed.id, isDark = true, BlackSurfaceMode.OLED),
                ThemeCatalog.resolveTokens(seed.id, isDark = true, BlackSurfaceMode.MATTE_DEAD)
            )
            for (t in cases) {
                val bg = t.bgMiddle.toArgbLong()
                val cardBg = ContrastUtils.compositeArgb(t.glassTintFallback.toArgbLong(), bg)
                val primaryOnCard = ContrastUtils.contrastRatio(t.textPrimary.toArgbLong(), cardBg)
                val secondaryOnCard = ContrastUtils.contrastRatio(t.textSecondary.toArgbLong(), cardBg)
                val onAccentBtn = ContrastUtils.contrastRatio(t.onPrimaryAccent.toArgbLong(), t.primaryAccent.toArgbLong())
                val tag = "${seed.id} dark=${t.isDark} black=${t.blackSurfaceMode}"

                assertTrue("$tag textPrimary contrast $primaryOnCard < 4.5", primaryOnCard >= 4.5)
                assertTrue("$tag textSecondary contrast $secondaryOnCard < 4.5", secondaryOnCard >= 4.5)
                assertTrue("$tag onPrimaryAccent contrast $onAccentBtn < 4.5", onAccentBtn >= 4.5)
            }
        }
    }
}
