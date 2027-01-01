package com.jaafar.capsule2027.core.designsystem.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.jaafar.capsule2027.core.designsystem.motion.rememberReducedMotion
import dev.chrisbanes.haze.HazeState
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

val LocalCapsuleColors = staticCompositionLocalOf {
    ThemeCatalog.resolveTokens("OBSIDIAN", isDark = true, blackSurfaceMode = BlackSurfaceMode.MATTE_DEAD)
}

val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }
val LocalReducedMotion = staticCompositionLocalOf { false }

object CapsuleTheme {
    val colors: CapsuleColorTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalCapsuleColors.current

    val hazeState: HazeState?
        @Composable
        @ReadOnlyComposable
        get() = LocalHazeState.current

    val reducedMotion: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalReducedMotion.current
}

/**
 * Pure JVM-safe WCAG 2.1 contrast calculation helpers.
 */
object ContrastUtils {
    private fun srgbChannel(c: Double): Double =
        if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)

    fun relativeLuminance(argb: Long): Double {
        val r = ((argb shr 16) and 0xFF) / 255.0
        val g = ((argb shr 8) and 0xFF) / 255.0
        val b = (argb and 0xFF) / 255.0
        return 0.2126 * srgbChannel(r) + 0.7152 * srgbChannel(g) + 0.0722 * srgbChannel(b)
    }

    fun compositeArgb(fgArgb: Long, bgArgb: Long): Long {
        val fa = ((fgArgb shr 24) and 0xFF) / 255.0
        val fr = ((fgArgb shr 16) and 0xFF)
        val fg = ((fgArgb shr 8) and 0xFF)
        val fb = (fgArgb and 0xFF)
        val br = ((bgArgb shr 16) and 0xFF)
        val bg = ((bgArgb shr 8) and 0xFF)
        val bb = (bgArgb and 0xFF)
        val rr = (fr * fa + br * (1.0 - fa)).toLong().coerceIn(0, 255)
        val rg = (fg * fa + bg * (1.0 - fa)).toLong().coerceIn(0, 255)
        val rb = (fb * fa + bb * (1.0 - fa)).toLong().coerceIn(0, 255)
        return (0xFFL shl 24) or (rr shl 16) or (rg shl 8) or rb
    }

    fun contrastRatio(fgArgb: Long, bgArgb: Long): Double {
        val l1 = relativeLuminance(fgArgb)
        val l2 = relativeLuminance(bgArgb)
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }

    fun composeContrastRatio(foreground: Color, background: Color): Double {
        val effectiveFg = if (foreground.alpha < 1f) foreground.compositeOver(background) else foreground
        val l1 = effectiveFg.luminance().toDouble()
        val l2 = background.luminance().toDouble()
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }
}

@Composable
fun JaafarCapsuleTheme(
    paletteId: String = "OBSIDIAN",
    appearanceMode: AppearanceMode = AppearanceMode.DARK,
    blackSurfaceMode: BlackSurfaceMode = BlackSurfaceMode.MATTE_DEAD,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val effectiveDark = when (appearanceMode) {
        AppearanceMode.DARK -> true
        AppearanceMode.LIGHT -> false
        AppearanceMode.SYSTEM -> systemDark
    }
    val raw = ThemeCatalog.resolveTokens(paletteId, effectiveDark, blackSurfaceMode)
    val reducedMotion = rememberReducedMotion()
    val dur = if (reducedMotion) 120 else 380
    val animSpec = tween<Color>(durationMillis = dur)

    val animated = raw.copy(
        bgStart = animateColorAsState(raw.bgStart, animSpec, label = "bgStart").value,
        bgMiddle = animateColorAsState(raw.bgMiddle, animSpec, label = "bgMiddle").value,
        bgEnd = animateColorAsState(raw.bgEnd, animSpec, label = "bgEnd").value,
        glowOrbPrimary = animateColorAsState(raw.glowOrbPrimary, animSpec, label = "orb1").value,
        glowOrbSecondary = animateColorAsState(raw.glowOrbSecondary, animSpec, label = "orb2").value,
        glassTint = animateColorAsState(raw.glassTint, animSpec, label = "glassTint").value,
        glassTintFallback = animateColorAsState(raw.glassTintFallback, animSpec, label = "glassFallback").value,
        glassElevated = animateColorAsState(raw.glassElevated, animSpec, label = "glassElevated").value,
        borderHighlight = animateColorAsState(raw.borderHighlight, animSpec, label = "borderHi").value,
        borderShadow = animateColorAsState(raw.borderShadow, animSpec, label = "borderSh").value,
        primaryAccent = animateColorAsState(raw.primaryAccent, animSpec, label = "accent").value,
        onPrimaryAccent = animateColorAsState(raw.onPrimaryAccent, animSpec, label = "onAccent").value,
        textPrimary = animateColorAsState(raw.textPrimary, animSpec, label = "textPrimary").value,
        textSecondary = animateColorAsState(raw.textSecondary, animSpec, label = "textSecondary").value,
        lockedBadgeFill = animateColorAsState(raw.lockedBadgeFill, animSpec, label = "badgeFill").value,
        dangerColor = animateColorAsState(raw.dangerColor, animSpec, label = "danger").value,
        successColor = animateColorAsState(raw.successColor, animSpec, label = "success").value
    )

    val materialColors = if (effectiveDark) {
        darkColorScheme(
            primary = animated.primaryAccent,
            onPrimary = animated.onPrimaryAccent,
            background = animated.bgStart,
            onBackground = animated.textPrimary,
            surface = animated.bgMiddle,
            onSurface = animated.textPrimary,
            surfaceVariant = animated.glassElevated,
            onSurfaceVariant = animated.textSecondary,
            error = animated.dangerColor
        )
    } else {
        lightColorScheme(
            primary = animated.primaryAccent,
            onPrimary = animated.onPrimaryAccent,
            background = animated.bgStart,
            onBackground = animated.textPrimary,
            surface = animated.bgMiddle,
            onSurface = animated.textPrimary,
            surfaceVariant = animated.glassElevated,
            onSurfaceVariant = animated.textSecondary,
            error = animated.dangerColor
        )
    }

    // HARD INVARIANT #8: Forced RTL everywhere!
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalCapsuleColors provides animated,
        LocalReducedMotion provides reducedMotion
    ) {
        MaterialTheme(
            colorScheme = materialColors,
            typography = CapsuleTypography,
            content = content
        )
    }
}
