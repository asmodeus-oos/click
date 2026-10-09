package com.click.stopwatch

/**
 * Pure stopwatch math over monotonic time (unit-tested). Laps derive from
 * cumulative totals: lap[i] = total[i] − total[i−1].
 */
object StopwatchMath {

    /** Total shown at [nowElapsed] for stored state. */
    fun totalAt(accumulated: Long, running: Boolean, startElapsed: Long, nowElapsed: Long): Long =
        if (running) {
            (accumulated + (nowElapsed - startElapsed)).coerceAtLeast(0L)
        } else {
            accumulated.coerceAtLeast(0L)
        }

    /** Lap durations from cumulative totals. */
    fun lapDurations(totals: List<Long>): List<Long> {
        var prev = 0L
        return totals.map { total ->
            (total - prev).coerceAtLeast(0L).also { prev = total }
        }
    }

    /** Index of fastest/slowest lap, or null when the spread is meaningless. */
    fun fastestIndex(durations: List<Long>): Int? {
        if (durations.size <= 1) return null
        val min = durations.minOrNull() ?: return null
        if (durations.all { it == min }) return null
        return durations.indexOf(min)
    }

    fun slowestIndex(durations: List<Long>): Int? {
        if (durations.size <= 1) return null
        val max = durations.maxOrNull() ?: return null
        if (durations.all { it == max }) return null
        return durations.indexOf(max)
    }

    /**
     * Precision time breakdown for hero typography (minutes:seconds with separate sub-seconds).
     */
    data class SplitTime(
        val minutes: String,
        val seconds: String,
        val subSeconds: String,
        val formatted: String,
    )

    fun splitTime(millis: Long, showHundredths: Boolean = true): SplitTime {
        val t = millis.coerceAtLeast(0L)
        val m = (t / 60_000L).coerceAtMost(999L)
        val s = (t % 60_000L) / 1000L
        val minStr = java.lang.String.format(java.util.Locale.US, "%02d", m)
        val secStr = java.lang.String.format(java.util.Locale.US, "%02d", s)
        val subStr = if (showHundredths) {
            val c = (t % 1000L) / 10L
            java.lang.String.format(java.util.Locale.US, "%02d", c)
        } else {
            val d = (t % 1000L) / 100L
            java.lang.String.format(java.util.Locale.US, "%d", d)
        }
        return SplitTime(
            minutes = minStr,
            seconds = secStr,
            subSeconds = subStr,
            formatted = "$minStr:$secStr.$subStr",
        )
    }

    fun formatDuration(millis: Long, showHundredths: Boolean = true): String {
        return splitTime(millis, showHundredths).formatted
    }

    fun formatDelta(deltaMillis: Long): String {
        val sign = if (deltaMillis >= 0) "+" else "-"
        val abs = kotlin.math.abs(deltaMillis)
        val s = (abs % 60_000L) / 1000L
        val c = (abs % 1000L) / 10L
        return java.lang.String.format(java.util.Locale.US, "%s%02d.%02d", sign, s, c)
    }
}
