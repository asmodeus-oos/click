package com.click.alarm

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Procedural Horological In-App Tones for Click.
 *
 * Synthesizes pure, harmonic 44.1kHz 16-bit PCM WAV audio files on-demand
 * into the app's internal storage, requiring zero large external audio assets.
 * Compatible with Android MediaPlayer and AudioAttributes.USAGE_ALARM.
 */
object ClickToneEngine {

    const val SCHEME = "click"
    const val HOST_TONE = "tone"
    const val URI_PREFIX = "click://tone/"

    data class ToneInfo(
        val id: String,
        val name: String,
        val description: String,
    ) {
        val uri: String get() = "$URI_PREFIX$id"
    }

    val BUNDLED_TONES = listOf(
        ToneInfo(
            id = "loud",
            name = "Loud Alarm",
            description = "High-energy punchy wake-up alarm sound (loud.mp3)",
        ),
        ToneInfo(
            id = "zen_bell",
            name = "Zen Bell",
            description = "432 Hz calming acoustic gong with harmonic decay",
        ),
        ToneInfo(
            id = "dawn_horizon",
            name = "Dawn Horizon",
            description = "Warm rising harmonic major chord sequence",
        ),
        ToneInfo(
            id = "minimal_pulse",
            name = "Minimal Pulse",
            description = "Subtle tactile electronic pulses",
        ),
        ToneInfo(
            id = "mechanical_chime",
            name = "Mechanical Chime",
            description = "Precision horological escapement resonance",
        ),
        ToneInfo(
            id = "gentle_chimes",
            name = "Gentle Waking Chimes",
            description = "Pentatonic acoustic wind chime harmonics with gentle harmonic decay",
        ),
        ToneInfo(
            id = "sunrise_radiance",
            name = "Sunrise Radiance",
            description = "Ascending golden morning chime chords with ethereal acoustic shimmer",
        ),
        ToneInfo(
            id = "ocean_waves",
            name = "Alpha Ocean Surf",
            description = "Gentle surging waves with pink noise for alpha wave meditation and sleep",
        ),
        ToneInfo(
            id = "deep_space",
            name = "Deep Space Drone",
            description = "Ethereal 108 Hz delta wave harmonic resonance for deep restorative sanctuary",
        ),
        ToneInfo(
            id = "forest_rain",
            name = "Shinrin-yoku Rain",
            description = "Soft organic pine needle raindrops with gentle natural ambient white noise",
        ),
        ToneInfo(
            id = "mechanical_escapement",
            name = "Swiss Escapement",
            description = "Calming 60 BPM precision horological mechanical lever escapement heartbeat",
        ),
    )

    fun isBundledUri(uriString: String?): Boolean =
        uriString != null && uriString.startsWith(URI_PREFIX)

    fun getToneById(id: String): ToneInfo? =
        BUNDLED_TONES.find { it.id == id }

    fun getToneByUri(uriString: String?): ToneInfo? {
        if (uriString == null || !uriString.startsWith(URI_PREFIX)) return null
        val id = uriString.removePrefix(URI_PREFIX)
        return getToneById(id)
    }

    /**
     * Ensures the synthesized WAV or bundled MP3 file exists in internal files.
     * Returns the absolute file path for MediaPlayer.
     */
    fun ensureToneFile(context: Context, toneId: String): File {
        val dir = File(context.filesDir, "bundled_tones")
        if (!dir.exists()) dir.mkdirs()

        if (toneId == "loud") {
            val file = File(dir, "loud.mp3")
            if (file.exists() && file.length() > 1000L) {
                return file
            }
            try {
                context.resources.openRawResource(com.click.R.raw.loud).use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("ClickToneEngine", "Failed to extract loud.mp3", e)
            }
            return file
        }

        val file = File(dir, "$toneId.wav")
        if (file.exists() && file.length() > 44L) {
            return file
        }

        val sampleRate = 44100
        val pcmData = generatePcm(toneId, sampleRate)
        writeWavFile(file, pcmData, sampleRate)
        return file
    }

    /** Resolves a playable Uri for MediaPlayer. */
    fun getPlayableUri(context: Context, uriString: String?): Uri? {
        if (uriString == null) return null
        if (isBundledUri(uriString)) {
            val toneId = uriString.removePrefix(URI_PREFIX)
            val file = ensureToneFile(context, toneId)
            return Uri.fromFile(file)
        }
        return Uri.parse(uriString)
    }

    private fun generatePcm(toneId: String, sampleRate: Int): ShortArray {
        return when (toneId) {
            "zen_bell" -> generateZenBell(sampleRate)
            "dawn_horizon" -> generateDawnHorizon(sampleRate)
            "minimal_pulse" -> generateMinimalPulse(sampleRate)
            "mechanical_chime" -> generateMechanicalChime(sampleRate)
            "gentle_chimes" -> generateGentleChimes(sampleRate)
            "sunrise_radiance" -> generateSunriseRadiance(sampleRate)
            "ocean_waves" -> generateOceanWaves(sampleRate)
            "deep_space" -> generateDeepSpace(sampleRate)
            "forest_rain" -> generateForestRain(sampleRate)
            "mechanical_escapement" -> generateMechanicalEscapement(sampleRate)
            else -> generateGentleChimes(sampleRate)
        }
    }

    private fun generateZenBell(sampleRate: Int): ShortArray {
        val durationSec = 2.8f
        val totalSamples = (durationSec * sampleRate).toInt()
        val buffer = ShortArray(totalSamples)
        val f1 = 432.0 // Primary A4
        val f2 = 864.0 // Octave harmonic
        val f3 = 1296.0 // Third harmonic

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val decay = exp(-1.8 * t)
            val wave = 0.70 * sin(2 * PI * f1 * t) +
                0.20 * sin(2 * PI * f2 * t) +
                0.10 * sin(2 * PI * f3 * t)
            val sample = (wave * decay * 28000.0).toInt().coerceIn(-32767, 32767)
            buffer[i] = sample.toShort()
        }
        return buffer
    }

    private fun generateDawnHorizon(sampleRate: Int): ShortArray {
        val durationSec = 3.0f
        val totalSamples = (durationSec * sampleRate).toInt()
        val buffer = ShortArray(totalSamples)
        val notes = doubleArrayOf(261.63, 329.63, 392.00, 523.25) // C4, E4, G4, C5

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            var wave = 0.0
            for ((idx, freq) in notes.withIndex()) {
                val start = idx * 0.40
                if (t >= start) {
                    val noteT = t - start
                    val env = (1.0 - exp(-8.0 * noteT)) * exp(-1.2 * noteT)
                    wave += 0.25 * sin(2 * PI * freq * noteT) * env
                }
            }
            val sample = (wave * 26000.0).toInt().coerceIn(-32767, 32767)
            buffer[i] = sample.toShort()
        }
        return buffer
    }

    private fun generateMinimalPulse(sampleRate: Int): ShortArray {
        val durationSec = 2.0f
        val totalSamples = (durationSec * sampleRate).toInt()
        val buffer = ShortArray(totalSamples)
        val freq = 587.33 // D5

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            // 4 pulses per 2 seconds (0.0s, 0.5s, 1.0s, 1.5s)
            val period = 0.50
            val offset = t % period
            var wave = 0.0
            if (offset < 0.12) {
                val env = sin(PI * (offset / 0.12))
                wave = sin(2 * PI * freq * offset) * env
            }
            val sample = (wave * 24000.0).toInt().coerceIn(-32767, 32767)
            buffer[i] = sample.toShort()
        }
        return buffer
    }

    private fun generateMechanicalChime(sampleRate: Int): ShortArray {
        val durationSec = 2.5f
        val totalSamples = (durationSec * sampleRate).toInt()
        val buffer = ShortArray(totalSamples)
        val chimeFreq = 1318.51 // E6

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            var wave = 0.0
            // Fast ticking clicks in first 0.6s
            if (t < 0.6) {
                val tickSlot = (t % 0.15)
                if (tickSlot < 0.015) {
                    wave += 0.3 * sin(2 * PI * 2400.0 * tickSlot) * (1.0 - tickSlot / 0.015)
                }
            }
            // Sustained resonant chime starting at 0.5s
            if (t >= 0.5) {
                val chimeT = t - 0.5
                val decay = exp(-1.5 * chimeT)
                wave += 0.7 * sin(2 * PI * chimeFreq * chimeT) * decay
            }
            val sample = (wave * 27000.0).toInt().coerceIn(-32767, 32767)
            buffer[i] = sample.toShort()
        }
        return buffer
    }

    private fun generateGentleChimes(sampleRate: Int): ShortArray {
        val durationSec = 3.5f
        val totalSamples = (durationSec * sampleRate).toInt()
        val buffer = ShortArray(totalSamples)
        val notes = doubleArrayOf(622.25, 783.99, 932.33, 1046.50, 1244.51) // Eb5, G5, Bb5, C6, Eb6
        val strikeTimes = doubleArrayOf(0.0, 0.45, 0.95, 1.40, 1.90)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            var wave = 0.0
            for (idx in notes.indices) {
                val start = strikeTimes[idx]
                if (t >= start) {
                    val dt = t - start
                    val attack = (1.0 - exp(-18.0 * dt))
                    val decay = exp(-1.4 * dt)
                    val freq = notes[idx]
                    // Pure bell overtone synthesis: fundamental + non-integer bell overtone
                    val tone = 0.75 * sin(2 * PI * freq * dt) + 0.25 * sin(2 * PI * (freq * 2.76) * dt)
                    wave += 0.22 * tone * attack * decay
                }
            }
            val sample = (wave * 26000.0).toInt().coerceIn(-32767, 32767)
            buffer[i] = sample.toShort()
        }
        return buffer
    }

    private fun generateSunriseRadiance(sampleRate: Int): ShortArray {
        val durationSec = 3.6f
        val totalSamples = (durationSec * sampleRate).toInt()
        val buffer = ShortArray(totalSamples)
        val chord = doubleArrayOf(261.63, 329.63, 392.00, 493.88, 587.33) // C4, E4, G4, B4, D5 (Cmaj9)
        val strikeTimes = doubleArrayOf(0.0, 0.50, 1.05, 1.60, 2.15)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            var wave = 0.0
            for (idx in chord.indices) {
                val start = strikeTimes[idx]
                if (t >= start) {
                    val dt = t - start
                    val attack = (1.0 - exp(-12.0 * dt))
                    val decay = exp(-1.2 * dt)
                    val freq = chord[idx]
                    val tone = 0.80 * sin(2 * PI * freq * dt) + 0.20 * sin(2 * PI * (freq * 2.0) * dt)
                    wave += 0.20 * tone * attack * decay
                }
            }
            val sample = (wave * 26000.0).toInt().coerceIn(-32767, 32767)
            buffer[i] = sample.toShort()
        }
        return buffer
    }

    private fun generateOceanWaves(sampleRate: Int): ShortArray {
        val durationSec = 4.0f
        val totalSamples = (durationSec * sampleRate).toInt()
        val buffer = ShortArray(totalSamples)
        var noiseSeed = 123456789L

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            noiseSeed = (noiseSeed * 1103515245L + 12345L) and 0x7fffffffL
            val white = (noiseSeed.toDouble() / 0x7fffffffL) * 2.0 - 1.0

            val swell = 0.5 * (1.0 + sin(2 * PI * 0.25 * t - PI / 2))
            val rumble = 0.45 * sin(2 * PI * 85.0 * t) + 0.25 * sin(2 * PI * 130.0 * t)

            val wave = (0.45 * white + 0.55 * rumble) * swell
            val sample = (wave * 22000.0).toInt().coerceIn(-32767, 32767)
            buffer[i] = sample.toShort()
        }
        return buffer
    }

    private fun generateDeepSpace(sampleRate: Int): ShortArray {
        val durationSec = 4.0f
        val totalSamples = (durationSec * sampleRate).toInt()
        val buffer = ShortArray(totalSamples)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val wave = 0.50 * sin(2 * PI * 108.0 * t) +
                0.30 * sin(2 * PI * 216.5 * t) +
                0.15 * sin(2 * PI * 324.0 * t) +
                0.05 * sin(2 * PI * 432.0 * t)
            val env = sin(PI * (t / durationSec)).coerceIn(0.0, 1.0)
            val sample = (wave * env * 25000.0).toInt().coerceIn(-32767, 32767)
            buffer[i] = sample.toShort()
        }
        return buffer
    }

    private fun generateForestRain(sampleRate: Int): ShortArray {
        val durationSec = 3.5f
        val totalSamples = (durationSec * sampleRate).toInt()
        val buffer = ShortArray(totalSamples)
        var seed = 987654321L

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            seed = (seed * 1103515245L + 12345L) and 0x7fffffffL
            val white = (seed.toDouble() / 0x7fffffffL) * 2.0 - 1.0

            val dropletSlot = (t % 0.12)
            val droplet = if (dropletSlot < 0.02) {
                sin(2 * PI * 2800.0 * dropletSlot) * exp(-150.0 * dropletSlot)
            } else 0.0

            val wave = 0.25 * white + 0.40 * droplet
            val sample = (wave * 20000.0).toInt().coerceIn(-32767, 32767)
            buffer[i] = sample.toShort()
        }
        return buffer
    }

    private fun generateMechanicalEscapement(sampleRate: Int): ShortArray {
        val durationSec = 3.0f
        val totalSamples = (durationSec * sampleRate).toInt()
        val buffer = ShortArray(totalSamples)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val slot = (t % 1.0)
            val tick = if (slot < 0.04) {
                val freq = if ((t.toInt() % 2) == 0) 3200.0 else 2650.0
                sin(2 * PI * freq * slot) * exp(-120.0 * slot)
            } else 0.0

            val sample = (tick * 26000.0).toInt().coerceIn(-32767, 32767)
            buffer[i] = sample.toShort()
        }
        return buffer
    }

    private fun writeWavFile(file: File, pcmData: ShortArray, sampleRate: Int) {
        val channels = 1
        val bitsPerSample = 16
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val subChunk2Size = pcmData.size * 2
        val chunkSize = 36 + subChunk2Size

        val header = ByteBuffer.allocate(44).apply {
            order(ByteOrder.LITTLE_ENDIAN)
            put("RIFF".toByteArray())
            putInt(chunkSize)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16) // Subchunk1Size for PCM
            putShort(1.toShort()) // AudioFormat 1 = PCM
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort((channels * bitsPerSample / 8).toShort()) // BlockAlign
            putShort(bitsPerSample.toShort())
            put("data".toByteArray())
            putInt(subChunk2Size)
        }.array()

        val pcmBytes = ByteBuffer.allocate(subChunk2Size).apply {
            order(ByteOrder.LITTLE_ENDIAN)
            for (sample in pcmData) {
                putShort(sample)
            }
        }.array()

        FileOutputStream(file).use { out ->
            out.write(header)
            out.write(pcmBytes)
            out.flush()
        }
    }
}
