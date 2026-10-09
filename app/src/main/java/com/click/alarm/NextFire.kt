package com.click.alarm

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Next-fire computation. Bitmask is Monday-fixed (Mon=0x01 … Sun=0x40);
 * 0 = one-shot (next upcoming occurrence). All candidates resolve through
 * ZonedDateTime, so DST gaps push forward and overlaps keep the earlier
 * offset — the same semantics pinned in ZoneMathTest.
 */
object NextFire {

    fun bitFor(dayOfWeekValue: Int): Int = 1 shl (dayOfWeekValue - 1)

    fun isBitOn(bitmask: Int, dayOfWeekValue: Int): Boolean =
        bitmask and bitFor(dayOfWeekValue) != 0

    fun isRepeating(bitmask: Int): Boolean = bitmask != 0

    fun isEveryDay(bitmask: Int): Boolean = bitmask and 0x7F == 0x7F

    /**
     * Epoch millis of the next fire strictly after [nowMillis], or -1 if a
     * one-shot time is somehow unresolvable (never in practice).
     */
    fun nextFireMillis(
        hour: Int,
        minute: Int,
        daysBitmask: Int,
        nowMillis: Long,
        zone: ZoneId,
    ): Long {
        val now = ZonedDateTime.ofInstant(
            java.time.Instant.ofEpochMilli(nowMillis), zone,
        )
        val time = LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        for (ahead in 0..7) {
            val date: LocalDate = now.toLocalDate().plusDays(ahead.toLong())
            if (daysBitmask != 0 && !isBitOn(daysBitmask, date.dayOfWeek.value)) continue
            val candidate = date.atTime(time).atZone(zone)
            if (candidate.toInstant().toEpochMilli() > nowMillis) {
                return candidate.toInstant().toEpochMilli()
            }
        }
        return -1L
    }
}
