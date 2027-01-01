package com.jaafar.capsule2027.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jaafar.capsule2027.R
import com.jaafar.capsule2027.core.designsystem.components.CountdownProgressRing
import com.jaafar.capsule2027.core.designsystem.components.LiquidGlassButton
import com.jaafar.capsule2027.core.designsystem.components.LiquidGlassCard
import com.jaafar.capsule2027.core.designsystem.motion.rememberSpecularTiltDegrees
import com.jaafar.capsule2027.core.designsystem.theme.CapsuleTheme
import com.jaafar.capsule2027.core.designsystem.theme.TabularStyle
import com.jaafar.capsule2027.domain.model.PeriodCountdown
import java.util.Locale

@Composable
fun HomeScreen(
    onOpenCapture: () -> Unit,
    onOpenRecap: () -> Unit,
    onOpenSurprise: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = CapsuleTheme.colors
    val tilt by rememberSpecularTiltDegrees(enabled = !colors.isMatteFlat && !colors.isOled)
    val cd = state.countdown

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Brand Pill + Lock Badge
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassCard(
                    shape = RoundedCornerShape(999.dp),
                    specularAngleDegrees = tilt,
                    enableBlur = false
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(colors.primaryAccent)
                        )
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.lockedBadgeFill)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (state.isUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(
                                if (state.isUnlocked) R.string.home_unlocked_badge else R.string.home_locked_badge
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Subtle tamper verification banner (release only)
        if (state.forwardJumpWarning) {
            item {
                LiquidGlassCard(shape = RoundedCornerShape(18.dp), enableBlur = false) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = colors.dangerColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.home_clock_tamper_banner),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }

        // Hero Liquid Glass Card with Dual Ring + Elapsed Year Percentage
        item {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                specularAngleDegrees = tilt
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp, horizontal = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CountdownProgressRing(
                        recordedProgress = state.recordedCount / 365f,
                        yearElapsedProgress = cd.yearProgress,
                        ringSize = 224.dp,
                        strokeWidth = 10.dp
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(R.string.home_year_elapsed_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = String.format(Locale.US, "%.2f%%", cd.yearElapsedPercent),
                                style = TabularStyle.copy(
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.8).sp
                                ),
                                color = colors.textPrimary,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.home_day_of_year, cd.dayOfYear.coerceAtLeast(1)),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primaryAccent
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    AnimatedContent(
                        targetState = Pair(cd.yearDaysRemaining, cd.yearHoursRemaining),
                        transitionSpec = {
                            (fadeIn() + slideInVertically { it / 3 }) togetherWith
                                (fadeOut() + slideOutVertically { -it / 3 })
                        },
                        label = "yearFlip"
                    ) { (d, h) ->
                        Text(
                            text = stringResource(R.string.home_year_remaining, d, h),
                            style = MaterialTheme.typography.titleMedium.merge(TabularStyle),
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }

        // Compact Stats Trio
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatGlassTile(
                    label = stringResource(R.string.home_stat_recorded),
                    value = "${state.recordedCount}",
                    modifier = Modifier.weight(1f),
                    tilt = tilt
                )
                StatGlassTile(
                    label = stringResource(R.string.home_stat_remaining),
                    value = "${(365 - state.recordedCount).coerceAtLeast(0)}",
                    modifier = Modifier.weight(1f),
                    tilt = tilt
                )
                StatGlassTile(
                    label = stringResource(R.string.home_stat_streak),
                    value = stringResource(R.string.home_streak_unit, state.currentStreak),
                    modifier = Modifier.weight(1f),
                    tilt = tilt
                )
            }
        }

        // Daily Capsule Action Card (ZERO preview when already recorded!)
        item {
            if (state.isUnlocked) {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    specularAngleDegrees = tilt
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LockOpen,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = stringResource(R.string.home_unlocked_badge),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary
                        )
                        LiquidGlassButton(
                            onClick = onOpenRecap,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.home_open_recap),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onPrimaryAccent
                            )
                        }
                    }
                }
            } else if (state.todayEntry != null) {
                val entry = state.todayEntry!!
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    specularAngleDegrees = tilt
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.lockedBadgeFill),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = entry.mood?.emoji ?: "🔒",
                                    fontSize = 24.sp
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(R.string.home_recorded_today),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = stringResource(R.string.home_recorded_today_sub),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary,
                                    maxLines = 2
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = colors.successColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            } else {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    specularAngleDegrees = tilt
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LiquidGlassButton(
                            onClick = onOpenCapture,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Videocam,
                                contentDescription = null,
                                tint = colors.onPrimaryAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.home_capture_cta),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onPrimaryAccent
                            )
                        }
                        Text(
                            text = stringResource(R.string.home_capture_helper),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }

        // Next Reminder Window Chip (keeps randomized minute secret)
        item {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                enableBlur = false
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsNone,
                        contentDescription = null,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (state.notificationsEnabled) {
                            stringResource(R.string.home_next_reminder, state.windowStartLabel, state.windowEndLabel)
                        } else {
                            stringResource(R.string.home_reminders_paused)
                        },
                        style = MaterialTheme.typography.bodyMedium.merge(TabularStyle),
                        color = colors.textSecondary
                    )
                }
            }
        }

        // 4 Live Period Countdowns: Year / Month / Week / Day
        item {
            Text(
                text = stringResource(R.string.home_countdown_section),
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PeriodCountdownCard(
                    title = stringResource(R.string.home_cd_year),
                    countdown = cd.yearCountdown,
                    showDays = true,
                    tilt = tilt,
                    modifier = Modifier.weight(1f)
                )
                PeriodCountdownCard(
                    title = stringResource(R.string.home_cd_month),
                    countdown = cd.monthCountdown,
                    showDays = true,
                    tilt = tilt,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PeriodCountdownCard(
                    title = stringResource(R.string.home_cd_week),
                    countdown = cd.weekCountdown,
                    showDays = true,
                    tilt = tilt,
                    modifier = Modifier.weight(1f)
                )
                PeriodCountdownCard(
                    title = stringResource(R.string.home_cd_day),
                    countdown = cd.dayCountdown,
                    showDays = false,
                    tilt = tilt,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Secret Year-End Surprise Card (ZERO spoilers while locked!)
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = state.isUnlocked, onClick = onOpenSurprise),
                shape = RoundedCornerShape(24.dp),
                specularAngleDegrees = tilt
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(colors.lockedBadgeFill),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (state.isUnlocked) Icons.Rounded.AutoAwesome else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(
                                if (state.isUnlocked) R.string.home_mystery_unlocked_title
                                else R.string.home_mystery_locked_title
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = stringResource(
                                if (state.isUnlocked) R.string.home_mystery_unlocked_body
                                else R.string.home_mystery_locked_body
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                    if (!state.isUnlocked) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.lockedBadgeFill)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.home_mystery_locked_chip),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatGlassTile(
    label: String,
    value: String,
    tilt: Float,
    modifier: Modifier = Modifier
) {
    val colors = CapsuleTheme.colors
    LiquidGlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        specularAngleDegrees = tilt,
        enableBlur = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.merge(TabularStyle),
                color = colors.textPrimary,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PeriodCountdownCard(
    title: String,
    countdown: PeriodCountdown,
    showDays: Boolean,
    tilt: Float,
    modifier: Modifier = Modifier
) {
    val colors = CapsuleTheme.colors
    LiquidGlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        specularAngleDegrees = tilt,
        enableBlur = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary,
                    maxLines = 1
                )
                Text(
                    text = String.format(Locale.US, "%d%%", (countdown.elapsedProgress * 100f).toInt()),
                    style = MaterialTheme.typography.labelSmall.merge(TabularStyle),
                    color = colors.primaryAccent
                )
            }

            val formatted = if (showDays) {
                String.format(
                    Locale.US,
                    "%dd %02d:%02d:%02d",
                    countdown.days,
                    countdown.hours,
                    countdown.minutes,
                    countdown.seconds
                )
            } else {
                String.format(
                    Locale.US,
                    "%02d:%02d:%02d",
                    countdown.hours,
                    countdown.minutes,
                    countdown.seconds
                )
            }

            Text(
                text = formatted,
                style = TabularStyle.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp
                ),
                color = colors.textPrimary,
                maxLines = 1
            )

            // Hairline progress track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.borderHighlight.copy(alpha = if (colors.isDark) 0.14f else 0.35f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(countdown.elapsedProgress.coerceIn(0.01f, 1f))
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.primaryAccent)
                )
            }

            Text(
                text = countdown.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
