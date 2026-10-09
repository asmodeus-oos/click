package com.click

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime

/**
 * Time-zone math is the highest-risk logic in a clock app (alarms must fire
 * through DST transitions). java.time is the source of truth; these tests pin
 * the tricky cases.
 */
class ZoneMathTest {

    @Test
    fun dstGap_skipsForward() {
        // New York springs forward 2026-03-08 02:00 -> 03:00; 02:30 is a gap.
        val zone = ZoneId.of("America/New_York")
        val gap = LocalDateTime.of(2026, 3, 8, 2, 30)
        val resolved = gap.atZone(zone)
        // java.time pushes gap times forward by the gap length.
        assertEquals(3, resolved.hour)
        assertEquals(30, resolved.minute)
    }

    @Test
    fun dstOverlap_prefersEarlierOffset() {
        // New York falls back 2026-11-01 02:00 -> 01:00; 01:30 is ambiguous.
        val zone = ZoneId.of("America/New_York")
        val ambiguous = LocalDateTime.of(2026, 11, 1, 1, 30)
        val resolved = ambiguous.atZone(zone)
        // Default resolution keeps the earlier (pre-transition) offset.
        assertEquals(ZoneOffset.of("-04:00"), resolved.offset)
    }

    @Test
    fun sameInstant_readsDifferentWallTimePerZone() {
        val instant = ZonedDateTime.of(2026, 6, 1, 12, 0, 0, 0, ZoneOffset.UTC).toInstant()
        val tokyo = instant.atZone(ZoneId.of("Asia/Tokyo")).hour
        val london = instant.atZone(ZoneId.of("Europe/London")).hour
        assertEquals(21, tokyo)
        assertEquals(13, london) // BST in June
    }

    @Test
    fun allZoneIds_parse() {
        assertTrue(ZoneId.getAvailableZoneIds().size > 400)
        ZoneId.of("Europe/Berlin")
        ZoneId.of("America/Chicago")
    }
}
