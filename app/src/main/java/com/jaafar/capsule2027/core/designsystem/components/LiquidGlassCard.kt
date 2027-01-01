package com.jaafar.capsule2027.core.designsystem.components

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jaafar.capsule2027.core.designsystem.theme.CapsuleTheme
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Layer 1 + Layer 2 — Liquid Glass Card with Specular Edge Light Tracking.
 * - API 31+: Real-time GPU RenderEffect blur via Haze (when not in ultra-flat Matte Dead Black).
 * - API 26-30 & Matte Dead Black: High-craft translucent / flat anodized fallback with hairline rim.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    specularAngleDegrees: Float = 0f,
    enableBlur: Boolean = true,
    elevated: Boolean = false,
    borderWidth: Dp = 1.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = CapsuleTheme.colors
    val hazeState = CapsuleTheme.hazeState
    val useRealBlur = enableBlur &&
        hazeState != null &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        !colors.isMatteFlat &&
        !colors.isOled

    val angleRad = ((135f + specularAngleDegrees) * PI / 180.0)
    val dx = cos(angleRad).toFloat()
    val dy = sin(angleRad).toFloat()

    val rimBrush = Brush.linearGradient(
        colors = listOf(
            colors.borderHighlight,
            colors.borderShadow,
            colors.borderHighlight.copy(alpha = colors.borderHighlight.alpha * 0.4f)
        ),
        start = Offset(if (dx >= 0) 0f else 600f, if (dy >= 0) 0f else 600f),
        end = Offset(if (dx >= 0) 600f else 0f, if (dy >= 0) 600f else 0f)
    )

    val fillColor = when {
        elevated -> colors.glassElevated
        useRealBlur -> colors.glassTint
        else -> colors.glassTintFallback
    }

    val blurModifier = if (useRealBlur) {
        Modifier.hazeEffect(
            state = hazeState,
            style = HazeStyle(
                backgroundColor = if (colors.isDark) Color(0xFF0A0B0E) else Color(0xFFF6F7FA),
                tint = HazeTint(fillColor),
                blurRadius = if (elevated) 28.dp else 22.dp,
                noiseFactor = HazeDefaults.noiseFactor
            )
        )
    } else {
        Modifier.background(fillColor)
    }

    Box(
        modifier = modifier
            .clip(shape)
            .then(blurModifier)
            .border(BorderStroke(borderWidth, rimBrush), shape),
        content = content
    )
}
