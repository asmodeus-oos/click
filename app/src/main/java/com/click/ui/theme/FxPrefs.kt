package com.click.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Synchronous feedback switches (sounds + haptics). These live in the
 * default shared-preferences file — not DataStore — because ClickFx.perform
 * is a synchronous call-frame path and Application.onCreate must seed the
 * in-memory flags without blocking on a Flow. Everything reactive stays in
 * SettingsRepository; these two switches are the documented exception.
 */
object FxPrefs {
    const val KEY_SOUNDS = "fx_ui_sounds"
    const val KEY_HAPTICS = "fx_haptics"

    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(context.packageName + "_preferences", Context.MODE_PRIVATE)

    fun soundsEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_SOUNDS, true)

    fun hapticsEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_HAPTICS, true)

    fun setSounds(context: Context, value: Boolean) {
        prefs(context).edit { putBoolean(KEY_SOUNDS, value) }
        ClickSound.enabled = value
    }

    fun setHaptics(context: Context, value: Boolean) {
        prefs(context).edit { putBoolean(KEY_HAPTICS, value) }
        ClickFx.hapticsEnabled = value
    }

    /** Seed in-memory flags before any UI exists. */
    fun syncAll(context: Context) {
        ClickSound.enabled = soundsEnabled(context)
        ClickFx.hapticsEnabled = hapticsEnabled(context)
    }
}
