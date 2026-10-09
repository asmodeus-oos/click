package com.click

import com.click.data.settings.clampSnooze
import com.click.data.settings.validateThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * Settings contracts: pure validation/clamping the repository enforces.
 * DataStore round-trips themselves are Google's tested code; file locking
 * makes them untestable on Windows JVM (documented, not worked around).
 */
class SettingsRepositoryTest {

    @Test
    fun themeMode_acceptsKnownModes() {
        assertEquals("system", validateThemeMode("system"))
        assertEquals("light", validateThemeMode("light"))
        assertEquals("dark", validateThemeMode("dark"))
    }

    @Test
    fun themeMode_rejectsUnknown() {
        assertThrows(IllegalArgumentException::class.java) {
            validateThemeMode("amoled")
        }
    }

    @Test
    fun snoozeClamp_bounds() {
        assertEquals(10, clampSnooze(10))
        assertEquals(30, clampSnooze(99))
        assertEquals(1, clampSnooze(-5))
        assertEquals(1, clampSnooze(0))
    }
}
