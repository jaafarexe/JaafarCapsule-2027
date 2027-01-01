package com.jaafar.capsule2027.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.jaafar.capsule2027.core.designsystem.haptics.CapsuleHaptics
import com.jaafar.capsule2027.core.designsystem.motion.CapsuleMotion
import com.jaafar.capsule2027.core.designsystem.theme.CapsuleTheme

/**
 * Apple Design instant response button:
 * - Reacts IMMEDIATELY on pointer-down (scale 0.965f via damped spring) rather than waiting for release
 * - Fires tactile haptic tick right on commit
 */
@Composable
fun LiquidGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isPrimary: Boolean = true,
    shape: Shape = RoundedCornerShape(999.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 15.dp),
    containerColorOverride: Color? = null,
    content: @Composable RowScope.() -> Unit
) {
    val colors = CapsuleTheme.colors
    val reducedMotion = CapsuleTheme.reducedMotion
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val targetScale = if (pressed && enabled && !reducedMotion) CapsuleMotion.PRESS_SCALE else 1f
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = CapsuleMotion.pressSpring(),
        label = "btnScale"
    )

    val bgBrush = when {
        containerColorOverride != null -> Brush.linearGradient(listOf(containerColorOverride, containerColorOverride))
        isPrimary -> Brush.linearGradient(
            listOf(
                colors.primaryAccent,
                colors.primaryAccent.copy(alpha = if (colors.isMatteFlat) 0.94f else 0.86f)
            )
        )
        else -> Brush.linearGradient(listOf(colors.glassElevated, colors.glassTintFallback))
    }

    val borderStroke = if (isPrimary) {
        BorderStroke(1.dp, Color.White.copy(alpha = if (colors.isDark) 0.24f else 0.14f))
    } else {
        BorderStroke(1.dp, colors.borderHighlight)
    }

    Box(
        modifier = modifier
            .scale(scale)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .background(bgBrush, shape)
            .border(borderStroke, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
                    CapsuleHaptics.subtleTick(view)
                    onClick()
                }
            )
            .defaultMinSize(minHeight = 48.dp)
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}
