package com.click.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.click.data.backup.DataBackupManager
import com.click.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Settings shell state: every row reads and writes through here. */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repo: SettingsRepository,
    private val backupManager: DataBackupManager,
) : ViewModel() {

    val themeMode: StateFlow<String> = repo.themeMode
    val monetEnabled: StateFlow<Boolean> = repo.monetEnabled
    val accentColorHex: StateFlow<String> = repo.accentColorHex
    val fontMode: StateFlow<String> = repo.fontMode
    val customFontName: StateFlow<String?> = repo.customFontName
    val use24h: StateFlow<Boolean> = repo.use24h
    val showMs: StateFlow<Boolean> = repo.showMs
    val singleTimer: StateFlow<Boolean> = repo.singleTimer
    val defaultSnooze: StateFlow<Int> = repo.defaultSnooze

    private val _backupStatus = MutableStateFlow<String?>(null)
    val backupStatus: StateFlow<String?> = _backupStatus.asStateFlow()

    fun setTheme(mode: String) {
        viewModelScope.launch { repo.setThemeMode(mode) }
    }

    fun toggleTheme() {
        val next = if (themeMode.value == "dark") "light" else "dark"
        setTheme(next)
    }

    fun setMonetEnabled(enabled: Boolean) {
        viewModelScope.launch { repo.setMonetEnabled(enabled) }
    }

    fun setAccentColorHex(hex: String) {
        viewModelScope.launch { repo.setAccentColorHex(hex) }
    }

    fun setFontMode(mode: String) {
        viewModelScope.launch { repo.setFontMode(mode) }
    }

    fun importCustomFont(uri: Uri, displayName: String) {
        viewModelScope.launch {
            val success = repo.importCustomFont(uri, displayName)
            if (success) {
                _backupStatus.value = "Font applied: $displayName"
            } else {
                _backupStatus.value = "Failed to load font file: $displayName"
            }
        }
    }

    fun setUse24h(value: Boolean) {
        viewModelScope.launch { repo.setUse24h(value) }
    }

    fun setShowMs(value: Boolean) {
        viewModelScope.launch { repo.setShowMs(value) }
    }

    fun setSingleTimer(value: Boolean) {
        viewModelScope.launch { repo.setSingleTimer(value) }
    }

    fun setDefaultSnooze(minutes: Int) {
        viewModelScope.launch { repo.setDefaultSnooze(minutes) }
    }

    fun exportAndShareBackup(context: Context) {
        viewModelScope.launch {
            try {
                val json = backupManager.exportBackupJson()
                backupManager.shareBackup(context, json)
                _backupStatus.value = "Backup generated successfully"
            } catch (e: Exception) {
                _backupStatus.value = "Export failed: ${e.message}"
            }
        }
    }

    fun importBackup(jsonString: String) {
        viewModelScope.launch {
            when (val result = backupManager.importBackupJson(jsonString)) {
                is DataBackupManager.Result.Success -> {
                    _backupStatus.value = "Imported ${result.alarmsCount} alarms and settings"
                }
                is DataBackupManager.Result.Error -> {
                    _backupStatus.value = "Import error: ${result.message}"
                }
            }
        }
    }

    fun clearBackupStatus() {
        _backupStatus.value = null
    }
}
