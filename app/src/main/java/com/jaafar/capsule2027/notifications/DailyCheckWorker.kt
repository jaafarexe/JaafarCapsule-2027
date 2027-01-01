package com.jaafar.capsule2027.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.jaafar.capsule2027.core.clock.VaultClock
import com.jaafar.capsule2027.data.preferences.SettingsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.time.ZoneId

/**
 * Periodic 6-hour offline watchdog (zero network constraint).
 * Re-arms the daily reminder alarm if missing or stale (>15 min past due).
 */
@HiltWorker
class DailyCheckWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val settingsRepository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler,
    private val clock: VaultClock
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val settings = settingsRepository.settingsFlow.first()
        if (!settings.notificationsEnabled) return Result.success()

        val zone = try {
            ZoneId.of(settings.timezoneId)
        } catch (_: Throwable) {
            ZoneId.of("Asia/Damascus")
        }
        val nowMs = clock.trustedNowInstant().toEpochMilli()
        val nextMs = settings.nextAlarmEpochMs
        val isMissingOrStale = nextMs == 0L || (nowMs - nextMs) > STALE_THRESHOLD_MS

        if (isMissingOrStale) {
            reminderScheduler.scheduleNextReminder(forceReschedule = true)
        } else {
            // Check clock watermark cleanly without wakelock loops
            clock.trustedNow(zone)
        }
        return Result.success()
    }

    companion object {
        private const val STALE_THRESHOLD_MS = 15L * 60L * 1000L
    }
}
