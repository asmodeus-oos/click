package com.click.timer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.click.data.timer.TimerRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Notification actions: pause / resume / +1:00 / stop. Idempotent by state. */
@AndroidEntryPoint
class TimerActionReceiver : BroadcastReceiver() {

    @Inject lateinit var repo: TimerRepository
    @Inject lateinit var scheduler: TimerScheduler
    @Inject lateinit var notifier: TimerNotifier

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TimerScheduler.ACTION_TIMER_ACTION) return
        val id = intent.getLongExtra(TimerScheduler.EXTRA_TIMER_ID, -1L)
        val op = intent.getStringExtra(TimerScheduler.EXTRA_OP) ?: return
        if (id < 0L) return
        val pending = goAsync()
        scope.launch {
            try {
                val timer = repo.get(id) ?: return@launch
                when (op) {
                    TimerScheduler.OP_PAUSE -> {
                        repo.pause(timer)
                        scheduler.disarm(id)
                    }
                    TimerScheduler.OP_RESUME -> {
                        repo.start(timer)
                        repo.get(id)?.let { scheduler.arm(it) }
                    }
                    TimerScheduler.OP_ADD_MINUTE -> {
                        repo.addMinute(timer)
                        repo.get(id)?.let { scheduler.arm(it) }
                    }
                    TimerScheduler.OP_STOP -> {
                        scheduler.disarm(id)
                        repo.reset(timer)
                    }
                }
                val running = repo.running().minByOrNull { it.endElapsedRealtime }
                if (running == null) notifier.hideOngoing() else notifier.showOngoing(running, scheduler)
            } finally {
                pending.finish()
            }
        }
    }
}
