package com.click.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.click.timer.TimerNotifier
import com.click.timer.TimerScheduler
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Boot / time / timezone: rebuild every schedule. AlarmManager state dies
 * with reboot; Room + wall clock don't, so both engines repair here.
 */
@AndroidEntryPoint
class RescheduleReceiver : BroadcastReceiver() {

    @Inject lateinit var scheduler: AlarmScheduler
    @Inject lateinit var timerScheduler: TimerScheduler
    @Inject lateinit var timerNotifier: TimerNotifier

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            // NOTE: ACTION_TIME_SET was removed in API 37; ACTION_TIME_CHANGED
            // is the surviving time-change broadcast.
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            -> {
                val pending = goAsync()
                scope.launch {
                    try {
                        scheduler.scheduleAll()
                        timerScheduler.fixAfterBoot(timerNotifier)
                    } finally {
                        pending.finish()
                    }
                }
            }
        }
    }
}
