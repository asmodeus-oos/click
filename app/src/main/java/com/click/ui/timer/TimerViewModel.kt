package com.click.ui.timer

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.click.data.db.TimerEntity
import com.click.data.settings.SettingsRepository
import com.click.data.timer.TimerRepository
import com.click.timer.TimerNotifier
import com.click.timer.TimerScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Timer tab state. Expiry is clock-derived; the ticker only displays. */
@HiltViewModel
class TimerViewModel @Inject constructor(
    private val repo: TimerRepository,
    private val scheduler: TimerScheduler,
    private val notifier: TimerNotifier,
    settings: SettingsRepository,
) : ViewModel() {

    val singleTimer: StateFlow<Boolean> = settings.singleTimer
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val timers: StateFlow<List<TimerEntity>> = repo.timers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Instant responsive display ticker while running (50ms ~20fps); parks completely when idle. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val tick: StateFlow<Long> = repo.timers.flatMapLatest { list ->
        val running = list.any { it.state == TimerEntity.RUNNING }
        flow {
            emit(SystemClock.elapsedRealtime())
            if (running) {
                while (true) {
                    emit(SystemClock.elapsedRealtime())
                    delay(50L)
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SystemClock.elapsedRealtime())

    private val _deleted = MutableStateFlow<TimerEntity?>(null)
    val deleted: StateFlow<TimerEntity?> = _deleted.asStateFlow()

    fun add(totalMillis: Long, label: String = "") {
        viewModelScope.launch {
            val timer = repo.addAndStart(totalMillis, label)
            scheduler.arm(timer)
            refreshTray()
        }
    }

    fun pause(timer: TimerEntity) {
        viewModelScope.launch {
            repo.pause(timer)
            scheduler.disarm(timer.id)
            refreshTray()
        }
    }

    fun resume(timer: TimerEntity) {
        viewModelScope.launch {
            val started = repo.start(timer)
            scheduler.arm(started)
            refreshTray()
        }
    }

    fun addMinute(timer: TimerEntity) {
        viewModelScope.launch {
            repo.addMinute(timer)
            repo.get(timer.id)?.let { scheduler.arm(it) }
        }
    }

    fun stop(timer: TimerEntity) {
        viewModelScope.launch {
            scheduler.disarm(timer.id)
            if (timer.state == TimerEntity.EXPIRED) {
                repo.reset(timer)
            } else {
                repo.remove(timer)
            }
            refreshTray()
        }
    }

    fun deleteWithUndo(timer: TimerEntity) {
        viewModelScope.launch {
            _deleted.value = timer
            scheduler.disarm(timer.id)
            repo.remove(timer)
            refreshTray()
        }
    }

    fun undoDelete() {
        val timer = _deleted.value ?: return
        viewModelScope.launch {
            _deleted.value = null
            repo.add(timer.totalMillis, timer.label)
            refreshTray()
        }
    }

    fun clearUndo() {
        _deleted.value = null
    }

    private suspend fun refreshTray() {
        val running = repo.running().minByOrNull { it.endElapsedRealtime }
        if (running == null) {
            notifier.hideOngoing()
        } else {
            notifier.showOngoing(running, scheduler)
        }
    }
}
