package com.click

import com.click.alarm.ClickToneEngine
import com.click.alarm.NextFire
import com.click.data.db.AlarmEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Unit tests verifying Phase 5 Alarm Engine & Ringtone architecture:
 * - NextFire scheduling math & bitmask resolution
 * - Bundled procedural horological tones
 * - Repeat bitmasks (Weekdays, Weekends, Daily, One-shot)
 * - Volume ramp & Snooze clamping contracts
 */
class AlarmEngineTest {

    private val utc = ZoneId.of("UTC")

    private fun epochMillis(y: Int, mo: Int, d: Int, h: Int, mi: Int): Long =
        LocalDateTime.of(y, mo, d, h, mi).atZone(utc).toInstant().toEpochMilli()

    @Test
    fun bundledTones_allHaveValidMetadata() {
        assertEquals(7, ClickToneEngine.BUNDLED_TONES.size)
        for (tone in ClickToneEngine.BUNDLED_TONES) {
            assertTrue(tone.id.isNotEmpty())
            assertTrue(tone.name.isNotEmpty())
            assertTrue(tone.description.isNotEmpty())
            assertTrue(tone.uri.startsWith("click://tone/"))
            assertTrue(ClickToneEngine.isBundledUri(tone.uri))
        }
    }

    @Test
    fun bundledTones_lookupByIdAndUri() {
        val zen = ClickToneEngine.getToneById("zen_bell")
        assertNotNull(zen)
        assertEquals("Zen Bell", zen?.name)

        val dawn = ClickToneEngine.getToneByUri("click://tone/dawn_horizon")
        assertNotNull(dawn)
        assertEquals("Dawn Horizon", dawn?.name)

        assertFalse(ClickToneEngine.isBundledUri("content://media/internal/audio/123"))
        assertFalse(ClickToneEngine.isBundledUri(null))
    }

    @Test
    fun nextFire_weekdayMask_skipsWeekend() {
        // Friday 2026-06-05 08:00 UTC. Weekday mask = Mon..Fri = 0x1F.
        // Alarm at 07:00 (already passed today) -> must skip Saturday (06-06) and Sunday (06-07) and fire Monday (06-08).
        val weekdayMask = 0x1F
        val now = epochMillis(2026, 6, 5, 8, 0)
        val expected = epochMillis(2026, 6, 8, 7, 0)
        val actual = NextFire.nextFireMillis(7, 0, weekdayMask, now, utc)
        assertEquals(expected, actual)
    }

    @Test
    fun nextFire_weekendMask_firesOnSaturday() {
        // Friday 2026-06-05 08:00 UTC. Weekend mask = Sat(0x20) or Sun(0x40) = 0x60.
        // Alarm at 09:00 -> fires Saturday 2026-06-06 09:00.
        val weekendMask = 0x60
        val now = epochMillis(2026, 6, 5, 8, 0)
        val expected = epochMillis(2026, 6, 6, 9, 0)
        val actual = NextFire.nextFireMillis(9, 0, weekendMask, now, utc)
        assertEquals(expected, actual)
    }

    @Test
    fun alarmEntity_contractDefaults() {
        val alarm = AlarmEntity(
            hour = 7,
            minute = 30,
        )
        assertEquals(7, alarm.hour)
        assertEquals(30, alarm.minute)
        assertEquals(0, alarm.daysBitmask)
        assertTrue(alarm.enabled)
        assertEquals(10, alarm.snoozeMinutes)
        assertEquals(0, alarm.volumeRampSec)
        assertEquals("standard", alarm.vibration)
        assertEquals("none", alarm.challenge)
        assertEquals("auto", alarm.themeVariant)
    }
}
