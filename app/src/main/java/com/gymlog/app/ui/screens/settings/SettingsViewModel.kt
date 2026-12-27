package com.gymlog.app.ui.screens.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymlog.app.data.repository.AppSettings
import com.gymlog.app.data.repository.BackupManager
import com.gymlog.app.data.repository.SettingsRepository
import com.gymlog.app.data.repository.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val backupManager: BackupManager
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun setDefaultRestSeconds(seconds: Int) {
        viewModelScope.launch { settingsRepository.setDefaultRestSeconds(seconds) }
    }

    fun setKeepScreenAwake(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setKeepScreenAwake(enabled) }
    }

    fun setAutoStartRestTimer(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoStartRestTimer(enabled) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun exportJson(uri: Uri) {
        viewModelScope.launch {
            backupManager.exportJsonToUri(uri)
                .onSuccess { count -> _statusMessage.value = "Backup saved ($count workouts)." }
                .onFailure { _statusMessage.value = "Export failed: ${it.localizedMessage}" }
        }
    }

    fun importJson(uri: Uri) {
        viewModelScope.launch {
            backupManager.importJsonFromUri(uri)
                .onSuccess { payload ->
                    _statusMessage.value = "Restored ${payload.workouts.size} workouts and ${payload.routines.size} routines."
                }
                .onFailure { _statusMessage.value = "Import failed: ${it.localizedMessage}" }
        }
    }

    fun exportCsv(uri: Uri) {
        viewModelScope.launch {
            backupManager.exportWorkoutsCsvToUri(uri)
                .onSuccess { rows -> _statusMessage.value = "CSV exported ($rows logged sets)." }
                .onFailure { _statusMessage.value = "CSV export failed: ${it.localizedMessage}" }
        }
    }

    fun clearStatus() {
        _statusMessage.value = null
    }

    class Factory(
        private val settingsRepository: SettingsRepository,
        private val backupManager: BackupManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(settingsRepository, backupManager) as T
        }
    }
}
