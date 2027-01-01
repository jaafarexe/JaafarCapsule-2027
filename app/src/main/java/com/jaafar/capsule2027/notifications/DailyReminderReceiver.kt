package com.jaafar.capsule2027.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.jaafar.capsule2027.core.clock.VaultClock
import com.jaafar.capsule2027.data.preferences.SettingsRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.ZoneId
import javax.inject.Inject

@AndroidEntryPoint
class DailyReminderReceiver : BroadcastReceiver() {

    @Inject lateinit var notificationHelper: NotificationHelper
    @Inject lateinit var reminderScheduler: ReminderScheduler
    @Inject lateinit var settingsRepository: SettingsRepository
    @Inject lateinit var clock: VaultClock

    override fun onReceive(context: Context, intent: Intent) {
        val isUnlock = intent.getBooleanExtra(NotificationHelper.EXTRA_IS_UNLOCK, false)
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (isUnlock) {
                    notificationHelper.showUnlockNotification()
                    settingsRepository.setNextAlarmEpochMs(0L)
                } else {
                    val zoneId = try {
                        ZoneId.of(settingsRepository.settingsFlow.first().timezoneId)
                    } catch (_: Throwable) {
                        ZoneId.of("Asia/Damascus")
                    }
                    val today = clock.trustedNow(zoneId).toLocalDate()
                    notificationHelper.showDailyReminder(today)
                    settingsRepository.setLastNotifiedDate(today.toString())
                    settingsRepository.setNextAlarmEpochMs(0L)
                    reminderScheduler.scheduleNextReminder(forceReschedule = true)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
