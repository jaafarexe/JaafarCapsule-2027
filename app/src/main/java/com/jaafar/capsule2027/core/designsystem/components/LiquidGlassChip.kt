package com.jaafar.capsule2027.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.jaafar.capsule2027.core.designsystem.haptics.CapsuleHaptics
import com.jaafar.capsule2027.core.designsystem.motion.CapsuleMotion
import com.jaafar.capsule2027.core.designsystem.theme.CapsuleTheme

@Composable
fun LiquidGlassChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = CapsuleTheme.colors.primaryAccent,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val colors = CapsuleTheme.colors
    val reducedMotion = CapsuleTheme.reducedMotion
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val targetScale = when {
        reducedMotion -> 1f
        pressed -> CapsuleMotion.PRESS_SCALE
        selected -> CapsuleMotion.CHIP_SELECTED_SCALE
        else -> 1f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = CapsuleMotion.pressSpring(),
        label = "chipScale"
    )

    val bgColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = if (colors.isDark) 0.22f else 0.14f) else colors.glassTintFallback,
        animationSpec = tween(220),
        label = "chipBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.85f) else colors.borderHighlight.copy(alpha = if (colors.isDark) 0.28f else 0.9f),
        animationSpec = tween(220),
        label = "chipBorder"
    )

    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(bgColor, shape)
            .border(BorderStroke(if (selected) 1.4.dp else 1.dp, borderColor), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    CapsuleHaptics.selectionTick(context)
                    onClick()
                }
            )
            .defaultMinSize(minHeight = 42.dp)
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}
