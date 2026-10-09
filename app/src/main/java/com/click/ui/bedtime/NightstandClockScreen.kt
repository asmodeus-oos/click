package com.click.ui.bedtime

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.click.icon.ClickIcon
import com.click.icon.SolarIcons
import com.click.ui.components.DotMatrixDigit
import com.click.ui.formatHourMinute
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickText
import java.util.Calendar

/**
 * Pure OLED Minimalist Nightstand Clock Surface.
 *
 * - Zero ambient light pollution: OLED #000000 black canvas.
 * - Hardware flag: Keeps screen awake while docked/charging bedside.
 * - Gentle LED dot-matrix display with sub-15% luminescent ambient breath.
 * - Single-tap reveals minimal controls; auto-dims after 5 seconds of inactivity.
 */
@Composable
fun NightstandClockScreen(
    wakeHour: Int,
    wakeMinute: Int,
    use24h: Boolean,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    dndEnabled: Boolean = false,
    dndFilterMode: Int = com.click.bedtime.BedtimeDndManager.FILTER_PRIORITY,
) {
    val context = LocalContext.current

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

    // System Do Not Disturb (DND) Integration during Nightstand Mode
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

    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var userControlsVisible by remember { mutableStateOf(false) }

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
    val currentHour = timeSnapshot.hour
    val currentMinute = timeSnapshot.minute
    val currentSecond = timeSnapshot.second
    val amPm = timeSnapshot.amPm

    val hTens = currentHour / 10
    val hOnes = currentHour % 10
    val mTens = currentMinute / 10
    val mOnes = currentMinute % 10

    // Organic breathing luminescence transition
    val infiniteTransition = rememberInfiniteTransition(label = "NightstandBreath")
    val breathAlpha by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "BreathAlpha",
    )

    val accent = ClickColors.accent
    val accentGlow = ClickColors.accentGlow
    val activeDotColor = accent.copy(alpha = brightnessLevel) // Dynamic Horological Luminescence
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
        // 1. Atmospheric Ambient Breathing Halo (Zero glare, ultra-soft)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.width.coerceAtMost(size.height) * 0.75f
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to accent.copy(alpha = breathAlpha * brightnessLevel),
                    0.6f to accentGlow.copy(alpha = (breathAlpha * 0.4f) * brightnessLevel),
                    1.0f to Color.Transparent,
                    center = Offset(cx, cy),
                    radius = r,
                ),
                radius = r,
                center = Offset(cx, cy),
            )
        }

        // 2. Center LED Dot-Matrix Clock
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                DotMatrixDigit(
                    char = ('0' + hTens),
                    activeColor = activeDotColor,
                    inactiveColor = inactiveDotColor,
                    dotSize = 7.dp,
                    dotSpacing = 3.dp,
                )
                Spacer(Modifier.width(10.dp))
                DotMatrixDigit(
                    char = ('0' + hOnes),
                    activeColor = activeDotColor,
                    inactiveColor = inactiveDotColor,
                    dotSize = 7.dp,
                    dotSpacing = 3.dp,
                )
                Spacer(Modifier.width(14.dp))

                // Colon separator blinking every second
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val colonAlpha = if (currentSecond % 2 == 0) brightnessLevel else 0.15f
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
                    char = ('0' + mTens),
                    activeColor = activeDotColor,
                    inactiveColor = inactiveDotColor,
                    dotSize = 7.dp,
                    dotSpacing = 3.dp,
                )
                Spacer(Modifier.width(10.dp))
                DotMatrixDigit(
                    char = ('0' + mOnes),
                    activeColor = activeDotColor,
                    inactiveColor = inactiveDotColor,
                    dotSize = 7.dp,
                    dotSpacing = 3.dp,
                )
            }

            if (amPm.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                ClickText(
                    text = amPm,
                    type = Click.Typography.captionUpper,
                    color = ClickColors.accent.copy(alpha = brightnessLevel * 0.75f),
                )
            }

            Spacer(Modifier.height(28.dp))

            // Upcoming Wake-Up Alarm pill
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

        // 3. User Controls Overlay (visible on tap)
        if (userControlsVisible) {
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
                        .clickable { onExit() },
                    contentAlignment = Alignment.Center,
                ) {
                    ClickIcon(
                        imageVector = SolarIcons.Close,
                        contentDescription = "Exit Nightstand",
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

