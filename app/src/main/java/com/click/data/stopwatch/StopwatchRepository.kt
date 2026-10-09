package com.click.data.stopwatch

import android.os.SystemClock
import com.click.data.db.LapEntity
import com.click.data.db.MAX_LAPS
import com.click.data.db.StopwatchDao
import com.click.data.db.StopwatchStateEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Stopwatch persistence. Survives process death; monotonic throughout. */
@Singleton
class StopwatchRepository @Inject constructor(
    private val dao: StopwatchDao,
) {
    val laps: Flow<List<LapEntity>> = dao.observeLaps()

    private val _state = MutableStateFlow(StopwatchStateEntity())
    val state: StateFlow<StopwatchStateEntity> = _state.asStateFlow()

    @Volatile
    private var initialized = false

    suspend fun snapshot(nowElapsed: Long = SystemClock.elapsedRealtime()): StopwatchStateEntity {
        if (!initialized) {
            val fromDb = dao.getState()
            if (fromDb != null) {
                _state.value = fromDb
            }
            initialized = true
        }
        return _state.value
    }

    suspend fun totalAt(nowElapsed: Long = SystemClock.elapsedRealtime()): Long {
        val s = snapshot(nowElapsed)
        return com.click.stopwatch.StopwatchMath.totalAt(
            s.accumulatedMillis, s.running, s.startElapsedRealtime, nowElapsed,
        )
    }

    suspend fun start() {
        val s = snapshot()
        if (s.running) return
        val updated = s.copy(running = true, startElapsedRealtime = SystemClock.elapsedRealtime())
        _state.value = updated
        persist(updated)
    }

    suspend fun pause() {
        val s = snapshot()
        if (!s.running) return
        val now = SystemClock.elapsedRealtime()
        val total = com.click.stopwatch.StopwatchMath.totalAt(
            s.accumulatedMillis, true, s.startElapsedRealtime, now,
        )
        val updated = s.copy(running = false, accumulatedMillis = total)
        _state.value = updated
        persist(updated)
    }

    suspend fun reset() {
        val updated = StopwatchStateEntity()
        _state.value = updated
        persist(updated)
        dao.clearLaps()
    }

    /** Returns false when the lap cap is reached (caller shows it). */
    suspend fun lap(): Boolean {
        if (dao.lapCount() >= MAX_LAPS) return false
        val now = SystemClock.elapsedRealtime()
        val s = snapshot(now)
        val total = com.click.stopwatch.StopwatchMath.totalAt(
            s.accumulatedMillis, s.running, s.startElapsedRealtime, now,
        )
        val laps = dao.getLaps()
        val prevTotal = laps.lastOrNull()?.totalMillis ?: 0L
        dao.insertLap(
            LapEntity(
                lapNumber = laps.size + 1,
                lapMillis = (total - prevTotal).coerceAtLeast(0L),
                totalMillis = total,
            ),
        )
        return true
    }

    private suspend fun persist(state: StopwatchStateEntity) {
        if (dao.getState() == null) {
            dao.insertState(state)
        } else {
            dao.updateState(state)
        }
    }
}
