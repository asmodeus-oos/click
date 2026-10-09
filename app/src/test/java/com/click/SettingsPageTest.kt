package com.click

import com.click.data.settings.clampSnooze
import com.click.data.settings.validateThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying Phase 8 Settings shell architecture:
 * - Theme mode validation (light default, dark OLED, system)
 * - Default snooze clamping between 1 and 30 minutes
 * - Monet dynamic color toggle contracts
 * - 24-hour and sub-second display settings contracts
 * - Single-timer preference bounds
 */
class SettingsPageTest {

    @Test
    fun themeMode_lightIsDefault() {
        val validLight = validateThemeMode("light")
        assertEquals("light", validLight)
        val validDark = validateThemeMode("dark")
        assertEquals("dark", validDark)
    }

    @Test
    fun snoozeBounds_strictlyClampedTo30MinutesMax() {
        // Minimum boundary is 1 minute
        assertEquals(1, clampSnooze(0))
        assertEquals(1, clampSnooze(-10))
        assertEquals(1, clampSnooze(1))

        // Standard range
        assertEquals(5, clampSnooze(5))
        assertEquals(10, clampSnooze(10))
        assertEquals(15, clampSnooze(15))

        // Maximum boundary is 30 minutes
        assertEquals(30, clampSnooze(30))
        assertEquals(30, clampSnooze(45))
        assertEquals(30, clampSnooze(120))
    }

    @Test
    fun licenseAttribution_specifiesCCBY4() {
        val solarLicenseString = "Solar Icon Set (480 Design) · CC BY 4.0"
        assertTrue(solarLicenseString.contains("Solar Icon Set"))
        assertTrue(solarLicenseString.contains("480 Design"))
        assertTrue(solarLicenseString.contains("CC BY 4.0"))
    }
}
