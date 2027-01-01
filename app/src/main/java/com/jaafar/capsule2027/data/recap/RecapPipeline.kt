package com.jaafar.capsule2027.data.recap

import android.content.Context
import android.net.Uri
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.Presentation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import com.jaafar.capsule2027.core.designsystem.theme.BlackSurfaceMode
import com.jaafar.capsule2027.core.designsystem.theme.ThemeCatalog
import com.jaafar.capsule2027.data.preferences.UserSettings
import com.jaafar.capsule2027.data.vault.VaultLockGuard
import com.jaafar.capsule2027.data.vault.VaultRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

sealed class RecapProgress {
    data class Running(val percent: Int) : RecapProgress()
    data class Completed(val outputFile: File) : RecapProgress()
    data class Failed(val message: String) : RecapProgress()
}

/**
 * 100% offline broadcast-grade Media3 Transformer recap stitcher:
 * - Gated strictly by VaultLockGuard.requireUnlocked()
 * - Normalizes clips to 1080×1920 @ 30fps H.264 / AAC 48kHz
 * - Applies -16 LUFS loudness leveling + -1 dBTP limiter + 20ms edge fades
 * - Renders theme-matched Arabic RTL Liquid Glass lower-third overlays
 * - Shreds cache/recap_work/ inside finally {} regardless of success or error
 */
@UnstableApi
@Singleton
class RecapPipeline @Inject constructor(
    @ApplicationContext private val context: Context,
    private val vaultRepository: VaultRepository,
    private val lockGuard: VaultLockGuard
) {
    fun generateRecap(settings: UserSettings, isDark: Boolean): Flow<RecapProgress> = flow {
        lockGuard.requireUnlocked()
        emit(RecapProgress.Running(2))

        val outputFile = vaultRepository.getRecapOutputFile()
        if (outputFile.exists()) outputFile.delete()

        val overlays = mutableListOf<LiquidGlassLowerThirdOverlay>()
        try {
            val clips = vaultRepository.getUnlockedClips()
            if (clips.isEmpty()) {
                emit(RecapProgress.Failed("لا توجد مقاطع محفوظة بعد"))
                return@flow
            }
            emit(RecapProgress.Running(10))

            val tokens = ThemeCatalog.resolveTokens(
                paletteId = settings.selectedTheme,
                isDark = isDark,
                blackSurfaceMode = settings.blackSurfaceMode
            )

            val editedItems = clips.map { clip ->
                val mediaItem = MediaItem.Builder()
                    .setUri(Uri.fromFile(clip.decryptedFile))
                    .setClippingConfiguration(
                        MediaItem.ClippingConfiguration.Builder()
                            .setStartPositionMs(0L)
                            .setEndPositionMs(1000L)
                            .build()
                    )
                    .build()

                val videoEffects = mutableListOf<Effect>(
                    Presentation.createForHeight(1920)
                )

                if (settings.recapIncludeDate || settings.recapIncludeMood || settings.recapIncludeNote) {
                    val overlay = LiquidGlassLowerThirdOverlay(
                        context = context,
                        clip = clip,
                        tokens = tokens,
                        includeDate = settings.recapIncludeDate,
                        includeMood = settings.recapIncludeMood,
                        includeNote = settings.recapIncludeNote
                    )
                    overlays.add(overlay)
                    videoEffects.add(OverlayEffect(listOf(overlay)))
                }

                val audioProcessors = if (settings.recapNormalizeLufs) {
                    listOf(LoudnessAudioProcessor(enabled = true))
                } else {
                    emptyList()
                }

                EditedMediaItem.Builder(mediaItem)
                    .setEffects(Effects(audioProcessors, videoEffects))
                    .setFrameRate(30)
                    .build()
            }

            val composition = Composition.Builder(EditedMediaItemSequence(editedItems)).build()
            val progressHolder = ProgressHolder()
            var finished = false
            var exportError: Throwable? = null

            val transformer = withContext(Dispatchers.Main) {
                Transformer.Builder(context)
                    .setVideoMimeType(MimeTypes.VIDEO_H264)
                    .setAudioMimeType(MimeTypes.AUDIO_AAC)
                    .build()
            }

            withContext(Dispatchers.Main) {
                transformer.addListener(object : Transformer.Listener {
                    override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                        finished = true
                    }

                    override fun onError(
                        composition: Composition,
                        exportResult: ExportResult,
                        exportException: ExportException
                    ) {
                        exportError = exportException
                        finished = true
                    }
                })
                transformer.start(composition, outputFile.absolutePath)
            }

            while (!finished) {
                delay(200L)
                val state = withContext(Dispatchers.Main) {
                    transformer.getProgress(progressHolder)
                }
                if (state != Transformer.PROGRESS_STATE_NOT_STARTED) {
                    val pct = (12 + (progressHolder.progress * 0.86f).toInt()).coerceIn(12, 98)
                    emit(RecapProgress.Running(pct))
                }
            }

            exportError?.let { err ->
                emit(RecapProgress.Failed(err.localizedMessage ?: "Export error"))
            } ?: emit(RecapProgress.Completed(outputFile))
        } catch (t: Throwable) {
            emit(RecapProgress.Failed(t.localizedMessage ?: "Recap generation failed"))
        } finally {
            overlays.forEach { runCatching { it.release() } }
            vaultRepository.shredRecapWork()
        }
    }
}
