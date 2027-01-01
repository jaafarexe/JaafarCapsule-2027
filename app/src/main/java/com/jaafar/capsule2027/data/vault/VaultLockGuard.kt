package com.jaafar.capsule2027.data.vault

import com.jaafar.capsule2027.BuildConfig
import com.jaafar.capsule2027.core.clock.VaultClock
import com.jaafar.capsule2027.data.preferences.SettingsRepository
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton

class VaultLockedException(message: String) : SecurityException(message)

/**
 * HARD INVARIANT #7:
 * Any unlock override is strictly gated behind BuildConfig.ALLOW_DEBUG_UNLOCK
 * (which is compile-time `false` in release builds).
 */
@Singleton
class VaultLockGuard @Inject constructor(
    private val clock: VaultClock,
    private val settingsRepository: SettingsRepository
) {
    suspend fun isUnlocked(): Boolean {
        val debugBypass = BuildConfig.ALLOW_DEBUG_UNLOCK &&
            settingsRepository.settingsFlow.first().debugForceUnlocked
        if (debugBypass) return true
        return !clock.trustedNowInstant().isBefore(UNLOCK_INSTANT)
    }

    suspend fun requireUnlocked() {
        if (!isUnlocked()) {
            throw VaultLockedException("Vault sealed until 2028-01-01 00:00 Asia/Damascus")
        }
    }

    companion object {
        val DAMASCUS_ZONE: ZoneId = ZoneId.of("Asia/Damascus")
        val UNLOCK_INSTANT: Instant = ZonedDateTime.of(
            2028, 1, 1, 0, 0, 0, 0, DAMASCUS_ZONE
        ).toInstant()
    }
}
