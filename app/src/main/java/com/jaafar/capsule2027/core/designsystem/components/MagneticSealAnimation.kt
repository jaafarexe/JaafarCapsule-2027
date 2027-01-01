package com.jaafar.capsule2027.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.jaafar.capsule2027.core.designsystem.haptics.CapsuleHaptics
import com.jaafar.capsule2027.core.designsystem.motion.CapsuleMotion
import com.jaafar.capsule2027.core.designsystem.theme.CapsuleTheme
import kotlinx.coroutines.delay

/**
 * Choreographed glass capsule lid snapping shut with magnetic pull + lock glyph bloom (620ms)
 * paired frame-accurately with escalating magnetic haptic waveform.
 */
@Composable
fun MagneticSealAnimation(
    modifier: Modifier = Modifier,
    onCompleted: (() -> Unit)? = null
) {
    val colors = CapsuleTheme.colors
    val reducedMotion = CapsuleTheme.reducedMotion
    val context = LocalContext.current
    var sealed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(if (reducedMotion) 80L else 180L)
        sealed = true
        CapsuleHaptics.magneticSealLock(context)
        delay(620L)
        onCompleted?.invoke()
    }

    val capProgress by animateFloatAsState(
        targetValue = if (sealed) 1f else 0f,
        animationSpec = if (reducedMotion) tween(160) else CapsuleMotion.sealSpring(),
        label = "capSeal"
    )
    val pulseRadius by animateFloatAsState(
        targetValue = if (sealed) 1f else 0.4f,
        animationSpec = tween(durationMillis = if (reducedMotion) 180 else 620),
        label = "pulseR"
    )
    val pulseAlpha by animateFloatAsState(
        targetValue = if (sealed) 0f else 0.65f,
        animationSpec = tween(durationMillis = if (reducedMotion) 180 else 620),
        label = "pulseA"
    )

    Box(
        modifier = modifier.size(132.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            // Expanding lock bloom ring
            if (sealed && !colors.isMatteFlat) {
                drawCircle(
                    color = colors.primaryAccent.copy(alpha = pulseAlpha),
                    radius = size.minDimension * 0.48f * pulseRadius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
            // Glass capsule shell
            val capW = 68.dp.toPx()
            val capH = 98.dp.toPx()
            val gapOffset = (1f - capProgress) * 18.dp.toPx()
            drawRoundRect(
                color = colors.glassElevated,
                topLeft = Offset(cx - capW / 2f, cy - capH / 2f + gapOffset * 0.35f),
                size = Size(capW, capH),
                cornerRadius = CornerRadius(capW / 2f, capW / 2f)
            )
            drawRoundRect(
                color = colors.primaryAccent.copy(alpha = 0.25f + 0.65f * capProgress),
                topLeft = Offset(cx - capW / 2f, cy - capH / 2f - gapOffset * 0.5f),
                size = Size(capW, capH),
                cornerRadius = CornerRadius(capW / 2f, capW / 2f),
                style = Stroke(width = (1.5 + capProgress * 1.0).dp.toPx())
            )
        }
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = colors.primaryAccent,
            modifier = Modifier
                .size(34.dp)
                .scale(0.75f + 0.25f * capProgress)
                .alpha(0.35f + 0.65f * capProgress)
        )
    }
}
