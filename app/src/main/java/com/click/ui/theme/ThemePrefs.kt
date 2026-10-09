package com.click.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.ui.graphics.Color

/**
 * Synchronous theme preferences.
 *
 * Seeded synchronously on process start and before Compose frame-0 rendering.
 * Prevents cold start white flashes when the user is in Dark mode,
 * prevents SunMoonToggle jumping from Light to Dark on navigation,
 * and caches accent color and typography mode for instant zero-latency theme loading.
 */
object ThemePrefs {
    const val KEY_THEME_MODE = "theme_mode"
    const val KEY_MONET_ENABLED = "monet_enabled"
    const val KEY_ACCENT_COLOR_HEX = "accent_color_hex"
    const val DEFAULT_ACCENT_HEX = "#FF5500" // Classic Horological Vermilion

    const val KEY_FONT_MODE = "font_mode"
    const val DEFAULT_FONT_MODE = "app" // "app", "system", "custom"
    const val KEY_CUSTOM_FONT_NAME = "custom_font_name"

    private const val PREFS_NAME = "click_fast_settings"

    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getThemeMode(context: Context): String {
        val p = prefs(context)
        val saved = p.getString(KEY_THEME_MODE, null)
        if (saved != null) return saved

        return detectInitialThemeFromDataStore(context, p)
    }

    private fun detectInitialThemeFromDataStore(context: Context, p: SharedPreferences): String {
        return runCatching {
            val pbFile = java.io.File(context.filesDir, "datastore/click_settings.preferences_pb")
            if (pbFile.exists()) {
                val content = pbFile.readBytes().toString(Charsets.ISO_8859_1)
                val idx = content.indexOf("theme_mode")
                if (idx != -1) {
                    val snippet = content.substring(idx, (idx + 30).coerceAtMost(content.length))
                    if (snippet.contains("dark")) {
                        p.edit().putString(KEY_THEME_MODE, "dark").apply()
                        return@runCatching "dark"
                    } else if (snippet.contains("light")) {
                        p.edit().putString(KEY_THEME_MODE, "light").apply()
                        return@runCatching "light"
                    }
                }
            }
            "light"
        }.getOrDefault("light")
    }

    fun setThemeMode(context: Context, mode: String) {
        prefs(context).edit().putString(KEY_THEME_MODE, mode).apply()
    }

    fun isMonetEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_MONET_ENABLED, false)

    fun setMonetEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_MONET_ENABLED, enabled).apply()
    }

    fun getAccentColorHex(context: Context): String =
        prefs(context).getString(KEY_ACCENT_COLOR_HEX, DEFAULT_ACCENT_HEX) ?: DEFAULT_ACCENT_HEX

    fun setAccentColorHex(context: Context, hex: String) {
        prefs(context).edit().putString(KEY_ACCENT_COLOR_HEX, hex).apply()
    }

    fun getFontMode(context: Context): String =
        prefs(context).getString(KEY_FONT_MODE, DEFAULT_FONT_MODE) ?: DEFAULT_FONT_MODE

    fun setFontMode(context: Context, mode: String) {
        prefs(context).edit().putString(KEY_FONT_MODE, mode).apply()
    }

    fun getCustomFontName(context: Context): String? =
        prefs(context).getString(KEY_CUSTOM_FONT_NAME, null)

    fun setCustomFontName(context: Context, name: String?) {
        prefs(context).edit().putString(KEY_CUSTOM_FONT_NAME, name).apply()
    }

    /**
     * Parse hex string (#RRGGBB or RRGGBB) safely into Compose Color.
     */
    fun parseColorOrNull(hex: String): Color? {
        val clean = hex.trim().removePrefix("#")
        return try {
            val fullHex = when (clean.length) {
                6 -> "FF$clean"
                8 -> clean
                else -> return null
            }
            Color(fullHex.toLong(16))
        } catch (_: Exception) {
            null
        }
    }
}
