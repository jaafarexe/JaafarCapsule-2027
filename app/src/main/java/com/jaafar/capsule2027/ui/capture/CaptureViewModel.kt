package com.jaafar.capsule2027.ui.capture

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jaafar.capsule2027.data.preferences.SettingsRepository
import com.jaafar.capsule2027.data.vault.VaultRepository
import com.jaafar.capsule2027.data.vault.VaultStorageManager
import com.jaafar.capsule2027.domain.model.Mood
import com.jaafar.capsule2027.notifications.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

enum class CapturePhase {
    VIEWFINDER,
    RECORDING,
    MOOD_SHEET,
    SAVING,
    SEALED
}

data class CaptureUiState(
    val phase: CapturePhase = CapturePhase.VIEWFINDER,
    val selectedMood: Mood = Mood.HAPPY,
    val note: String = "",
    val isFrontCamera: Boolean = false,
    val torchEnabled: Boolean = false,
    val preferHevc: Boolean = true,
    val recordedCodec: String = "H264",
    val errorMessage: String? = null
)

@HiltViewModel
class CaptureViewModel @Inject constructor(
    private val vaultRepository: VaultRepository,
    private val storageManager: VaultStorageManager,
    private val settingsRepository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(CaptureUiState())
    val uiState: StateFlow<CaptureUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val prefs = settingsRepository.settingsFlow.first()
            _uiState.update { it.copy(preferHevc = prefs.preferHevc) }
        }
    }

    fun pendingOutputFile(): File = storageManager.pendingCaptureFile()

    fun hasEnoughStorage(): Boolean = storageManager.availableInternalBytes() >= MIN_STORAGE_BYTES

    fun toggleCameraLens() {
        _uiState.update { it.copy(isFrontCamera = !it.isFrontCamera, torchEnabled = false) }
    }

    fun toggleTorch() {
        _uiState.update { it.copy(torchEnabled = !it.torchEnabled) }
    }

    fun onRecordingStarted(codec: String) {
        _uiState.update { it.copy(phase = CapturePhase.RECORDING, recordedCodec = codec, errorMessage = null) }
    }

    fun onRecordingFinalized(success: Boolean, error: String? = null) {
        if (success) {
            _uiState.update { it.copy(phase = CapturePhase.MOOD_SHEET, errorMessage = null) }
        } else {
            viewModelScope.launch { storageManager.shredAndDelete(storageManager.pendingCaptureFile()) }
            _uiState.update { it.copy(phase = CapturePhase.VIEWFINDER, errorMessage = error) }
        }
    }

    fun selectMood(mood: Mood) {
        _uiState.update { it.copy(selectedMood = mood) }
    }

    fun updateNote(text: String) {
        _uiState.update { it.copy(note = text.replace("\n", " ").take(140)) }
    }

    fun sealCapture() {
        val current = _uiState.value
        if (current.phase == CapturePhase.SAVING || current.phase == CapturePhase.SEALED) return
        _uiState.update { it.copy(phase = CapturePhase.SAVING, errorMessage = null) }
        viewModelScope.launch {
            try {
                vaultRepository.sealPendingCapture(
                    mood = current.selectedMood,
                    note = current.note,
                    durationMs = 1000L,
                    codec = current.recordedCodec,
                    cameraLens = if (current.isFrontCamera) "FRONT" else "BACK"
                )
                reminderScheduler.scheduleNextReminder(forceReschedule = true)
                _uiState.update { it.copy(phase = CapturePhase.SEALED) }
            } catch (t: Throwable) {
                storageManager.shredAndDelete(storageManager.pendingCaptureFile())
                _uiState.update {
                    it.copy(phase = CapturePhase.VIEWFINDER, errorMessage = t.localizedMessage)
                }
            }
        }
    }

    fun discardPending() {
        viewModelScope.launch {
            storageManager.shredAndDelete(storageManager.pendingCaptureFile())
        }
    }

    companion object {
        const val CAPTURE_DURATION_MS = 1000L
        const val MIN_STORAGE_BYTES = 50L * 1024L * 1024L
    }
}
