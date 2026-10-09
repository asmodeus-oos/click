package com.click

import com.click.alarm.NextFire
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

/** Alarm fire math: repeats, one-shots, DST edges. Fires must never be lost. */
class NextFireTest {

    private val utc = ZoneId.of("UTC")
    private fun millis(y: Int, mo: Int, d: Int, h: Int, mi: Int, zone: ZoneId = utc): Long =
        LocalDateTime.of(y, mo, d, h, mi).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun oneShot_todayOrTomorrow() {
        // Monday 2026-06-01 08:00 UTC; alarm 09:00 fires today.
        assertEquals(
            millis(2026, 6, 1, 9, 0),
            NextFire.nextFireMillis(9, 0, 0, millis(2026, 6, 1, 8, 0), utc),
        )
        // Alarm 07:00 already passed → tomorrow.
        assertEquals(
            millis(2026, 6, 2, 7, 0),
            NextFire.nextFireMillis(7, 0, 0, millis(2026, 6, 1, 8, 0), utc),
        )
    }

    @Test
    fun repeating_skipsUnselectedDays() {
        // Monday 2026-06-01. Tue+Thu only (Tue=0x02, Thu=0x08).
        val mask = 0x02 or 0x08
        assertEquals(
            millis(2026, 6, 2, 7, 0),
            NextFire.nextFireMillis(7, 0, mask, millis(2026, 6, 1, 8, 0), utc),
        )
        // Same-day later time on a selected day fires today.
        val thuMask = 0x08 // 2026-06-04 is Thursday
        assertEquals(
            millis(2026, 6, 4, 7, 0),
            NextFire.nextFireMillis(7, 0, thuMask, millis(2026, 6, 4, 6, 0), utc),
        )
    }

    @Test
    fun repeating_todayPassed_goesNextSelected() {
        // Monday 10:00, Mon-only alarm at 07:00 → next Monday.
        assertEquals(
            millis(2026, 6, 8, 7, 0),
            NextFire.nextFireMillis(7, 0, 0x01, millis(2026, 6, 1, 10, 0), utc),
        )
    }

    @Test
    fun bitHelpers_matchMondayFixedLayout() {
        assertEquals(0x01, NextFire.bitFor(1)) // Monday
        assertEquals(0x40, NextFire.bitFor(7)) // Sunday
        assertTrue(NextFire.isBitOn(0x01 or 0x40, 1))
        assertTrue(!NextFire.isBitOn(0x01, 7))
        assertTrue(!NextFire.isRepeating(0))
        assertTrue(NextFire.isEveryDay(0x7F))
    }

    @Test
    fun dstGap_resolvesForward() {
        // New York springs forward 2026-03-08; 02:30 alarm on Sundays.
        // 2026-03-08 IS a Sunday; 02:30 doesn't exist → 03:30 EDT (-04:00).
        val ny = ZoneId.of("America/New_York")
        val before = LocalDateTime.of(2026, 3, 8, 0, 10).atZone(ny).toInstant().toEpochMilli()
        val fire = NextFire.nextFireMillis(2, 30, 0x40, before, ny)
        val resolved = java.time.Instant.ofEpochMilli(fire).atZone(ny)
        assertEquals(3, resolved.hour)
        assertEquals(30, resolved.minute)
        assertEquals(ZoneOffset.of("-04:00"), resolved.offset)
    }

    @Test
    fun alwaysStrictlyAfterNow() {
        val now = millis(2026, 6, 1, 8, 0)
        for (mask in listOf(0, 0x01, 0x7F, 0x40, 0x15)) {
            val fire = NextFire.nextFireMillis(8, 0, mask, now, utc)
            assertTrue("mask=$mask", fire > now)
        }
    }
}
