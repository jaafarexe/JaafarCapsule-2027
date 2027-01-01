package com.jaafar.capsule2027.domain.model

data class PeriodCountdown(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val elapsedProgress: Float,
    val subtitle: String
)

data class CountdownSnapshot(
    val dayOfYear: Int,
    val totalDaysInYear: Int,
    val yearElapsedPercent: Double,
    val yearProgress: Float,
    val yearDaysRemaining: Long,
    val yearHoursRemaining: Long,
    val yearMinutesRemaining: Long,
    val yearSecondsRemaining: Long,
    val yearCountdown: PeriodCountdown,
    val monthCountdown: PeriodCountdown,
    val weekCountdown: PeriodCountdown,
    val dayCountdown: PeriodCountdown,
    val currentMonthNameArabic: String,
    val isUnlockedByCalendar: Boolean
)
