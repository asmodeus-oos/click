package com.click.data.timer

import android.os.SystemClock
import com.click.data.db.TimerDao
import com.click.data.db.TimerEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/** Timer CRUD. Time math lives in TimerMath; firing lives in TimerScheduler. */
@Singleton
class TimerRepository @Inject constructor(
    private val dao: TimerDao,
) {
    val timers: Flow<List<TimerEntity>> = dao.observeAll()

    suspend fun get(id: Long): TimerEntity? = dao.getById(id)

    suspend fun add(totalMillis: Long, label: String = ""): Long {
        require(totalMillis > 0L) { "timer needs a duration" }
        return dao.insert(
            TimerEntity(
                label = label,
                totalMillis = totalMillis,
                remainingMillis = totalMillis,
                state = TimerEntity.PAUSED,
            ),
        )
    }

    suspend fun addAndStart(totalMillis: Long, label: String = ""): TimerEntity {
        require(totalMillis > 0L) { "timer needs a duration" }
        val now = SystemClock.elapsedRealtime()
        val timer = TimerEntity(
            label = label,
            totalMillis = totalMillis,
            remainingMillis = totalMillis,
            state = TimerEntity.RUNNING,
            endElapsedRealtime = now + totalMillis,
            wallEndMillis = System.currentTimeMillis() + totalMillis,
        )
        val id = dao.insert(timer)
        return timer.copy(id = id)
    }

    suspend fun start(timer: TimerEntity): TimerEntity {
        val now = SystemClock.elapsedRealtime()
        val remaining = if (timer.state == TimerEntity.PAUSED) {
            timer.remainingMillis
        } else {
            timer.totalMillis
        }.coerceAtLeast(1L)
        val updated = timer.copy(
            state = TimerEntity.RUNNING,
            remainingMillis = remaining,
            endElapsedRealtime = now + remaining,
            wallEndMillis = System.currentTimeMillis() + remaining,
        )
        dao.update(updated)
        return updated
    }

    suspend fun pause(timer: TimerEntity) {
        if (timer.state != TimerEntity.RUNNING) return
        val left = (timer.endElapsedRealtime - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        dao.update(timer.copy(state = TimerEntity.PAUSED, remainingMillis = left))
    }

    suspend fun addMinute(timer: TimerEntity, minutes: Long = 1L) {
        val delta = minutes * 60_000L
        val now = SystemClock.elapsedRealtime()
        when (timer.state) {
            TimerEntity.RUNNING -> dao.update(
                timer.copy(
                    totalMillis = timer.totalMillis + delta,
                    endElapsedRealtime = timer.endElapsedRealtime + delta,
                    wallEndMillis = timer.wallEndMillis + delta,
                ),
            )
            TimerEntity.PAUSED -> dao.update(
                timer.copy(
                    totalMillis = timer.totalMillis + delta,
                    remainingMillis = timer.remainingMillis + delta,
                ),
            )
            else -> {
                // Expired +1:00 revives it (matches the firing action).
                val fresh = (timer.totalMillis + delta).coerceAtLeast(1L)
                dao.update(
                    timer.copy(
                        totalMillis = fresh,
                        remainingMillis = fresh,
                        state = TimerEntity.RUNNING,
                        endElapsedRealtime = now + fresh,
                        wallEndMillis = System.currentTimeMillis() + fresh,
                    ),
                )
            }
        }
    }

    suspend fun reset(timer: TimerEntity) {
        dao.update(
            timer.copy(
                state = TimerEntity.PAUSED,
                remainingMillis = timer.totalMillis,
            ),
        )
    }

    suspend fun markExpired(timer: TimerEntity) {
        if (timer.state == TimerEntity.RUNNING) {
            dao.update(timer.copy(state = TimerEntity.EXPIRED, remainingMillis = 0L))
        }
    }

    suspend fun remove(timer: TimerEntity) = dao.delete(timer)

    suspend fun running(): List<TimerEntity> = dao.getRunning()
}
