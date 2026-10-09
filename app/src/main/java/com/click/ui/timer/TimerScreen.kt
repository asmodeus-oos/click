package com.click.ui.timer

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.click.R
import com.click.data.db.TimerEntity
import com.click.icon.ClickIcon
import com.click.icon.SolarIcons
import com.click.nav.clickPressable
import com.click.timer.TimerMath
import com.click.timer.formatDuration
import com.click.ui.components.ButtonInButton
import com.click.ui.components.ClickButton
import com.click.ui.components.ClickField
import com.click.ui.components.DotMatrixTimeDisplay
import com.click.ui.components.SwipeDismissRow
import com.click.ui.components.TactileCard
import com.click.ui.components.TactileCardVariant
import com.click.ui.components.TactileFab
import com.click.ui.components.TactileFabVariant
import com.click.ui.components.TactileUndoBanner
import com.click.ui.components.WheelPicker
import com.click.ui.rememberAppLocale
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickFx
import com.click.ui.theme.ClickText
import java.text.DateFormat

import androidx.compose.foundation.lazy.rememberLazyListState

private val PRESETS_MIN = listOf(1, 5, 10, 15, 30, 60)

/**
 * Tactile Timer Screen (Phase 6).
 *
 * Mapped to Pinterest Design Skill:
 * - §3 Archetype 1: Precision Circular & Linear Progress Indicators
 * - §3 Archetype 3: Warm Tactile Neu-Minimalism (Light Mode Default)
 * - §3 Archetype 4: Button-in-Button Nested CTAs
 * - §4 Radii & Specular Rim: 1.2px directional specular top-rim lighting
 * - Capabilities: Concurrent multi-timers, monotonic timekeeping, survives process death.
 */
@Composable
fun TimerScreen(
    fabTrigger: Int = 0,
    showSetupOverride: Boolean = false,
    onSetupStateChanged: (Boolean) -> Unit = {},
    viewModel: TimerViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val locale = rememberAppLocale()
    val listState = rememberLazyListState()
    val timers by viewModel.timers.collectAsState()
    val singleTimerMode by viewModel.singleTimer.collectAsState()
    val tick by viewModel.tick.collectAsState()
    val deleted by viewModel.deleted.collectAsState()

    var hours by remember { mutableIntStateOf(0) }
    var minutes by remember { mutableIntStateOf(5) }
    var seconds by remember { mutableIntStateOf(0) }
    var labelInput by remember { mutableStateOf("") }
    var setupError by remember { mutableStateOf(false) }
    val now = remember(tick) { SystemClock.elapsedRealtime() }

    var isSetupVisible by remember { mutableStateOf(false) }

    // Synchronize with external override (e.g. from Context FAB)
    LaunchedEffect(showSetupOverride) {
        if (showSetupOverride) {
            isSetupVisible = true
        }
    }

    // Context FAB Action: Starts timer if setup visible & duration valid, otherwise reveals setup and scrolls to top
    LaunchedEffect(fabTrigger) {
        if (fabTrigger > 0) {
            val totalMillis = (hours * 3600L + minutes * 60L + seconds) * 1000L
            if (timers.isEmpty() || isSetupVisible) {
                if (totalMillis > 0L) {
                    viewModel.add(totalMillis, labelInput.trim())
                    hours = 0
                    minutes = 5
                    seconds = 0
                    labelInput = ""
                    isSetupVisible = false
                    onSetupStateChanged(false)
                } else {
                    setupError = true
                    ClickFx.perform(haptics, Click.Feedback.ERROR)
                }
            } else {
                isSetupVisible = true
                onSetupStateChanged(true)
                listState.animateScrollToItem(0)
            }
        }
    }

    val showSetup = timers.isEmpty() || isSetupVisible

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ClickColors.background),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = Click.Space.screenPad),
            contentPadding = PaddingValues(top = 76.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Quick Controls when timers exist
            if (timers.isNotEmpty()) {
                item(key = "header_summary") {
                    val runningCount = timers.count { it.state == TimerEntity.RUNNING }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ClickText(
                            text = if (runningCount > 0) "$runningCount ACTIVE" else "${timers.size} TOTAL",
                            type = Click.Typography.captionUpper,
                            color = ClickColors.textSecondary,
                        )

                        // Quick Toggle Setup Card Button
                        TactileFab(
                            onClick = {
                                val next = !isSetupVisible
                                isSetupVisible = next
                                onSetupStateChanged(next)
                            },
                            variant = TactileFabVariant.Surface,
                            size = 36.dp,
                            contentDescription = if (isSetupVisible) "Close Setup" else "New Timer",
                        ) {
                            ClickIcon(
                                imageVector = if (isSetupVisible) SolarIcons.Close else SolarIcons.Add,
                                contentDescription = null,
                                size = 18.dp,
                                tint = ClickColors.accent,
                            )
                        }
                    }
                }
            }

            // 2. Setup Card (when adding or empty)
            if (showSetup) {
                item(key = "timer_setup_card") {
                    TactileCard(
                        variant = TactileCardVariant.Standard,
                        modifier = Modifier.fillMaxWidth(),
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
                                    text = "SET DURATION",
                                    type = Click.Typography.captionUpper,
                                    color = ClickColors.accent,
                                )
                                if (timers.isNotEmpty()) {
                                    ClickText(
                                        text = "Cancel",
                                        type = Click.Typography.captionUpper,
                                        color = ClickColors.textSecondary,
                                        modifier = Modifier.clickPressable(
                                            clickLabel = "Cancel",
                                            onClick = {
                                                isSetupVisible = false
                                                onSetupStateChanged(false)
                                            },
                                        ),
                                    )
                                }
                            }

                            // Rotary Wheel Pickers
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                WheelPicker(
                                    value = hours,
                                    range = 0..23,
                                    onChange = { hours = it; setupError = false },
                                    label = stringResource(R.string.alarm_hours),
                                    modifier = Modifier.weight(1f),
                                )
                                ClickText(text = ":", type = Click.Typography.sectionTitle, color = ClickColors.accent)
                                WheelPicker(
                                    value = minutes,
                                    range = 0..59,
                                    onChange = { minutes = it; setupError = false },
                                    label = stringResource(R.string.alarm_minutes),
                                    modifier = Modifier.weight(1f),
                                )
                                ClickText(text = ":", type = Click.Typography.sectionTitle, color = ClickColors.accent)
                                WheelPicker(
                                    value = seconds,
                                    range = 0..59,
                                    onChange = { seconds = it; setupError = false },
                                    label = stringResource(R.string.alarm_seconds),
                                    modifier = Modifier.weight(1f),
                                )
                            }

                            // Preset Quick-Select Capsules (§3 Archetype 4)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                PRESETS_MIN.forEach { preset ->
                                    val shape = RoundedCornerShape(Click.Radius.pill)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(34.dp)
                                            .clip(shape)
                                            .background(ClickColors.surfaceRecessed, shape)
                                            .border(1.dp, ClickColors.hairline, shape)
                                            .clickPressable(
                                                clickLabel = "+$preset min",
                                                onClick = {
                                                    if (preset >= 60) {
                                                        hours = preset / 60
                                                        minutes = preset % 60
                                                    } else {
                                                        hours = 0
                                                        minutes = preset
                                                    }
                                                    seconds = 0
                                                    setupError = false
                                                },
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        ClickText(
                                            text = "${preset}m",
                                            type = Click.Typography.captionUpper.copy(size = 12.sp),
                                            color = ClickColors.text,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }

                            // Optional Timer Label Input
                            ClickField(
                                value = labelInput,
                                onValueChange = { if (it.length <= 32) labelInput = it },
                                label = "Timer label (optional)",
                            )

                            val totalMillis = (hours * 3600L + minutes * 60L + seconds) * 1000L

                            // Start CTA (Button-in-Button Archetype 4)
                            ButtonInButton(
                                text = "Start Timer" + if (totalMillis > 0) " · ${formatDuration(totalMillis)}" else "",
                                onClick = {
                                    if (totalMillis <= 0L) {
                                        setupError = true
                                        ClickFx.perform(haptics, Click.Feedback.ERROR)
                                    } else {
                                        viewModel.add(totalMillis, labelInput.trim())
                                        hours = 0
                                        minutes = 5
                                        seconds = 0
                                        labelInput = ""
                                        isSetupVisible = false
                                        onSetupStateChanged(false)
                                    }
                                },
                                innerGlyph = {
                                    ClickIcon(
                                        imageVector = SolarIcons.Play,
                                        contentDescription = null,
                                        size = 18.dp,
                                        tint = Color.White,
                                    )
                                },
                                innerDiscColor = ClickColors.accent,
                                outerContainerColor = ClickColors.surfaceCard,
                                modifier = Modifier.fillMaxWidth(),
                            )

                            if (setupError) {
                                ClickText(
                                    text = stringResource(R.string.alarm_timer_needs_duration),
                                    type = Click.Typography.captionUpper,
                                    color = ClickColors.accent,
                                )
                            }
                        }
                    }
                }
            }

            // 3. Hero Timer Card (when there are timers and setup is minimized)
            if (!showSetup && timers.isNotEmpty()) {
                val primaryTimer = timers.first()
                item(key = "hero_timer_${primaryTimer.id}") {
                    HeroTimerCard(
                        timer = primaryTimer,
                        nowElapsed = now,
                        viewModel = viewModel,
                    )
                }
            }

            // 4. Concurrent Timers Bento List (other timers)
            val subTimers = if (!showSetup && timers.isNotEmpty()) timers.drop(1) else emptyList()
            if (subTimers.isNotEmpty()) {
                item(key = "concurrent_header") {
                    ClickText(
                        text = "CONCURRENT TIMERS (${subTimers.size})",
                        type = Click.Typography.captionUpper,
                        color = ClickColors.textSecondary,
                    )
                }

                items(subTimers, key = { it.id }) { timer ->
                    TimerBentoRow(
                        timer = timer,
                        nowElapsed = now,
                        viewModel = viewModel,
                        onDelete = { viewModel.deleteWithUndo(timer) },
                    )
                }
            }
        }

        // 5. Undo Notification Banner
        TactileUndoBanner(
            visible = deleted != null,
            message = stringResource(R.string.alarm_deleted_timer),
            subtitle = deleted?.label?.ifBlank { null } ?: "Timer removed",
            icon = SolarIcons.Trash,
            onUndo = { viewModel.undoDelete() },
            onDismiss = { viewModel.clearUndo() },
            modifier = Modifier.align(Alignment.BottomCenter),
            autoDismissSeconds = 3,
        )
    }
}

/**
 * Large Horological Hero Timer Dial Card (§3 Archetype 1 & 4).
 */
@Composable
private fun HeroTimerCard(
    timer: TimerEntity,
    nowElapsed: Long,
    viewModel: TimerViewModel,
) {
    val remaining = TimerMath.remaining(timer, nowElapsed).coerceAtLeast(0L)
    val progress = TimerMath.progress(timer, nowElapsed)
    val stateTag = when (timer.state) {
        TimerEntity.RUNNING -> stringResource(R.string.alarm_state_running)
        TimerEntity.PAUSED -> stringResource(R.string.alarm_state_paused)
        TimerEntity.EXPIRED -> stringResource(R.string.alarm_state_done)
        else -> ""
    }
    var dotMatrixMode by remember { mutableStateOf(false) }

    TactileCard(
        variant = TactileCardVariant.Standard,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (timer.label.isNotBlank()) {
                ClickText(
                    text = timer.label.uppercase(),
                    type = Click.Typography.captionUpper,
                    color = ClickColors.accent,
                )
            }

            // Circular Dial Progress (§3 Archetype 1)
            TimerRing(
                progress = progress,
                size = 220.dp,
                trackWidth = 10.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickPressable(
                            clickLabel = "Toggle display mode",
                            onClick = { dotMatrixMode = !dotMatrixMode },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (dotMatrixMode) {
                            DotMatrixTimeDisplay(
                                text = formatDuration(remaining),
                                dotSize = 3.dp,
                                dotSpacing = 1.5.dp,
                                digitSpacing = 3.5.dp,
                                activeColor = ClickColors.accent,
                            )
                        } else {
                            ClickText(
                                text = formatDuration(remaining),
                                type = Click.Typography.instrumentTimer.copy(size = 46.sp),
                                color = ClickColors.text,
                                tabular = true,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        ClickText(
                            text = stateTag.uppercase(),
                            type = Click.Typography.captionUpper,
                            color = if (timer.state == TimerEntity.EXPIRED) ClickColors.accent else ClickColors.textSecondary,
                        )
                    }
                }
            }

            // Timestamps below circular ring
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ClickText(
                    text = "Total ${formatDuration(timer.totalMillis)}",
                    type = Click.Typography.captionUpper,
                    color = ClickColors.textSecondary,
                )
                if (timer.state == TimerEntity.RUNNING) {
                    val endWall = System.currentTimeMillis() + remaining
                    ClickText(
                        text = "Ends at " + DateFormat.getTimeInstance(DateFormat.SHORT).format(endWall),
                        type = Click.Typography.captionUpper,
                        color = ClickColors.textSecondary,
                    )
                }
            }

            // Action Dock Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when (timer.state) {
                    TimerEntity.RUNNING -> {
                        TactileFab(
                            onClick = { viewModel.addMinute(timer) },
                            variant = TactileFabVariant.Surface,
                            size = 48.dp,
                            contentDescription = "Add 1 minute",
                        ) {
                            ClickText(text = "+1m", type = Click.Typography.captionUpper, color = ClickColors.text)
                        }

                        ButtonInButton(
                            text = stringResource(R.string.alarm_pause),
                            onClick = { viewModel.pause(timer) },
                            innerGlyph = {
                                ClickIcon(
                                    imageVector = SolarIcons.Pause,
                                    contentDescription = null,
                                    size = 18.dp,
                                    tint = Color.White,
                                )
                            },
                            innerDiscColor = ClickColors.accent,
                            outerContainerColor = ClickColors.surfaceRecessed,
                            modifier = Modifier.weight(1f),
                        )

                        TactileFab(
                            onClick = { viewModel.stop(timer) },
                            variant = TactileFabVariant.Surface,
                            size = 48.dp,
                            contentDescription = "Stop timer",
                        ) {
                            ClickIcon(
                                imageVector = SolarIcons.Stop,
                                contentDescription = null,
                                size = 20.dp,
                                tint = ClickColors.accent,
                            )
                        }
                    }
                    TimerEntity.PAUSED -> {
                        TactileFab(
                            onClick = { viewModel.addMinute(timer) },
                            variant = TactileFabVariant.Surface,
                            size = 48.dp,
                            contentDescription = "Add 1 minute",
                        ) {
                            ClickText(text = "+1m", type = Click.Typography.captionUpper, color = ClickColors.text)
                        }

                        ButtonInButton(
                            text = stringResource(R.string.alarm_resume),
                            onClick = { viewModel.resume(timer) },
                            innerGlyph = {
                                ClickIcon(
                                    imageVector = SolarIcons.Play,
                                    contentDescription = null,
                                    size = 18.dp,
                                    tint = Color.White,
                                )
                            },
                            innerDiscColor = ClickColors.accent,
                            outerContainerColor = ClickColors.surfaceRecessed,
                            modifier = Modifier.weight(1f),
                        )

                        TactileFab(
                            onClick = { viewModel.stop(timer) },
                            variant = TactileFabVariant.Surface,
                            size = 48.dp,
                            contentDescription = "Stop timer",
                        ) {
                            ClickIcon(
                                imageVector = SolarIcons.Stop,
                                contentDescription = null,
                                size = 20.dp,
                                tint = ClickColors.accent,
                            )
                        }
                    }
                    else -> {
                        ButtonInButton(
                            text = stringResource(R.string.alarm_stop),
                            onClick = { viewModel.stop(timer) },
                            innerGlyph = {
                                ClickIcon(
                                    imageVector = SolarIcons.Close,
                                    contentDescription = null,
                                    size = 18.dp,
                                    tint = Color.White,
                                )
                            },
                            innerDiscColor = ClickColors.accent,
                            outerContainerColor = ClickColors.surfaceRecessed,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Redesigned Bento Card for Concurrent Timers (§3 Archetype 3 & Neu-Minimalism).
 *
 * Architecture:
 * - 2-tier spacious layout: Text is uncrowded with ample breathing room.
 * - Tier 1: 52dp Circular TimerRing (round progress ring ONLY, zero linear sliders),
 *   bold 26sp countdown time, custom label, end-wall timestamp, and top-trailing delete disc button.
 * - Tier 2: Dedicated tactile action dock with +1m quick bump, wide state CTA (Pause/Resume/Dismiss),
 *   and stop/reset button.
 */
@Composable
private fun TimerBentoRow(
    timer: TimerEntity,
    nowElapsed: Long,
    viewModel: TimerViewModel,
    onDelete: () -> Unit = {},
) {
    val remaining = TimerMath.remaining(timer, nowElapsed).coerceAtLeast(0L)
    val progress = TimerMath.progress(timer, nowElapsed)
    val stateTag = when (timer.state) {
        TimerEntity.RUNNING -> stringResource(R.string.alarm_state_running)
        TimerEntity.PAUSED -> stringResource(R.string.alarm_state_paused)
        TimerEntity.EXPIRED -> stringResource(R.string.alarm_state_done)
        else -> ""
    }

    TactileCard(
        variant = TactileCardVariant.Standard,
        contentPadding = 16.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // ── Tier 1: Info & Display Row ──────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Circular TimerRing ONLY (round progress ring)
                TimerRing(
                    progress = progress,
                    size = 52.dp,
                    trackWidth = 4.5.dp,
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        ClickIcon(
                            imageVector = when (timer.state) {
                                TimerEntity.RUNNING -> SolarIcons.Hourglass
                                TimerEntity.PAUSED -> SolarIcons.Pause
                                else -> SolarIcons.Check
                            },
                            contentDescription = null,
                            size = 18.dp,
                            tint = if (timer.state == TimerEntity.PAUSED) ClickColors.textSecondary else ClickColors.accent,
                        )
                    }
                }

                // Middle: Uncrowded Time, Label, and Wall-clock details
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 14.dp, end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    // Header tag row: Label / ID + State Tag
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val labelText = if (timer.label.isNotBlank()) timer.label else "TIMER"
                        ClickText(
                            text = labelText.uppercase(),
                            type = Click.Typography.captionUpper.copy(size = 11.sp),
                            color = if (timer.label.isNotBlank()) ClickColors.accent else ClickColors.textSecondary,
                            maxLines = 1,
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(Click.Radius.pill))
                                .background(
                                    if (timer.state == TimerEntity.RUNNING) ClickColors.accent.copy(alpha = 0.12f)
                                    else ClickColors.surfaceRecessed
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            ClickText(
                                text = stateTag.uppercase(),
                                type = Click.Typography.captionUpper.copy(size = 9.sp),
                                color = if (timer.state == TimerEntity.RUNNING) ClickColors.accent else ClickColors.textTertiary,
                            )
                        }
                    }

                    // Bold Countdown Display
                    ClickText(
                        text = formatDuration(remaining),
                        type = Click.Typography.instrumentTimer.copy(size = 26.sp),
                        color = ClickColors.text,
                        tabular = true,
                        maxLines = 1,
                    )

                    // Timing context: Total duration + End wall-clock time
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ClickText(
                            text = "Total ${formatDuration(timer.totalMillis)}",
                            type = Click.Typography.body.copy(size = 12.sp),
                            color = ClickColors.textTertiary,
                            maxLines = 1,
                        )
                        if (timer.state == TimerEntity.RUNNING) {
                            val endWall = System.currentTimeMillis() + remaining
                            ClickText(
                                text = "· Ends " + DateFormat.getTimeInstance(DateFormat.SHORT).format(endWall),
                                type = Click.Typography.body.copy(size = 12.sp),
                                color = ClickColors.textSecondary,
                                maxLines = 1,
                            )
                        }
                    }
                }

                // Top-right: Tactile Delete Button
                TactileFab(
                    onClick = onDelete,
                    variant = TactileFabVariant.Surface,
                    size = 38.dp,
                    contentDescription = "Delete timer",
                ) {
                    ClickIcon(
                        imageVector = SolarIcons.Trash,
                        contentDescription = null,
                        size = 16.dp,
                        tint = ClickColors.textTertiary,
                    )
                }
            }

            // ── Tier 2: Dedicated Tactile Action Dock ────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // +1 Minute Quick Bump Pill
                val pillShape = RoundedCornerShape(Click.Radius.pill)
                Box(
                    modifier = Modifier
                        .weight(0.32f)
                        .height(38.dp)
                        .clip(pillShape)
                        .background(ClickColors.surfaceRecessed)
                        .border(1.dp, ClickColors.hairline, pillShape)
                        .clickPressable(
                            clickLabel = "Add 1 minute",
                            onClick = { viewModel.addMinute(timer) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        ClickIcon(
                            imageVector = SolarIcons.Add,
                            contentDescription = null,
                            size = 14.dp,
                            tint = ClickColors.text,
                        )
                        ClickText(
                            text = "1 MIN",
                            type = Click.Typography.captionUpper.copy(size = 11.sp),
                            color = ClickColors.text,
                        )
                    }
                }

                // Primary State Action CTA (Pause / Resume / Dismiss)
                when (timer.state) {
                    TimerEntity.RUNNING -> {
                        Box(
                            modifier = Modifier
                                .weight(0.48f)
                                .height(38.dp)
                                .clip(pillShape)
                                .background(ClickColors.surfaceElevated)
                                .border(1.dp, ClickColors.hairline, pillShape)
                                .clickPressable(
                                    clickLabel = "Pause timer",
                                    onClick = { viewModel.pause(timer) },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                ClickIcon(
                                    imageVector = SolarIcons.Pause,
                                    contentDescription = null,
                                    size = 15.dp,
                                    tint = ClickColors.accent,
                                )
                                ClickText(
                                    text = "PAUSE",
                                    type = Click.Typography.captionUpper.copy(size = 11.sp),
                                    color = ClickColors.text,
                                )
                            }
                        }

                        // Stop Action
                        Box(
                            modifier = Modifier
                                .weight(0.20f)
                                .height(38.dp)
                                .clip(pillShape)
                                .background(ClickColors.surfaceRecessed)
                                .border(1.dp, ClickColors.hairline, pillShape)
                                .clickPressable(
                                    clickLabel = "Stop timer",
                                    onClick = { viewModel.stop(timer) },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            ClickIcon(
                                imageVector = SolarIcons.Stop,
                                contentDescription = "Stop",
                                size = 16.dp,
                                tint = ClickColors.textSecondary,
                            )
                        }
                    }
                    TimerEntity.PAUSED -> {
                        Box(
                            modifier = Modifier
                                .weight(0.48f)
                                .height(38.dp)
                                .clip(pillShape)
                                .background(ClickColors.accent)
                                .clickPressable(
                                    clickLabel = "Resume timer",
                                    onClick = { viewModel.resume(timer) },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                ClickIcon(
                                    imageVector = SolarIcons.Play,
                                    contentDescription = null,
                                    size = 15.dp,
                                    tint = ClickColors.onAccent,
                                )
                                ClickText(
                                    text = "RESUME",
                                    type = Click.Typography.captionUpper.copy(size = 11.sp),
                                    color = ClickColors.onAccent,
                                )
                            }
                        }

                        // Stop Action
                        Box(
                            modifier = Modifier
                                .weight(0.20f)
                                .height(38.dp)
                                .clip(pillShape)
                                .background(ClickColors.surfaceRecessed)
                                .border(1.dp, ClickColors.hairline, pillShape)
                                .clickPressable(
                                    clickLabel = "Stop timer",
                                    onClick = { viewModel.stop(timer) },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            ClickIcon(
                                imageVector = SolarIcons.Stop,
                                contentDescription = "Stop",
                                size = 16.dp,
                                tint = ClickColors.textSecondary,
                            )
                        }
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .weight(0.68f)
                                .height(38.dp)
                                .clip(pillShape)
                                .background(ClickColors.accent)
                                .clickPressable(
                                    clickLabel = "Dismiss timer",
                                    onClick = { viewModel.stop(timer) },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                ClickIcon(
                                    imageVector = SolarIcons.Check,
                                    contentDescription = null,
                                    size = 16.dp,
                                    tint = ClickColors.onAccent,
                                )
                                ClickText(
                                    text = "DISMISS",
                                    type = Click.Typography.captionUpper.copy(size = 11.sp),
                                    color = ClickColors.onAccent,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
