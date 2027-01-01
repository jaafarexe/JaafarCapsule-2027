package com.jaafar.capsule2027.notifications

import java.security.SecureRandom
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Random

sealed class ScheduleResult {
    data class DailyReminder(val triggerAt: ZonedDateTime, val targetDate: LocalDate) : ScheduleResult()
    data class UnlockNotification(val triggerAt: ZonedDateTime) : ScheduleResult()
    data object AlreadyUnlocked : ScheduleResult()
}

/**
 * Pure Kotlin uniform random reminder picker inside waking hours.
 * Enforces minimum 60-minute span, same-day cutoff, already-recorded rollover,
 * and post-2027 single Vault Unlocked notification at 2028-01-01 00:00:00 Asia/Damascus.
 */
object RandomScheduleCalculator {

    const val MIN_WINDOW_SPAN_MINUTES = 60

    fun computeNextReminder(
        now: ZonedDateTime,
        windowStartMinutes: Int,
        windowEndMinutes: Int,
        lastNotifiedDate: String,
        alreadyRecordedToday: Boolean,
        random: Random = SecureRandom()
    ): ScheduleResult {
        val damascusZone = ZoneId.of("Asia/Damascus")
        val unlockInstant = ZonedDateTime.of(2028, 1, 1, 0, 0, 0, 0, damascusZone)

        if (!now.toInstant().isBefore(unlockInstant.toInstant())) {
            return ScheduleResult.AlreadyUnlocked
        }

        val startMin = windowStartMinutes.coerceIn(0, 1439 - MIN_WINDOW_SPAN_MINUTES)
        val endMin = maxOf(windowEndMinutes.coerceIn(0, 1439), startMin + MIN_WINDOW_SPAN_MINUTES)
            .coerceAtMost(1439)

        val today = now.toLocalDate()
        val zone = now.zone
        val startTime = LocalTime.of(startMin / 60, startMin % 60)
        val endTime = LocalTime.of(endMin / 60, endMin % 60)

        val windowStartToday = ZonedDateTime.of(today, startTime, zone)
        val windowEndToday = ZonedDateTime.of(today, endTime, zone)

        val canScheduleToday = !alreadyRecordedToday &&
            lastNotifiedDate != today.toString() &&
            now.isBefore(windowEndToday.minusMinutes(10))

        val targetDate = if (canScheduleToday) today else today.plusDays(1)
        if (targetDate.year >= 2028) {
            return ScheduleResult.UnlockNotification(unlockInstant.withZoneSameInstant(zone))
        }

        val rangeStart = if (canScheduleToday) {
            val soonest = now.plusMinutes(5)
            if (soonest.isAfter(windowStartToday)) soonest else windowStartToday
        } else {
            ZonedDateTime.of(targetDate, startTime, zone)
        }
        val rangeEnd = if (canScheduleToday) {
            windowEndToday
        } else {
            ZonedDateTime.of(targetDate, endTime, zone)
        }

        val spanSeconds = Duration.between(rangeStart, rangeEnd).seconds.coerceAtLeast(1L)
        val offsetSeconds = (random.nextDouble() * spanSeconds).toLong().coerceIn(0L, spanSeconds)
        val trigger = rangeStart.plusSeconds(offsetSeconds)

        if (!trigger.toInstant().isBefore(unlockInstant.toInstant())) {
            return ScheduleResult.UnlockNotification(unlockInstant.withZoneSameInstant(zone))
        }

        return ScheduleResult.DailyReminder(triggerAt = trigger, targetDate = targetDate)
    }
}
