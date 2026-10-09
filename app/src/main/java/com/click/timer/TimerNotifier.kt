package com.click.timer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import com.click.R
import com.click.data.db.TimerEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Timer notifications: one ongoing (soonest running) + expiry alerts. */
@Singleton
class TimerNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    companion object {
        const val CHANNEL_RUNNING = "click_timer_running"
        const val CHANNEL_EXPIRED = "click_timer_expired"
        const val ONGOING_ID = 2001
    }

    private fun manager(): NotificationManager =
        context.getSystemService(NotificationManager::class.java)

    private fun ensureChannels() {
        val nm = manager()
        if (nm.getNotificationChannel(CHANNEL_RUNNING) == null) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_RUNNING, "Timers", NotificationManager.IMPORTANCE_LOW),
            )
        }
        if (nm.getNotificationChannel(CHANNEL_EXPIRED) == null) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_EXPIRED, "Timer done", NotificationManager.IMPORTANCE_HIGH),
            )
        }
    }

    fun showOngoing(timer: TimerEntity, scheduler: TimerScheduler) {
        ensureChannels()
        val title = timer.label.ifBlank {
            context.getString(R.string.alarm_timer) + " " + formatDuration(timer.totalMillis)
        }
        val n = NotificationCompat.Builder(context, CHANNEL_RUNNING)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setContentTitle(title)
            .setContentText(formatDuration(TimerMath.remaining(timer, android.os.SystemClock.elapsedRealtime())))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .addAction(
                0, context.getString(R.string.alarm_pause),
                scheduler.actionIntent(timer.id, TimerScheduler.OP_PAUSE),
            )
            .addAction(
                0, context.getString(R.string.alarm_add_minute),
                scheduler.actionIntent(timer.id, TimerScheduler.OP_ADD_MINUTE),
            )
            .addAction(
                0, context.getString(R.string.alarm_stop),
                scheduler.actionIntent(timer.id, TimerScheduler.OP_STOP),
            )
            .build()
        manager().notify(ONGOING_ID, n)
    }

    fun hideOngoing() {
        manager().cancel(ONGOING_ID)
    }

    fun showExpired(timer: TimerEntity) {        ensureChannels()
        val n = NotificationCompat.Builder(context, CHANNEL_EXPIRED)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setContentTitle(
                timer.label.ifBlank { context.getString(R.string.alarm_expired_timers) },
            )
            .setContentText(formatDuration(timer.totalMillis))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()
        manager().notify(3000 + timer.id.toInt(), n)
    }
}

/** Locale-safe H:MM:SS / MM:SS. */
fun formatDuration(millis: Long): String {
    val s = millis.coerceAtLeast(0L) / 1000L
    val h = s / 3600
    val m = (s % 3600) / 60
    val sec = s % 60
    return if (h > 0) {
        String.format(java.util.Locale.getDefault(), "%d:%02d:%02d", h, m, sec)
    } else {
        String.format(java.util.Locale.getDefault(), "%02d:%02d", m, sec)
    }
}
