package com.jaafar.capsule2027.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jaafar.capsule2027.BuildConfig
import com.jaafar.capsule2027.R
import com.jaafar.capsule2027.core.designsystem.components.LiquidGlassButton
import com.jaafar.capsule2027.core.designsystem.components.LiquidGlassCard
import com.jaafar.capsule2027.core.designsystem.components.LiquidGlassChip
import com.jaafar.capsule2027.core.designsystem.haptics.CapsuleHaptics
import com.jaafar.capsule2027.core.designsystem.theme.AppearanceMode
import com.jaafar.capsule2027.core.designsystem.theme.BlackSurfaceMode
import com.jaafar.capsule2027.core.designsystem.theme.CapsuleTheme
import com.jaafar.capsule2027.core.designsystem.theme.PaletteSeed
import com.jaafar.capsule2027.core.designsystem.theme.TabularStyle
import com.jaafar.capsule2027.core.designsystem.theme.ThemeCatalog
import com.jaafar.capsule2027.core.designsystem.theme.ThemeCategory
import com.jaafar.capsule2027.notifications.OemBatteryHelper
import java.time.ZoneId
import java.util.Locale

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = CapsuleTheme.colors
    val context = LocalContext.current
    val settings = state.settings
    var selectedCategory by remember {
        mutableStateOf(ThemeCatalog.byId(settings.selectedTheme).category)
    }
    val categoryPalettes = remember(selectedCategory) { ThemeCatalog.byCategory(selectedCategory) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 14.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineLarge,
                color = colors.textPrimary,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }

        // Appearance Mode (Dark / Light / System)
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                shape = RoundedCornerShape(24.dp),
                enableBlur = false
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.settings_appearance_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppearanceMode.entries.forEach { mode ->
                            LiquidGlassChip(
                                selected = settings.appearanceMode == mode,
                                onClick = {
                                    CapsuleHaptics.themeSwitchClick(context)
                                    viewModel.setAppearance(mode)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = mode.arabicLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }

                    // 3 Black Surface Modes: Standard / OLED / Matte Dead Black (#0B0B0C)
                    if (settings.appearanceMode != AppearanceMode.LIGHT) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.settings_black_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BlackSurfaceCard(
                                title = stringResource(R.string.settings_black_standard),
                                swatchHex = 0xFF13161E,
                                selected = settings.blackSurfaceMode == BlackSurfaceMode.STANDARD,
                                onClick = {
                                    CapsuleHaptics.themeSwitchClick(context)
                                    viewModel.setBlackSurface(BlackSurfaceMode.STANDARD)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            BlackSurfaceCard(
                                title = stringResource(R.string.settings_black_oled),
                                swatchHex = 0xFF000000,
                                selected = settings.blackSurfaceMode == BlackSurfaceMode.OLED,
                                onClick = {
                                    CapsuleHaptics.themeSwitchClick(context)
                                    viewModel.setBlackSurface(BlackSurfaceMode.OLED)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            BlackSurfaceCard(
                                title = stringResource(R.string.settings_black_matte),
                                swatchHex = 0xFF0B0B0C,
                                selected = settings.blackSurfaceMode == BlackSurfaceMode.MATTE_DEAD,
                                onClick = {
                                    CapsuleHaptics.themeSwitchClick(context)
                                    viewModel.setBlackSurface(BlackSurfaceMode.MATTE_DEAD)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 15 Luxury Cultural Palettes across 5 Category Tabs
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.settings_palette_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ThemeCategory.entries) { cat ->
                        LiquidGlassChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = cat.arabicLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textPrimary
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    categoryPalettes.forEach { seed ->
                        PalettePreviewCard(
                            seed = seed,
                            selected = settings.selectedTheme == seed.id,
                            isDarkPreview = colors.isDark,
                            blackSurfaceMode = settings.blackSurfaceMode,
                            onClick = {
                                CapsuleHaptics.themeSwitchClick(context)
                                viewModel.setTheme(seed.id)
                            }
                        )
                    }
                }
            }
        }

        // Notification Window & Samsung S24 Ultra Battery Reliability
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.settings_notif_section),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.settings_notif_toggle),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = settings.notificationsEnabled,
                            onCheckedChange = viewModel::setNotificationsEnabled,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onPrimaryAccent,
                                checkedTrackColor = colors.primaryAccent
                            )
                        )
                    }

                    val startHour = settings.windowStartMinutes / 60
                    val endHour = settings.windowEndMinutes / 60
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HourStepper(
                            label = stringResource(R.string.settings_window_from),
                            hour = startHour,
                            onDelta = { d -> viewModel.adjustWindow(startHour + d, endHour) },
                            modifier = Modifier.weight(1f)
                        )
                        HourStepper(
                            label = stringResource(R.string.settings_window_to),
                            hour = endHour,
                            onDelta = { d -> viewModel.adjustWindow(startHour, endHour + d) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Timezone selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val damascusSelected = settings.timezoneId == "Asia/Damascus"
                        LiquidGlassChip(
                            selected = damascusSelected,
                            onClick = { viewModel.setTimezoneId("Asia/Damascus") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "دمشق UTC+3",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textPrimary
                            )
                        }
                        LiquidGlassChip(
                            selected = !damascusSelected,
                            onClick = { viewModel.setTimezoneId(ZoneId.systemDefault().id) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "توقيت الجهاز",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textPrimary
                            )
                        }
                    }

                    // Exact Alarm status row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.lockedBadgeFill)
                            .clickable { if (!state.canScheduleExact) OemBatteryHelper.openExactAlarmSettings(context) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.settings_exact_alarm_label),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = stringResource(
                                if (state.canScheduleExact) R.string.settings_exact_alarm_ok
                                else R.string.settings_exact_alarm_missing
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.canScheduleExact) colors.successColor else colors.dangerColor
                        )
                    }

                    // OEM / Samsung S24 Ultra Battery Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.lockedBadgeFill)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BatterySaver,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.settings_battery_title),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textPrimary
                            )
                        }
                        Text(
                            text = OemBatteryHelper.guidanceTextArabic(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                        LiquidGlassButton(
                            onClick = { OemBatteryHelper.openBatterySettings(context) },
                            isPrimary = false,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_battery_open),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }

        // Security & Storage Card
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.settings_security_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.settings_flag_secure),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = settings.flagSecureWhenSealed,
                            onCheckedChange = viewModel::setFlagSecure,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onPrimaryAccent,
                                checkedTrackColor = colors.primaryAccent
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_hevc_toggle),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textPrimary
                            )
                            Text(
                                text = stringResource(R.string.settings_hevc_desc),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                        }
                        Switch(
                            checked = settings.preferHevc,
                            onCheckedChange = viewModel::setPreferHevc,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onPrimaryAccent,
                                checkedTrackColor = colors.primaryAccent
                            )
                        )
                    }

                    // Exact Arabic Backup Warning (Hard Invariant #6)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.dangerColor.copy(alpha = 0.12f))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = colors.dangerColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.settings_backup_warning),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                    }

                    val mb = String.format(Locale.US, "%.1f", state.vaultSizeBytes / (1024.0 * 1024.0))
                    Text(
                        text = stringResource(R.string.settings_vault_summary, state.vaultCount, mb),
                        style = MaterialTheme.typography.labelLarge.merge(TabularStyle),
                        color = colors.textSecondary
                    )
                }
            }
        }

        // HARD INVARIANT #7: Strictly compiled out of release builds!
        if (BuildConfig.ALLOW_DEBUG_UNLOCK) {
            item {
                val notifToast = stringResource(R.string.settings_debug_notif_done)
                val seedToast = stringResource(R.string.settings_debug_seed_done)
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
                            text = stringResource(R.string.settings_debug_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.dangerColor
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.settings_debug_unlock),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = settings.debugForceUnlocked,
                                onCheckedChange = viewModel::setDebugUnlocked
                            )
                        }
                        LiquidGlassButton(
                            onClick = { viewModel.triggerDebugNotification(notifToast) },
                            isPrimary = false,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.settings_debug_test_notif),
                                color = colors.textPrimary
                            )
                        }
                        LiquidGlassButton(
                            onClick = { viewModel.seedDebugEntries(seedToast) },
                            isPrimary = false,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.settings_debug_seed),
                                color = colors.textPrimary
                            )
                        }
                        if (state.toastMessage != null) {
                            Text(
                                text = state.toastMessage!!,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.successColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BlackSurfaceCard(
    title: String,
    swatchHex: Long,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CapsuleTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(swatchHex))
            .border(
                width = if (selected) 1.6.dp else 1.dp,
                color = if (selected) colors.primaryAccent else Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = colors.primaryAccent,
                modifier = Modifier.size(16.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFEDEDEF),
            maxLines = 1
        )
    }
}

@Composable
private fun PalettePreviewCard(
    seed: PaletteSeed,
    selected: Boolean,
    isDarkPreview: Boolean,
    blackSurfaceMode: BlackSurfaceMode,
    onClick: () -> Unit
) {
    val preview = ThemeCatalog.resolveTokens(seed.id, isDarkPreview, blackSurfaceMode)
    val colors = CapsuleTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(listOf(preview.bgStart, preview.bgEnd))
            )
            .border(
                width = if (selected) 1.8.dp else 1.dp,
                color = if (selected) preview.primaryAccent else colors.borderHighlight.copy(alpha = if (colors.isDark) 0.22f else 0.7f),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(preview.primaryAccent)
                    .border(2.dp, preview.borderHighlight, CircleShape)
            )
            Column {
                Text(
                    text = seed.arabicName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = preview.textPrimary
                )
                Text(
                    text = seed.category.arabicLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = preview.textSecondary
                )
            }
        }
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = preview.primaryAccent,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun HourStepper(
    label: String,
    hour: Int,
    onDelta: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CapsuleTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(colors.lockedBadgeFill)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onDelta(-1) }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.Remove, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
            }
            Text(
                text = String.format(Locale.US, "%02d:00", hour),
                style = MaterialTheme.typography.labelLarge.merge(TabularStyle),
                color = colors.textPrimary
            )
            IconButton(onClick = { onDelta(1) }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
            }
        }
    }
}
