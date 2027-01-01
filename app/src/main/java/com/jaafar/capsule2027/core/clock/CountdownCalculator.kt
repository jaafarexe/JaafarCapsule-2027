package com.jaafar.capsule2027.core.clock

import com.jaafar.capsule2027.domain.model.CountdownSnapshot
import com.jaafar.capsule2027.domain.model.PeriodCountdown
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters

/**
 * Pure Kotlin calculator for Year, Month, Week (Sun-Sat for Syria/Arab workweek),
 * and Day countdowns plus exact elapsed percentage of 2027.
 */
object CountdownCalculator {

    val DEFAULT_ZONE: ZoneId = ZoneId.of("Asia/Damascus")

    private val ARABIC_MONTHS = mapOf(
        1 to "كانون الثاني",
        2 to "شباط",
        3 to "آذار",
        4 to "نيسان",
        5 to "أيار",
        6 to "حزيران",
        7 to "تموز",
        8 to "آب",
        9 to "أيلول",
        10 to "تشرين الأول",
        11 to "تشرين الثاني",
        12 to "كانون الأول"
    )

    fun monthNameArabic(month: Int): String = ARABIC_MONTHS[month] ?: month.toString()

    fun compute(now: ZonedDateTime): CountdownSnapshot {
        val zone = now.zone
        val yearStart = ZonedDateTime.of(LocalDate.of(2027, 1, 1), LocalTime.MIDNIGHT, zone)
        val yearEnd = ZonedDateTime.of(LocalDate.of(2028, 1, 1), LocalTime.MIDNIGHT, zone)

        val totalYearSeconds = Duration.between(yearStart, yearEnd).seconds.coerceAtLeast(1L)
        val elapsedYearSeconds = Duration.between(yearStart, now).seconds.coerceIn(0L, totalYearSeconds)
        val remainingYearSeconds = (totalYearSeconds - elapsedYearSeconds).coerceAtLeast(0L)
        val yearProgress = (elapsedYearSeconds.toDouble() / totalYearSeconds.toDouble()).toFloat()
        val yearElapsedPercent = (elapsedYearSeconds.toDouble() / totalYearSeconds.toDouble()) * 100.0

        val isUnlockedByCalendar = !now.toInstant().isBefore(yearEnd.toInstant())
        val dayOfYear = when {
            now.year < 2027 -> 0
            now.year > 2027 -> 365
            else -> now.dayOfYear.coerceIn(1, 365)
        }

        // Day countdown (to next local midnight)
        val dayStart = now.toLocalDate().atStartOfDay(zone)
        val dayEnd = now.toLocalDate().plusDays(1).atStartOfDay(zone)
        val dayCd = periodBetween(now, dayStart, dayEnd, "اليوم الحالي")

        // Week countdown (Syria/Arab week: Sunday 00:00 -> next Sunday 00:00)
        val weekStartDate = now.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
        val weekStart = weekStartDate.atStartOfDay(zone)
        val weekEnd = weekStartDate.plusDays(7).atStartOfDay(zone)
        val weekCd = periodBetween(now, weekStart, weekEnd, "الأسبوع الحالي")

        // Month countdown
        val monthStartDate = now.toLocalDate().withDayOfMonth(1)
        val monthStart = monthStartDate.atStartOfDay(zone)
        val monthEnd = monthStartDate.plusMonths(1).atStartOfDay(zone)
        val monthName = monthNameArabic(now.monthValue)
        val monthCd = periodBetween(now, monthStart, monthEnd, monthName)

        // Year countdown
        val yDays = remainingYearSeconds / 86_400L
        val yHours = (remainingYearSeconds % 86_400L) / 3_600L
        val yMinutes = (remainingYearSeconds % 3_600L) / 60L
        val ySeconds = remainingYearSeconds % 60L
        val yearCd = PeriodCountdown(
            days = yDays,
            hours = yHours,
            minutes = yMinutes,
            seconds = ySeconds,
            elapsedProgress = yearProgress,
            subtitle = "حتى 1 يناير 2028"
        )

        return CountdownSnapshot(
            dayOfYear = dayOfYear,
            totalDaysInYear = 365,
            yearElapsedPercent = yearElapsedPercent,
            yearProgress = yearProgress,
            yearDaysRemaining = yDays,
            yearHoursRemaining = yHours,
            yearMinutesRemaining = yMinutes,
            yearSecondsRemaining = ySeconds,
            yearCountdown = yearCd,
            monthCountdown = monthCd,
            weekCountdown = weekCd,
            dayCountdown = dayCd,
            currentMonthNameArabic = monthName,
            isUnlockedByCalendar = isUnlockedByCalendar
        )
    }

    private fun periodBetween(
        now: ZonedDateTime,
        start: ZonedDateTime,
        end: ZonedDateTime,
        subtitle: String
    ): PeriodCountdown {
        val total = Duration.between(start, end).seconds.coerceAtLeast(1L)
        val elapsed = Duration.between(start, now).seconds.coerceIn(0L, total)
        val rem = (total - elapsed).coerceAtLeast(0L)
        return PeriodCountdown(
            days = rem / 86_400L,
            hours = (rem % 86_400L) / 3_600L,
            minutes = (rem % 3_600L) / 60L,
            seconds = rem % 60L,
            elapsedProgress = (elapsed.toDouble() / total.toDouble()).toFloat(),
            subtitle = subtitle
        )
    }
}
