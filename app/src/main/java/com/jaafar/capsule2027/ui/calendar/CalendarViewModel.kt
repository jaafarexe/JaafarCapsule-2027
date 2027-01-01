package com.jaafar.capsule2027.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaafar.capsule2027.core.clock.CountdownCalculator
import com.jaafar.capsule2027.data.preferences.SettingsRepository
import com.jaafar.capsule2027.data.vault.VaultRepository
import com.jaafar.capsule2027.domain.model.CapsuleMetadata
import com.jaafar.capsule2027.domain.model.Mood
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class CalendarUiState(
    val selectedMonth: Int = 1,
    val today: LocalDate = LocalDate.of(2027, 1, 1),
    val entriesByDate: Map<String, CapsuleMetadata> = emptyMap(),
    val moodCounts: Map<Mood, Int> = emptyMap(),
    val recordedCount: Int = 0,
    val missedPastCount: Int = 0,
    val selectedEntry: CapsuleMetadata? = null
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    vaultRepository: VaultRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(
        Instant.now().atZone(CountdownCalculator.DEFAULT_ZONE).let {
            if (it.year == 2027) it.monthValue else 1
        }
    )
    private val _selectedEntry = MutableStateFlow<CapsuleMetadata?>(null)

    val uiState: StateFlow<CalendarUiState> = combine(
        vaultRepository.observeAllMetadata(),
        settingsRepository.settingsFlow,
        _selectedMonth,
        _selectedEntry
    ) { entries, settings, month, selected ->
        val zone = runCatching { ZoneId.of(settings.timezoneId) }.getOrDefault(CountdownCalculator.DEFAULT_ZONE)
        val today = Instant.now().atZone(zone).toLocalDate()
        val byDate = entries.associateBy { it.dateKey }
        val counts = Mood.entries.associateWith { m -> entries.count { it.mood == m } }.filterValues { it > 0 }
        val pastDaysIn2027 = when {
            today.year < 2027 -> 0
            today.year > 2027 -> 365
            else -> (today.dayOfYear - 1).coerceAtLeast(0)
        }
        val recordedBeforeToday = entries.count {
            runCatching { LocalDate.parse(it.dateKey) }.getOrNull()?.isBefore(today) == true
        }
        CalendarUiState(
            selectedMonth = month.coerceIn(1, 12),
            today = today,
            entriesByDate = byDate,
            moodCounts = counts,
            recordedCount = entries.size,
            missedPastCount = (pastDaysIn2027 - recordedBeforeToday).coerceAtLeast(0),
            selectedEntry = selected
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CalendarUiState()
    )

    fun selectMonth(month: Int) {
        _selectedMonth.value = month.coerceIn(1, 12)
    }

    fun selectEntry(entry: CapsuleMetadata?) {
        _selectedEntry.value = entry
    }
}
