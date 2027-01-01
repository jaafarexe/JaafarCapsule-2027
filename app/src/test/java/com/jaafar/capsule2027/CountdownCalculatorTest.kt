package com.jaafar.capsule2027

import com.jaafar.capsule2027.core.clock.CountdownCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class CountdownCalculatorTest {

    private val damascus = ZoneId.of("Asia/Damascus")

    @Test
    fun startOfYearIsZeroPercentAnd365DaysRemaining() {
        val now = ZonedDateTime.of(2027, 1, 1, 0, 0, 0, 0, damascus)
        val s = CountdownCalculator.compute(now)
        assertEquals(1, s.dayOfYear)
        assertEquals(0.0, s.yearElapsedPercent, 0.001)
        assertEquals(365L, s.yearDaysRemaining)
        assertFalse(s.isUnlockedByCalendar)
        assertEquals("كانون الثاني", s.currentMonthNameArabic)
    }

    @Test
    fun midYearCalculatesElapsedPercentageAccurately() {
        val now = ZonedDateTime.of(2027, 7, 2, 12, 0, 0, 0, damascus)
        val s = CountdownCalculator.compute(now)
        assertEquals(183, s.dayOfYear)
        assertTrue(s.yearElapsedPercent in 49.5..50.5)
        assertFalse(s.isUnlockedByCalendar)
    }

    @Test
    fun midnightEntering2028UnlocksByCalendar() {
        val now = ZonedDateTime.of(2028, 1, 1, 0, 0, 0, 0, damascus)
        val s = CountdownCalculator.compute(now)
        assertTrue(s.isUnlockedByCalendar)
        assertEquals(100.0, s.yearElapsedPercent, 0.001)
        assertEquals(0L, s.yearDaysRemaining)
    }

    @Test
    fun dayWeekAndMonthCountdownsArePositiveWithinDay() {
        val now = ZonedDateTime.of(2027, 4, 14, 18, 30, 0, 0, damascus)
        val s = CountdownCalculator.compute(now)
        assertEquals(5L, s.dayCountdown.hours)
        assertEquals(30L, s.dayCountdown.minutes)
        assertTrue(s.weekCountdown.days in 0L..6L)
        assertEquals(16L, s.monthCountdown.days)
    }
}
