package com.jaafar.capsule2027.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jaafar.capsule2027.R
import com.jaafar.capsule2027.core.clock.CountdownCalculator
import com.jaafar.capsule2027.core.designsystem.components.LiquidGlassCard
import com.jaafar.capsule2027.core.designsystem.components.LiquidGlassChip
import com.jaafar.capsule2027.core.designsystem.theme.CapsuleTheme
import com.jaafar.capsule2027.core.designsystem.theme.TabularStyle
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = CapsuleTheme.colors
    val monthObj = YearMonth.of(2027, state.selectedMonth)
    val daysInMonth = monthObj.lengthOfMonth()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.calendar_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.textPrimary
                )
                Text(
                    text = stringResource(R.string.calendar_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        }

        // Summary counters
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassCard(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    enableBlur = false
                ) {
                    Text(
                        text = stringResource(R.string.calendar_recorded_count, state.recordedCount),
                        style = MaterialTheme.typography.labelLarge.merge(TabularStyle),
                        color = colors.primaryAccent,
                        modifier = Modifier.padding(14.dp)
                    )
                }
                LiquidGlassCard(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    enableBlur = false
                ) {
                    Text(
                        text = stringResource(R.string.calendar_missed_count, state.missedPastCount),
                        style = MaterialTheme.typography.labelLarge.merge(TabularStyle),
                        color = colors.textSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        // Month switcher
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items((1..12).toList()) { m ->
                    LiquidGlassChip(
                        selected = m == state.selectedMonth,
                        onClick = { viewModel.selectMonth(m) },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = CountdownCalculator.monthNameArabic(m),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }

        // Sealed Month Heatmap Card (ZERO thumbnails / ZERO video paths)
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "${CountdownCalculator.monthNameArabic(state.selectedMonth)} 2027",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )

                    val rows = (1..daysInMonth).chunked(7)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rows.forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                week.forEach { day ->
                                    val date = LocalDate.of(2027, state.selectedMonth, day)
                                    val entry = state.entriesByDate[date.toString()]
                                    val isPast = date.isBefore(state.today)
                                    val isToday = date == state.today

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                when {
                                                    entry != null -> Color(entry.mood?.accentHex ?: 0xFF8FD8E8).copy(alpha = 0.24f)
                                                    isToday -> colors.lockedBadgeFill
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .border(
                                                width = if (isToday) 1.5.dp else 1.dp,
                                                color = when {
                                                    entry != null -> Color(entry.mood?.accentHex ?: 0xFF8FD8E8).copy(alpha = 0.7f)
                                                    isToday -> colors.primaryAccent
                                                    isPast -> colors.textSecondary.copy(alpha = 0.22f)
                                                    else -> colors.textSecondary.copy(alpha = 0.10f)
                                                },
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable(enabled = entry != null) {
                                                viewModel.selectEntry(entry)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "$day",
                                                style = TabularStyle.copy(
                                                    fontSize = 12.sp,
                                                    fontWeight = if (entry != null || isToday) FontWeight.Bold else FontWeight.Normal
                                                ),
                                                color = if (entry != null || isToday) colors.textPrimary else colors.textSecondary
                                            )
                                            if (entry != null) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Lock,
                                                    contentDescription = null,
                                                    tint = Color(entry.mood?.accentHex ?: 0xFF8FD8E8),
                                                    modifier = Modifier.size(9.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                repeat(7 - week.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // Legend
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        LegendDot(colors.primaryAccent, stringResource(R.string.calendar_legend_recorded))
                        LegendDot(colors.textSecondary.copy(alpha = 0.45f), stringResource(R.string.calendar_legend_missed))
                        LegendDot(colors.textSecondary.copy(alpha = 0.18f), stringResource(R.string.calendar_legend_future))
                    }
                }
            }
        }

        // Mood Stats Card
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                shape = RoundedCornerShape(24.dp),
                enableBlur = false
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.calendar_mood_breakdown),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    if (state.moodCounts.isEmpty()) {
                        Text(
                            text = stringResource(R.string.calendar_no_entries),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    } else {
                        val maxCount = (state.moodCounts.values.maxOrNull() ?: 1).coerceAtLeast(1)
                        state.moodCounts.entries.sortedByDescending { it.value }.forEach { (mood, count) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(text = mood.emoji, fontSize = 18.sp)
                                Text(
                                    text = mood.arabicLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textPrimary,
                                    modifier = Modifier.weight(0.32f)
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(0.55f)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(colors.textSecondary.copy(alpha = 0.14f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(count.toFloat() / maxCount.toFloat())
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(Color(mood.accentHex))
                                    )
                                }
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelMedium.merge(TabularStyle),
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Text-Only Sealed Day Sheet (ZERO thumbnails, ZERO file paths, ZERO share/delete!)
    val selected = state.selectedEntry
    if (selected != null) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.selectEntry(null) },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.glassTintFallback
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = selected.mood?.emoji ?: "🔒",
                    fontSize = 42.sp
                )
                Text(
                    text = selected.dateKey,
                    style = MaterialTheme.typography.headlineMedium.merge(TabularStyle),
                    color = colors.textPrimary
                )
                Text(
                    text = selected.mood?.arabicLabel ?: "",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(selected.mood?.accentHex ?: 0xFF8FD8E8)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.lockedBadgeFill)
                        .padding(16.dp)
                ) {
                    Text(
                        text = selected.notePreview ?: stringResource(R.string.calendar_empty_note),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.lockedBadgeFill)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.calendar_locked_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val colors = CapsuleTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary
        )
    }
}
