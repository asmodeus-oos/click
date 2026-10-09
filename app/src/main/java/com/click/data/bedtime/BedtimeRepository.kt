package com.click.data.bedtime

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Bedtime & Sleep Schedule Repository.
 *
 * Implements synchronous fast-cache (SharedPreferences) for 0ms cold-start
 * combined with Jetpack DataStore Preferences for reactive, crash-safe persistence.
 */
@Singleton
class BedtimeRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val store: DataStore<Preferences>,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val fastPrefs = context.getSharedPreferences("click_bedtime_fast", Context.MODE_PRIVATE)

    private object Keys {
        val ENABLED = booleanPreferencesKey("bedtime_enabled")
        val BED_HOUR = intPreferencesKey("bedtime_hour")
        val BED_MINUTE = intPreferencesKey("bedtime_minute")
        val WAKE_HOUR = intPreferencesKey("wake_hour")
        val WAKE_MINUTE = intPreferencesKey("wake_minute")
        val TARGET_SLEEP_HOURS = floatPreferencesKey("target_sleep_hours")
        val DAYS_BITMASK = intPreferencesKey("days_bitmask")
        val DND_ENABLED = booleanPreferencesKey("dnd_enabled")
        val DND_FILTER_MODE = intPreferencesKey("dnd_filter_mode")
        val SUNRISE_ALARM = booleanPreferencesKey("sunrise_alarm_enabled")
        val SUNRISE_DURATION = intPreferencesKey("sunrise_duration_minutes")
        val WIND_DOWN_REMINDER = intPreferencesKey("wind_down_reminder_minutes")
        val SOUNDSCAPE_TRACK = stringPreferencesKey("soundscape_track")
        val ASSOCIATED_ALARM_ID = longPreferencesKey("associated_alarm_id")
        val ZEN_DURATION_MINUTES = intPreferencesKey("zen_focus_duration_minutes")
        val ZEN_STRICT_LOCK = booleanPreferencesKey("zen_strict_lock_enabled")
        val ZEN_SOUNDSCAPE = stringPreferencesKey("zen_soundscape")
        val ZEN_BREATHE_ENABLED = booleanPreferencesKey("zen_breathe_enabled")
        val ZEN_AUTO_TRANSITION = booleanPreferencesKey("zen_auto_transition_to_sleep")
        val ZEN_TOTAL_MINUTES = intPreferencesKey("zen_total_minutes")
    }

    private val _enabled = MutableStateFlow(fastPrefs.getBoolean("bedtime_enabled", false))
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    private val _bedtimeHour = MutableStateFlow(fastPrefs.getInt("bedtime_hour", 23))
    val bedtimeHour: StateFlow<Int> = _bedtimeHour.asStateFlow()

    private val _bedtimeMinute = MutableStateFlow(fastPrefs.getInt("bedtime_minute", 0))
    val bedtimeMinute: StateFlow<Int> = _bedtimeMinute.asStateFlow()

    private val _wakeHour = MutableStateFlow(fastPrefs.getInt("wake_hour", 7))
    val wakeHour: StateFlow<Int> = _wakeHour.asStateFlow()

    private val _wakeMinute = MutableStateFlow(fastPrefs.getInt("wake_minute", 0))
    val wakeMinute: StateFlow<Int> = _wakeMinute.asStateFlow()

    private val _targetSleepHours = MutableStateFlow(fastPrefs.getFloat("target_sleep_hours", 8.0f))
    val targetSleepHours: StateFlow<Float> = _targetSleepHours.asStateFlow()

    private val _daysBitmask = MutableStateFlow(fastPrefs.getInt("days_bitmask", 0x7F)) // Mon..Sun default
    val daysBitmask: StateFlow<Int> = _daysBitmask.asStateFlow()

    private val _dndEnabled = MutableStateFlow(fastPrefs.getBoolean("dnd_enabled", true))
    val dndEnabled: StateFlow<Boolean> = _dndEnabled.asStateFlow()

    private val _dndFilterMode = MutableStateFlow(fastPrefs.getInt("dnd_filter_mode", 2)) // 2 = PRIORITY, 4 = ALARMS
    val dndFilterMode: StateFlow<Int> = _dndFilterMode.asStateFlow()

    private val _sunriseAlarmEnabled = MutableStateFlow(fastPrefs.getBoolean("sunrise_alarm_enabled", true))
    val sunriseAlarmEnabled: StateFlow<Boolean> = _sunriseAlarmEnabled.asStateFlow()

    private val _sunriseDurationMinutes = MutableStateFlow(fastPrefs.getInt("sunrise_duration_minutes", 20))
    val sunriseDurationMinutes: StateFlow<Int> = _sunriseDurationMinutes.asStateFlow()

    private val _windDownReminderMinutes = MutableStateFlow(fastPrefs.getInt("wind_down_reminder_minutes", 30))
    val windDownReminderMinutes: StateFlow<Int> = _windDownReminderMinutes.asStateFlow()

    private val _soundscapeTrack = MutableStateFlow(fastPrefs.getString("soundscape_track", "dawn_horizon") ?: "dawn_horizon")
    val soundscapeTrack: StateFlow<String> = _soundscapeTrack.asStateFlow()

    private val _associatedAlarmId = MutableStateFlow(fastPrefs.getLong("associated_alarm_id", -1L))
    val associatedAlarmId: StateFlow<Long> = _associatedAlarmId.asStateFlow()

    private val _zenDurationMinutes = MutableStateFlow(fastPrefs.getInt("zen_focus_duration_minutes", 25))
    val zenDurationMinutes: StateFlow<Int> = _zenDurationMinutes.asStateFlow()

    private val _zenStrictLock = MutableStateFlow(fastPrefs.getBoolean("zen_strict_lock_enabled", false))
    val zenStrictLock: StateFlow<Boolean> = _zenStrictLock.asStateFlow()

    private val _zenSoundscape = MutableStateFlow(fastPrefs.getString("zen_soundscape", "ocean_waves") ?: "ocean_waves")
    val zenSoundscape: StateFlow<String> = _zenSoundscape.asStateFlow()

    private val _zenBreatheEnabled = MutableStateFlow(fastPrefs.getBoolean("zen_breathe_enabled", true))
    val zenBreatheEnabled: StateFlow<Boolean> = _zenBreatheEnabled.asStateFlow()

    private val _zenAutoTransition = MutableStateFlow(fastPrefs.getBoolean("zen_auto_transition_to_sleep", true))
    val zenAutoTransition: StateFlow<Boolean> = _zenAutoTransition.asStateFlow()

    private val _zenTotalMinutes = MutableStateFlow(fastPrefs.getInt("zen_total_minutes", 0))
    val zenTotalMinutes: StateFlow<Int> = _zenTotalMinutes.asStateFlow()

    init {
        scope.launch {
            store.data.collect { prefs ->
                prefs[Keys.ENABLED]?.let { if (it != _enabled.value) _enabled.value = it }
                prefs[Keys.BED_HOUR]?.let { if (it != _bedtimeHour.value) _bedtimeHour.value = it }
                prefs[Keys.BED_MINUTE]?.let { if (it != _bedtimeMinute.value) _bedtimeMinute.value = it }
                prefs[Keys.WAKE_HOUR]?.let { if (it != _wakeHour.value) _wakeHour.value = it }
                prefs[Keys.WAKE_MINUTE]?.let { if (it != _wakeMinute.value) _wakeMinute.value = it }
                prefs[Keys.TARGET_SLEEP_HOURS]?.let { if (it != _targetSleepHours.value) _targetSleepHours.value = it }
                prefs[Keys.DAYS_BITMASK]?.let { if (it != _daysBitmask.value) _daysBitmask.value = it }
                prefs[Keys.DND_ENABLED]?.let { if (it != _dndEnabled.value) _dndEnabled.value = it }
                prefs[Keys.DND_FILTER_MODE]?.let { if (it != _dndFilterMode.value) _dndFilterMode.value = it }
                prefs[Keys.SUNRISE_ALARM]?.let { if (it != _sunriseAlarmEnabled.value) _sunriseAlarmEnabled.value = it }
                prefs[Keys.SUNRISE_DURATION]?.let { if (it != _sunriseDurationMinutes.value) _sunriseDurationMinutes.value = it }
                prefs[Keys.WIND_DOWN_REMINDER]?.let { if (it != _windDownReminderMinutes.value) _windDownReminderMinutes.value = it }
                prefs[Keys.SOUNDSCAPE_TRACK]?.let { if (it != _soundscapeTrack.value) _soundscapeTrack.value = it }
                prefs[Keys.ASSOCIATED_ALARM_ID]?.let { if (it != _associatedAlarmId.value) _associatedAlarmId.value = it }
                prefs[Keys.ZEN_DURATION_MINUTES]?.let { if (it != _zenDurationMinutes.value) _zenDurationMinutes.value = it }
                prefs[Keys.ZEN_STRICT_LOCK]?.let { if (it != _zenStrictLock.value) _zenStrictLock.value = it }
                prefs[Keys.ZEN_SOUNDSCAPE]?.let { if (it != _zenSoundscape.value) _zenSoundscape.value = it }
                prefs[Keys.ZEN_BREATHE_ENABLED]?.let { if (it != _zenBreatheEnabled.value) _zenBreatheEnabled.value = it }
                prefs[Keys.ZEN_TOTAL_MINUTES]?.let { if (it != _zenTotalMinutes.value) _zenTotalMinutes.value = it }
            }
        }
    }

    suspend fun setEnabled(value: Boolean) {
        _enabled.value = value
        fastPrefs.edit().putBoolean("bedtime_enabled", value).apply()
        store.edit { it[Keys.ENABLED] = value }
    }

    suspend fun setBedtime(hour: Int, minute: Int) {
        _bedtimeHour.value = hour
        _bedtimeMinute.value = minute
        fastPrefs.edit().putInt("bedtime_hour", hour).putInt("bedtime_minute", minute).apply()
        store.edit {
            it[Keys.BED_HOUR] = hour
            it[Keys.BED_MINUTE] = minute
        }
    }

    suspend fun setWakeTime(hour: Int, minute: Int) {
        _wakeHour.value = hour
        _wakeMinute.value = minute
        fastPrefs.edit().putInt("wake_hour", hour).putInt("wake_minute", minute).apply()
        store.edit {
            it[Keys.WAKE_HOUR] = hour
            it[Keys.WAKE_MINUTE] = minute
        }
    }

    suspend fun setTargetSleepHours(hours: Float) {
        _targetSleepHours.value = hours
        fastPrefs.edit().putFloat("target_sleep_hours", hours).apply()
        store.edit { it[Keys.TARGET_SLEEP_HOURS] = hours }
    }

    suspend fun setDaysBitmask(bitmask: Int) {
        _daysBitmask.value = bitmask
        fastPrefs.edit().putInt("days_bitmask", bitmask).apply()
        store.edit { it[Keys.DAYS_BITMASK] = bitmask }
    }

    suspend fun setDndEnabled(value: Boolean) {
        _dndEnabled.value = value
        fastPrefs.edit().putBoolean("dnd_enabled", value).apply()
        store.edit { it[Keys.DND_ENABLED] = value }
    }

    suspend fun setDndFilterMode(mode: Int) {
        _dndFilterMode.value = mode
        fastPrefs.edit().putInt("dnd_filter_mode", mode).apply()
        store.edit { it[Keys.DND_FILTER_MODE] = mode }
    }

    suspend fun setSunriseAlarmEnabled(value: Boolean) {
        _sunriseAlarmEnabled.value = value
        fastPrefs.edit().putBoolean("sunrise_alarm_enabled", value).apply()
        store.edit { it[Keys.SUNRISE_ALARM] = value }
    }

    suspend fun setSunriseDurationMinutes(minutes: Int) {
        _sunriseDurationMinutes.value = minutes
        fastPrefs.edit().putInt("sunrise_duration_minutes", minutes).apply()
        store.edit { it[Keys.SUNRISE_DURATION] = minutes }
    }

    suspend fun setWindDownReminderMinutes(minutes: Int) {
        _windDownReminderMinutes.value = minutes
        fastPrefs.edit().putInt("wind_down_reminder_minutes", minutes).apply()
        store.edit { it[Keys.WIND_DOWN_REMINDER] = minutes }
    }

    suspend fun setSoundscapeTrack(track: String) {
        _soundscapeTrack.value = track
        fastPrefs.edit().putString("soundscape_track", track).apply()
        store.edit { it[Keys.SOUNDSCAPE_TRACK] = track }
    }

    suspend fun setAssociatedAlarmId(id: Long) {
        _associatedAlarmId.value = id
        fastPrefs.edit().putLong("associated_alarm_id", id).apply()
        store.edit { it[Keys.ASSOCIATED_ALARM_ID] = id }
    }

    suspend fun setZenDurationMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(5, 180)
        _zenDurationMinutes.value = clamped
        fastPrefs.edit().putInt("zen_focus_duration_minutes", clamped).apply()
        store.edit { it[Keys.ZEN_DURATION_MINUTES] = clamped }
    }

    suspend fun setZenStrictLock(enabled: Boolean) {
        _zenStrictLock.value = enabled
        fastPrefs.edit().putBoolean("zen_strict_lock_enabled", enabled).apply()
        store.edit { it[Keys.ZEN_STRICT_LOCK] = enabled }
    }

    suspend fun setZenSoundscape(track: String) {
        _zenSoundscape.value = track
        fastPrefs.edit().putString("zen_soundscape", track).apply()
        store.edit { it[Keys.ZEN_SOUNDSCAPE] = track }
    }

    suspend fun setZenBreatheEnabled(enabled: Boolean) {
        _zenBreatheEnabled.value = enabled
        fastPrefs.edit().putBoolean("zen_breathe_enabled", enabled).apply()
        store.edit { it[Keys.ZEN_BREATHE_ENABLED] = enabled }
    }

    suspend fun setZenAutoTransition(enabled: Boolean) {
        _zenAutoTransition.value = enabled
        fastPrefs.edit().putBoolean("zen_auto_transition_to_sleep", enabled).apply()
        store.edit { it[Keys.ZEN_AUTO_TRANSITION] = enabled }
    }

    suspend fun logCompletedZenSession(minutes: Int) {
        val newTotal = _zenTotalMinutes.value + minutes
        _zenTotalMinutes.value = newTotal
        fastPrefs.edit().putInt("zen_total_minutes", newTotal).apply()
        store.edit { it[Keys.ZEN_TOTAL_MINUTES] = newTotal }
    }
}
