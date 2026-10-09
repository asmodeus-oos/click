package com.click.timer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import android.os.Build
import android.os.SystemClock
import com.click.data.db.TimerEntity
import com.click.data.timer.TimerRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Exact expiry scheduling + boot rebase. Expiry itself is time-derived
 * (TimerMath), so a missed callback can never lose a timer — the worst case
 * is a late notification, never a wrong state.
 */
@Singleton
class TimerScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repo: TimerRepository,
) {
    companion object {
        const val ACTION_TIMER_FIRE = "com.click.timer.FIRE"
        const val ACTION_TIMER_ACTION = "com.click.timer.ACTION"
        const val EXTRA_TIMER_ID = "timer_id"
        const val EXTRA_OP = "op"
        const val OP_PAUSE = "pause"
        const val OP_RESUME = "resume"
        const val OP_ADD_MINUTE = "add_minute"
        const val OP_STOP = "stop"
    }

    private fun manager(): AlarmManager =
        context.getSystemService(AlarmManager::class.java)

    private fun fireIntent(timerId: Long): PendingIntent {
        val intent = Intent(context, TimerReceiver::class.java).apply {
            action = ACTION_TIMER_FIRE
            putExtra(EXTRA_TIMER_ID, timerId)
            data = "click://timer/$timerId".toUri()
        }
        return PendingIntent.getBroadcast(
            context,
            (timerId and 0x7FFFFFFF).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun actionIntent(timerId: Long, op: String): PendingIntent {
        val intent = Intent(context, TimerActionReceiver::class.java).apply {
            action = ACTION_TIMER_ACTION
            putExtra(EXTRA_TIMER_ID, timerId)
            putExtra(EXTRA_OP, op)
            data = "click://timer/$timerId/$op".toUri()
        }
        return PendingIntent.getBroadcast(
            context,
            ((timerId * 31 + op.hashCode()) and 0x7FFFFFFF).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    /** Arm the exact expiry callback for a running timer. */
    fun arm(timer: TimerEntity) {
        if (timer.state != TimerEntity.RUNNING) return
        val triggerAt = System.currentTimeMillis() +
            (timer.endElapsedRealtime - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        val pi = fireIntent(timer.id)
        if (com.click.alarm.AlarmCheckers.canScheduleExact(context)) {
            manager().setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        } else {
            // Inexact fallback: state still expires correctly by the clock;
            // only the alert may drift (banner explains why).
            manager().setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    fun disarm(timerId: Long) {
        manager().cancel(fireIntent(timerId))
    }

    /**
     * Boot/timezone repair: elapsedRealtime reset, so rebase every RUNNING
     * timer from its wall end. Already-past timers expire immediately.
     */
    suspend fun fixAfterBoot(notifier: TimerNotifier) {
        val nowWall = System.currentTimeMillis()
        repo.running().forEach { timer ->
            val left = TimerMath.rebaseAfterBoot(timer.wallEndMillis, nowWall)
            if (left <= 0L) {
                repo.markExpired(timer)
                notifier.showExpired(timer)
            } else {
                repo.start(timer.copy(state = TimerEntity.PAUSED, remainingMillis = left))
                repo.get(timer.id)?.let { arm(it) }
            }
        }
    }
}
