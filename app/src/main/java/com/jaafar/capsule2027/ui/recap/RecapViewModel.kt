package com.jaafar.capsule2027.ui.recap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import com.jaafar.capsule2027.core.designsystem.theme.AppearanceMode
import com.jaafar.capsule2027.data.preferences.SettingsRepository
import com.jaafar.capsule2027.data.preferences.UserSettings
import com.jaafar.capsule2027.data.recap.GalleryExporter
import com.jaafar.capsule2027.data.recap.RecapPipeline
import com.jaafar.capsule2027.data.recap.RecapProgress
import com.jaafar.capsule2027.data.vault.VaultLockGuard
import com.jaafar.capsule2027.data.vault.VaultRepository
import com.jaafar.capsule2027.domain.model.CapsuleMetadata
import com.jaafar.capsule2027.domain.model.UnlockedCapsuleClip
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class RecapUiState(
    val isUnlocked: Boolean = false,
    val checkedLock: Boolean = false,
    val settings: UserSettings = UserSettings(),
    val entries: List<CapsuleMetadata> = emptyList(),
    val generating: Boolean = false,
    val progressPercent: Int = 0,
    val recapFile: File? = null,
    val activeSingleClip: UnlockedCapsuleClip? = null,
    val statusMessage: String? = null,
    val showSurprise: Boolean = false
)

@UnstableApi
@HiltViewModel
class RecapViewModel @Inject constructor(
    private val lockGuard: VaultLockGuard,
    private val vaultRepository: VaultRepository,
    private val settingsRepository: SettingsRepository,
    private val recapPipeline: RecapPipeline,
    private val galleryExporter: GalleryExporter
) : ViewModel() {

    private val _unlocked = MutableStateFlow(false)
    private val _checked = MutableStateFlow(false)
    private val _entries = MutableStateFlow<List<CapsuleMetadata>>(emptyList())
    private val _generating = MutableStateFlow(false)
    private val _progress = MutableStateFlow(0)
    private val _recapFile = MutableStateFlow<File?>(null)
    private val _activeClip = MutableStateFlow<UnlockedCapsuleClip?>(null)
    private val _status = MutableStateFlow<String?>(null)
    private val _showSurprise = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            val ok = lockGuard.isUnlocked()
            _unlocked.value = ok
            _checked.value = true
            if (ok) {
                _entries.value = runCatching { vaultRepository.getAllMetadataUnlocked() }.getOrDefault(emptyList())
                val existing = vaultRepository.getRecapOutputFile()
                if (existing.exists() && existing.length() > 0L) {
                    _recapFile.value = existing
                }
            }
        }
    }

    val uiState: StateFlow<RecapUiState> = combine(
        _unlocked,
        _checked,
        settingsRepository.settingsFlow,
        _entries,
        _generating,
        _progress,
        _recapFile,
        _activeClip,
        _status,
        _showSurprise
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        RecapUiState(
            isUnlocked = arr[0] as Boolean,
            checkedLock = arr[1] as Boolean,
            settings = arr[2] as UserSettings,
            entries = arr[3] as List<CapsuleMetadata>,
            generating = arr[4] as Boolean,
            progressPercent = arr[5] as Int,
            recapFile = arr[6] as File?,
            activeSingleClip = arr[7] as UnlockedCapsuleClip?,
            statusMessage = arr[8] as String?,
            showSurprise = arr[9] as Boolean
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = RecapUiState()
    )

    fun setIncludeDate(v: Boolean) = viewModelScope.launch { settingsRepository.setRecapIncludeDate(v) }
    fun setIncludeMood(v: Boolean) = viewModelScope.launch { settingsRepository.setRecapIncludeMood(v) }
    fun setIncludeNote(v: Boolean) = viewModelScope.launch { settingsRepository.setRecapIncludeNote(v) }
    fun setNormalizeLufs(v: Boolean) = viewModelScope.launch { settingsRepository.setRecapNormalizeLufs(v) }
    fun setCrossfade(v: Boolean) = viewModelScope.launch { settingsRepository.setRecapCrossfade(v) }

    fun generateRecap(systemDark: Boolean) {
        if (_generating.value) return
        viewModelScope.launch {
            val s = settingsRepository.settingsFlow.first()
            val isDark = when (s.appearanceMode) {
                AppearanceMode.DARK -> true
                AppearanceMode.LIGHT -> false
                AppearanceMode.SYSTEM -> systemDark
            }
            _generating.value = true
            _status.value = null
            _progress.value = 0
            recapPipeline.generateRecap(s, isDark).collect { p ->
                when (p) {
                    is RecapProgress.Running -> _progress.value = p.percent
                    is RecapProgress.Completed -> {
                        _recapFile.value = p.outputFile
                        _generating.value = false
                        _progress.value = 100
                        settingsRepository.setLastRecapFileName(p.outputFile.name)
                    }
                    is RecapProgress.Failed -> {
                        _generating.value = false
                        _status.value = p.message
                    }
                }
            }
        }
    }

    fun exportToGallery(successMsg: String, errorMsg: String) {
        val file = _recapFile.value ?: return
        viewModelScope.launch {
            val res = galleryExporter.exportRecapToGallery(file)
            _status.value = if (res.isSuccess) successMsg else errorMsg
        }
    }

    fun openSingleClip(dateKey: String) {
        viewModelScope.launch {
            _activeClip.value = runCatching { vaultRepository.getUnlockedClipForDate(dateKey) }.getOrNull()
        }
    }

    fun dismissSingleClip() {
        _activeClip.value = null
        viewModelScope.launch { vaultRepository.shredRecapWork() }
    }

    fun setShowSurprise(show: Boolean) {
        _showSurprise.value = show
    }

    fun savePromise(text: String) = viewModelScope.launch {
        settingsRepository.setSecretPromise(text)
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch { vaultRepository.shredRecapWork() }
    }
}
