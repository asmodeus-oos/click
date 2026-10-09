package com.click

import com.click.data.db.TimerEntity
import com.click.timer.TimerMath
import com.click.timer.formatDuration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying Phase 6 Timer architecture:
 * - Multi-timer concurrent execution states
 * - Duration string formatting across sub-minute, hour, and multi-hour ranges
 * - Monotonic elapsed calculations and progress clamp guarantees
 * - Reboot recovery contracts
 */
class TimerPageTest {

    @Test
    fun formatDuration_subMinuteAndHour() {
        assertEquals("00:00", formatDuration(0L))
        assertEquals("00:45", formatDuration(45_000L))
        assertEquals("05:00", formatDuration(300_000L))
        assertEquals("59:59", formatDuration(3599_000L))
        assertEquals("1:00:00", formatDuration(3600_000L))
        assertEquals("2:15:30", formatDuration(8130_000L))
    }

    @Test
    fun multiTimers_concurrentStateTracking() {
        val now = 5_000_000L

        val timer1 = TimerEntity(
            id = 1L,
            label = "Pasta",
            totalMillis = 600_000L,
            remainingMillis = 400_000L,
            state = TimerEntity.RUNNING,
            endElapsedRealtime = now + 400_000L,
        )

        val timer2 = TimerEntity(
            id = 2L,
            label = "Tea",
            totalMillis = 180_000L,
            remainingMillis = 60_000L,
            state = TimerEntity.PAUSED,
            endElapsedRealtime = 0L,
        )

        val timer3 = TimerEntity(
            id = 3L,
            label = "Workout",
            totalMillis = 300_000L,
            remainingMillis = 0L,
            state = TimerEntity.EXPIRED,
            endElapsedRealtime = now - 1000L,
        )

        val allTimers = listOf(timer1, timer2, timer3)

        // Validate multiple concurrent timers in distinct states
        assertEquals(1, allTimers.count { it.state == TimerEntity.RUNNING })
        assertEquals(1, allTimers.count { it.state == TimerEntity.PAUSED })
        assertEquals(1, allTimers.count { it.state == TimerEntity.EXPIRED })

        // Validate remaining calculations
        assertEquals(400_000L, TimerMath.remaining(timer1, now))
        assertEquals(60_000L, TimerMath.remaining(timer2, now))
        assertEquals(0L, TimerMath.remaining(timer3, now))

        assertFalse(TimerMath.isExpiredNow(timer1, now))
        assertFalse(TimerMath.isExpiredNow(timer2, now))
        // timer3 is marked EXPIRED, remaining is 0
        assertEquals(0L, timer3.remainingMillis)
    }

    @Test
    fun timerProgress_clampedBetweenZeroAndOne() {
        val now = 1_000_000L
        val timer = TimerEntity(
            totalMillis = 100_000L,
            state = TimerEntity.RUNNING,
            endElapsedRealtime = now + 50_000L,
        )

        assertEquals(0.5f, TimerMath.progress(timer, now), 0.001f)

        // Progress when overrun should clamp to 1.0
        val overrunTimer = TimerEntity(
            totalMillis = 100_000L,
            state = TimerEntity.RUNNING,
            endElapsedRealtime = now - 10_000L,
        )
        assertEquals(1.0f, TimerMath.progress(overrunTimer, now), 0.001f)

        // Progress before start should clamp to 0.0
        val freshTimer = TimerEntity(
            totalMillis = 100_000L,
            state = TimerEntity.RUNNING,
            endElapsedRealtime = now + 120_000L,
        )
        assertEquals(0.0f, TimerMath.progress(freshTimer, now), 0.001f)
    }

    @Test
    fun rebootRebase_correctlyPreservesWallTime() {
        val wallEnd = 1_700_000_000_000L
        val beforeReboot = 1_699_999_700_000L // 300,000 ms before end
        val afterReboot = 1_699_999_850_000L // 150,000 ms passed while down

        val remaining = TimerMath.rebaseAfterBoot(wallEnd, afterReboot)
        assertEquals(150_000L, remaining)
        assertTrue(remaining > 0L)

        // Expired during boot
        val pastReboot = 1_700_000_100_000L
        val expiredRemaining = TimerMath.rebaseAfterBoot(wallEnd, pastReboot)
        assertTrue(expiredRemaining <= 0L)
    }
}
