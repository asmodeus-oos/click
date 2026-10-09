package com.click.ui.alarm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.click.alarm.AlarmScheduler
import com.click.data.alarm.AlarmRepository
import com.click.data.db.AlarmEntity
import com.click.data.backup.DataBackupManager
import com.click.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Alarm tab state. Every write re-arms the scheduler — no silent drift. */
@HiltViewModel
class AlarmViewModel @Inject constructor(
    private val repo: AlarmRepository,
    private val scheduler: AlarmScheduler,
    private val backupManager: DataBackupManager,
    settings: SettingsRepository,
) : ViewModel() {

    fun shareAlarm(context: android.content.Context, alarm: AlarmEntity) {
        backupManager.shareSingleAlarm(context, alarm)
    }

    suspend fun getAlarm(id: Long): AlarmEntity? = repo.get(id)

    val alarms: StateFlow<List<AlarmEntity>> = repo.alarms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val use24h: StateFlow<Boolean> = settings.use24h
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)
    val defaultSnooze: StateFlow<Int> = settings.defaultSnooze
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 10)

    fun toggle(alarm: AlarmEntity, on: Boolean) {
        viewModelScope.launch {
            repo.setEnabled(alarm, on)
            if (on) {
                scheduler.schedule(alarm.id)
            } else {
                scheduler.cancelAllCounts(alarm.id)
            }
        }
    }

    fun save(alarm: AlarmEntity, isNew: Boolean) {
        viewModelScope.launch {
            if (isNew) {
                val id = repo.add(alarm.copy(id = 0L))
                scheduler.schedule(id)
            } else {
                repo.update(alarm)
                scheduler.schedule(alarm.id)
            }
            clearUndo()
        }
    }

    fun duplicate(alarm: AlarmEntity) {
        viewModelScope.launch {
            val id = repo.duplicate(alarm)
            scheduler.schedule(id)
        }
    }

    private val _deleted = MutableStateFlow<AlarmEntity?>(null)
    val deleted: StateFlow<AlarmEntity?> = _deleted.asStateFlow()

    fun deleteWithUndo(alarm: AlarmEntity) {
        viewModelScope.launch {
            _deleted.value = alarm
            scheduler.cancelAllCounts(alarm.id)
            repo.delete(alarm)
            kotlinx.coroutines.delay(3000L)
            if (_deleted.value?.id == alarm.id) {
                _deleted.value = null
            }
        }
    }

    fun undoDelete() {
        val alarm = _deleted.value ?: return
        viewModelScope.launch {
            _deleted.value = null
            val id = repo.add(alarm.copy(id = 0L))
            scheduler.schedule(id)
        }
    }

    fun clearUndo() {
        _deleted.value = null
    }
}
