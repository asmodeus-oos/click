package com.click

import com.click.ui.clock.ClockFaceMode
import com.click.ui.clock.ZoneFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.util.TimeZone

/**
 * Unit tests verifying Phase 4 Clock & World Clock logic:
 * - Device zone detection
 * - Zone formatting and disambiguation
 * - Offset labels relative to home
 * - Solar day/night indicator logic
 * - Clock face modes (digital / analog)
 */
class ClockPageTest {

    @Test
    fun defaultDeviceZone_isValidZoneId() {
        val defaultId = TimeZone.getDefault().toZoneId().id
        assertNotNull(defaultId)
        assertTrue(defaultId.isNotEmpty())
        val parsed = ZoneId.of(defaultId)
        assertEquals(defaultId, parsed.id)
    }

    @Test
    fun prettyName_formatsCityCorrectly() {
        assertEquals("Tokyo", ZoneFormat.prettyName("Asia/Tokyo"))
        assertEquals("London", ZoneFormat.prettyName("Europe/London"))
        assertEquals("New York", ZoneFormat.prettyName("America/New_York"))
        assertEquals("Buenos Aires · Argentina", ZoneFormat.prettyName("America/Argentina/Buenos_Aires"))
        assertEquals("Paris", ZoneFormat.prettyName("Europe/Paris"))
    }

    @Test
    fun offsetLabel_computesCorrectDeltas() {
        assertEquals("Same time", ZoneFormat.offsetLabel(0, 0, "Same time"))
        assertEquals("+9h", ZoneFormat.offsetLabel(9 * 3600, 0, "Same time"))
        assertEquals("−5h", ZoneFormat.offsetLabel(-5 * 3600, 0, "Same time"))
        assertEquals("+5h 30m", ZoneFormat.offsetLabel(19800, 0, "Same time"))
    }

    @Test
    fun dayNightIndicator_accurateSolarWindow() {
        // Daytime: 6am through 5pm (hour 6 to 17)
        assertTrue(ZoneFormat.isDaytime(6))
        assertTrue(ZoneFormat.isDaytime(12))
        assertTrue(ZoneFormat.isDaytime(17))

        // Nighttime: 6pm through 5am (hour 18 to 23, 0 to 5)
        assertTrue(!ZoneFormat.isDaytime(18))
        assertTrue(!ZoneFormat.isDaytime(22))
        assertTrue(!ZoneFormat.isDaytime(0))
        assertTrue(!ZoneFormat.isDaytime(5))
    }

    @Test
    fun gmtLabel_matchesExpectedOffsets() {
        assertEquals("GMT+9:00", ZoneFormat.gmtLabel(9 * 3600))
        assertEquals("GMT−5:00", ZoneFormat.gmtLabel(-5 * 3600))
        assertEquals("GMT+0:00", ZoneFormat.gmtLabel(0))
    }

    @Test
    fun clockFaceModes_coverDigitalAndAnalog() {
        val modes = ClockFaceMode.entries
        assertEquals(2, modes.size)
        assertTrue(modes.contains(ClockFaceMode.DIGITAL))
        assertTrue(modes.contains(ClockFaceMode.ANALOG))
    }
}
