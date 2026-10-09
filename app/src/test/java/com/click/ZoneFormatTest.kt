package com.click

import com.click.ui.clock.ZoneFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Zone presentation math (offset labels, names, day/night rule). */
class ZoneFormatTest {

    @Test
    fun prettyName_stripsRegionAndUnderscores() {
        assertEquals("New York", ZoneFormat.prettyName("America/New_York"))
        assertEquals("UTC", ZoneFormat.prettyName("UTC"))
    }

    @Test
    fun offsetLabel_wholeHoursAndMinutes() {
        assertEquals("Same time", ZoneFormat.offsetLabel(3600, 3600, "Same time"))
        assertEquals("+2h", ZoneFormat.offsetLabel(7200, 0, "Same time"))
        assertEquals("−5h", ZoneFormat.offsetLabel(-18000, 0, "Same time"))
        // Kathmandu is +5:45: half hours render explicitly.
        assertEquals("+5h 45m", ZoneFormat.offsetLabel(20700, 0, "Same time"))
    }

    @Test
    fun isDaytime_coversFullDay() {
        for (h in 6..17) assertTrue(ZoneFormat.isDaytime(h))
        assertTrue(!ZoneFormat.isDaytime(5))
        assertTrue(!ZoneFormat.isDaytime(18))
        assertTrue(!ZoneFormat.isDaytime(0))
        assertTrue(!ZoneFormat.isDaytime(23))
    }

    @Test
    fun gmtLabel_formats() {
        assertEquals("GMT+0:00", ZoneFormat.gmtLabel(0))
        assertEquals("GMT+5:45", ZoneFormat.gmtLabel(20700))
    }
}
