package com.click.ui.clock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.click.data.clock.ClockRepository
import com.click.data.db.ZoneEntity
import com.click.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Clock tab state: home zone (always live), pinned zones, one-second clock. */
@HiltViewModel
class ClockViewModel @Inject constructor(
    private val repo: ClockRepository,
    settings: SettingsRepository,
) : ViewModel() {

    val use24h = settings.use24h
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val zones: StateFlow<List<ZoneEntity>> = repo.zones
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Wall-clock tick; runs only while collected. Clocks show wall time. */
    val nowMillis: StateFlow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1_000L)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), System.currentTimeMillis())

    fun homeZoneId(): String = repo.homeZoneId()

    fun addZone(zoneId: String) {
        viewModelScope.launch { repo.addZone(zoneId) }
    }

    fun removeZone(id: Long) {
        viewModelScope.launch { repo.removeZone(id) }
    }

    fun moveZone(from: Int, to: Int) {
        viewModelScope.launch { repo.moveZone(from, to) }
    }

    private val _deleted = MutableStateFlow<ZoneEntity?>(null)
    val deleted: StateFlow<ZoneEntity?> = _deleted.asStateFlow()

    fun deleteWithUndo(zone: ZoneEntity) {
        viewModelScope.launch {
            _deleted.value = zone
            repo.removeZone(zone.id)
            delay(3000L)
            if (_deleted.value?.id == zone.id) {
                _deleted.value = null
            }
        }
    }

    fun undoDelete() {
        val zone = _deleted.value ?: return
        viewModelScope.launch {
            _deleted.value = null
            repo.addZone(zone.zoneId, zone.label)
        }
    }

    fun clearUndo() {
        _deleted.value = null
    }
}
