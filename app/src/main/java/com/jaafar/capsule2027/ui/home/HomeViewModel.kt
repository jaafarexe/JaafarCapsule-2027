package com.jaafar.capsule2027.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaafar.capsule2027.core.clock.CountdownCalculator
import com.jaafar.capsule2027.core.clock.VaultClock
import com.jaafar.capsule2027.data.preferences.SettingsRepository
import com.jaafar.capsule2027.data.preferences.UserSettings
import com.jaafar.capsule2027.data.vault.VaultLockGuard
import com.jaafar.capsule2027.data.vault.VaultRepository
import com.jaafar.capsule2027.domain.model.CapsuleMetadata
import com.jaafar.capsule2027.domain.model.CountdownSnapshot
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class HomeUiState(
    val countdown: CountdownSnapshot = CountdownCalculator.compute(
        java.time.ZonedDateTime.of(2027, 1, 1, 9, 0, 0, 0, CountdownCalculator.DEFAULT_ZONE)
    ),
    val recordedCount: Int = 0,
    val currentStreak: Int = 0,
    val todayEntry: CapsuleMetadata? = null,
    val isUnlocked: Boolean = false,
    val forwardJumpWarning: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val windowStartLabel: String = "09:00",
    val windowEndLabel: String = "22:00"
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val vaultRepository: VaultRepository,
    private val vaultLockGuard: VaultLockGuard,
    private val settingsRepository: SettingsRepository,
    private val clock: VaultClock
) : ViewModel() {

    private val _ticker = MutableStateFlow(0L)
    private val _unlocked = MutableStateFlow(false)
    private val _tamperWarning = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            while (isActive) {
                _unlocked.value = vaultLockGuard.isUnlocked()
                _tamperWarning.value = clock.isForwardJumpDetected()
                _ticker.value = System.currentTimeMillis()
                delay(1_000L)
            }
        }
    }

    val uiState: StateFlow<HomeUiState> = combine(
        vaultRepository.observeAllMetadata(),
        settingsRepository.settingsFlow,
        _ticker,
        _unlocked,
        _tamperWarning
    ) { entries, settings, _, unlocked, tamper ->
        buildState(entries, settings, unlocked, tamper)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HomeUiState()
    )

    private fun buildState(
        entries: List<CapsuleMetadata>,
        settings: UserSettings,
        unlocked: Boolean,
        tamper: Boolean
    ): HomeUiState {
        val zone = try {
            ZoneId.of(settings.timezoneId)
        } catch (_: Throwable) {
            CountdownCalculator.DEFAULT_ZONE
        }
        val now = java.time.Instant.now().atZone(zone)
        val snapshot = CountdownCalculator.compute(now)
        val todayKey = now.toLocalDate().toString()
        val todayEntry = entries.firstOrNull { it.dateKey == todayKey }
        val streak = computeCurrentStreak(entries, now.toLocalDate())

        return HomeUiState(
            countdown = snapshot,
            recordedCount = entries.size,
            currentStreak = streak,
            todayEntry = todayEntry,
            isUnlocked = unlocked,
            forwardJumpWarning = tamper,
            notificationsEnabled = settings.notificationsEnabled,
            windowStartLabel = formatMinutes(settings.windowStartMinutes),
            windowEndLabel = formatMinutes(settings.windowEndMinutes)
        )
    }

    private fun computeCurrentStreak(entries: List<CapsuleMetadata>, today: LocalDate): Int {
        if (entries.isEmpty()) return 0
        val recordedDates = entries.mapNotNull { runCatching { LocalDate.parse(it.dateKey) }.getOrNull() }.toSet()
        var cursor = if (recordedDates.contains(today)) today else today.minusDays(1)
        var streak = 0
        while (recordedDates.contains(cursor)) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    private fun formatMinutes(totalMinutes: Int): String {
        val h = (totalMinutes / 60).coerceIn(0, 23)
        val m = (totalMinutes % 60).coerceIn(0, 59)
        return String.format(java.util.Locale.US, "%02d:%02d", h, m)
    }
}
