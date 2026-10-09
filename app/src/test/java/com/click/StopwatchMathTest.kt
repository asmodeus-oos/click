package com.click

import com.click.stopwatch.StopwatchMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Stopwatch math: monotonic totals, lap derivation, strict best/worst. */
class StopwatchMathTest {

    @Test
    fun totalAt_tracksWhileRunning() {
        assertEquals(5_000L, StopwatchMath.totalAt(2_000L, true, 1_000L, 4_000L))
        assertEquals(2_000L, StopwatchMath.totalAt(2_000L, false, 1_000L, 99_000L))
        // Clock skew can never show negative time.
        assertEquals(0L, StopwatchMath.totalAt(0L, true, 5_000L, 1_000L))
    }

    @Test
    fun lapDurations_differenceCumulatives() {
        assertEquals(
            listOf(10_000L, 15_000L, 5_000L),
            StopwatchMath.lapDurations(listOf(10_000L, 25_000L, 30_000L)),
        )
        assertEquals(emptyList<Long>(), StopwatchMath.lapDurations(emptyList()))
    }

    @Test
    fun bestWorst_strictSpreadOnly() {
        assertEquals(2, StopwatchMath.fastestIndex(listOf(10L, 15L, 5L)))
        assertEquals(1, StopwatchMath.slowestIndex(listOf(10L, 15L, 5L)))
        assertNull(StopwatchMath.fastestIndex(listOf(10L)))
        assertNull(StopwatchMath.slowestIndex(listOf(10L, 10L, 10L)))
        assertNull(StopwatchMath.fastestIndex(emptyList()))
    }

    @Test
    fun firstLap_equalsTotal() {
        assertEquals(listOf(42_000L), StopwatchMath.lapDurations(listOf(42_000L)))
        assertTrue(StopwatchMath.totalAt(0L, false, 0L, 0L) == 0L)
    }

    @Test
    fun splitTime_formatsPrecisionTenthsAndHundredths() {
        // 1 minute, 24 seconds, 850 milliseconds (85 hundredths)
        val t = 60_000L + 24_000L + 850L
        val hundredthsSplit = StopwatchMath.splitTime(t, showHundredths = true)
        assertEquals("01", hundredthsSplit.minutes)
        assertEquals("24", hundredthsSplit.seconds)
        assertEquals("85", hundredthsSplit.subSeconds)
        assertEquals("01:24.85", hundredthsSplit.formatted)

        val tenthsSplit = StopwatchMath.splitTime(t, showHundredths = false)
        assertEquals("01", tenthsSplit.minutes)
        assertEquals("24", tenthsSplit.seconds)
        assertEquals("8", tenthsSplit.subSeconds)
        assertEquals("01:24.8", tenthsSplit.formatted)
    }

    @Test
    fun formatDelta_formatsPositiveAndNegativeSplits() {
        // Faster by 1.25s
        assertEquals("-01.25", StopwatchMath.formatDelta(-1250L))
        // Slower by 3.50s
        assertEquals("+03.50", StopwatchMath.formatDelta(3500L))
        // Zero delta
        assertEquals("+00.00", StopwatchMath.formatDelta(0L))
    }
}
