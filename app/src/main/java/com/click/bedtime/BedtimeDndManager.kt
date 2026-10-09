package com.click.bedtime

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.provider.Settings

/**
 * System Do Not Disturb (DND) Integration for Click Bedtime Mode.
 *
 * Interacts with Android's [NotificationManager] using [android.Manifest.permission.ACCESS_NOTIFICATION_POLICY]:
 * - [NotificationManager.INTERRUPTION_FILTER_PRIORITY] (Priority interruptions only, allows alarms & selected contacts)
 * - [NotificationManager.INTERRUPTION_FILTER_ALARMS] (Alarms only, mutes all calls and notifications except wake-up alarm)
 * - [NotificationManager.INTERRUPTION_FILTER_ALL] (Normal unmuted interruption flow)
 */
object BedtimeDndManager {

    const val FILTER_PRIORITY = NotificationManager.INTERRUPTION_FILTER_PRIORITY
    const val FILTER_ALARMS = NotificationManager.INTERRUPTION_FILTER_ALARMS
    const val FILTER_ALL = NotificationManager.INTERRUPTION_FILTER_ALL

    /**
     * Checks if the user has granted Do Not Disturb policy access in system settings.
     */
    fun hasDndAccess(context: Context): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        return nm?.isNotificationPolicyAccessGranted == true
    }

    /**
     * Creates an explicit intent directing the user to the system DND access settings.
     */
    fun createDndSettingsIntent(): Intent {
        return Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }

    /**
     * Applies the specified interruption filter ([FILTER_PRIORITY] or [FILTER_ALARMS]).
     * Returns true if successfully set, false otherwise.
     */
    fun applyInterruptionFilter(context: Context, filter: Int = FILTER_PRIORITY): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return false
        if (!nm.isNotificationPolicyAccessGranted) return false
        return try {
            nm.setInterruptionFilter(filter)
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Restores normal notification delivery ([FILTER_ALL]).
     */
    fun restoreInterruptionFilter(context: Context): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return false
        if (!nm.isNotificationPolicyAccessGranted) return false
        return try {
            nm.setInterruptionFilter(FILTER_ALL)
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Gets the currently active interruption filter on the system.
     */
    fun getCurrentFilter(context: Context): Int {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return NotificationManager.INTERRUPTION_FILTER_UNKNOWN
        return nm.currentInterruptionFilter
    }
}
