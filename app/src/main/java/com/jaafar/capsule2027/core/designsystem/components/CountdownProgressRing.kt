package com.jaafar.capsule2027.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jaafar.capsule2027.core.designsystem.motion.CapsuleMotion
import com.jaafar.capsule2027.core.designsystem.theme.CapsuleTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 120fps Canvas ring with specular arc tip & optional subtle secondary ring
 * (outer arc = recorded days / 365, inner hairline arc = elapsed calendar year).
 */
@Composable
fun CountdownProgressRing(
    recordedProgress: Float,
    yearElapsedProgress: Float,
    modifier: Modifier = Modifier,
    ringSize: Dp = 228.dp,
    strokeWidth: Dp = 10.dp,
    centerContent: @Composable BoxScope.() -> Unit
) {
    val colors = CapsuleTheme.colors
    val animRecorded by animateFloatAsState(
        targetValue = recordedProgress.coerceIn(0f, 1f),
        animationSpec = CapsuleMotion.standardSpring(),
        label = "recordedArc"
    )
    val animElapsed by animateFloatAsState(
        targetValue = yearElapsedProgress.coerceIn(0f, 1f),
        animationSpec = CapsuleMotion.standardSpring(),
        label = "elapsedArc"
    )

    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val outerStrokePx = strokeWidth.toPx()
            val innerStrokePx = 3.dp.toPx()
            val pad = outerStrokePx * 0.9f
            val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
            val topLeft = Offset(pad, pad)

            // Outer track
            drawArc(
                color = colors.borderHighlight.copy(alpha = if (colors.isDark) 0.16f else 0.45f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = outerStrokePx, cap = StrokeCap.Round)
            )

            // Outer recorded progress arc
            val sweep = (animRecorded * 360f).coerceAtLeast(if (animRecorded > 0f) 4f else 0f)
            if (sweep > 0f) {
                if (!colors.isMatteFlat) {
                    drawArc(
                        color = colors.primaryAccent.copy(alpha = 0.20f),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = outerStrokePx * 2.1f, cap = StrokeCap.Round)
                    )
                }
                drawArc(
                    brush = Brush.sweepGradient(
                        colorStops = arrayOf(
                            0.0f to colors.primaryAccent.copy(alpha = 0.65f),
                            0.5f to colors.primaryAccent,
                            1.0f to colors.primaryAccent
                        )
                    ),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = outerStrokePx, cap = StrokeCap.Round)
                )

                // Specular glowing tip dot
                val tipAngleRad = ((-90f + sweep) * PI / 180.0)
                val radius = arcSize.width / 2f
                val cx = size.width / 2f
                val cy = size.height / 2f
                val tip = Offset(
                    x = cx + (radius * cos(tipAngleRad)).toFloat(),
                    y = cy + (radius * sin(tipAngleRad)).toFloat()
                )
                drawCircle(
                    color = if (colors.isDark) Color.White else colors.onPrimaryAccent,
                    radius = outerStrokePx * 0.36f,
                    center = tip
                )
            }

            // Inner delicate calendar year elapsed ring
            val innerPad = pad + outerStrokePx + 8.dp.toPx()
            val innerSize = Size(size.width - innerPad * 2, size.height - innerPad * 2)
            val innerTopLeft = Offset(innerPad, innerPad)
            drawArc(
                color = colors.textSecondary.copy(alpha = 0.14f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = innerTopLeft,
                size = innerSize,
                style = Stroke(width = innerStrokePx, cap = StrokeCap.Round)
            )
            val elapsedSweep = (animElapsed * 360f).coerceAtLeast(if (animElapsed > 0f) 2f else 0f)
            if (elapsedSweep > 0f) {
                drawArc(
                    color = colors.textSecondary.copy(alpha = 0.68f),
                    startAngle = -90f,
                    sweepAngle = elapsedSweep,
                    useCenter = false,
                    topLeft = innerTopLeft,
                    size = innerSize,
                    style = Stroke(width = innerStrokePx, cap = StrokeCap.Round)
                )
            }
        }
        centerContent()
    }
}
