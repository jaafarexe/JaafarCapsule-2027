package com.jaafar.capsule2027.data.preferences

import com.jaafar.capsule2027.core.designsystem.theme.AppearanceMode
import com.jaafar.capsule2027.core.designsystem.theme.BlackSurfaceMode

data class UserSettings(
    val onboardingCompleted: Boolean = false,
    val selectedTheme: String = "OBSIDIAN",
    val appearanceMode: AppearanceMode = AppearanceMode.DARK,
    val blackSurfaceMode: BlackSurfaceMode = BlackSurfaceMode.MATTE_DEAD,
    val windowStartMinutes: Int = 540,  // 09:00
    val windowEndMinutes: Int = 1320,   // 22:00
    val timezoneId: String = "Asia/Damascus",
    val notificationsEnabled: Boolean = true,
    val nextAlarmEpochMs: Long = 0L,
    val lastNotifiedDate: String = "",
    val highWatermarkEpochMs: Long = 0L,
    val lastBootElapsedMs: Long = 0L,
    val flagSecureWhenSealed: Boolean = false,
    val preferHevc: Boolean = true,
    val recapIncludeDate: Boolean = true,
    val recapIncludeMood: Boolean = true,
    val recapIncludeNote: Boolean = true,
    val recapCrossfadeEnabled: Boolean = true,
    val recapNormalizeLufs: Boolean = true,
    val debugForceUnlocked: Boolean = false,
    val lastRecapFileName: String = "",
    val secretPromiseTo2029: String = ""
)
