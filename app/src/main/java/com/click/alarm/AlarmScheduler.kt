package com.click.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.click.MainActivity
import com.click.alarm.NextFire.nextFireMillis
import com.click.data.alarm.AlarmRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.ZoneId
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Exact alarm scheduling. setAlarmClock is used for every fire: it is
 * exempt from battery optimizations, shows the status-bar alarm icon, and
 * does not require SCHEDULE_EXACT_ALARM — but the app still requests that
 * permission (banner + rationale) so future setExact paths stay legal.
 */
@Singleton
class AlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repo: AlarmRepository,
) {
    companion object {
        const val ACTION_FIRE = "com.click.alarm.FIRE"
        const val EXTRA_ALARM_ID = "alarm_id"
        const val EXTRA_SNOOZE_COUNT = "snooze_count"
        const val EXTRA_FIRE_AT = "fire_at"
    }

    private fun manager(): AlarmManager =
        context.getSystemService(AlarmManager::class.java)

    fun canScheduleExact(): Boolean =
        manager().canScheduleExactAlarms()

    fun exactAlarmSettingsIntent(): Intent =
        Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
            data = "package:${context.packageName}".toUri()
        }

    private fun fireIntent(alarmId: Long, snoozeCount: Int, fireAt: Long): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_FIRE
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_SNOOZE_COUNT, snoozeCount)
            putExtra(EXTRA_FIRE_AT, fireAt)
            // Distinct data URI per (alarm, count): snooze PendingIntents must
            // never collide with the parent's, or cancels hit the wrong one.
            data = "click://alarm/$alarmId/$snoozeCount".toUri()
        }
        // Deterministic across reboots (cancels must find their target).
        val code = ((alarmId * 1_000_003L + snoozeCount) and 0x7FFFFFFF).toInt()
        return PendingIntent.getBroadcast(
            context,
            code,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun showIntent(): PendingIntent =
        PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    /** Schedule (or reschedule) one alarm's next fire. No-op when disabled. */
    suspend fun schedule(alarmId: Long) {
        val alarm = repo.get(alarmId) ?: return
        cancelAllCounts(alarmId)
        if (!alarm.enabled) return
        val zone = TimeZone.getDefault().toZoneId()
        val fireAt = nextFireMillis(
            alarm.hour, alarm.minute, alarm.daysBitmask,
            System.currentTimeMillis(), zone,
        )
        if (fireAt <= 0L) return
        manager().setAlarmClock(
            AlarmManager.AlarmClockInfo(fireAt, showIntent()),
            fireIntent(alarmId, 0, fireAt),
        )
    }

    /** Snooze: one-shot fire, count carried for maxSnoozes enforcement. */
    suspend fun snooze(alarmId: Long, minutes: Int, count: Int) {
        if (minutes <= 0) return
        val fireAt = System.currentTimeMillis() + minutes * 60_000L
        manager().setAlarmClock(
            AlarmManager.AlarmClockInfo(fireAt, showIntent()),
            fireIntent(alarmId, count, fireAt),
        )
    }

    fun cancel(alarmId: Long, snoozeCount: Int) {
        manager().cancel(fireIntent(alarmId, snoozeCount, 0L))
    }

    /**
     * Cancel every pending fire for an alarm (parent + any snooze one-shots).
     * Counts beyond the window would imply hundreds of snoozes in one boot
     * session; the window covers realistic use and every boot clears the rest.
     */
    fun cancelAllCounts(alarmId: Long) {
        for (count in 0..64) cancel(alarmId, count)
    }

    /** Rebuild the entire schedule (boot / time / timezone / data change). */
    suspend fun scheduleAll() {
        // Cancel unknown strays first: query is cheap, ghosts are not.
        repo.enabled().forEach { schedule(it.id) }
    }

    fun zoneNow(): ZoneId = TimeZone.getDefault().toZoneId()
}
