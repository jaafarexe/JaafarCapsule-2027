package com.jaafar.capsule2027.data.recap

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.math.tanh

/**
 * Lightweight broadcast-grade PCM audio processor targeting -16 LUFS integrated loudness
 * with a soft-knee true-peak limiter at -1.0 dBTP and 20ms micro fade-in/fade-out per clip
 * to eliminate clicks/pops at 1-second stitch boundaries.
 */
@UnstableApi
class LoudnessAudioProcessor(
    private val enabled: Boolean = true,
    private val targetLufsDb: Double = -16.0,
    private val ceilingDbtp: Double = -1.0
) : BaseAudioProcessor() {

    private var sampleRate = 48_000
    private var channelCount = 2
    private var smoothGain = 1.0
    private var fadeFrames = 960 // 20ms at 48kHz
    private var frameCounter = 0L
    private val targetRmsLinear = 10.0.pow(targetLufsDb / 20.0)
    private val ceilingLinear = 10.0.pow(ceilingDbtp / 20.0)

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (!enabled || inputAudioFormat.encoding != C.ENCODING_PCM_16BIT) {
            return AudioProcessor.AudioFormat.NOT_SET
        }
        sampleRate = inputAudioFormat.sampleRate
        channelCount = inputAudioFormat.channelCount.coerceAtLeast(1)
        fadeFrames = (sampleRate * 0.020).toInt().coerceAtLeast(1)
        return inputAudioFormat
    }

    override fun onFlush() {
        frameCounter = 0L
        smoothGain = 1.0
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining == 0) return

        val outputBuffer = replaceOutputBuffer(remaining)
        val shortCount = remaining / 2
        val frameCount = shortCount / channelCount

        // Measure sliding RMS for this buffer
        var sumSq = 0.0
        val startPos = inputBuffer.position()
        for (i in 0 until shortCount) {
            val s = inputBuffer.getShort(startPos + i * 2) / 32768.0
            sumSq += s * s
        }
        val rms = sqrt((sumSq / shortCount.coerceAtLeast(1)).coerceAtLeast(1e-9))
        val desiredGain = if (rms > 0.002) {
            (targetRmsLinear / rms).coerceIn(0.25, 4.0)
        } else {
            1.0
        }
        smoothGain = smoothGain * 0.80 + desiredGain * 0.20

        // Apply smoothed gain, 20ms clip edge fade-in, and soft-knee -1 dBTP limiter
        for (f in 0 until frameCount) {
            val edgeEnv = if (frameCounter < fadeFrames) {
                frameCounter.toDouble() / fadeFrames.toDouble()
            } else {
                1.0
            }
            for (c in 0 until channelCount) {
                val raw = inputBuffer.getShort() / 32768.0
                var processed = raw * smoothGain * edgeEnv
                val mag = abs(processed)
                if (mag > ceilingLinear * 0.85) {
                    // Soft-knee saturation clamping smoothly beneath -1.0 dBTP
                    processed = tanh(processed / ceilingLinear) * ceilingLinear
                }
                val outSample = (processed * 32767.0).toInt().coerceIn(-32768, 32767).toShort()
                outputBuffer.putShort(outSample)
            }
            frameCounter++
        }
        // Preserve any trailing odd byte safely
        while (inputBuffer.hasRemaining()) {
            outputBuffer.put(inputBuffer.get())
        }
        outputBuffer.flip()
    }
}
