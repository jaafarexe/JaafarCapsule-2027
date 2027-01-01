package com.jaafar.capsule2027.core.clock

import android.os.SystemClock
import com.jaafar.capsule2027.BuildConfig
import com.jaafar.capsule2027.data.preferences.SettingsRepository
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

/**
 * Offline anti-tamper clock using monotonic elapsedRealtime() + high-watermark wall clock.
 * Honest privacy trade-off: with zero INTERNET permission, no NTP server is contacted;
 * a device owner manually advancing system date across a reboot could bypass the offline date.
 */
@Singleton
class SystemVaultClock @Inject constructor(
    private val settingsRepository: SettingsRepository
) : VaultClock {

    @Volatile
    private var forwardJumpFlag: Boolean = false

    override suspend fun trustedNowInstant(): Instant {
        val currentSettings = settingsRepository.settingsFlow.first()
        val systemNow = System.currentTimeMillis()
        val currentElapsed = SystemClock.elapsedRealtime()
        val highWatermark = currentSettings.highWatermarkEpochMs
        val lastBootElapsed = currentSettings.lastBootElapsedMs

        val expectedMinEpoch = if (highWatermark > 0L && currentElapsed > lastBootElapsed) {
            highWatermark + (currentElapsed - lastBootElapsed)
        } else {
            highWatermark
        }

        // Backward rollback detection (> 5 min behind expected monotonic minimum)
        val trustedEpoch = if (expectedMinEpoch > 0L && (systemNow + ROLLBACK_TOLERANCE_MS) < expectedMinEpoch) {
            expectedMinEpoch
        } else {
            systemNow
        }

        // Extreme forward jump detection (> 48 hours beyond expectedMinEpoch in release builds)
        forwardJumpFlag = !BuildConfig.ALLOW_DEBUG_UNLOCK &&
            expectedMinEpoch > 0L &&
            (systemNow - expectedMinEpoch) > FORWARD_JUMP_THRESHOLD_MS

        val newWatermark = max(systemNow, expectedMinEpoch)
        if (newWatermark > highWatermark || currentElapsed != lastBootElapsed) {
            settingsRepository.updateClockWatermark(newWatermark, currentElapsed)
        }

        return Instant.ofEpochMilli(trustedEpoch)
    }

    override suspend fun trustedNow(zoneId: ZoneId): ZonedDateTime {
        return trustedNowInstant().atZone(zoneId)
    }

    override suspend fun isForwardJumpDetected(): Boolean {
        trustedNowInstant()
        return forwardJumpFlag
    }

    companion object {
        private const val ROLLBACK_TOLERANCE_MS = 5L * 60L * 1000L
        private const val FORWARD_JUMP_THRESHOLD_MS = 48L * 60L * 60L * 1000L
    }
}
