package com.jaafar.capsule2027.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.jaafar.capsule2027.core.clock.VaultClock
import com.jaafar.capsule2027.data.preferences.SettingsRepository
import com.jaafar.capsule2027.data.vault.VaultRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val clock: VaultClock,
    private val settingsRepository: SettingsRepository,
    private val vaultRepository: VaultRepository
) {
    private val alarmManager: AlarmManager
        get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExact(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    suspend fun scheduleNextReminder(forceReschedule: Boolean = false) {
        val settings = settingsRepository.settingsFlow.first()
        if (!settings.notificationsEnabled) {
            cancelAlarm()
            return
        }

        val zone = try {
            ZoneId.of(settings.timezoneId)
        } catch (_: Throwable) {
            ZoneId.of("Asia/Damascus")
        }
        val now = clock.trustedNow(zone)
        val alreadyRecorded = vaultRepository.hasRecordedToday()

        val result = RandomScheduleCalculator.computeNextReminder(
            now = now,
            windowStartMinutes = settings.windowStartMinutes,
            windowEndMinutes = settings.windowEndMinutes,
            lastNotifiedDate = settings.lastNotifiedDate,
            alreadyRecordedToday = alreadyRecorded
        )

        when (result) {
            is ScheduleResult.AlreadyUnlocked -> {
                cancelAlarm()
                settingsRepository.setNextAlarmEpochMs(0L)
            }
            is ScheduleResult.UnlockNotification -> {
                val epochMs = result.triggerAt.toInstant().toEpochMilli()
                armAlarm(epochMs, isUnlock = true)
                settingsRepository.setNextAlarmEpochMs(epochMs)
            }
            is ScheduleResult.DailyReminder -> {
                val epochMs = result.triggerAt.toInstant().toEpochMilli()
                if (!forceReschedule && settings.nextAlarmEpochMs > now.toInstant().toEpochMilli()) {
                    return
                }
                armAlarm(epochMs, isUnlock = false)
                settingsRepository.setNextAlarmEpochMs(epochMs)
            }
        }
    }

    fun scheduleDebugTestIn5Seconds() {
        val triggerMs = System.currentTimeMillis() + 5_000L
        armAlarm(triggerMs, isUnlock = false)
    }

    fun ensureWatchdogWorker() {
        val req = PeriodicWorkRequestBuilder<DailyCheckWorker>(6, TimeUnit.HOURS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WATCHDOG_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            req
        )
    }

    private fun armAlarm(triggerAtEpochMs: Long, isUnlock: Boolean) {
        val intent = Intent(context, DailyReminderReceiver::class.java).apply {
            putExtra(NotificationHelper.EXTRA_IS_UNLOCK, isUnlock)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_DAILY_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (canScheduleExact()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtEpochMs, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtEpochMs, pi)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtEpochMs, pi)
        }
    }

    fun cancelAlarm() {
        val intent = Intent(context, DailyReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_DAILY_ALARM,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    companion object {
        private const val REQ_DAILY_ALARM = 202711
        private const val WATCHDOG_WORK_NAME = "jaafarcapsule_2027_watchdog"
    }
}
