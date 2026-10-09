package com.click.ui.bedtime

import android.app.Activity
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.click.alarm.ClickToneEngine
import com.click.icon.ClickIcon
import com.click.icon.SolarIcons
import com.click.ui.components.ButtonInButton
import com.click.ui.components.DotMatrixDigit
import com.click.ui.formatHourMinute
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickFx
import com.click.ui.theme.ClickText
import java.util.Calendar

/**
 * Pure OLED Minimalist Nightstand Clock & Zen Focus Sanctuary Surface.
 *
 * Integrated Circadian & Zen Architecture:
 * - Dual Mode: Standalone Nightstand Clock or Zen Focus Sanctuary countdown.
 * - Zero ambient light pollution: Pure OLED #000000 black canvas.
 * - Hardware flag: Keeps screen awake while docked bedside or during focus sessions.
 * - Procedural ambient soundscapes (Alpha Waves, Delta Drone, Forest Rain, 60 BPM Horology).
 * - Resonant 4s / 4s autonomic breathing halo for heart-rate variability & parasympathetic tone.
 * - Schelling Commitment Lock: Prevents impulsive aborts via a 3-second progressive tactile hold.
 * - System Do Not Disturb (DND) integration during both nightstand and zen sessions.
 * - Single-tap reveals minimal controls; auto-dims after 5 seconds of inactivity.
 */
@Composable
fun NightstandClockScreen(
    wakeHour: Int = 7,
    wakeMinute: Int = 0,
    use24h: Boolean = true,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    dndEnabled: Boolean = false,
    dndFilterMode: Int = com.click.bedtime.BedtimeDndManager.FILTER_PRIORITY,
    zenDurationMinutes: Int = 0,
    strictLock: Boolean = false,
    soundscapeTrack: String = "",
    breatheEnabled: Boolean = true,
    onZenComplete: (Int) -> Unit = {},
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val isZenMode = zenDurationMinutes > 0

    // Sub-10% illumination default (8% for zero night-time glare)
    var brightnessLevel by remember { mutableFloatStateOf(0.08f) }

    // Keep screen on & apply physical hardware screen dimming
    DisposableEffect(brightnessLevel) {
        val window = (context as? Activity)?.window
        val oldBrightness = window?.attributes?.screenBrightness ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        window?.let { w ->
            w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            val lp = w.attributes
            lp.screenBrightness = (brightnessLevel * 0.6f).coerceIn(0.01f, 1.0f)
            w.attributes = lp
        }
        onDispose {
            window?.let { w ->
                w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                val lp = w.attributes
                lp.screenBrightness = oldBrightness
                w.attributes = lp
            }
        }
    }

    // System Do Not Disturb (DND) Integration during Nightstand & Zen Mode
    DisposableEffect(dndEnabled, dndFilterMode) {
        if (dndEnabled) {
            com.click.bedtime.BedtimeDndManager.applyInterruptionFilter(context, dndFilterMode)
        }
        onDispose {
            if (dndEnabled) {
                com.click.bedtime.BedtimeDndManager.restoreInterruptionFilter(context)
            }
        }
    }

    // Looping procedural soundscape player during active Zen sessions
    DisposableEffect(soundscapeTrack, isZenMode) {
        var player: MediaPlayer? = null
        if (isZenMode && soundscapeTrack.isNotBlank()) {
            try {
                val file = ClickToneEngine.ensureToneFile(context, soundscapeTrack)
                player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    setDataSource(context, Uri.fromFile(file))
                    isLooping = true
                    prepare()
                    start()
                }
            } catch (_: Exception) {}
        }
        onDispose {
            try {
                if (player?.isPlaying == true) {
                    player?.stop()
                }
                player?.release()
            } catch (_: Exception) {}
        }
    }

    // State & Chronometry
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var userControlsVisible by remember { mutableStateOf(false) }
    var showAbortModal by remember { mutableStateOf(false) }

    val totalZenMillis = remember(zenDurationMinutes) { zenDurationMinutes * 60 * 1000L }
    var remainingMillis by remember(zenDurationMinutes) { mutableLongStateOf(totalZenMillis) }
    var isZenComplete by remember { mutableStateOf(false) }

    // Zen countdown timer ticker
    LaunchedEffect(isZenMode, isZenComplete) {
        if (isZenMode && !isZenComplete) {
            val startUptime = android.os.SystemClock.uptimeMillis()
            val initialRemaining = remainingMillis
            while (remainingMillis > 0 && !isZenComplete) {
                kotlinx.coroutines.delay(200L)
                val elapsed = android.os.SystemClock.uptimeMillis() - startUptime
                val newRem = (initialRemaining - elapsed).coerceAtLeast(0L)
                remainingMillis = newRem
                if (newRem <= 0L) {
                    isZenComplete = true
                    onZenComplete(zenDurationMinutes)
                    ClickFx.perform(haptics, Click.Feedback.COMMIT)
                    break
                }
            }
        }
    }

    // Standard clock ticker (1 Hz)
    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            kotlinx.coroutines.delay(1000L)
        }
    }

    // Auto-hide controls after 5 seconds
    LaunchedEffect(userControlsVisible) {
        if (userControlsVisible) {
            kotlinx.coroutines.delay(5000L)
            userControlsVisible = false
        }
    }

    // Resonant 4s / 4s Autonomic Breathing synchronization
    var breatheText by remember { mutableStateOf("BREATHE IN") }
    LaunchedEffect(isZenMode, breatheEnabled) {
        if (isZenMode && breatheEnabled) {
            while (true) {
                breatheText = "BREATHE IN"
                kotlinx.coroutines.delay(4000L)
                breatheText = "BREATHE OUT"
                kotlinx.coroutines.delay(4000L)
            }
        }
    }

    // Intercept back gesture if strict lock is engaged
    BackHandler(enabled = true) {
        if (isZenMode && strictLock && !isZenComplete) {
            showAbortModal = true
        } else {
            onExit()
        }
    }

    val reusableCal = remember { Calendar.getInstance() }
    val timeSnapshot = remember(currentTimeMillis, use24h) {
        reusableCal.timeInMillis = currentTimeMillis
        val h = reusableCal.get(if (use24h) Calendar.HOUR_OF_DAY else Calendar.HOUR).let {
            if (!use24h && it == 0) 12 else it
        }
        val m = reusableCal.get(Calendar.MINUTE)
        val s = reusableCal.get(Calendar.SECOND)
        val ap = if (use24h) "" else if (reusableCal.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
        NightstandTimeSnapshot(h, m, s, ap)
    }

    // Digits for Center LED Dot-Matrix:
    val firstTens: Int
    val firstOnes: Int
    val secondTens: Int
    val secondOnes: Int
    val colonAlpha: Float

    if (isZenMode && !isZenComplete) {
        val totalSecs = (remainingMillis / 1000L).coerceAtLeast(0L)
        val remM = (totalSecs / 60L).toInt()
        val remS = (totalSecs % 60L).toInt()
        firstTens = (remM / 10).coerceIn(0, 9)
        firstOnes = (remM % 10).coerceIn(0, 9)
        secondTens = (remS / 10).coerceIn(0, 9)
        secondOnes = (remS % 10).coerceIn(0, 9)
        colonAlpha = if ((totalSecs % 2L) == 0L) brightnessLevel else 0.15f
    } else {
        firstTens = timeSnapshot.hour / 10
        firstOnes = timeSnapshot.hour % 10
        secondTens = timeSnapshot.minute / 10
        secondOnes = timeSnapshot.minute % 10
        colonAlpha = if (timeSnapshot.second % 2 == 0) brightnessLevel else 0.15f
    }

    // Organic breathing luminescence transition (4s cycle matching autonomic rhythm)
    val infiniteTransition = rememberInfiniteTransition(label = "NightstandBreath")
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.70f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "BreathScale",
    )
    val breathAlpha by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "BreathAlpha",
    )

    val accent = ClickColors.accent
    val accentGlow = ClickColors.accentGlow
    val activeDotColor = accent.copy(alpha = brightnessLevel)
    val inactiveDotColor = Color(0xFF14181E).copy(alpha = 0.40f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
            ) {
                userControlsVisible = !userControlsVisible
            },
        contentAlignment = Alignment.Center,
    ) {
        // 1. Atmospheric Ambient Breathing Halo (Zero glare, autonomic rhythm)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val baseR = size.width.coerceAtMost(size.height) * 0.75f
            val dynamicR = baseR * (if (isZenMode && breatheEnabled) breathScale else 1.0f)
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to accent.copy(alpha = breathAlpha * brightnessLevel),
                    0.6f to accentGlow.copy(alpha = (breathAlpha * 0.45f) * brightnessLevel),
                    1.0f to Color.Transparent,
                    center = Offset(cx, cy),
                    radius = dynamicR,
                ),
                radius = dynamicR,
                center = Offset(cx, cy),
            )
        }

        // 2. Main Stage Content
        if (isZenMode && isZenComplete) {
            // Post-Session Mindful Completion Card
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(horizontal = 32.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(ClickColors.accent.copy(alpha = 0.20f))
                        .border(1.5.dp, ClickColors.accent, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    ClickIcon(
                        imageVector = SolarIcons.Check,
                        contentDescription = "Session Complete",
                        tint = ClickColors.accent,
                        size = 36.dp,
                    )
                }

                ClickText(
                    text = "SANCTUARY COMPLETE",
                    type = Click.Typography.cardHeader,
                    color = ClickColors.accent,
                )

                ClickText(
                    text = "$zenDurationMinutes minutes mindful focus completed",
                    type = Click.Typography.body.copy(size = 14.sp),
                    color = Color.White.copy(alpha = 0.85f),
                )

                ClickText(
                    text = "Soundscape settled · Autonomic parasympathetic state restored",
                    type = Click.Typography.captionUpper.copy(size = 11.sp),
                    color = Color.White.copy(alpha = 0.50f),
                )

                Spacer(Modifier.height(16.dp))

                ButtonInButton(
                    text = "Return to Bedtime",
                    onClick = onExit,
                    modifier = Modifier.fillMaxWidth(0.8f),
                    innerDiscColor = ClickColors.accent,
                    innerGlyph = {
                        ClickIcon(
                            imageVector = SolarIcons.ChevronRight,
                            contentDescription = null,
                            tint = Color.White,
                            size = 18.dp,
                        )
                    },
                )
            }
        } else {
            // LED Dot-Matrix Display Stage (Countdown or Wall Clock)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    DotMatrixDigit(
                        char = ('0' + firstTens),
                        activeColor = activeDotColor,
                        inactiveColor = inactiveDotColor,
                        dotSize = 7.dp,
                        dotSpacing = 3.dp,
                    )
                    Spacer(Modifier.width(10.dp))
                    DotMatrixDigit(
                        char = ('0' + firstOnes),
                        activeColor = activeDotColor,
                        inactiveColor = inactiveDotColor,
                        dotSize = 7.dp,
                        dotSpacing = 3.dp,
                    )
                    Spacer(Modifier.width(14.dp))

                    // Colon separator
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(ClickColors.accent.copy(alpha = colonAlpha))
                        )
                        Box(
                            Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(ClickColors.accent.copy(alpha = colonAlpha))
                        )
                    }

                    Spacer(Modifier.width(14.dp))
                    DotMatrixDigit(
                        char = ('0' + secondTens),
                        activeColor = activeDotColor,
                        inactiveColor = inactiveDotColor,
                        dotSize = 7.dp,
                        dotSpacing = 3.dp,
                    )
                    Spacer(Modifier.width(10.dp))
                    DotMatrixDigit(
                        char = ('0' + secondOnes),
                        activeColor = activeDotColor,
                        inactiveColor = inactiveDotColor,
                        dotSize = 7.dp,
                        dotSpacing = 3.dp,
                    )
                }

                if (!isZenMode && timeSnapshot.amPm.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    ClickText(
                        text = timeSnapshot.amPm,
                        type = Click.Typography.captionUpper,
                        color = ClickColors.accent.copy(alpha = brightnessLevel * 0.75f),
                    )
                }

                // Autonomic Breathing Cue Pill
                if (isZenMode && breatheEnabled) {
                    Spacer(Modifier.height(18.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF14181E).copy(alpha = 0.50f))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(ClickColors.accent.copy(alpha = breathAlpha * 2.5f)),
                        )
                        Spacer(Modifier.width(8.dp))
                        ClickText(
                            text = breatheText,
                            type = Click.Typography.captionUpper.copy(size = 11.sp),
                            color = ClickColors.accent.copy(alpha = (brightnessLevel * 2.0f).coerceAtMost(0.95f)),
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Bottom Status Pill: Nightstand Alarm or Zen Session Status
                if (isZenMode) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF14181E).copy(alpha = 0.60f))
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        val trackName = ClickToneEngine.BUNDLED_TONES.find { it.id == soundscapeTrack }?.name
                            ?: if (soundscapeTrack.isNotBlank()) soundscapeTrack.replace('_', ' ').uppercase() else null

                        val label = if (trackName != null) "FOCUS SANCTUARY · $trackName" else "FOCUS SANCTUARY"
                        ClickText(
                            text = label,
                            type = Click.Typography.captionUpper.copy(size = 11.sp),
                            color = Color.White.copy(alpha = brightnessLevel * 0.90f),
                        )
                    }

                    if (strictLock) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF1E242E).copy(alpha = 0.40f))
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                        ) {
                            ClickIcon(
                                imageVector = SolarIcons.Shield,
                                contentDescription = null,
                                tint = ClickColors.accent.copy(alpha = brightnessLevel * 0.80f),
                                size = 12.dp,
                            )
                            Spacer(Modifier.width(6.dp))
                            ClickText(
                                text = "SCHELLING COMMITMENT LOCK",
                                type = Click.Typography.captionUpper.copy(size = 10.sp),
                                color = ClickColors.accent.copy(alpha = brightnessLevel * 0.80f),
                            )
                        }
                    }
                } else {
                    // Standard Nightstand: Upcoming Wake-Up Alarm Pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF14181E).copy(alpha = 0.60f))
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        ClickIcon(
                            imageVector = SolarIcons.Sun,
                            contentDescription = null,
                            tint = ClickColors.accent.copy(alpha = brightnessLevel),
                            size = 16.dp,
                        )
                        Spacer(Modifier.width(8.dp))
                        val wakeStr = formatHourMinute(wakeHour, wakeMinute, use24h)
                        ClickText(
                            text = "Alarm set for $wakeStr",
                            type = Click.Typography.captionUpper.copy(size = 12.sp),
                            color = Color.White.copy(alpha = brightnessLevel * 0.85f),
                        )
                    }

                    if (dndEnabled) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF14181E).copy(alpha = 0.50f))
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            val filterLabel = if (dndFilterMode == com.click.bedtime.BedtimeDndManager.FILTER_ALARMS) "DND: ALARMS ONLY" else "DND: PRIORITY"
                            ClickText(
                                text = filterLabel,
                                type = Click.Typography.captionUpper.copy(size = 11.sp),
                                color = ClickColors.accent.copy(alpha = (brightnessLevel * 1.8f).coerceAtMost(0.9f)),
                            )
                        }
                    }
                }
            }
        }

        // 3. User Controls Overlay (visible on tap)
        if (userControlsVisible && !isZenComplete && !showAbortModal) {
            // Top Exit Button
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E242E))
                        .clickable {
                            if (isZenMode && strictLock) {
                                showAbortModal = true
                            } else {
                                onExit()
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    ClickIcon(
                        imageVector = SolarIcons.Close,
                        contentDescription = "Exit",
                        tint = Color.White,
                        size = 20.dp,
                    )
                }
            }

            // Bottom Brightness Level Buttons
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp)
                .clip(CircleShape)
                .background(Color(0xFF1E242E).copy(alpha = 0.90f))
                .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrightnessChip("STEALTH 4%", isSelected = brightnessLevel <= 0.05f) {
                    brightnessLevel = 0.04f
                }
                BrightnessChip("SUB-10% (8%)", isSelected = brightnessLevel in 0.06f..0.10f) {
                    brightnessLevel = 0.08f
                }
                BrightnessChip("MOONLIGHT 15%", isSelected = brightnessLevel in 0.11f..0.22f) {
                    brightnessLevel = 0.15f
                }
                BrightnessChip("DESK 35%", isSelected = brightnessLevel > 0.22f) {
                    brightnessLevel = 0.35f
                }
            }
        }

        // 4. Schelling Commitment Lock: Hold-to-Abort Dialog
        if (showAbortModal) {
            SchellingAbortOverlay(
                onAbortConfirmed = {
                    showAbortModal = false
                    onExit()
                },
                onDismiss = {
                    showAbortModal = false
                },
            )
        }
    }
}

/**
 * Schelling Commitment Lock Emergency Abort Overlay.
 * Requires continuous 3-second physical press with progressive haptic ticks
 * to defeat impulse unlocking while guaranteeing emergency exits.
 */
@Composable
private fun SchellingAbortOverlay(
    onAbortConfirmed: () -> Unit,
    onDismiss: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val accentColor = ClickColors.accent
    var isHolding by remember { mutableStateOf(false) }
    var holdProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isHolding) {
        if (isHolding) {
            val startTime = System.currentTimeMillis()
            while (isHolding) {
                val elapsed = System.currentTimeMillis() - startTime
                holdProgress = (elapsed / 3000f).coerceIn(0f, 1f)
                ClickFx.perform(haptics, Click.Feedback.SNAP)
                if (holdProgress >= 1f) {
                    ClickFx.perform(haptics, Click.Feedback.COMMIT)
                    onAbortConfirmed()
                    break
                }
                kotlinx.coroutines.delay(100L)
            }
        } else {
            holdProgress = 0f
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.92f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
            ) { onDismiss() },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .clip(RoundedCornerShape(Click.Radius.card))
                .background(Color(0xFF14181E))
                .border(1.2.dp, accentColor.copy(alpha = 0.30f), RoundedCornerShape(Click.Radius.card))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                ) {}
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ClickIcon(
                    imageVector = SolarIcons.Shield,
                    contentDescription = null,
                    tint = accentColor,
                    size = 20.dp,
                )
                ClickText(
                    text = "COMMITMENT LOCK",
                    type = Click.Typography.cardHeader,
                    color = accentColor,
                )
            }

            ClickText(
                text = "Hold button firmly for 3 seconds to cancel your focus sanctuary early.",
                type = Click.Typography.body.copy(size = 13.sp),
                color = Color.White.copy(alpha = 0.70f),
            )

            Spacer(Modifier.height(8.dp))

            // Hold-to-Abort Disc with dynamic radial progress rim
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                isHolding = true
                                val released = tryAwaitRelease()
                                isHolding = false
                            }
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 4.dp.toPx()
                    val pad = strokeW / 2f
                    // Background track
                    drawCircle(
                        color = Color(0xFF222934),
                        radius = (size.minDimension / 2f) - pad,
                        style = Stroke(width = strokeW),
                    )
                    // Progress arc
                    if (holdProgress > 0f) {
                        drawArc(
                            color = accentColor,
                            startAngle = -90f,
                            sweepAngle = holdProgress * 360f,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = Size(size.width - strokeW, size.height - strokeW),
                            style = Stroke(width = strokeW, cap = StrokeCap.Round),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(if (isHolding) ClickColors.accent else Color(0xFF1E242E)),
                    contentAlignment = Alignment.Center,
                ) {
                    ClickIcon(
                        imageVector = SolarIcons.Close,
                        contentDescription = "Abort Focus",
                        tint = if (isHolding) Color.Black else ClickColors.accent,
                        size = 24.dp,
                    )
                }
            }

            val holdLabel = if (isHolding) {
                val secRem = (3 - (holdProgress * 3).toInt()).coerceAtLeast(1)
                "HOLDING... ${secRem}S"
            } else {
                "PRESS & HOLD TO ABORT"
            }

            ClickText(
                text = holdLabel,
                type = Click.Typography.captionUpper.copy(size = 11.sp),
                color = if (isHolding) ClickColors.accent else Color.White.copy(alpha = 0.50f),
            )

            Spacer(Modifier.height(4.dp))

            // Cancel / Dismiss button
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFF1E242E))
                    .clickable { onDismiss() }
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                ClickText(
                    text = "STAY IN SANCTUARY",
                    type = Click.Typography.captionUpper.copy(size = 11.sp),
                    color = Color.White.copy(alpha = 0.90f),
                )
            }
        }
    }
}

@Composable
private fun BrightnessChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (isSelected) ClickColors.accent.copy(alpha = 0.30f) else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        ClickText(
            text = label,
            type = Click.Typography.captionUpper.copy(size = 10.sp),
            color = if (isSelected) ClickColors.accent else Color.White.copy(alpha = 0.60f),
        )
    }
}

private class NightstandTimeSnapshot(
    val hour: Int,
    val minute: Int,
    val second: Int,
    val amPm: String,
)
