package com.click.data.settings

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.click.ui.theme.ThemePrefs
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * App settings (DataStore Preferences + Synchronous Fast Prefs).
 *
 * FastPrefs guarantees frame-0 synchronous theme, accent, and typography resolution
 * on cold open, recent tasks restore, and navigation to Settings without white flashes
 * or toggle jump.
 */
@Singleton
class SettingsRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val store: DataStore<Preferences>,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val MONET_ENABLED = booleanPreferencesKey("monet_enabled")
        val ACCENT_COLOR_HEX = stringPreferencesKey("accent_color_hex")
        val FONT_MODE = stringPreferencesKey("font_mode")
        val CUSTOM_FONT_NAME = stringPreferencesKey("custom_font_name")
        val USE_24H = booleanPreferencesKey("use_24h")
        val SHOW_MS = booleanPreferencesKey("show_milliseconds")
        val SINGLE_TIMER = booleanPreferencesKey("single_timer")
        val DEFAULT_SNOOZE = intPreferencesKey("default_snooze_minutes")
    }

    private val fastPrefs = ThemePrefs.prefs(context)

    // Synchronously seeded from ThemePrefs / FastPrefs (0ms frame-0 resolution)
    private val _themeMode = MutableStateFlow(ThemePrefs.getThemeMode(context))
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _monetEnabled = MutableStateFlow(ThemePrefs.isMonetEnabled(context))
    val monetEnabled: StateFlow<Boolean> = _monetEnabled.asStateFlow()

    private val _accentColorHex = MutableStateFlow(ThemePrefs.getAccentColorHex(context))
    val accentColorHex: StateFlow<String> = _accentColorHex.asStateFlow()

    private val _fontMode = MutableStateFlow(ThemePrefs.getFontMode(context))
    val fontMode: StateFlow<String> = _fontMode.asStateFlow()

    private val _customFontName = MutableStateFlow(ThemePrefs.getCustomFontName(context))
    val customFontName: StateFlow<String?> = _customFontName.asStateFlow()

    private val _use24h = MutableStateFlow(fastPrefs.getBoolean("use_24h", false))
    val use24h: StateFlow<Boolean> = _use24h.asStateFlow()

    private val _showMs = MutableStateFlow(fastPrefs.getBoolean("show_milliseconds", false))
    val showMs: StateFlow<Boolean> = _showMs.asStateFlow()

    private val _singleTimer = MutableStateFlow(fastPrefs.getBoolean("single_timer", false))
    val singleTimer: StateFlow<Boolean> = _singleTimer.asStateFlow()

    private val _defaultSnooze = MutableStateFlow(fastPrefs.getInt("default_snooze_minutes", 10))
    val defaultSnooze: StateFlow<Int> = _defaultSnooze.asStateFlow()

    val currentThemeMode: String get() = _themeMode.value
    val isDark: Boolean get() = _themeMode.value == "dark"
    val currentMonetEnabled: Boolean get() = _monetEnabled.value
    val currentAccentColorHex: String get() = _accentColorHex.value
    val currentFontMode: String get() = _fontMode.value
    val currentCustomFontName: String? get() = _customFontName.value

    init {
        scope.launch {
            store.data.collect { prefs ->
                prefs[Keys.THEME_MODE]?.let { mode ->
                    if (mode != _themeMode.value) {
                        _themeMode.value = mode
                        ThemePrefs.setThemeMode(context, mode)
                    }
                }
                prefs[Keys.MONET_ENABLED]?.let { monet ->
                    if (monet != _monetEnabled.value) {
                        _monetEnabled.value = monet
                        ThemePrefs.setMonetEnabled(context, monet)
                    }
                }
                prefs[Keys.ACCENT_COLOR_HEX]?.let { hex ->
                    if (hex != _accentColorHex.value) {
                        _accentColorHex.value = hex
                        ThemePrefs.setAccentColorHex(context, hex)
                    }
                }
                prefs[Keys.FONT_MODE]?.let { fm ->
                    if (fm != _fontMode.value) {
                        _fontMode.value = fm
                        ThemePrefs.setFontMode(context, fm)
                    }
                }
                prefs[Keys.CUSTOM_FONT_NAME]?.let { fn ->
                    if (fn != _customFontName.value) {
                        _customFontName.value = fn
                        ThemePrefs.setCustomFontName(context, fn)
                    }
                }
                prefs[Keys.USE_24H]?.let { u24 ->
                    if (u24 != _use24h.value) {
                        _use24h.value = u24
                        fastPrefs.edit().putBoolean("use_24h", u24).apply()
                    }
                }
                prefs[Keys.SHOW_MS]?.let { ms ->
                    if (ms != _showMs.value) {
                        _showMs.value = ms
                        fastPrefs.edit().putBoolean("show_milliseconds", ms).apply()
                    }
                }
                prefs[Keys.SINGLE_TIMER]?.let { st ->
                    if (st != _singleTimer.value) {
                        _singleTimer.value = st
                        fastPrefs.edit().putBoolean("single_timer", st).apply()
                    }
                }
                prefs[Keys.DEFAULT_SNOOZE]?.let { sn ->
                    if (sn != _defaultSnooze.value) {
                        _defaultSnooze.value = sn
                        fastPrefs.edit().putInt("default_snooze_minutes", sn).apply()
                    }
                }
            }
        }
    }

    suspend fun setThemeMode(mode: String) {
        val validated = validateThemeMode(mode)
        _themeMode.value = validated
        ThemePrefs.setThemeMode(context, validated)
        store.edit { it[Keys.THEME_MODE] = validated }
    }

    suspend fun toggleThemeMode() {
        val next = if (_themeMode.value == "dark") "light" else "dark"
        setThemeMode(next)
    }

    suspend fun setMonetEnabled(enabled: Boolean) {
        _monetEnabled.value = enabled
        ThemePrefs.setMonetEnabled(context, enabled)
        store.edit { it[Keys.MONET_ENABLED] = enabled }
    }

    suspend fun setAccentColorHex(hex: String) {
        val formatted = if (hex.startsWith("#")) hex else "#$hex"
        _accentColorHex.value = formatted
        ThemePrefs.setAccentColorHex(context, formatted)
        store.edit { it[Keys.ACCENT_COLOR_HEX] = formatted }
    }

    suspend fun setFontMode(mode: String) {
        _fontMode.value = mode
        ThemePrefs.setFontMode(context, mode)
        store.edit { it[Keys.FONT_MODE] = mode }
    }

    suspend fun importCustomFont(uri: Uri, displayName: String): Boolean {
        return try {
            val fontsDir = File(context.filesDir, "fonts")
            if (!fontsDir.exists()) fontsDir.mkdirs()
            val destFile = File(fontsDir, "custom_font.ttf")

            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return false

            val typeface = android.graphics.Typeface.createFromFile(destFile)
            if (typeface == null) {
                destFile.delete()
                return false
            }

            _customFontName.value = displayName
            ThemePrefs.setCustomFontName(context, displayName)
            setFontMode("custom")
            store.edit {
                it[Keys.CUSTOM_FONT_NAME] = displayName
                it[Keys.FONT_MODE] = "custom"
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun setUse24h(value: Boolean) {
        _use24h.value = value
        fastPrefs.edit().putBoolean("use_24h", value).apply()
        store.edit { it[Keys.USE_24H] = value }
    }

    suspend fun setShowMs(value: Boolean) {
        _showMs.value = value
        fastPrefs.edit().putBoolean("show_milliseconds", value).apply()
        store.edit { it[Keys.SHOW_MS] = value }
    }

    suspend fun setSingleTimer(value: Boolean) {
        _singleTimer.value = value
        fastPrefs.edit().putBoolean("single_timer", value).apply()
        store.edit { it[Keys.SINGLE_TIMER] = value }
    }

    suspend fun setDefaultSnooze(minutes: Int) {
        val clamped = clampSnooze(minutes)
        _defaultSnooze.value = clamped
        fastPrefs.edit().putInt("default_snooze_minutes", clamped).apply()
        store.edit { it[Keys.DEFAULT_SNOOZE] = clamped }
    }
}

private val VALID_THEMES = setOf("system", "light", "dark")

fun clampSnooze(minutes: Int): Int = minutes.coerceIn(1, 30)

fun validateThemeMode(mode: String): String {
    require(mode in VALID_THEMES) { "bad theme mode: $mode (must be light or dark)" }
    return mode
}
