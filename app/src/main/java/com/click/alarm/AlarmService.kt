package com.click.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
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
 * Alarm audio + vibration. Foreground (mediaPlayback) so Doze never mutes a
 * ring. Every start path has a matching stop: snooze/dismiss stop it, and a
 * 10-minute safety cap stops strays (configurable in Phase 8).
 */
@AndroidEntryPoint
class AlarmService : Service() {

    @Inject lateinit var repo: AlarmRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var player: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private val handler = Handler(Looper.getMainLooper())
    private var rampTask: Runnable? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
                if (alarmId < 0L) {
                    stopSelf()
                    return START_NOT_STICKY
                }
                startForeground(NOTIFICATION_ID, serviceNotification())
                scope.launch { startRinging(alarmId) }
            }
            ACTION_STOP -> stopRinging()
        }
        return START_NOT_STICKY
    }

    private suspend fun startRinging(alarmId: Long) {
        val alarm = try {
            repo.get(alarmId)
        } catch (_: Exception) {
            null
        } ?: run {
            stopSelf()
            return
        }
        val uri: Uri = when {
            alarm.ringtoneUri.isNullOrBlank() ->
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ClickToneEngine.isBundledUri(alarm.ringtoneUri) -> {
                val toneId = alarm.ringtoneUri.removePrefix(ClickToneEngine.URI_PREFIX)
                val file = ClickToneEngine.ensureToneFile(this@AlarmService, toneId)
                Uri.fromFile(file)
            }
            else -> Uri.parse(alarm.ringtoneUri)
        }
        val rampSec = alarm.volumeRampSec.coerceIn(0, 1800)
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                setDataSource(this@AlarmService, uri)
                isLooping = true
                prepare()
            }
            player = mp
            if (rampSec <= 0) {
                mp.setVolume(1f, 1f)
            } else {
                // Gentle acoustic start: begins at 0.005 volume (barely audible)
                mp.setVolume(0.005f, 0.005f)
                val intervalMs = if (rampSec > 120) 1000L else 200L
                val steps = ((rampSec * 1000L) / intervalMs).coerceAtLeast(1L).toInt()
                var step = 0
                val task = object : Runnable {
                    override fun run() {
                        step++
                        // Perceptual quadratic curve matches human hearing for gentle sunrise waking
                        val progress = (step.toFloat() / steps).coerceIn(0f, 1f)
                        val v = (0.005f + 0.995f * (progress * progress)).coerceIn(0.005f, 1f)
                        runCatching { mp.setVolume(v, v) }
                        if (step < steps && mp.isPlaying) {
                            handler.postDelayed(this, intervalMs)
                        }
                    }
                }
                rampTask = task
                handler.postDelayed(task, intervalMs)
            }
            mp.start()
        } catch (_: Exception) {
            stopSelf()
            return
        }
        if (alarm.vibrate) startVibration(alarm.vibration)
        // Safety cap: accommodate long sunrise ramps + 5 min unattended window
        val safetyCapMs = maxOf(SAFETY_CAP_MS, (rampSec * 1000L) + 5 * 60 * 1000L)
        handler.postDelayed({ stopRinging() }, safetyCapMs)
    }

    private fun startVibration(preset: String) {
        val pattern = when (preset) {
            "off" -> return
            "short" -> longArrayOf(0, 200)
            "long" -> longArrayOf(0, 1000, 500, 1000)
            else -> longArrayOf(0, 400, 200, 400) // standard
        }
        val vib = getSystemService(VibratorManager::class.java)?.defaultVibrator
        vibrator = vib
        runCatching {
            vib?.vibrate(VibrationEffect.createWaveform(pattern, -1))
        }
    }

    private fun stopRinging() {
        rampTask?.let { handler.removeCallbacks(it) }
        rampTask = null
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        runCatching { vibrator?.cancel() }
        vibrator = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun serviceNotification(): Notification {
        val nm = getSystemService(NotificationManager::class.java)
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Alarm audio", NotificationManager.IMPORTANCE_LOW),
            )
        }
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setContentTitle(getString(R.string.app_name))
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    override fun onDestroy() {
        stopRinging()
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.click.alarm.START"
        const val ACTION_STOP = "com.click.alarm.STOP"
        const val CHANNEL_ID = "click_audio"
        const val NOTIFICATION_ID = 1001
        const val SAFETY_CAP_MS = 10 * 60_000L
    }
}
