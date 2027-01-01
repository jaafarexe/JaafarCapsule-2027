package com.jaafar.capsule2027.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaafar.capsule2027.core.designsystem.theme.AppearanceMode
import com.jaafar.capsule2027.core.designsystem.theme.BlackSurfaceMode
import com.jaafar.capsule2027.data.preferences.SettingsRepository
import com.jaafar.capsule2027.data.preferences.UserSettings
import com.jaafar.capsule2027.data.vault.VaultRepository
import com.jaafar.capsule2027.notifications.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val vaultCount: Int = 0,
    val vaultSizeBytes: Long = 0L,
    val canScheduleExact: Boolean = true,
    val toastMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val vaultRepository: VaultRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _toast = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.settingsFlow,
        vaultRepository.observeCount(),
        vaultRepository.observeTotalSizeBytes(),
        _toast
    ) { settings, count, bytes, toast ->
        SettingsUiState(
            settings = settings,
            vaultCount = count,
            vaultSizeBytes = bytes,
            canScheduleExact = reminderScheduler.canScheduleExact(),
            toastMessage = toast
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SettingsUiState()
    )

    fun setTheme(paletteId: String) = viewModelScope.launch {
        settingsRepository.setSelectedTheme(paletteId)
    }

    fun setAppearance(mode: AppearanceMode) = viewModelScope.launch {
        settingsRepository.setAppearanceMode(mode)
    }

    fun setBlackSurface(mode: BlackSurfaceMode) = viewModelScope.launch {
        settingsRepository.setBlackSurfaceMode(mode)
    }

    fun setNotificationsEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setNotificationsEnabled(enabled)
        reminderScheduler.scheduleNextReminder(forceReschedule = true)
    }

    fun adjustWindow(startHour: Int, endHour: Int) = viewModelScope.launch {
        val start = (startHour.coerceIn(0, 22)) * 60
        val end = maxOf(endHour.coerceIn(1, 23) * 60, start + 60).coerceAtMost(23 * 60 + 59)
        settingsRepository.setNotificationWindow(start, end)
        reminderScheduler.scheduleNextReminder(forceReschedule = true)
    }

    fun setTimezoneId(zoneId: String) = viewModelScope.launch {
        settingsRepository.setTimezoneId(zoneId)
        reminderScheduler.scheduleNextReminder(forceReschedule = true)
    }

    fun setFlagSecure(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setFlagSecureWhenSealed(enabled)
    }

    fun setPreferHevc(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setPreferHevc(enabled)
    }

    fun setDebugUnlocked(unlocked: Boolean) = viewModelScope.launch {
        settingsRepository.setDebugForceUnlocked(unlocked)
    }

    fun triggerDebugNotification(message: String) {
        reminderScheduler.scheduleDebugTestIn5Seconds()
        _toast.value = message
    }

    fun seedDebugEntries(message: String) = viewModelScope.launch {
        vaultRepository.seedDebugDemoEntries()
        _toast.value = message
    }

    fun clearToast() {
        _toast.value = null
    }
}
