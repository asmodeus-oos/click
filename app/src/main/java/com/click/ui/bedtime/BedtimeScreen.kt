package com.click.ui.bedtime

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.click.alarm.ClickToneEngine
import com.click.bedtime.BedtimeDndManager
import com.click.bedtime.BedtimeMath
import com.click.icon.ClickIcon
import com.click.icon.SolarIcons
import com.click.ui.components.ButtonInButton
import com.click.ui.components.ClickDiscButton
import com.click.ui.components.ClickSlider
import com.click.ui.components.DayCircles
import com.click.ui.components.TactileCard
import com.click.ui.components.TactileCardVariant
import com.click.ui.components.TactileSwitch
import com.click.ui.formatHourMinute
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickFx
import com.click.ui.theme.ClickText
import java.util.Calendar
import kotlin.math.roundToInt

/**
 * Deep Redesigned Bedtime & Sleep Screen (Physical Horology & Neu-Minimalism).
 *
 * Designed with generous spacing, zero crowding, and continuous tactile physics:
 * - 24-hour circular Chrono-Dial centerpiece with warm vermilion/amber glow.
 * - Full custom target sleep duration (hours + minutes stepper & continuous slider).
 * - Full custom sunrise wake illumination (5–60 mins stepper & continuous slider).
 * - Full custom wind-down reminder lead time (5–120 mins stepper & continuous slider).
 * - System Do Not Disturb (DND) integration (Priority vs Alarms only).
 * - Button-in-Button launcher for sub-10% OLED nightstand clock.
 * - Procedural gentle waking chimes and ambient soundscape player.
 */
@Composable
fun BedtimeScreen(
    onNavigateBack: () -> Unit,
    onOpenNightstand: () -> Unit,
    onOpenZen: (durationMinutes: Int, strictLock: Boolean, soundscapeTrack: String, autoTransition: Boolean) -> Unit = { _, _, _, _ -> },
    viewModel: BedtimeViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    val enabled by viewModel.enabled.collectAsState()
    val bedHour by viewModel.bedtimeHour.collectAsState()
    val bedMinute by viewModel.bedtimeMinute.collectAsState()
    val wakeHour by viewModel.wakeHour.collectAsState()
    val wakeMinute by viewModel.wakeMinute.collectAsState()
    val targetHours by viewModel.targetSleepHours.collectAsState()
    val daysBitmask by viewModel.daysBitmask.collectAsState()
    val dndEnabled by viewModel.dndEnabled.collectAsState()
    val dndFilterMode by viewModel.dndFilterMode.collectAsState()
    val hasDndAccess by viewModel.hasDndAccess.collectAsState()
    val sunriseEnabled by viewModel.sunriseAlarmEnabled.collectAsState()
    val sunriseDuration by viewModel.sunriseDurationMinutes.collectAsState()
    val windDownReminder by viewModel.windDownReminderMinutes.collectAsState()
    val soundscapeTrack by viewModel.soundscapeTrack.collectAsState()
    val isPlayingPreview by viewModel.isPlayingPreview.collectAsState()
    val zenDurationMinutes by viewModel.zenDurationMinutes.collectAsState()
    val zenStrictLock by viewModel.zenStrictLock.collectAsState()
    val zenSoundscape by viewModel.zenSoundscape.collectAsState()
    val zenBreatheEnabled by viewModel.zenBreatheEnabled.collectAsState()
    val zenAutoTransition by viewModel.zenAutoTransition.collectAsState()
    val zenTotalMinutes by viewModel.zenTotalMinutes.collectAsState()
    val use24h by viewModel.use24h.collectAsState()

    DisposableEffect(Unit) {
        viewModel.checkDndAccess()
        onDispose {}
    }

    val selectedDays = remember(daysBitmask) {
        val days = mutableSetOf<Int>()
        for (i in 0 until 7) {
            val bit = 1 shl i
            if ((daysBitmask and bit) != 0) {
                val calDay = if (i == 6) Calendar.SUNDAY else (Calendar.MONDAY + i)
                days.add(calDay)
            }
        }
        days
    }

    val sleepDurationMins = BedtimeMath.sleepDurationMinutes(bedHour, bedMinute, wakeHour, wakeMinute)
    val sleepDurationStr = BedtimeMath.formatSleepDurationShort(sleepDurationMins)
    val goalDelta = BedtimeMath.sleepGoalDeltaMinutes(sleepDurationMins, targetHours)
    val bedTimeFormatted = formatHourMinute(bedHour, bedMinute, use24h)
    val wakeTimeFormatted = formatHourMinute(wakeHour, wakeMinute, use24h)

    val targetTotalMins = (targetHours * 60f).roundToInt()
    val targetH = targetTotalMins / 60
    val targetM = targetTotalMins % 60
    val targetDurationFormatted = if (targetM == 0) "${targetH} hrs" else "${targetH} hrs ${targetM} mins"

    // Calculate sunrise start time
    val wakeTotalMins = (wakeHour * 60 + wakeMinute)
    val sunriseStartTotalMins = (wakeTotalMins - sunriseDuration + 24 * 60) % (24 * 60)
    val sunriseStartStr = formatHourMinute(sunriseStartTotalMins / 60, sunriseStartTotalMins % 60, use24h)

    // Calculate wind down start time
    val bedTotalMins = (bedHour * 60 + bedMinute)
    val windDownStartTotalMins = (bedTotalMins - windDownReminder + 24 * 60) % (24 * 60)
    val windDownStartStr = formatHourMinute(windDownStartTotalMins / 60, windDownStartTotalMins % 60, use24h)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ClickColors.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            // ── Sticky Header: Back, Title & Master Switch ────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ClickDiscButton(
                        size = 42.dp,
                        onClick = onNavigateBack,
                        clickLabel = "Back",
                    ) {
                        ClickIcon(
                            imageVector = SolarIcons.ChevronLeft,
                            contentDescription = "Back",
                            size = 20.dp,
                            tint = ClickColors.text,
                            autoMirror = true,
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ClickText(
                            text = "BEDTIME & SLEEP",
                            type = Click.Typography.cardHeader,
                            color = ClickColors.text,
                            isHeading = true,
                        )
                        ClickText(
                            text = if (enabled) "$sleepDurationStr schedule active" else "Schedule disabled",
                            type = Click.Typography.captionUpper.copy(size = 11.sp),
                            color = if (enabled) ClickColors.accent else ClickColors.textMuted,
                        )
                    }
                }

                TactileSwitch(
                    checked = enabled,
                    onCheckedChange = {
                        ClickFx.perform(haptics, Click.Feedback.COMMIT)
                        viewModel.toggleEnabled(it)
                    },
                    activeColor = ClickColors.accent,
                )
            }

            // ── Generous Scroll Body (No Crowding, Spacious Bento Layout) ─
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {

                // ── Hero Chrono-Dial Stage ────────────────────────────────
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        TactileSleepChronoDial(
                            bedHour = bedHour,
                            bedMinute = bedMinute,
                            wakeHour = wakeHour,
                            wakeMinute = wakeMinute,
                            targetSleepHours = targetHours,
                            use24h = use24h,
                            onBedtimeChanged = { h, m -> viewModel.setBedtime(h, m) },
                            onWakeTimeChanged = { h, m -> viewModel.setWakeTime(h, m) },
                            dialSize = 300.dp,
                        )

                        Spacer(Modifier.height(18.dp))

                        // Horological Dual-Pill Readout Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            // Bedtime Card
                            TactileCard(
                                variant = TactileCardVariant.Standard,
                                modifier = Modifier.weight(1f),
                                contentPadding = 14.dp,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF282C40)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        ClickIcon(
                                            imageVector = SolarIcons.Moon,
                                            contentDescription = null,
                                            tint = Color(0xFFFFB300),
                                            size = 18.dp,
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                        ClickText(
                                            text = "BEDTIME",
                                            type = Click.Typography.captionUpper.copy(size = 10.sp),
                                            color = ClickColors.textMuted,
                                        )
                                        ClickText(
                                            text = bedTimeFormatted,
                                            type = Click.Typography.cardHeader,
                                            color = ClickColors.text,
                                        )
                                    }
                                }
                            }

                            // Wake-Up Card
                            TactileCard(
                                variant = TactileCardVariant.Standard,
                                modifier = Modifier.weight(1f),
                                contentPadding = 14.dp,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(ClickColors.accent),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        ClickIcon(
                                            imageVector = SolarIcons.Sun,
                                            contentDescription = null,
                                            tint = Color.White,
                                            size = 18.dp,
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                        ClickText(
                                            text = "WAKE UP",
                                            type = Click.Typography.captionUpper.copy(size = 10.sp),
                                            color = ClickColors.textMuted,
                                        )
                                        ClickText(
                                            text = wakeTimeFormatted,
                                            type = Click.Typography.cardHeader,
                                            color = ClickColors.text,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Hero CTA: Enter Nightstand Surface (Button-In-Button) ─
                item {
                    ButtonInButton(
                        text = "Enter Nightstand Mode",
                        onClick = onOpenNightstand,
                        modifier = Modifier.fillMaxWidth(),
                        innerDiscColor = ClickColors.accent,
                        innerGlyph = {
                            ClickIcon(
                                imageVector = SolarIcons.Moon,
                                contentDescription = null,
                                tint = Color.White,
                                size = 18.dp,
                            )
                        },
                    )
                }

                // ── Zen Focus & Recovery Sanctuary Module ─────────────────
                item {
                    TactileCard(
                        variant = TactileCardVariant.Standard,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 20.dp,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            // Section Header with Mindful Minutes Pill
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    ClickText(
                                        text = "ZEN FOCUS & RECOVERY",
                                        type = Click.Typography.captionUpper,
                                        color = ClickColors.accent,
                                    )
                                    ClickText(
                                        text = "$zenDurationMinutes Minutes Sanctuary",
                                        type = Click.Typography.sectionTitle.copy(size = 20.sp),
                                        color = ClickColors.text,
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(ClickColors.accent.copy(alpha = 0.15f))
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                ) {
                                    ClickText(
                                        text = if (zenTotalMinutes > 0) "${zenTotalMinutes}m focused" else "Mindful Focus",
                                        type = Click.Typography.captionUpper.copy(size = 11.sp),
                                        color = ClickColors.accent,
                                    )
                                }
                            }

                            ClickText(
                                text = "OnePlus/OPPO inspired deep focus lock, procedural audio soundscapes & resonant autonomic breathing pulse.",
                                type = Click.Typography.body.copy(size = 13.sp),
                                color = ClickColors.textMuted,
                            )

                            // Duration Steppers + ClickSlider
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ClickDiscButton(
                                    size = 40.dp,
                                    onClick = {
                                        ClickFx.perform(haptics, Click.Feedback.SNAP)
                                        viewModel.adjustZenDurationMinutes(-5)
                                    },
                                    clickLabel = "Decrease zen duration",
                                ) {
                                    ClickText(
                                        text = "−5",
                                        type = Click.Typography.captionUpper.copy(size = 12.sp),
                                        color = ClickColors.text,
                                    )
                                }

                                TactileSlider(
                                    value = zenDurationMinutes.toFloat(),
                                    range = 5f..120f,
                                    step = 5f,
                                    onValueChange = { viewModel.setZenDurationMinutes(it.roundToInt()) },
                                    modifier = Modifier.weight(1f),
                                    activeColor = ClickColors.accent,
                                )

                                ClickDiscButton(
                                    size = 40.dp,
                                    onClick = {
                                        ClickFx.perform(haptics, Click.Feedback.SNAP)
                                        viewModel.adjustZenDurationMinutes(5)
                                    },
                                    clickLabel = "Increase zen duration",
                                ) {
                                    ClickText(
                                        text = "+5",
                                        type = Click.Typography.captionUpper.copy(size = 12.sp),
                                        color = ClickColors.text,
                                    )
                                }
                            }

                            // Quick Shortcuts: 15m, 25m, 45m, 60m, 90m
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                listOf(15, 25, 45, 60, 90).forEach { mins ->
                                    val isSelected = zenDurationMinutes == mins
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (isSelected) ClickColors.accent.copy(alpha = 0.20f) else ClickColors.surfaceRecessed)
                                            .border(1.dp, if (isSelected) ClickColors.accent else Color.Transparent, CircleShape)
                                            .clickable {
                                                ClickFx.perform(haptics, Click.Feedback.SNAP)
                                                viewModel.setZenDurationMinutes(mins)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        ClickText(
                                            text = "${mins}m",
                                            type = Click.Typography.captionUpper.copy(size = 11.sp),
                                            color = if (isSelected) ClickColors.accent else ClickColors.textSecondary,
                                        )
                                    }
                                }
                            }

                            // Schelling Strict Lock Toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    ClickText(
                                        text = "Schelling Commitment Lock",
                                        type = Click.Typography.body.copy(size = 15.sp),
                                        color = ClickColors.text,
                                    )
                                    ClickText(
                                        text = "Requires 3s physical long-press countdown to abort. Destroys impulse checking.",
                                        type = Click.Typography.captionUpper.copy(size = 11.sp),
                                        color = ClickColors.textMuted,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                TactileSwitch(
                                    checked = zenStrictLock,
                                    onCheckedChange = {
                                        ClickFx.perform(haptics, Click.Feedback.COMMIT)
                                        viewModel.setZenStrictLock(it)
                                    },
                                    activeColor = ClickColors.accent,
                                )
                            }

                            // Resonant 4s / 4s Autonomic Breathing Guide Toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    ClickText(
                                        text = "Autonomic Breathing Guide",
                                        type = Click.Typography.body.copy(size = 15.sp),
                                        color = ClickColors.text,
                                    )
                                    ClickText(
                                        text = "Resonant 4s inhale / 4s exhale halo for heart-rate variability & nervous relaxation.",
                                        type = Click.Typography.captionUpper.copy(size = 11.sp),
                                        color = ClickColors.textMuted,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                TactileSwitch(
                                    checked = zenBreatheEnabled,
                                    onCheckedChange = {
                                        ClickFx.perform(haptics, Click.Feedback.COMMIT)
                                        viewModel.setZenBreatheEnabled(it)
                                    },
                                    activeColor = ClickColors.accent,
                                )
                            }

                            // Ambient Focus Soundscape Selector
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                ClickText(
                                    text = "FOCUS SOUNDSCAPE",
                                    type = Click.Typography.captionUpper.copy(size = 10.sp),
                                    color = ClickColors.textMuted,
                                )

                                val zenTones = listOf(
                                    "ocean_waves" to "Alpha Waves",
                                    "deep_space" to "108Hz Drone",
                                    "forest_rain" to "Forest Rain",
                                    "mechanical_escapement" to "60 BPM Horology",
                                    "" to "Silent Void",
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    zenTones.take(3).forEach { (id, label) ->
                                        val isSel = zenSoundscape == id
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(Click.Radius.compact))
                                                .background(if (isSel) ClickColors.accent.copy(alpha = 0.20f) else ClickColors.surfaceRecessed)
                                                .border(1.dp, if (isSel) ClickColors.accent else Color.Transparent, RoundedCornerShape(Click.Radius.compact))
                                                .clickable {
                                                    ClickFx.perform(haptics, Click.Feedback.SNAP)
                                                    viewModel.setZenSoundscape(id)
                                                }
                                                .padding(horizontal = 6.dp, vertical = 10.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            ClickText(
                                                text = label,
                                                type = Click.Typography.captionUpper.copy(size = 10.sp),
                                                color = if (isSel) ClickColors.accent else ClickColors.textSecondary,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    zenTones.drop(3).forEach { (id, label) ->
                                        val isSel = zenSoundscape == id
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(Click.Radius.compact))
                                                .background(if (isSel) ClickColors.accent.copy(alpha = 0.20f) else ClickColors.surfaceRecessed)
                                                .border(1.dp, if (isSel) ClickColors.accent else Color.Transparent, RoundedCornerShape(Click.Radius.compact))
                                                .clickable {
                                                    ClickFx.perform(haptics, Click.Feedback.SNAP)
                                                    viewModel.setZenSoundscape(id)
                                                }
                                                .padding(horizontal = 6.dp, vertical = 10.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            ClickText(
                                                text = label,
                                                type = Click.Typography.captionUpper.copy(size = 10.sp),
                                                color = if (isSel) ClickColors.accent else ClickColors.textSecondary,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }

                            // Circadian Wind-Down Bridge Toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    ClickText(
                                        text = "Circadian Wind-Down Bridge",
                                        type = Click.Typography.body.copy(size = 15.sp),
                                        color = ClickColors.text,
                                    )
                                    ClickText(
                                        text = "Smoothly transitions directly into bedside nightstand clock when focus ends.",
                                        type = Click.Typography.captionUpper.copy(size = 11.sp),
                                        color = ClickColors.textMuted,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                TactileSwitch(
                                    checked = zenAutoTransition,
                                    onCheckedChange = {
                                        ClickFx.perform(haptics, Click.Feedback.COMMIT)
                                        viewModel.setZenAutoTransition(it)
                                    },
                                    activeColor = ClickColors.accent,
                                )
                            }

                            Spacer(Modifier.height(4.dp))

                            // Enter Zen Sanctuary Button-in-Button CTA
                            ButtonInButton(
                                text = "Begin Zen Sanctuary (${zenDurationMinutes}m)",
                                onClick = {
                                    onOpenZen(zenDurationMinutes, zenStrictLock, zenSoundscape, zenAutoTransition)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                innerDiscColor = ClickColors.accent,
                                innerGlyph = {
                                    ClickIcon(
                                        imageVector = SolarIcons.Play,
                                        contentDescription = null,
                                        tint = Color.White,
                                        size = 18.dp,
                                    )
                                },
                            )
                        }
                    }
                }

                // ── Module 1: Custom Target Sleep Duration ───────────────
                item {
                    TactileCard(
                        variant = TactileCardVariant.Standard,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 20.dp,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    ClickText(
                                        text = "TARGET SLEEP DURATION",
                                        type = Click.Typography.captionUpper,
                                        color = ClickColors.textMuted,
                                    )
                                    ClickText(
                                        text = targetDurationFormatted,
                                        type = Click.Typography.sectionTitle.copy(size = 20.sp),
                                        color = ClickColors.text,
                                    )
                                }

                                val deltaText = when {
                                    goalDelta == 0 -> "Meets target"
                                    goalDelta > 0 -> "+${goalDelta}m surplus"
                                    else -> "${goalDelta}m deficit"
                                }
                                val deltaColor = when {
                                    goalDelta >= 0 -> Color(0xFF10B981)
                                    goalDelta >= -30 -> Color(0xFFF59E0B)
                                    else -> Color(0xFFEF4444)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(deltaColor.copy(alpha = 0.15f))
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                ) {
                                    ClickText(
                                        text = deltaText,
                                        type = Click.Typography.captionUpper.copy(size = 11.sp),
                                        color = deltaColor,
                                    )
                                }
                            }

                            // Stepper Controls & Continuous Tactile Scrubber
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ClickDiscButton(
                                    size = 40.dp,
                                    onClick = {
                                        ClickFx.perform(haptics, Click.Feedback.SNAP)
                                        viewModel.adjustTargetSleepMinutes(-15)
                                    },
                                    clickLabel = "Decrease sleep target",
                                ) {
                                    ClickText(
                                        text = "−15",
                                        type = Click.Typography.captionUpper.copy(size = 12.sp),
                                        color = ClickColors.text,
                                    )
                                }

                                TactileSlider(
                                    value = targetHours,
                                    range = 4.0f..12.0f,
                                    step = 0.25f, // 15-minute detent steps
                                    onValueChange = { viewModel.setTargetSleepHours(it) },
                                    modifier = Modifier.weight(1f),
                                    activeColor = ClickColors.accent,
                                )

                                ClickDiscButton(
                                    size = 40.dp,
                                    onClick = {
                                        ClickFx.perform(haptics, Click.Feedback.SNAP)
                                        viewModel.adjustTargetSleepMinutes(15)
                                    },
                                    clickLabel = "Increase sleep target",
                                ) {
                                    ClickText(
                                        text = "+15",
                                        type = Click.Typography.captionUpper.copy(size = 12.sp),
                                        color = ClickColors.text,
                                    )
                                }
                            }

                            // Quick Jump Shortcuts
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                listOf(6.0f, 7.0f, 7.5f, 8.0f, 9.0f).forEach { hours ->
                                    val isSelected = (targetHours * 10).roundToInt() == (hours * 10).roundToInt()
                                    val cycleHint = when (hours) {
                                        6.0f -> "4c"
                                        7.5f -> "5c"
                                        9.0f -> "6c"
                                        else -> null
                                    }
                                    val label = if (cycleHint != null) "${hours}h ($cycleHint)" else "${hours}h"
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (isSelected) ClickColors.accent.copy(alpha = 0.20f) else ClickColors.surfaceRecessed)
                                            .border(1.dp, if (isSelected) ClickColors.accent else Color.Transparent, CircleShape)
                                            .clickable {
                                                ClickFx.perform(haptics, Click.Feedback.SNAP)
                                                viewModel.setTargetSleepHours(hours)
                                            }
                                            .padding(horizontal = 10.dp, vertical = 7.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        ClickText(
                                            text = label,
                                            type = Click.Typography.captionUpper.copy(size = 10.sp),
                                            color = if (isSelected) ClickColors.accent else ClickColors.textSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Module 2: Schedule Repeat Days ────────────────────────
                item {
                    TactileCard(
                        variant = TactileCardVariant.Standard,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 20.dp,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ClickText(
                                    text = "SCHEDULE REPEAT DAYS",
                                    type = Click.Typography.captionUpper,
                                    color = ClickColors.textMuted,
                                )
                                ClickText(
                                    text = "${selectedDays.size} days active",
                                    type = Click.Typography.captionUpper.copy(size = 11.sp),
                                    color = ClickColors.textSecondary,
                                )
                            }

                            DayCircles(
                                selected = selectedDays,
                                onToggle = { calDay ->
                                    val bitIndex = if (calDay == Calendar.SUNDAY) 6 else calDay - Calendar.MONDAY
                                    viewModel.toggleDayBit(bitIndex)
                                },
                            )
                        }
                    }
                }

                // ── Module 3: System Do Not Disturb (DND) ─────────────────
                item {
                    TactileCard(
                        variant = TactileCardVariant.Standard,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 20.dp,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    ClickText(
                                        text = "Do Not Disturb",
                                        type = Click.Typography.cardHeader,
                                        color = ClickColors.text,
                                    )
                                    ClickText(
                                        text = "Silences incoming calls, notifications, and alerts during bedtime.",
                                        type = Click.Typography.body.copy(size = 13.sp),
                                        color = ClickColors.textMuted,
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                TactileSwitch(
                                    checked = dndEnabled,
                                    onCheckedChange = {
                                        ClickFx.perform(haptics, Click.Feedback.COMMIT)
                                        viewModel.toggleDnd(it)
                                    },
                                    activeColor = ClickColors.accent,
                                )
                            }

                            if (dndEnabled) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    ClickText(
                                        text = "INTERRUPTION FILTER",
                                        type = Click.Typography.captionUpper.copy(size = 10.sp),
                                        color = ClickColors.textMuted,
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        val isPriority = dndFilterMode == BedtimeDndManager.FILTER_PRIORITY
                                        val isAlarmsOnly = dndFilterMode == BedtimeDndManager.FILTER_ALARMS

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(Click.Radius.compact))
                                                .background(if (isPriority) ClickColors.accent.copy(alpha = 0.20f) else ClickColors.surfaceRecessed)
                                                .border(1.dp, if (isPriority) ClickColors.accent else Color.Transparent, RoundedCornerShape(Click.Radius.compact))
                                                .clickable {
                                                    ClickFx.perform(haptics, Click.Feedback.SNAP)
                                                    viewModel.setDndFilterMode(BedtimeDndManager.FILTER_PRIORITY)
                                                }
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            ClickText(
                                                text = "Priority Only",
                                                type = Click.Typography.captionUpper.copy(size = 11.sp),
                                                color = if (isPriority) ClickColors.accent else ClickColors.textSecondary,
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(Click.Radius.compact))
                                                .background(if (isAlarmsOnly) ClickColors.accent.copy(alpha = 0.20f) else ClickColors.surfaceRecessed)
                                                .border(1.dp, if (isAlarmsOnly) ClickColors.accent else Color.Transparent, RoundedCornerShape(Click.Radius.compact))
                                                .clickable {
                                                    ClickFx.perform(haptics, Click.Feedback.SNAP)
                                                    viewModel.setDndFilterMode(BedtimeDndManager.FILTER_ALARMS)
                                                }
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            ClickText(
                                                text = "Alarms Only",
                                                type = Click.Typography.captionUpper.copy(size = 11.sp),
                                                color = if (isAlarmsOnly) ClickColors.accent else ClickColors.textSecondary,
                                            )
                                        }
                                    }

                                    if (!hasDndAccess) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(Click.Radius.compact))
                                                .background(Color(0xFFF59E0B).copy(alpha = 0.15f))
                                                .clickable {
                                                    context.startActivity(BedtimeDndManager.createDndSettingsIntent())
                                                }
                                                .padding(horizontal = 16.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            ClickText(
                                                text = "Policy permission required",
                                                type = Click.Typography.captionUpper.copy(size = 11.sp),
                                                color = Color(0xFFF59E0B),
                                            )
                                            ClickText(
                                                text = "GRANT ACCESS",
                                                type = Click.Typography.captionUpper.copy(size = 11.sp),
                                                color = Color(0xFFF59E0B),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Module 4: Custom Sunrise Wake & Light Ramp ────────────
                item {
                    TactileCard(
                        variant = TactileCardVariant.Standard,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 20.dp,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    ClickText(
                                        text = "Sunrise Alarm Glow",
                                        type = Click.Typography.cardHeader,
                                        color = ClickColors.text,
                                    )
                                    ClickText(
                                        text = "Gradual illumination & gentle waking chimes ahead of wake time.",
                                        type = Click.Typography.body.copy(size = 13.sp),
                                        color = ClickColors.textMuted,
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                TactileSwitch(
                                    checked = sunriseEnabled,
                                    onCheckedChange = {
                                        ClickFx.perform(haptics, Click.Feedback.COMMIT)
                                        viewModel.toggleSunrise(it)
                                    },
                                    activeColor = ClickColors.accent,
                                )
                            }

                            if (sunriseEnabled) {
                                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        ClickText(
                                            text = "LEAD TIME: $sunriseDuration MINS",
                                            type = Click.Typography.captionUpper,
                                            color = ClickColors.accent,
                                        )
                                        ClickText(
                                            text = "Starts at $sunriseStartStr",
                                            type = Click.Typography.captionUpper.copy(size = 11.sp),
                                            color = ClickColors.textSecondary,
                                        )
                                    }

                                    // Steppers + Custom Slider
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        ClickDiscButton(
                                            size = 40.dp,
                                            onClick = {
                                                ClickFx.perform(haptics, Click.Feedback.SNAP)
                                                viewModel.adjustSunriseDuration(-5)
                                            },
                                            clickLabel = "Decrease sunrise duration",
                                        ) {
                                            ClickText(
                                                text = "−5",
                                                type = Click.Typography.captionUpper.copy(size = 12.sp),
                                                color = ClickColors.text,
                                            )
                                        }

                                        TactileSlider(
                                            value = sunriseDuration.toFloat(),
                                            range = 5f..60f,
                                            step = 5f,
                                            onValueChange = { viewModel.setSunriseDuration(it.roundToInt()) },
                                            modifier = Modifier.weight(1f),
                                            activeColor = ClickColors.accent,
                                        )

                                        ClickDiscButton(
                                            size = 40.dp,
                                            onClick = {
                                                ClickFx.perform(haptics, Click.Feedback.SNAP)
                                                viewModel.adjustSunriseDuration(5)
                                            },
                                            clickLabel = "Increase sunrise duration",
                                        ) {
                                            ClickText(
                                                text = "+5",
                                                type = Click.Typography.captionUpper.copy(size = 12.sp),
                                                color = ClickColors.text,
                                            )
                                        }
                                    }

                                    // Quick Shortcuts
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        listOf(10, 15, 20, 30, 45).forEach { mins ->
                                            val isSel = sunriseDuration == mins
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(if (isSel) ClickColors.accent.copy(alpha = 0.20f) else ClickColors.surfaceRecessed)
                                                    .border(1.dp, if (isSel) ClickColors.accent else Color.Transparent, CircleShape)
                                                    .clickable {
                                                        ClickFx.perform(haptics, Click.Feedback.SNAP)
                                                        viewModel.setSunriseDuration(mins)
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                ClickText(
                                                    text = "${mins}m",
                                                    type = Click.Typography.captionUpper.copy(size = 11.sp),
                                                    color = if (isSel) ClickColors.accent else ClickColors.textSecondary,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Module 5: Custom Wind-Down Reminder ───────────────────
                item {
                    TactileCard(
                        variant = TactileCardVariant.Standard,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 20.dp,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    ClickText(
                                        text = "Wind-Down Notification",
                                        type = Click.Typography.cardHeader,
                                        color = ClickColors.text,
                                    )
                                    ClickText(
                                        text = "Gentle heads-up notification prior to bedtime.",
                                        type = Click.Typography.body.copy(size = 13.sp),
                                        color = ClickColors.textMuted,
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(ClickColors.surfaceRecessed)
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                    ) {
                                        ClickText(
                                            text = "${windDownReminder}m before",
                                            type = Click.Typography.captionUpper.copy(size = 10.sp),
                                            color = ClickColors.textSecondary,
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    ClickText(
                                        text = "REMINDER LEAD: $windDownReminder MINS",
                                        type = Click.Typography.captionUpper,
                                        color = ClickColors.accent,
                                    )
                                    ClickText(
                                        text = "Alerts at $windDownStartStr",
                                        type = Click.Typography.captionUpper.copy(size = 11.sp),
                                        color = ClickColors.textSecondary,
                                    )
                                }

                                // Steppers + Custom Slider
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    ClickDiscButton(
                                        size = 40.dp,
                                        onClick = {
                                            ClickFx.perform(haptics, Click.Feedback.SNAP)
                                            viewModel.adjustWindDownReminder(-5)
                                        },
                                        clickLabel = "Decrease wind-down reminder",
                                    ) {
                                        ClickText(
                                            text = "−5",
                                            type = Click.Typography.captionUpper.copy(size = 12.sp),
                                            color = ClickColors.text,
                                        )
                                    }

                                    TactileSlider(
                                        value = windDownReminder.toFloat(),
                                        range = 5f..120f,
                                        step = 5f,
                                        onValueChange = { viewModel.setWindDownReminder(it.roundToInt()) },
                                        modifier = Modifier.weight(1f),
                                        activeColor = ClickColors.accent,
                                    )

                                    ClickDiscButton(
                                        size = 40.dp,
                                        onClick = {
                                            ClickFx.perform(haptics, Click.Feedback.SNAP)
                                            viewModel.adjustWindDownReminder(5)
                                        },
                                        clickLabel = "Increase wind-down reminder",
                                    ) {
                                        ClickText(
                                            text = "+5",
                                            type = Click.Typography.captionUpper.copy(size = 12.sp),
                                            color = ClickColors.text,
                                        )
                                    }
                                }

                                // Quick Shortcuts
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    listOf(15, 30, 45, 60, 90).forEach { mins ->
                                        val isSel = windDownReminder == mins
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(if (isSel) ClickColors.accent.copy(alpha = 0.20f) else ClickColors.surfaceRecessed)
                                                .border(1.dp, if (isSel) ClickColors.accent else Color.Transparent, CircleShape)
                                                .clickable {
                                                    ClickFx.perform(haptics, Click.Feedback.SNAP)
                                                    viewModel.setWindDownReminder(mins)
                                                }
                                                .padding(horizontal = 12.dp, vertical = 6.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            ClickText(
                                                text = "${mins}m",
                                                type = Click.Typography.captionUpper.copy(size = 11.sp),
                                                color = if (isSel) ClickColors.accent else ClickColors.textSecondary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Module 6: Wake Soundscapes & Gentle Chimes ────────────
                item {
                    TactileCard(
                        variant = TactileCardVariant.Standard,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 20.dp,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            ClickText(
                                text = "WAKE SOUNDSCAPE & CHIMES",
                                type = Click.Typography.captionUpper,
                                color = ClickColors.textMuted,
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ClickToneEngine.BUNDLED_TONES.filter { it.id != "loud" }.forEach { tone ->
                                    val isSelected = soundscapeTrack == tone.id
                                    val isPlaying = isPlayingPreview == tone.id

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(Click.Radius.compact))
                                            .background(
                                                if (isSelected) ClickColors.accent.copy(alpha = 0.12f)
                                                else ClickColors.surfaceRecessed
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) ClickColors.accent.copy(alpha = 0.60f) else Color.Transparent,
                                                shape = RoundedCornerShape(Click.Radius.compact),
                                            )
                                            .clickable {
                                                ClickFx.perform(haptics, Click.Feedback.SNAP)
                                                viewModel.setSoundscapeTrack(tone.id)
                                            }
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            ClickText(
                                                text = tone.name,
                                                type = Click.Typography.body.copy(size = 15.sp),
                                                color = if (isSelected) ClickColors.accent else ClickColors.text,
                                            )
                                            ClickText(
                                                text = tone.description,
                                                type = Click.Typography.captionUpper.copy(size = 11.sp),
                                                color = ClickColors.textMuted,
                                            )
                                        }

                                        Spacer(Modifier.width(12.dp))

                                        // Play / Stop Preview Disc Button
                                        ClickDiscButton(
                                            size = 38.dp,
                                            onClick = {
                                                ClickFx.perform(haptics, Click.Feedback.SNAP)
                                                viewModel.toggleSoundscapePreview(tone.id)
                                            },
                                            clickLabel = if (isPlaying) "Stop audio preview" else "Play audio preview",
                                        ) {
                                            ClickIcon(
                                                imageVector = if (isPlaying) SolarIcons.Close else SolarIcons.Play,
                                                contentDescription = null,
                                                size = 16.dp,
                                                tint = if (isPlaying) ClickColors.accent else ClickColors.text,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Generous bottom clearance
                item {
                    Spacer(Modifier.height(80.dp))
                }
            }
        }
    }
}

/**
 * Continuous Tactile Capsule Slider.
 * Aligned with Snooze Length slider across the entire app.
 */
@Composable
private fun TactileSlider(
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = ClickColors.accent,
    step: Float? = null,
) {
    ClickSlider(
        value = value,
        range = range,
        onValueChange = onValueChange,
        modifier = modifier,
        step = step,
        accentColor = activeColor,
    )
}

