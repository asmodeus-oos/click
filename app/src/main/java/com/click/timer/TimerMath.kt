package com.click.timer

import com.click.data.db.TimerEntity

/**
 * Pure timer math over monotonic time (unit-tested). UI ticks only *display*
 * these values; expiry is a fact of the clock, never of a callback firing.
 */
object TimerMath {

    /** Remaining millis at [nowElapsed] (elapsedRealtime base). */
    fun remaining(timer: TimerEntity, nowElapsed: Long): Long = when (timer.state) {
        TimerEntity.RUNNING -> timer.endElapsedRealtime - nowElapsed
        else -> timer.remainingMillis
    }

    fun isExpiredNow(timer: TimerEntity, nowElapsed: Long): Boolean =
        timer.state == TimerEntity.RUNNING && remaining(timer, nowElapsed) <= 0L

    /** 0..1 fraction elapsed (for rings/bars). */
    fun progress(timer: TimerEntity, nowElapsed: Long): Float {
        val total = timer.totalMillis.coerceAtLeast(1L)
        val left = remaining(timer, nowElapsed).coerceIn(0L, total)
        return 1f - left.toFloat() / total.toFloat()
    }

    /**
     * Reboot rebase: elapsedRealtime resets, so recompute from the wall end.
     * Returns fresh remaining (<=0 means it expired while down).
     */
    fun rebaseAfterBoot(wallEndMillis: Long, nowWallMillis: Long): Long =
        wallEndMillis - nowWallMillis
}
