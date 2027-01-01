package com.jaafar.capsule2027.core.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import com.jaafar.capsule2027.core.designsystem.theme.CapsuleTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Layer 0 — Animated Ambient Mesh Background:
 * Uses drawWithCache so zero heavy shader/gradient allocations occur per frame.
 * Automatically ultra-quiet in Matte Dead Black (#0B0B0C) and pitch pure black in OLED (#000000).
 * Pauses drifting animation when system Reduced Motion is active.
 */
@Composable
fun AmbientMeshBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = CapsuleTheme.colors
    val reducedMotion = CapsuleTheme.reducedMotion

    val phase = if (reducedMotion || colors.isMatteFlat || colors.isOled) {
        0.25f
    } else {
        val transition = rememberInfiniteTransition(label = "ambientMesh")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "meshPhase"
        )
        animated
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val baseBrush = Brush.linearGradient(
                    colors = listOf(colors.bgStart, colors.bgMiddle, colors.bgEnd),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                )
                val maxDim = maxOf(size.width, size.height)
                onDrawBehind {
                    drawRect(brush = baseBrush)
                    if (!colors.isOled && !colors.isMatteFlat) {
                        val x1 = size.width * (0.22f + 0.14f * cos(phase))
                        val y1 = size.height * (0.20f + 0.10f * sin(phase))
                        val r1 = maxDim * 0.62f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    colors.glowOrbPrimary,
                                    colors.glowOrbPrimary.copy(alpha = 0f)
                                ),
                                center = Offset(x1, y1),
                                radius = r1
                            ),
                            radius = r1,
                            center = Offset(x1, y1)
                        )
                        val x2 = size.width * (0.80f - 0.12f * sin(phase))
                        val y2 = size.height * (0.76f - 0.11f * cos(phase))
                        val r2 = maxDim * 0.56f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    colors.glowOrbSecondary,
                                    colors.glowOrbSecondary.copy(alpha = 0f)
                                ),
                                center = Offset(x2, y2),
                                radius = r2
                            ),
                            radius = r2,
                            center = Offset(x2, y2)
                        )
                    } else if (colors.isMatteFlat) {
                        // Whisper-quiet hairline zenith sheen for Dead Matte Carbon luxury (no glow!)
                        val r = maxDim * 0.58f
                        val c = Offset(size.width * 0.5f, 0f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(colors.glowOrbPrimary, colors.glowOrbPrimary.copy(alpha = 0f)),
                                center = c,
                                radius = r
                            ),
                            radius = r,
                            center = c
                        )
                    }
                }
            },
        content = content
    )
}
