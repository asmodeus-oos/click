package com.click.alarm

import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Ringtone handling for Click:
 * - System RingtoneManager alarms
 * - Storage Access Framework (SAF) custom audio files with persistable URI permissions
 * - Bundled procedural in-app tones (ClickToneEngine)
 * - Safe preview playback with volume ramp simulation and AudioAttributes.USAGE_ALARM
 */
object RingtoneHelper {

    /** Resolves human-readable label for any ringtone URI string. */
    fun getDisplayName(context: Context, uriString: String?): String {
        if (uriString.isNullOrBlank()) {
            val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            return try {
                RingtoneManager.getRingtone(context, defaultUri)?.getTitle(context)
                    ?: "Default (System Alarm)"
            } catch (_: Exception) {
                "Default (System Alarm)"
            }
        }

        // 1. In-app bundled tones
        if (ClickToneEngine.isBundledUri(uriString)) {
            val tone = ClickToneEngine.getToneByUri(uriString)
            return tone?.let { "${it.name} (In-App)" } ?: "In-App Tone"
        }

        val uri = Uri.parse(uriString)

        // 2. Storage Access Framework (SAF) document URI
        if (uri.scheme == "content" && uri.authority?.contains("documents") == true) {
            val name = queryOpenableDisplayName(context, uri)
            if (name != null) return "$name (Custom Audio)"
        }

        // 3. System ringtone query
        return try {
            val ringtone = RingtoneManager.getRingtone(context, uri)
            val title = ringtone?.getTitle(context)
            if (!title.isNullOrBlank()) title else "Custom Ringtone"
        } catch (_: Exception) {
            "Custom Ringtone"
        }
    }

    /** Queries OpenableColumns.DISPLAY_NAME for SAF picked documents. */
    private fun queryOpenableDisplayName(context: Context, uri: Uri): String? {
        return try {
            val cursor: Cursor? = context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null,
            )
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) it.getString(nameIndex) else null
                } else null
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Persists URI read permissions for Storage Access Framework picked URIs
     * so they survive phone reboots and process death.
     */
    fun takePersistableUriPermission(context: Context, uri: Uri) {
        try {
            val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, takeFlags)
        } catch (_: SecurityException) {
            // Some providers do not support persistable permissions
        } catch (_: Exception) {
            // Ignore failure on non-document URIs
        }
    }
}

/**
 * Singleton preview player for testing ringtones and volume ramp inside alarm settings.
 */
class RingtonePreviewPlayer {

    private var mediaPlayer: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var rampRunnable: Runnable? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    fun play(context: Context, uriString: String?, rampSec: Int = 0) {
        stop()

        val uri: Uri = when {
            uriString.isNullOrBlank() ->
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ClickToneEngine.isBundledUri(uriString) -> {
                val toneId = uriString.removePrefix(ClickToneEngine.URI_PREFIX)
                val file = ClickToneEngine.ensureToneFile(context, toneId)
                Uri.fromFile(file)
            }
            else -> Uri.parse(uriString)
        }

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                setDataSource(context, uri)
                isLooping = true
                prepare()
            }
            mediaPlayer = player

            if (rampSec <= 0) {
                player.setVolume(1f, 1f)
            } else {
                player.setVolume(0.05f, 0.05f)
                val steps = (rampSec * 4).coerceAtLeast(1)
                var currentStep = 0
                val task = object : Runnable {
                    override fun run() {
                        currentStep++
                        val fraction = (currentStep.toFloat() / steps).coerceIn(0.05f, 1f)
                        runCatching { player.setVolume(fraction, fraction) }
                        if (currentStep < steps && player.isPlaying) {
                            handler.postDelayed(this, 250L)
                        }
                    }
                }
                rampRunnable = task
                handler.postDelayed(task, 250L)
            }

            player.start()
            _isPlaying.value = true
        } catch (_: Exception) {
            stop()
        }
    }

    fun stop() {
        rampRunnable?.let { handler.removeCallbacks(it) }
        rampRunnable = null
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
            _isPlaying.value = false
        }
    }
}
