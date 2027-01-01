package com.jaafar.capsule2027.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.jaafar.capsule2027.core.designsystem.theme.AppearanceMode
import com.jaafar.capsule2027.core.designsystem.theme.BlackSurfaceMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.capsuleDataStore: DataStore<Preferences> by preferencesDataStore(name = "capsule_settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val SELECTED_THEME = stringPreferencesKey("selected_theme")
        val APPEARANCE_MODE = stringPreferencesKey("appearance_mode")
        val BLACK_SURFACE_MODE = stringPreferencesKey("black_surface_mode")
        val WINDOW_START_MINUTES = intPreferencesKey("window_start_minutes")
        val WINDOW_END_MINUTES = intPreferencesKey("window_end_minutes")
        val TIMEZONE_ID = stringPreferencesKey("timezone_id")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val NEXT_ALARM_EPOCH_MS = longPreferencesKey("next_alarm_epoch_ms")
        val LAST_NOTIFIED_DATE = stringPreferencesKey("last_notified_date")
        val HIGH_WATERMARK_EPOCH_MS = longPreferencesKey("high_watermark_epoch_ms")
        val LAST_BOOT_ELAPSED_MS = longPreferencesKey("last_boot_elapsed_ms")
        val FLAG_SECURE_WHEN_SEALED = booleanPreferencesKey("flag_secure_when_sealed")
        val PREFER_HEVC = booleanPreferencesKey("prefer_hevc")
        val RECAP_INCLUDE_DATE = booleanPreferencesKey("recap_include_date")
        val RECAP_INCLUDE_MOOD = booleanPreferencesKey("recap_include_mood")
        val RECAP_INCLUDE_NOTE = booleanPreferencesKey("recap_include_note")
        val RECAP_CROSSFADE_ENABLED = booleanPreferencesKey("recap_crossfade_enabled")
        val RECAP_NORMALIZE_LUFS = booleanPreferencesKey("recap_normalize_lufs")
        val DEBUG_FORCE_UNLOCKED = booleanPreferencesKey("debug_force_unlocked")
        val LAST_RECAP_FILE_NAME = stringPreferencesKey("last_recap_file_name")
        val SECRET_PROMISE = stringPreferencesKey("secret_promise_to_2029")
    }

    val settingsFlow: Flow<UserSettings> = context.capsuleDataStore.data
        .catch { if (it is IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw it }
        .map { p ->
            UserSettings(
                onboardingCompleted = p[Keys.ONBOARDING_COMPLETED] ?: false,
                selectedTheme = p[Keys.SELECTED_THEME] ?: "OBSIDIAN",
                appearanceMode = AppearanceMode.fromId(p[Keys.APPEARANCE_MODE] ?: "DARK"),
                blackSurfaceMode = BlackSurfaceMode.fromId(p[Keys.BLACK_SURFACE_MODE] ?: "MATTE_DEAD"),
                windowStartMinutes = p[Keys.WINDOW_START_MINUTES] ?: 540,
                windowEndMinutes = p[Keys.WINDOW_END_MINUTES] ?: 1320,
                timezoneId = p[Keys.TIMEZONE_ID] ?: "Asia/Damascus",
                notificationsEnabled = p[Keys.NOTIFICATIONS_ENABLED] ?: true,
                nextAlarmEpochMs = p[Keys.NEXT_ALARM_EPOCH_MS] ?: 0L,
                lastNotifiedDate = p[Keys.LAST_NOTIFIED_DATE] ?: "",
                highWatermarkEpochMs = p[Keys.HIGH_WATERMARK_EPOCH_MS] ?: 0L,
                lastBootElapsedMs = p[Keys.LAST_BOOT_ELAPSED_MS] ?: 0L,
                flagSecureWhenSealed = p[Keys.FLAG_SECURE_WHEN_SEALED] ?: false,
                preferHevc = p[Keys.PREFER_HEVC] ?: true,
                recapIncludeDate = p[Keys.RECAP_INCLUDE_DATE] ?: true,
                recapIncludeMood = p[Keys.RECAP_INCLUDE_MOOD] ?: true,
                recapIncludeNote = p[Keys.RECAP_INCLUDE_NOTE] ?: true,
                recapCrossfadeEnabled = p[Keys.RECAP_CROSSFADE_ENABLED] ?: true,
                recapNormalizeLufs = p[Keys.RECAP_NORMALIZE_LUFS] ?: true,
                debugForceUnlocked = p[Keys.DEBUG_FORCE_UNLOCKED] ?: false,
                lastRecapFileName = p[Keys.LAST_RECAP_FILE_NAME] ?: "",
                secretPromiseTo2029 = p[Keys.SECRET_PROMISE] ?: ""
            )
        }

    suspend fun setOnboardingCompleted(done: Boolean) = edit { it[Keys.ONBOARDING_COMPLETED] = done }
    suspend fun setSelectedTheme(themeId: String) = edit { it[Keys.SELECTED_THEME] = themeId }
    suspend fun setAppearanceMode(mode: AppearanceMode) = edit { it[Keys.APPEARANCE_MODE] = mode.id }
    suspend fun setBlackSurfaceMode(mode: BlackSurfaceMode) = edit { it[Keys.BLACK_SURFACE_MODE] = mode.id }
    suspend fun setNotificationWindow(startMin: Int, endMin: Int) = edit {
        it[Keys.WINDOW_START_MINUTES] = startMin.coerceIn(0, 1439)
        it[Keys.WINDOW_END_MINUTES] = endMin.coerceIn(0, 1439)
    }
    suspend fun setTimezoneId(zoneId: String) = edit { it[Keys.TIMEZONE_ID] = zoneId }
    suspend fun setNotificationsEnabled(enabled: Boolean) = edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    suspend fun setNextAlarmEpochMs(epochMs: Long) = edit { it[Keys.NEXT_ALARM_EPOCH_MS] = epochMs }
    suspend fun setLastNotifiedDate(dateKey: String) = edit { it[Keys.LAST_NOTIFIED_DATE] = dateKey }
    suspend fun updateClockWatermark(watermarkMs: Long, elapsedMs: Long) = edit {
        it[Keys.HIGH_WATERMARK_EPOCH_MS] = watermarkMs
        it[Keys.LAST_BOOT_ELAPSED_MS] = elapsedMs
    }
    suspend fun setFlagSecureWhenSealed(enabled: Boolean) = edit { it[Keys.FLAG_SECURE_WHEN_SEALED] = enabled }
    suspend fun setPreferHevc(enabled: Boolean) = edit { it[Keys.PREFER_HEVC] = enabled }
    suspend fun setRecapIncludeDate(enabled: Boolean) = edit { it[Keys.RECAP_INCLUDE_DATE] = enabled }
    suspend fun setRecapIncludeMood(enabled: Boolean) = edit { it[Keys.RECAP_INCLUDE_MOOD] = enabled }
    suspend fun setRecapIncludeNote(enabled: Boolean) = edit { it[Keys.RECAP_INCLUDE_NOTE] = enabled }
    suspend fun setRecapCrossfade(enabled: Boolean) = edit { it[Keys.RECAP_CROSSFADE_ENABLED] = enabled }
    suspend fun setRecapNormalizeLufs(enabled: Boolean) = edit { it[Keys.RECAP_NORMALIZE_LUFS] = enabled }
    suspend fun setDebugForceUnlocked(unlocked: Boolean) = edit { it[Keys.DEBUG_FORCE_UNLOCKED] = unlocked }
    suspend fun setLastRecapFileName(name: String) = edit { it[Keys.LAST_RECAP_FILE_NAME] = name }
    suspend fun setSecretPromise(note: String) = edit { it[Keys.SECRET_PROMISE] = note.take(280) }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.capsuleDataStore.edit(block)
    }
}
