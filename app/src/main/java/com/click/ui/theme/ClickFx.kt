package com.click.ui.theme

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

/**
 * Same-frame multimodal commit (§13 Harmony): visuals flip in the component,
 * haptic + sound fire here on the identical frame. Only LongPress +
 * TextHandleMove exist on HapticFeedbackType — the tick sound carries
 * confirmation weight, so COMMIT rides the light tick.
 */
object ClickFx {
    /** Master haptic kill-switch (settings). Checked on the commit frame. */
    @Volatile var hapticsEnabled = true

    private fun hapticType(kind: Click.Feedback): HapticFeedbackType = when (kind) {
        Click.Feedback.TICK,
        Click.Feedback.SNAP,
        Click.Feedback.COMMIT,
        -> HapticFeedbackType.TextHandleMove
        Click.Feedback.SUCCESS,
        Click.Feedback.ERROR,
        -> HapticFeedbackType.LongPress
    }

    fun perform(haptics: HapticFeedback, kind: Click.Feedback) {
        if (hapticsEnabled) {
            haptics.performHapticFeedback(hapticType(kind))
        }
        ClickSound.play(kind)
    }
}

/**
 * UI sonification without assets (offline-first, §16 Responsibility):
 * framework ToneGenerator, no downloads. Utility-only roles (§13).
 */
object ClickSound {
    @Volatile private var generator: ToneGenerator? = null
    var enabled = true

    fun play(kind: Click.Feedback) {
        if (!enabled) return
        // Detents stay silent; motion + haptic carry them.
        if (kind == Click.Feedback.SNAP || kind == Click.Feedback.TICK) return
        try {
            val g = generator
                ?: ToneGenerator(AudioManager.STREAM_SYSTEM, 40).also { generator = it }
            val (tone, durationMs) = when (kind) {
                Click.Feedback.COMMIT -> ToneGenerator.TONE_PROP_ACK to 40
                Click.Feedback.SUCCESS -> ToneGenerator.TONE_PROP_BEEP to 60
                Click.Feedback.ERROR -> ToneGenerator.TONE_PROP_NACK to 80
                else -> return
            }
            g.startTone(tone, durationMs)
        } catch (_: Exception) {
            // Sonification must never crash or block input.
        }
    }

    fun release() {
        runCatching { generator?.release() }
        generator = null
    }
}
