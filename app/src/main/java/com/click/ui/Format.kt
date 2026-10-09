package com.click.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import java.text.DateFormatSymbols
import java.util.Locale

/**
 * Observable locale for composition. Locale.getDefault() inside a
 * composable never recomposes on locale change; LocalConfiguration does.
 */
@Composable
fun rememberAppLocale(): Locale {
    val configuration = LocalConfiguration.current
    return remember(configuration) {
        configuration.locales[0] ?: Locale.getDefault()
    }
}

/** Locale-correct clock text. 12-hour form uses the locale's dayperiod. */
fun formatHourMinute(hour: Int, minute: Int, use24h: Boolean): String =
    formatHourMinute(hour, minute, use24h, Locale.getDefault())

/** Locale-injectable core (unit-testable, no ambient reads). */
fun formatHourMinute(hour: Int, minute: Int, use24h: Boolean, locale: Locale): String {
    val h = hour.coerceIn(0, 23)
    val m = minute.coerceIn(0, 59)
    if (use24h) {
        return String.format(locale, "%02d:%02d", h, m)
    }
    val h12 = h % 12
    val shown = if (h12 == 0) 12 else h12
    val symbols = DateFormatSymbols.getInstance(locale)
    val amPmStrings = symbols.amPmStrings
    val mark = if (h < 12) {
        amPmStrings.getOrNull(0) ?: "AM"
    } else {
        amPmStrings.getOrNull(1) ?: "PM"
    }
    return String.format(locale, "%d:%02d %s", shown, m, mark)
}
