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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Timer tab state. Expiry is clock-derived; the ticker only displays with 0ms instantaneous response. */
@HiltViewModel
class TimerViewModel @Inject constructor(
    private val repo: TimerRepository,
    private val scheduler: TimerScheduler,
    private val notifier: TimerNotifier,
    settings: SettingsRepository,
) : ViewModel() {

    val singleTimer: StateFlow<Boolean> = settings.singleTimer
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    // Immediate in-memory cache to guarantee 0ms UI latency when starting/stopping/resuming
    private val _optimisticTimers = MutableStateFlow<List<TimerEntity>?>(null)

    val timers: StateFlow<List<TimerEntity>> = combine(
        repo.timers,
        _optimisticTimers,
    ) { dbTimers, optimistic ->
        optimistic ?: dbTimers
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Instant responsive display ticker while running (16ms ~60fps); parks completely when idle. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val tick: StateFlow<Long> = timers.flatMapLatest { list ->
        val running = list.any { it.state == TimerEntity.RUNNING }
        flow {
            emit(SystemClock.elapsedRealtime())
            if (running) {
                while (true) {
                    emit(SystemClock.elapsedRealtime())
                    delay(16L)
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SystemClock.elapsedRealtime())

    private val _deleted = MutableStateFlow<TimerEntity?>(null)
    val deleted: StateFlow<TimerEntity?> = _deleted.asStateFlow()

    fun add(totalMillis: Long, label: String = "") {
        val now = SystemClock.elapsedRealtime()
        val tempId = -(System.currentTimeMillis())
        val optimistic = TimerEntity(
            id = tempId,
            label = label,
            totalMillis = totalMillis,
            remainingMillis = totalMillis,
            state = TimerEntity.RUNNING,
            endElapsedRealtime = now + totalMillis,
            wallEndMillis = System.currentTimeMillis() + totalMillis,
        )
        // Show in UI immediately (0ms latency)
        _optimisticTimers.value = listOf(optimistic) + (timers.value)
        viewModelScope.launch {
            val timer = repo.addAndStart(totalMillis, label)
            scheduler.arm(timer)
            refreshTray()
            _optimisticTimers.value = null
        }
    }

    fun pause(timer: TimerEntity) {
        val now = SystemClock.elapsedRealtime()
        val left = (timer.endElapsedRealtime - now).coerceAtLeast(0L)
        val paused = timer.copy(state = TimerEntity.PAUSED, remainingMillis = left)
        // Instant freeze in UI
        _optimisticTimers.value = timers.value.map { if (it.id == timer.id) paused else it }
        viewModelScope.launch {
            repo.pause(timer)
            scheduler.disarm(timer.id)
            refreshTray()
            _optimisticTimers.value = null
        }
    }

    fun resume(timer: TimerEntity) {
        val now = SystemClock.elapsedRealtime()
        val remaining = if (timer.state == TimerEntity.PAUSED) timer.remainingMillis else timer.totalMillis
        val running = timer.copy(
            state = TimerEntity.RUNNING,
            remainingMillis = remaining,
            endElapsedRealtime = now + remaining,
            wallEndMillis = System.currentTimeMillis() + remaining,
        )
        // Instant continuation in UI
        _optimisticTimers.value = timers.value.map { if (it.id == timer.id) running else it }
        viewModelScope.launch {
            val started = repo.start(timer)
            scheduler.arm(started)
            refreshTray()
            _optimisticTimers.value = null
        }
    }

    fun addMinute(timer: TimerEntity) {
        val delta = 60_000L
        val updated = timer.copy(
            totalMillis = timer.totalMillis + delta,
            remainingMillis = timer.remainingMillis + delta,
            endElapsedRealtime = timer.endElapsedRealtime + delta,
            wallEndMillis = timer.wallEndMillis + delta,
        )
        _optimisticTimers.value = timers.value.map { if (it.id == timer.id) updated else it }
        viewModelScope.launch {
            repo.addMinute(timer)
            repo.get(timer.id)?.let { scheduler.arm(it) }
            _optimisticTimers.value = null
        }
    }

    fun stop(timer: TimerEntity) {
        _optimisticTimers.value = timers.value.filter { it.id != timer.id }
        viewModelScope.launch {
            scheduler.disarm(timer.id)
            if (timer.state == TimerEntity.EXPIRED) {
                repo.reset(timer)
            } else {
                repo.remove(timer)
            }
            refreshTray()
            _optimisticTimers.value = null
        }
    }

    fun deleteWithUndo(timer: TimerEntity) {
        _deleted.value = timer
        _optimisticTimers.value = timers.value.filter { it.id != timer.id }
        viewModelScope.launch {
            scheduler.disarm(timer.id)
            repo.remove(timer)
            refreshTray()
            _optimisticTimers.value = null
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
