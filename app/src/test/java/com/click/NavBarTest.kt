package com.click

import androidx.compose.ui.unit.dp
import com.click.nav.ClickDestination
import com.click.nav.ClickTab
import com.click.ui.theme.Click
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying Phase 3 Navigation Shell constraints:
 * - Exactly 4 tabs: Alarm, Clock, Timer, Stopwatch
 * - Settings is NOT in the bottom dock
 * - Every tab has a typed non-null ImageVector
 * - Token geometry matches Pinterest skill specs
 * - Type-safe navigation destination contracts
 */
class NavBarTest {

    @Test
    fun tabCount_isExactlyFour() {
        assertEquals("Dock must have exactly 4 tabs", 4, ClickTab.entries.size)
    }

    @Test
    fun tabOrder_matchesSpecification() {
        val expected = listOf(
            ClickTab.ALARM,
            ClickTab.CLOCK,
            ClickTab.TIMER,
            ClickTab.STOPWATCH,
        )
        assertEquals(expected, ClickTab.entries)
    }

    @Test
    fun tabLabels_areAccurate() {
        assertEquals("Alarm", ClickTab.ALARM.label)
        assertEquals("Clock", ClickTab.CLOCK.label)
        assertEquals("Timer", ClickTab.TIMER.label)
        assertEquals("Stopwatch", ClickTab.STOPWATCH.label)
    }

    @Test
    fun everyTab_hasNonNullImageVector() {
        assertEquals("Solar.Alarm", ClickTab.ALARM.icon.name)
        assertEquals("Solar.Clock", ClickTab.CLOCK.icon.name)
        assertEquals("Solar.Hourglass", ClickTab.TIMER.icon.name)
        assertEquals("Solar.Stopwatch", ClickTab.STOPWATCH.icon.name)
    }

    @Test
    fun dockDimensions_matchPinterestSpecs() {
        // §5 Floating Glass Dock Navigation
        assertEquals(64.dp, Click.Component.dockHeight)
        assertEquals(20.dp, Click.Component.dockMarginH)
        assertEquals(24.dp, Click.Component.dockMarginBottom)
        assertEquals(56.dp, Click.Component.fabSize)
    }

    @Test
    fun typeSafeDestinations_existAndInstantiate() {
        val main = ClickDestination.MainShell
        val settings = ClickDestination.Settings
        val perms = ClickDestination.PermissionsCenter
        val alarmDetail = ClickDestination.AlarmDetail(alarmId = 42L)
        val demo = ClickDestination.PrimitivesDemo

        assertEquals(42L, alarmDetail.alarmId)
        assertNotNull(main)
        assertNotNull(settings)
        assertNotNull(perms)
        assertNotNull(demo)
    }
}
