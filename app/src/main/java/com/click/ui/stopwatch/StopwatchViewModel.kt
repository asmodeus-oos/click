package com.click.ui.stopwatch

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.click.data.db.LapEntity
import com.click.data.db.StopwatchStateEntity
import com.click.data.settings.SettingsRepository
import com.click.data.stopwatch.StopwatchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Stopwatch tab state. 50 ms display ticker while running, idle otherwise. */
@HiltViewModel
class StopwatchViewModel @Inject constructor(
    private val repo: StopwatchRepository,
    private val settings: SettingsRepository,
) : ViewModel() {

    val showHundredths: StateFlow<Boolean> = settings.showMs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val laps: StateFlow<List<LapEntity>> = repo.laps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val state: StateFlow<StopwatchStateEntity> = repo.state

    init {
        viewModelScope.launch { repo.snapshot() }
    }

    /**
     * Display total: Instant 16 ms cadence when running (~60 fps ultra-smooth sub-second rendering),
     * parked otherwise. Uses flatMapLatest so starting the stopwatch wakes the ticker with 0 ms latency.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val tick: StateFlow<Long> = repo.state.flatMapLatest { s ->
        flow {
            if (!s.running) {
                emit(s.accumulatedMillis)
            } else {
                while (true) {
                    val now = SystemClock.elapsedRealtime()
                    emit(
                        com.click.stopwatch.StopwatchMath.totalAt(
                            s.accumulatedMillis, s.running, s.startElapsedRealtime, now,
                        ),
                    )
                    delay(16L)
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    fun start() {
        viewModelScope.launch { repo.start() }
    }

    fun pause() {
        viewModelScope.launch { repo.pause() }
    }

    fun reset() {
        viewModelScope.launch { repo.reset() }
    }

    fun lap(onCapped: () -> Unit = {}) {
        viewModelScope.launch {
            if (!repo.lap()) onCapped()
        }
    }

    fun toggleHundredths() {
        viewModelScope.launch {
            settings.setShowMs(!showHundredths.value)
        }
    }
}
