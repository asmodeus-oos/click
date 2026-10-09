package com.click.ui.clock

import java.time.Instant
import java.time.ZoneId
import java.util.Locale

/** Pure presentation math for zones (unit-tested in ZoneFormatTest). */
object ZoneFormat {

    /** "New York" + disambiguating region for duplicate city names. */
    fun prettyName(zoneId: String): String {
        val parts = zoneId.split("/")
        val city = parts.lastOrNull().orEmpty().replace('_', ' ')
        if (parts.size <= 2 || city.isEmpty()) return city.ifEmpty { zoneId }
        val siblings = ZoneId.getAvailableZoneIds()
            .filter { it.substringAfterLast("/") == parts.last() }
        return if (siblings.size > 1) "$city · ${parts[parts.size - 2]}" else city
    }

    /** Whole-hour offset label vs home ("+2h", "−30m", "Same time"). */
    fun offsetLabel(zoneOffsetSec: Int, homeOffsetSec: Int, sameTime: String): String {
        val diffMin = (zoneOffsetSec - homeOffsetSec) / 60
        if (diffMin == 0) return sameTime
        val sign = if (diffMin > 0) "+" else "−"
        val abs = kotlin.math.abs(diffMin)
        return if (abs % 60 == 0) {
            "$sign${abs / 60}h"
        } else {
            String.format(Locale.getDefault(), "%s%dh %02dm", sign, abs / 60, abs % 60)
        }
    }

    /** Day/night from zone-local hour. Solar approximation (no location
     * permission by design); documented on the indicator itself. */
    fun isDaytime(localHour: Int): Boolean = localHour in 6..17

    fun gmtLabel(offsetSec: Int): String {
        val sign = if (offsetSec < 0) "−" else "+"
        val abs = kotlin.math.abs(offsetSec) / 60
        return String.format(Locale.getDefault(), "GMT%s%d:%02d", sign, abs / 60, abs % 60)
    }

    fun instantNow(): Instant = Instant.now()
}
