package com.click.nav

import kotlinx.serialization.Serializable

/**
 * Type-safe navigation destinations for Click.
 *
 * Architecture choice: Type-Safe Navigation Compose (`androidx.navigation:navigation-compose:2.9.0`)
 * over experimental Navigation 3:
 * 1. Stability: Stable production API without experimental churn.
 * 2. Type safety: Compile-time routes via `@Serializable` data objects/classes, eliminating string parsing.
 * 3. Predictive Back: Native Android 14+ predictive back gesture support with interruptible progress.
 * 4. Architecture: Direct Hilt `hiltViewModel()` lifecycle scoping across nested backstack entries.
 * 5. Adaptability: Integrates cleanly with WindowSizeClass and large-screen foldable panes.
 */
@Serializable
sealed interface ClickDestination {

    /** Main 4-tab pager shell (Alarm, Clock, Timer, Stopwatch) with dock and context FAB. */
    @Serializable
    data object MainShell : ClickDestination

    /** App settings shell (appearance, clock formats, default snooze, system links). */
    @Serializable
    data object Settings : ClickDestination

    /** Permissions Center showing live granted/denied status and deep-links to system settings. */
    @Serializable
    data object PermissionsCenter : ClickDestination

    /** Deep customization page per alarm (time, repeat, label, sound, volume ramp, challenge). */
    @Serializable
    data class AlarmDetail(val alarmId: Long = -1L) : ClickDestination

    /** Interactive primitives demo screen (Phase 2 design system showcase). */
    @Serializable
    data object PrimitivesDemo : ClickDestination

    /** Bedtime Mode & Sleep schedule customization center (24h chrono-dial, DND, soundscapes). */
    @Serializable
    data object Bedtime : ClickDestination

    /** Minimal OLED black bedside nightstand clock & Zen focus sanctuary display with keep-screen-on. */
    @Serializable
    data class Nightstand(
        val zenDurationMinutes: Int = 0,
        val strictLock: Boolean = false,
        val soundscape: String = "",
        val autoTransitionToSleep: Boolean = true,
    ) : ClickDestination
}
