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

/** Exact expiry callback: flip state, alert, refresh the ongoing tray. */
@AndroidEntryPoint
class TimerReceiver : BroadcastReceiver() {

    @Inject lateinit var repo: TimerRepository
    @Inject lateinit var notifier: TimerNotifier
    @Inject lateinit var scheduler: TimerScheduler

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TimerScheduler.ACTION_TIMER_FIRE) return
        val id = intent.getLongExtra(TimerScheduler.EXTRA_TIMER_ID, -1L)
        if (id < 0L) return
        val pending = goAsync()
        scope.launch {
            try {
                val timer = repo.get(id) ?: return@launch
                repo.markExpired(timer)
                notifier.showExpired(timer)
                refreshOngoing()
            } finally {
                pending.finish()
            }
        }
    }

    private suspend fun refreshOngoing() {
        val running = repo.running().minByOrNull { it.endElapsedRealtime }
        if (running == null) {
            notifier.hideOngoing()
        } else {
            // Re-arm guard: exact callbacks don't survive reboot; state does.
            scheduler.arm(running)
            notifier.showOngoing(running, scheduler)
        }
    }
}
