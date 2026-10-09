package com.click.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.click.R
import com.click.data.alarm.AlarmRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Alarm trigger. Posts the high-priority notification (full-screen intent
 * fires [FiringActivity]) and starts audio/vibration. Fast path only —
 * heavy work goes to the service and IO scope.
 */
@AndroidEntryPoint
class AlarmReceiver : BroadcastReceiver() {

    @Inject lateinit var repo: AlarmRepository
    @Inject lateinit var scheduler: AlarmScheduler

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AlarmScheduler.ACTION_FIRE) return
        val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
        if (alarmId < 0L) return
        val snoozeCount = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_COUNT, 0)
        val pending = goAsync()
        scope.launch {
            try {
                val alarm = repo.get(alarmId) ?: return@launch
                if (!alarm.enabled) return@launch
                // One-shots retire on first fire (snooze one-shots bypass this:
                // they carry count > 0 and their own fire instant).
                if (snoozeCount == 0 && alarm.daysBitmask == 0) {
                    repo.setEnabled(alarm, false)
                }
                ensureChannel(context)
                context.startForegroundService(
                    Intent(context, AlarmService::class.java).apply {
                        action = AlarmService.ACTION_START
                        putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
                    },
                )
                val fire = Intent(context, FiringActivity::class.java).apply {
                    putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
                    putExtra(AlarmScheduler.EXTRA_SNOOZE_COUNT, snoozeCount)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_NO_USER_ACTION
                }
                val fullScreen = PendingIntent.getActivity(
                    context, alarmId.toInt(),
                    fire,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_stat_alarm)
                    .setContentTitle(
                        alarm.label.ifBlank { context.getString(R.string.app_name) },
                    )
                    .setContentText(fireTimeText(alarm.hour, alarm.minute))
                    .setPriority(NotificationCompat.PRIORITY_MAX)
                    .setCategory(NotificationCompat.CATEGORY_ALARM)
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                    .setOngoing(true)
                    .setAutoCancel(false)
                    .setContentIntent(fullScreen)
                    .setFullScreenIntent(fullScreen, true)
                    .build()
                val nm = context.getSystemService(NotificationManager::class.java)
                nm.notify(alarmId.toInt(), notification)
            } finally {
                pending.finish()
            }
        }
    }

    private fun fireTimeText(hour: Int, minute: Int): String =
        String.format(java.util.Locale.getDefault(), "%02d:%02d", hour, minute)

    companion object {
        const val CHANNEL_ID = "click_firing"

        fun ensureChannel(context: Context) {
            val nm = context.getSystemService(NotificationManager::class.java)
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ID,
                        "Alarms",
                        NotificationManager.IMPORTANCE_HIGH,
                    ).apply { description = "Firing alarms" },
                )
            }
        }
    }
}
