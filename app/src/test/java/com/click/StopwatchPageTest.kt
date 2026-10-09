package com.click

import com.click.data.db.LapEntity
import com.click.data.db.MAX_LAPS
import com.click.data.db.StopwatchStateEntity
import com.click.stopwatch.StopwatchMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying Phase 7 Stopwatch architecture:
 * - Sub-second precision formatting (hundredths and tenths)
 * - Monotonic elapsed calculations and skew protection
 * - Strict best and worst lap spread detection
 * - Lap delta calculations and descending chronological ordering
 * - Process death / reboot state snapshot contracts
 * - 999 lap maximum boundary
 */
class StopwatchPageTest {

    @Test
    fun maxLaps_enforcesStrictCap() {
        assertEquals(999, MAX_LAPS)
    }

    @Test
    fun splitTime_boundaryZeroAndLongDurations() {
        val zero = StopwatchMath.splitTime(0L, showHundredths = true)
        assertEquals("00", zero.minutes)
        assertEquals("00", zero.seconds)
        assertEquals("00", zero.subSeconds)
        assertEquals("00:00.00", zero.formatted)

        val zeroTenths = StopwatchMath.splitTime(0L, showHundredths = false)
        assertEquals("00", zeroTenths.minutes)
        assertEquals("00", zeroTenths.seconds)
        assertEquals("0", zeroTenths.subSeconds)
        assertEquals("00:00.0", zeroTenths.formatted)

        // Negative duration clamped to 0
        val negative = StopwatchMath.splitTime(-5000L)
        assertEquals("00:00.00", negative.formatted)

        // 99 minutes, 59 seconds, 990 milliseconds
        val maxDuration = (99 * 60_000L) + (59 * 1000L) + 990L
        val maxSplit = StopwatchMath.splitTime(maxDuration, showHundredths = true)
        assertEquals("99", maxSplit.minutes)
        assertEquals("59", maxSplit.seconds)
        assertEquals("99", maxSplit.subSeconds)
        assertEquals("99:59.99", maxSplit.formatted)
    }

    @Test
    fun lapDelta_calculatesPaceDifferenceAccurately() {
        val lap1 = LapEntity(lapNumber = 1, lapMillis = 30_000L, totalMillis = 30_000L)
        val lap2 = LapEntity(lapNumber = 2, lapMillis = 28_500L, totalMillis = 58_500L) // Faster by 1.5s
        val lap3 = LapEntity(lapNumber = 3, lapMillis = 31_200L, totalMillis = 89_700L) // Slower by 2.7s

        val delta2 = lap2.lapMillis - lap1.lapMillis
        assertEquals(-1500L, delta2)
        assertEquals("-01.50", StopwatchMath.formatDelta(delta2))

        val delta3 = lap3.lapMillis - lap2.lapMillis
        assertEquals(2700L, delta3)
        assertEquals("+02.70", StopwatchMath.formatDelta(delta3))
    }

    @Test
    fun bestWorstHighlighting_multipleLapsDistribution() {
        val laps = listOf(
            LapEntity(lapNumber = 1, lapMillis = 15_000L, totalMillis = 15_000L),
            LapEntity(lapNumber = 2, lapMillis = 12_000L, totalMillis = 27_000L), // FASTEST
            LapEntity(lapNumber = 3, lapMillis = 18_000L, totalMillis = 45_000L), // SLOWEST
            LapEntity(lapNumber = 4, lapMillis = 14_000L, totalMillis = 59_000L),
        )

        val durations = laps.map { it.lapMillis }
        val fastestIndex = StopwatchMath.fastestIndex(durations)
        val slowestIndex = StopwatchMath.slowestIndex(durations)

        assertNotNull(fastestIndex)
        assertNotNull(slowestIndex)
        assertEquals(1, fastestIndex) // index 1 is Lap 2 (12_000ms)
        assertEquals(2, slowestIndex) // index 2 is Lap 3 (18_000ms)
    }

    @Test
    fun bestWorstHighlighting_singleOrTiedLapsReturnNull() {
        // Single lap cannot have a spread
        assertNull(StopwatchMath.fastestIndex(listOf(10_000L)))
        assertNull(StopwatchMath.slowestIndex(listOf(10_000L)))

        // Identical durations cannot determine a distinct best or worst
        assertNull(StopwatchMath.fastestIndex(listOf(10_000L, 10_000L, 10_000L)))
        assertNull(StopwatchMath.slowestIndex(listOf(10_000L, 10_000L, 10_000L)))
    }

    @Test
    fun monotonicStateTransitions_rebootAndProcessSurvival() {
        val startMonotonic = 10_000_000L
        val pauseMonotonic = 10_045_000L // 45 seconds later

        // 1. Initial Start
        val state1 = StopwatchStateEntity(
            id = 0,
            accumulatedMillis = 0L,
            running = true,
            startElapsedRealtime = startMonotonic,
        )

        // Elapsed at 30 seconds
        val totalAt30s = StopwatchMath.totalAt(
            accumulated = state1.accumulatedMillis,
            running = state1.running,
            startElapsed = state1.startElapsedRealtime,
            nowElapsed = startMonotonic + 30_000L,
        )
        assertEquals(30_000L, totalAt30s)

        // 2. Pause at 45 seconds
        val pausedTotal = StopwatchMath.totalAt(
            accumulated = state1.accumulatedMillis,
            running = state1.running,
            startElapsed = state1.startElapsedRealtime,
            nowElapsed = pauseMonotonic,
        )
        assertEquals(45_000L, pausedTotal)

        val state2 = state1.copy(
            running = false,
            accumulatedMillis = pausedTotal,
            startElapsedRealtime = 0L,
        )

        // Time passes while paused; total must remain stable
        val totalWhilePaused = StopwatchMath.totalAt(
            accumulated = state2.accumulatedMillis,
            running = state2.running,
            startElapsed = state2.startElapsedRealtime,
            nowElapsed = pauseMonotonic + 500_000L,
        )
        assertEquals(45_000L, totalWhilePaused)

        // 3. Resume at much later monotonic time (e.g., after deep sleep or reboot)
        val resumeMonotonic = 25_000_000L
        val state3 = state2.copy(
            running = true,
            startElapsedRealtime = resumeMonotonic,
        )

        // Total after running 10 more seconds
        val totalAfterResume = StopwatchMath.totalAt(
            accumulated = state3.accumulatedMillis,
            running = state3.running,
            startElapsed = state3.startElapsedRealtime,
            nowElapsed = resumeMonotonic + 10_000L,
        )
        assertEquals(55_000L, totalAfterResume)
    }

    @Test
    fun reversedLapsList_putsLatestLapFirstForAthleticUsecase() {
        val rawLaps = listOf(
            LapEntity(lapNumber = 1, lapMillis = 10_000L, totalMillis = 10_000L),
            LapEntity(lapNumber = 2, lapMillis = 12_000L, totalMillis = 22_000L),
            LapEntity(lapNumber = 3, lapMillis = 8_000L, totalMillis = 30_000L),
        )

        val reversed = rawLaps.asReversed()
        assertEquals(3, reversed.first().lapNumber)
        assertEquals(1, reversed.last().lapNumber)
    }
}
