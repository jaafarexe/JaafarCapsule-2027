package com.jaafar.capsule2027

import com.jaafar.capsule2027.notifications.RandomScheduleCalculator
import com.jaafar.capsule2027.notifications.ScheduleResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Random

class RandomScheduleCalculatorTest {

    private val damascus = ZoneId.of("Asia/Damascus")

    @Test
    fun schedulesSameDayWhenInsideWindowAndNotRecorded() {
        val now = ZonedDateTime.of(2027, 3, 10, 10, 0, 0, 0, damascus)
        val result = RandomScheduleCalculator.computeNextReminder(
            now = now,
            windowStartMinutes = 540, // 09:00
            windowEndMinutes = 1320,  // 22:00
            lastNotifiedDate = "",
            alreadyRecordedToday = false,
            random = Random(42L)
        )
        assertTrue(result is ScheduleResult.DailyReminder)
        val r = result as ScheduleResult.DailyReminder
        assertEquals(LocalDate.of(2027, 3, 10), r.targetDate)
        assertTrue(!r.triggerAt.isBefore(now.plusMinutes(5)))
        assertTrue(!r.triggerAt.isAfter(ZonedDateTime.of(2027, 3, 10, 22, 0, 0, 0, damascus)))
    }

    @Test
    fun rollsOverToTomorrowWhenAlreadyRecordedToday() {
        val now = ZonedDateTime.of(2027, 5, 1, 11, 0, 0, 0, damascus)
        val result = RandomScheduleCalculator.computeNextReminder(
            now = now,
            windowStartMinutes = 540,
            windowEndMinutes = 1320,
            lastNotifiedDate = "",
            alreadyRecordedToday = true,
            random = Random(7L)
        )
        assertTrue(result is ScheduleResult.DailyReminder)
        val r = result as ScheduleResult.DailyReminder
        assertEquals(LocalDate.of(2027, 5, 2), r.targetDate)
    }

    @Test
    fun rollsOverToTomorrowWhenAlreadyNotifiedToday() {
        val now = ZonedDateTime.of(2027, 6, 15, 12, 0, 0, 0, damascus)
        val result = RandomScheduleCalculator.computeNextReminder(
            now = now,
            windowStartMinutes = 540,
            windowEndMinutes = 1320,
            lastNotifiedDate = "2027-06-15",
            alreadyRecordedToday = false,
            random = Random(99L)
        )
        assertTrue(result is ScheduleResult.DailyReminder)
        val r = result as ScheduleResult.DailyReminder
        assertEquals(LocalDate.of(2027, 6, 16), r.targetDate)
    }

    @Test
    fun rollsOverWhenTooCloseToWindowEnd() {
        val now = ZonedDateTime.of(2027, 7, 20, 21, 55, 0, 0, damascus)
        val result = RandomScheduleCalculator.computeNextReminder(
            now = now,
            windowStartMinutes = 540,
            windowEndMinutes = 1320,
            lastNotifiedDate = "",
            alreadyRecordedToday = false,
            random = Random(12L)
        )
        assertTrue(result is ScheduleResult.DailyReminder)
        assertEquals(LocalDate.of(2027, 7, 21), (result as ScheduleResult.DailyReminder).targetDate)
    }

    @Test
    fun schedulesUnlockNotificationOnNewYearsEveCutoff() {
        val now = ZonedDateTime.of(2027, 12, 31, 22, 30, 0, 0, damascus)
        val result = RandomScheduleCalculator.computeNextReminder(
            now = now,
            windowStartMinutes = 540,
            windowEndMinutes = 1320,
            lastNotifiedDate = "2027-12-31",
            alreadyRecordedToday = true,
            random = Random(1L)
        )
        assertTrue(result is ScheduleResult.UnlockNotification)
        val unlock = (result as ScheduleResult.UnlockNotification).triggerAt
        assertEquals(2028, unlock.year)
        assertEquals(1, unlock.monthValue)
        assertEquals(1, unlock.dayOfMonth)
        assertEquals(0, unlock.hour)
    }

    @Test
    fun returnsAlreadyUnlockedAfterMidnight2028() {
        val now = ZonedDateTime.of(2028, 1, 1, 0, 0, 1, 0, damascus)
        val result = RandomScheduleCalculator.computeNextReminder(
            now = now,
            windowStartMinutes = 540,
            windowEndMinutes = 1320,
            lastNotifiedDate = "",
            alreadyRecordedToday = false
        )
        assertEquals(ScheduleResult.AlreadyUnlocked, result)
    }
}
