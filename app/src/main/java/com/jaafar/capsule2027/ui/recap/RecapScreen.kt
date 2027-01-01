package com.jaafar.capsule2027.ui.recap

import android.app.Activity
import android.net.Uri
import android.view.WindowManager
import androidx.annotation.OptIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.jaafar.capsule2027.R
import com.jaafar.capsule2027.core.designsystem.components.LiquidGlassButton
import com.jaafar.capsule2027.core.designsystem.components.LiquidGlassCard
import com.jaafar.capsule2027.core.designsystem.theme.CapsuleTheme
import com.jaafar.capsule2027.core.designsystem.theme.TabularStyle
import com.jaafar.capsule2027.domain.model.CapsuleMetadata
import java.io.File

@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecapScreen(
    startWithSurprise: Boolean = false,
    onRedirectLocked: () -> Unit,
    viewModel: RecapViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = CapsuleTheme.colors
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()

    LaunchedEffect(state.checkedLock, state.isUnlocked) {
        if (state.checkedLock && !state.isUnlocked) {
            onRedirectLocked()
        } else if (state.checkedLock && state.isUnlocked && startWithSurprise) {
            viewModel.setShowSurprise(true)
        }
    }

    // Hold FLAG_KEEP_SCREEN_ON while exporting recap
    DisposableEffect(state.generating) {
        val window = (context as? Activity)?.window
        if (state.generating) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    if (!state.checkedLock || !state.isUnlocked) {
        return
    }

    if (state.showSurprise) {
        SecretSurpriseOverlay(
            entries = state.entries,
            existingPromise = state.settings.secretPromiseTo2029,
            onSavePromise = viewModel::savePromise,
            onDismiss = { viewModel.setShowSurprise(false) }
        )
        return
    }

    val successExportMsg = stringResource(R.string.recap_export_success)
    val errorExportMsg = stringResource(R.string.recap_export_error)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.recap_header),
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.textPrimary
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.lockedBadgeFill)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${state.entries.size}",
                        style = MaterialTheme.typography.labelLarge.merge(TabularStyle),
                        color = colors.primaryAccent
                    )
                }
            }
        }

        // Secret Surprise Entry Card
        item {
            LiquidGlassButton(
                onClick = { viewModel.setShowSurprise(true) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.onPrimaryAccent, modifier = Modifier.size(18.dp))
                Text(
                    text = stringResource(R.string.recap_surprise_button),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onPrimaryAccent
                )
            }
        }

        // Export Controls
        item {
            LiquidGlassCard(shape = RoundedCornerShape(24.dp), enableBlur = false) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RecapToggleRow(stringResource(R.string.recap_opt_date), state.settings.recapIncludeDate, viewModel::setIncludeDate)
                    RecapToggleRow(stringResource(R.string.recap_opt_mood), state.settings.recapIncludeMood, viewModel::setIncludeMood)
                    RecapToggleRow(stringResource(R.string.recap_opt_note), state.settings.recapIncludeNote, viewModel::setIncludeNote)
                    RecapToggleRow(stringResource(R.string.recap_opt_lufs), state.settings.recapNormalizeLufs, viewModel::setNormalizeLufs)
                    RecapToggleRow(stringResource(R.string.recap_opt_crossfade), state.settings.recapCrossfadeEnabled, viewModel::setCrossfade)

                    Spacer(modifier = Modifier.height(6.dp))

                    if (state.generating) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.recap_generating, state.progressPercent),
                                style = MaterialTheme.typography.labelLarge.merge(TabularStyle),
                                color = colors.primaryAccent
                            )
                            LinearProgressIndicator(
                                progress = { state.progressPercent / 100f },
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp)),
                                color = colors.primaryAccent
                            )
                        }
                    } else {
                        LiquidGlassButton(
                            onClick = { viewModel.generateRecap(systemDark) },
                            enabled = state.entries.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Movie, contentDescription = null, tint = colors.onPrimaryAccent, modifier = Modifier.size(18.dp))
                            Text(
                                text = stringResource(R.string.recap_generate_cta),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onPrimaryAccent
                            )
                        }
                    }

                    if (state.entries.isEmpty()) {
                        Text(
                            text = stringResource(R.string.recap_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                    state.statusMessage?.let { msg ->
                        Text(text = msg, style = MaterialTheme.typography.labelMedium, color = colors.primaryAccent)
                    }
                }
            }
        }

        // Unlocked ExoPlayer Player Card
        val recapFile = state.recapFile
        if (recapFile != null && recapFile.exists()) {
            item {
                LiquidGlassCard(shape = RoundedCornerShape(24.dp), enableBlur = false) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        VideoPlayerBox(
                            file = recapFile,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(9f / 16f)
                                .clip(RoundedCornerShape(18.dp))
                        )
                        LiquidGlassButton(
                            onClick = { viewModel.exportToGallery(successExportMsg, errorExportMsg) },
                            isPrimary = false,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                            Text(
                                text = stringResource(R.string.recap_export_cta),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }

        // Smooth Bezier Mood Curve
        if (state.entries.isNotEmpty()) {
            item {
                LiquidGlassCard(shape = RoundedCornerShape(24.dp), enableBlur = false) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.recap_mood_curve),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        MoodBezierChart(
                            entries = state.entries,
                            lineColor = colors.primaryAccent,
                            modifier = Modifier.fillMaxWidth().height(150.dp)
                        )
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.recap_timeline_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
            }

            items(state.entries, key = { it.dateKey }) { entry ->
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.openSingleClip(entry.dateKey) },
                    shape = RoundedCornerShape(20.dp),
                    enableBlur = false
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = entry.mood?.emoji ?: "✨", fontSize = 24.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${entry.dateKey} • ${entry.mood?.arabicLabel ?: ""}",
                                style = MaterialTheme.typography.labelLarge.merge(TabularStyle),
                                color = colors.textPrimary
                            )
                            Text(
                                text = entry.notePreview ?: "—",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(104.dp)) }
    }

    // Single-clip on-demand unlocked player sheet (shredded on dismiss!)
    val activeClip = state.activeSingleClip
    if (activeClip != null) {
        ModalBottomSheet(
            onDismissRequest = viewModel::dismissSingleClip,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.glassTintFallback
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${activeClip.mood.emoji} ${activeClip.dateKey}",
                        style = MaterialTheme.typography.titleMedium.merge(TabularStyle),
                        color = colors.textPrimary
                    )
                    IconButton(onClick = viewModel::dismissSingleClip) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = colors.textPrimary)
                    }
                }
                VideoPlayerBox(
                    file = activeClip.decryptedFile,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
                if (activeClip.note.isNotBlank()) {
                    Text(
                        text = activeClip.note,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textPrimary
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun RecapToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val colors = CapsuleTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun VideoPlayerBox(file: File, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val player = remember(file.absolutePath) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.fromFile(file)))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    AndroidView(
        factory = { PlayerView(it).apply { this.player = player } },
        modifier = modifier.background(Color.Black)
    )
}

@Composable
private fun MoodBezierChart(
    entries: List<CapsuleMetadata>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (entries.isEmpty()) return@Canvas
        val pts = entries.mapIndexed { i, e ->
            val x = if (entries.size == 1) size.width / 2f else i.toFloat() / (entries.size - 1).toFloat() * size.width
            val v = (e.mood?.valenceScore ?: 3).coerceIn(1, 5)
            val y = size.height - ((v - 1) / 4f) * (size.height - 28f) - 14f
            Offset(x, y)
        }
        val path = Path()
        path.moveTo(pts.first().x, pts.first().y)
        for (i in 1 until pts.size) {
            val prev = pts[i - 1]
            val curr = pts[i]
            val cx = (prev.x + curr.x) / 2f
            path.cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
        }
        drawPath(path, color = lineColor, style = Stroke(width = 3.dp.toPx()))
        pts.forEachIndexed { idx, p ->
            val c = Color(entries[idx].mood?.accentHex ?: 0xFF8FD8E8)
            drawCircle(c, radius = 5.dp.toPx(), center = p)
        }
    }
}
