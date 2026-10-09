package com.click

import com.click.data.db.TimerEntity
import com.click.timer.TimerMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Timer math: monotonic remaining, progress, reboot rebase. */
class TimerMathTest {

    private fun running(total: Long, endsIn: Long, now: Long = 1_000_000L): TimerEntity =
        TimerEntity(
            totalMillis = total,
            state = TimerEntity.RUNNING,
            endElapsedRealtime = now + endsIn,
            wallEndMillis = System.currentTimeMillis() + endsIn,
        )

    @Test
    fun remaining_countsDownMonotonically() {
        val t = running(total = 600_000L, endsIn = 100_000L)
        assertEquals(100_000L, TimerMath.remaining(t, 1_000_000L))
        assertEquals(90_000L, TimerMath.remaining(t, 1_010_000L))
    }

    @Test
    fun paused_freezes() {
        val t = TimerEntity(totalMillis = 600_000L, remainingMillis = 42_000L, state = TimerEntity.PAUSED)
        assertEquals(42_000L, TimerMath.remaining(t, 9_999_999L))
    }

    @Test
    fun expiry_detectedAtZero() {
        val t = running(total = 60_000L, endsIn = 0L)
        assertTrue(TimerMath.isExpiredNow(t, 1_000_000L))
        assertTrue(!TimerMath.isExpiredNow(t.copy(state = TimerEntity.PAUSED), 1_000_000L))
    }

    @Test
    fun progress_spansZeroToOne() {
        val t = running(total = 100_000L, endsIn = 25_000L)
        assertEquals(0.75f, TimerMath.progress(t, 1_000_000L), 0.001f)
    }

    @Test
    fun rebaseAfterBoot_usesWallClock() {
        // Wall end 5 min out → 5 min remain on the new boot clock.
        assertEquals(300_000L, TimerMath.rebaseAfterBoot(1_000_000L + 300_000L, 1_000_000L))
        // Already past → non-positive (caller expires it).
        assertTrue(TimerMath.rebaseAfterBoot(500L, 1_000L) <= 0L)
    }
}
