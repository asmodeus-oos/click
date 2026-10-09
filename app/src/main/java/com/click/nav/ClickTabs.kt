package com.click.nav

import androidx.compose.ui.graphics.vector.ImageVector
import com.click.icon.SolarIcons

/**
 * Exactly 4 tabs for the floating bottom navigation dock:
 * Alarm, Clock, Timer, Stopwatch.
 *
 * Settings is deliberately NOT in the bottom bar (accessed via the top trailing FAB).
 * Every tab has an associated Solar Linear ImageVector.
 */
enum class ClickTab(
    val label: String,
) {
    ALARM("Alarm"),
    CLOCK("Clock"),
    TIMER("Timer"),
    STOPWATCH("Stopwatch");

    val icon: ImageVector
        get() = when (this) {
            ALARM -> SolarIcons.Alarm
            CLOCK -> SolarIcons.Clock
            TIMER -> SolarIcons.Hourglass
            STOPWATCH -> SolarIcons.Stopwatch
        }
}
