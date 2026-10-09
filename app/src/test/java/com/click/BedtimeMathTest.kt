package com.click

import com.click.bedtime.BedtimeMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for Bedtime & Sleep horological calculations.
 */
class BedtimeMathTest {

    @Test
    fun sleepDuration_acrossMidnight() {
        // 23:00 to 07:00 = 8 hours = 480 minutes
        assertEquals(480, BedtimeMath.sleepDurationMinutes(23, 0, 7, 0))

        // 22:30 to 06:45 = 8 hours 15 minutes = 495 minutes
        assertEquals(495, BedtimeMath.sleepDurationMinutes(22, 30, 6, 45))

        // 21:15 to 05:00 = 7 hours 45 minutes = 465 minutes
        assertEquals(465, BedtimeMath.sleepDurationMinutes(21, 15, 5, 0))
    }

    @Test
    fun sleepDuration_sameDay() {
        // 01:00 to 09:00 = 8 hours = 480 minutes
        assertEquals(480, BedtimeMath.sleepDurationMinutes(1, 0, 9, 0))

        // 14:00 to 14:45 = 45 minutes nap
        assertEquals(45, BedtimeMath.sleepDurationMinutes(14, 0, 14, 45))

        // 00:00 to 08:30 = 8 hours 30 mins = 510 minutes
        assertEquals(510, BedtimeMath.sleepDurationMinutes(0, 0, 8, 30))
    }

    @Test
    fun formatSleepDuration_formatsCorrectly() {
        assertEquals("8 hrs", BedtimeMath.formatSleepDuration(480))
        assertEquals("7 hrs 30 mins", BedtimeMath.formatSleepDuration(450))
        assertEquals("45 mins", BedtimeMath.formatSleepDuration(45))
        assertEquals("8h", BedtimeMath.formatSleepDurationShort(480))
        assertEquals("7h 30m", BedtimeMath.formatSleepDurationShort(450))
    }

    @Test
    fun angleForTime_and_timeForAngle_roundTrip() {
        // 00:00 = 0°
        assertEquals(0f, BedtimeMath.angleForTime(0, 0), 0.01f)
        val (h0, m0) = BedtimeMath.timeForAngle(0f)
        assertEquals(0, h0)
        assertEquals(0, m0)

        // 06:00 = 90°
        assertEquals(90f, BedtimeMath.angleForTime(6, 0), 0.01f)
        val (h6, m6) = BedtimeMath.timeForAngle(90f)
        assertEquals(6, h6)
        assertEquals(0, m6)

        // 12:00 = 180°
        assertEquals(180f, BedtimeMath.angleForTime(12, 0), 0.01f)
        val (h12, m12) = BedtimeMath.timeForAngle(180f)
        assertEquals(12, h12)
        assertEquals(0, m12)

        // 18:00 = 270°
        assertEquals(270f, BedtimeMath.angleForTime(18, 0), 0.01f)
        val (h18, m18) = BedtimeMath.timeForAngle(270f)
        assertEquals(18, h18)
        assertEquals(0, m18)

        // Snapping: 23:02 snapped to 5-min increments should give 23:00
        val angle2302 = BedtimeMath.angleForTime(23, 2)
        val (snapH, snapM) = BedtimeMath.timeForAngle(angle2302, snapMinutes = 5)
        assertEquals(23, snapH)
        assertEquals(0, snapM)
    }

    @Test
    fun sleepGoalDelta_calculatesSurplusAndDeficit() {
        // Target 8.0h (480 mins)
        assertEquals(0, BedtimeMath.sleepGoalDeltaMinutes(480, 8.0f))
        assertEquals(30, BedtimeMath.sleepGoalDeltaMinutes(510, 8.0f)) // +30m surplus
        assertEquals(-30, BedtimeMath.sleepGoalDeltaMinutes(450, 8.0f)) // -30m deficit
    }

    @Test
    fun isSleepWindowActive_detectsActiveHours() {
        // Bed: 23:00, Wake: 07:00
        assertTrue(BedtimeMath.isSleepWindowActive(23, 30, 23, 0, 7, 0))
        assertTrue(BedtimeMath.isSleepWindowActive(2, 0, 23, 0, 7, 0))
        assertTrue(BedtimeMath.isSleepWindowActive(6, 59, 23, 0, 7, 0))

        assertFalse(BedtimeMath.isSleepWindowActive(7, 0, 23, 0, 7, 0))
        assertFalse(BedtimeMath.isSleepWindowActive(12, 0, 23, 0, 7, 0))
        assertFalse(BedtimeMath.isSleepWindowActive(22, 59, 23, 0, 7, 0))
    }

    @Test
    fun ultradianSleepCycles_evaluatesOptimalAndMidCycle() {
        // 450 mins = 7.5 hrs = exactly 5 cycles
        assertEquals(5.0f, BedtimeMath.sleepCycles(450), 0.01f)
        assertTrue(BedtimeMath.isOptimalCycleWake(450))
        assertEquals("5 CYCLES · OPTIMAL WAKE", BedtimeMath.formatSleepCycles(450))

        // 360 mins = 6.0 hrs = exactly 4 cycles
        assertEquals(4.0f, BedtimeMath.sleepCycles(360), 0.01f)
        assertTrue(BedtimeMath.isOptimalCycleWake(360))
        assertEquals("4 CYCLES · OPTIMAL WAKE", BedtimeMath.formatSleepCycles(360))

        // 495 mins = 8.25 hrs = 5.5 cycles (mid-cycle wake risk)
        assertEquals(5.5f, BedtimeMath.sleepCycles(495), 0.01f)
        assertFalse(BedtimeMath.isOptimalCycleWake(495))
        assertEquals("5.5 CYCLES · MID-CYCLE", BedtimeMath.formatSleepCycles(495))
    }
}
