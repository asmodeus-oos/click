package com.click.bedtime

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.roundToInt

/**
 * Pure horological mathematics for Bedtime & Sleep calculations.
 *
 * All functions are deterministic and unit-tested in BedtimeMathTest.
 */
object BedtimeMath {

    /**
     * Calculates sleep duration in minutes between bedtime and wake time.
     * Correctly handles wrapping past midnight (e.g. 23:00 to 07:00 = 480 mins).
     */
    fun sleepDurationMinutes(
        bedHour: Int,
        bedMinute: Int,
        wakeHour: Int,
        wakeMinute: Int,
    ): Int {
        val bedTotal = (bedHour % 24) * 60 + (bedMinute % 60)
        val wakeTotal = (wakeHour % 24) * 60 + (wakeMinute % 60)
        val diff = wakeTotal - bedTotal
        return if (diff < 0) diff + 24 * 60 else diff
    }

    /**
     * Formats sleep duration in minutes into a human-readable string.
     * Examples: "8 hrs", "7 hrs 30 mins", "45 mins".
     */
    fun formatSleepDuration(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h > 0 && m > 0 -> "${h} hrs ${m} mins"
            h > 0 -> "${h} hrs"
            else -> "${m} mins"
        }
    }

    /**
     * Short metric representation for tight spaces (e.g. "7h 30m" or "8h").
     */
    fun formatSleepDurationShort(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return if (m == 0) "${h}h" else "${h}h ${m}m"
    }

    /**
     * Converts a 24-hour time (0..23, 0..59) to an angle in degrees [0f, 360f).
     * 00:00 (Midnight) is at the top (270° standard polar or -90° / 12 o'clock).
     * Moving clockwise:
     * 06:00 = 90° (3 o'clock)
     * 12:00 = 180° (6 o'clock)
     * 18:00 = 270° (9 o'clock)
     */
    fun angleForTime(hour: Int, minute: Int): Float {
        val totalMinutes = (hour % 24) * 60 + (minute % 60)
        return (totalMinutes.toFloat() / (24 * 60).toFloat()) * 360f
    }

    /**
     * Converts an angle in degrees [0f, 360f) back into 24-hour time,
     * snapped to the nearest [snapMinutes] (default 5-minute increments).
     */
    fun timeForAngle(
        angleDeg: Float,
        snapMinutes: Int = 5,
    ): Pair<Int, Int> {
        val normalized = (angleDeg % 360f + 360f) % 360f
        val fraction = normalized / 360f
        val rawMinutes = fraction * (24 * 60)
        val snappedTotal = (rawMinutes / snapMinutes).roundToInt() * snapMinutes
        val bounded = (snappedTotal % (24 * 60) + (24 * 60)) % (24 * 60)
        val hour = bounded / 60
        val minute = bounded % 60
        return hour to minute
    }

    /**
     * Converts touch coordinates (x, y) relative to circle center (cx, cy)
     * into a clockwise angle [0f, 360f), where 0° is 12 o'clock (top).
     */
    fun touchToAngle(
        touchX: Float,
        touchY: Float,
        centerX: Float,
        centerY: Float,
    ): Float {
        val dx = touchX - centerX
        val dy = touchY - centerY
        // atan2(dy, dx) returns 0 at +X (3 o'clock), positive clockwise in screen coords
        var angleRad = atan2(dy.toDouble(), dx.toDouble())
        var angleDeg = Math.toDegrees(angleRad).toFloat()
        // Rotate so that 12 o'clock (dy < 0, dx = 0) is 0°
        var clockwiseFromTop = angleDeg + 90f
        if (clockwiseFromTop < 0f) clockwiseFromTop += 360f
        return clockwiseFromTop % 360f
    }

    /**
     * Calculates the delta in minutes against a user's target sleep goal.
     * Positive = surplus (slept more than target).
     * Negative = deficit (slept less than target).
     */
    fun sleepGoalDeltaMinutes(actualMinutes: Int, goalHours: Float): Int {
        val targetMinutes = (goalHours * 60f).roundToInt()
        return actualMinutes - targetMinutes
    }

    /**
     * Determines whether the current instant falls inside the active sleep window.
     */
    fun isSleepWindowActive(
        currentHour: Int,
        currentMinute: Int,
        bedHour: Int,
        bedMinute: Int,
        wakeHour: Int,
        wakeMinute: Int,
    ): Boolean {
        val current = (currentHour % 24) * 60 + (currentMinute % 60)
        val bed = (bedHour % 24) * 60 + (bedMinute % 60)
        val wake = (wakeHour % 24) * 60 + (wakeMinute % 60)

        return if (bed <= wake) {
            current in bed until wake
        } else {
            current >= bed || current < wake
        }
    }

    /**
     * Calculates the exact number of Ultradian 90-minute sleep cycles.
     * Human sleep architecture naturally cycles through NREM and REM stages every ~90 minutes.
     */
    fun sleepCycles(minutes: Int): Float {
        return minutes / 90.0f
    }

    /**
     * Checks if a sleep duration lands within an optimal wake window (within 12 minutes of a full cycle boundary).
     */
    fun isOptimalCycleWake(minutes: Int): Boolean {
        if (minutes < 90) return false
        val remainder = minutes % 90
        return remainder <= 12 || remainder >= 78
    }

    /**
     * Formats the Ultradian sleep cycle analysis string.
     */
    fun formatSleepCycles(minutes: Int): String {
        val cycles = minutes / 90f
        val full = (minutes + 12) / 90
        return if (isOptimalCycleWake(minutes)) {
            "$full CYCLES · OPTIMAL WAKE"
        } else {
            val rounded = (cycles * 10).roundToInt() / 10f
            "${rounded} CYCLES · MID-CYCLE"
        }
    }
}

