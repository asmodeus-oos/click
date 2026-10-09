package com.click.ui.stopwatch

import android.content.Intent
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.click.R
import com.click.icon.ClickIcon
import com.click.icon.SolarIcons
import com.click.nav.ClickTab
import com.click.nav.clickPressable
import com.click.stopwatch.StopwatchMath
import com.click.ui.components.ButtonInButton
import com.click.ui.components.ClickDiscButton
import com.click.ui.components.DotMatrixTimeDisplay
import com.click.ui.components.TactileCard
import com.click.ui.components.TactileCardVariant
import com.click.ui.rememberAppLocale
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickText
import com.click.ui.timer.TimerRing
import java.util.Locale

/**
 * Stopwatch: Monotonic sub-second precision horology, 60-second instrument dial,
 * tactile Button-in-Button primary CTA, LED Dot-Matrix vs Crisp Geometric typography,
 * and high-contrast Laps bento list with best/worst highlighting.
 *
 * Visual decision tracing to Pinterest Design Skill:
 * - §3 Archetype 1: Tactile Chrono-Scrubber (accent needles, instrument dial, perimeter LED dots)
 * - §3 Archetype 2: Specular rim lighting, solid tactile planes, OLED dark palette
 * - §3 Archetype 3: Warm champagne ivory canvas (#FAF6F2 default light mode)
 * - §3 Archetype 4: Button-in-Button nested CTA architecture with spring press scale
 * - §3 Archetype 5: Equalizer tactile lap meters with best/worst chromatic badges
 * - §4 Tokens: Radii scale, ClickMotion springs, tabular typography
 */
@Composable
fun StopwatchScreen(
    viewModel: StopwatchViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val total by viewModel.tick.collectAsStateWithLifecycle()
    val laps by viewModel.laps.collectAsStateWithLifecycle()
    val showHundredths by viewModel.showHundredths.collectAsStateWithLifecycle()
    val locale = rememberAppLocale()

    val running = state.running
    val isReset = !running && total == 0L && laps.isEmpty()
    val isDark = ClickColors.isDark

    val split = remember(total, showHundredths) {
        StopwatchMath.splitTime(total, showHundredths)
    }

    val durations = remember(laps) { laps.map { it.lapMillis } }
    val fastest = remember(durations) { StopwatchMath.fastestIndex(durations) }
    val slowest = remember(durations) { StopwatchMath.slowestIndex(durations) }

    var dotMatrixMode by remember { mutableStateOf(false) }

    // Best/worst highlight colors per design tokens
    val bestColor = if (isDark) Click.Accent.neonLime else Color(0xFF15803D)
    val bestBg = if (isDark) Click.Accent.neonLime.copy(alpha = 0.16f) else Color(0xFF15803D).copy(alpha = 0.12f)
    val worstColor = Click.Accent.vermilion
    val worstBg = Click.Accent.vermilion.copy(alpha = 0.16f)

    val reversedLaps = remember(laps) { laps.asReversed() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = Click.Space.screenPad),
        contentPadding = PaddingValues(
            top = 76.dp,
            bottom = Click.Component.dockHeight + Click.Component.dockMarginBottom + 40.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Share action disc button (PII-free)
        if (total > 0L || laps.isNotEmpty()) {
            item(key = "share_action") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val shareTitle = stringResource(R.string.alarm_share)
                    val shareBody = remember(total, laps, showHundredths) {
                        buildString {
                            append("Click Stopwatch: ")
                            append(StopwatchMath.formatDuration(total, showHundredths))
                            append("\n\n")
                            if (laps.isNotEmpty()) {
                                append("Laps (${laps.size}):\n")
                                laps.sortedBy { it.lapNumber }.forEach { lap ->
                                    append("Lap ${lap.lapNumber}: ")
                                    append(StopwatchMath.formatDuration(lap.lapMillis, showHundredths))
                                    append("  (Total: ")
                                    append(StopwatchMath.formatDuration(lap.totalMillis, showHundredths))
                                    append(")\n")
                                }
                            }
                        }.trim()
                    }

                    ClickDiscButton(
                        size = 36.dp,
                        clickLabel = shareTitle,
                        onClick = {
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, shareBody)
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, shareTitle))
                        },
                    ) {
                        ClickIcon(
                            imageVector = SolarIcons.Share,
                            contentDescription = shareTitle,
                            tint = ClickColors.textSecondary,
                            size = 18.dp,
                        )
                    }
                }
            }
        }

        // ── Hero Chronometer Dial ──────────────────────────────────────
        item(key = "chronometer_dial") {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                val dialProgress = ((total % 60_000L).toFloat() / 60_000f).coerceIn(0f, 1f)
                TimerRing(
                    progress = dialProgress,
                    size = 260.dp,
                    trackWidth = 10.dp,
                    animated = false, // Monotonic continuous 60fps tracking without spring oscillation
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
                        if (dotMatrixMode) {
                            DotMatrixTimeDisplay(
                                text = split.formatted,
                                dotSize = 3.2.dp,
                                dotSpacing = 1.6.dp,
                                digitSpacing = 5.dp,
                                activeColor = ClickColors.accent,
                            )
                        } else {
                            SelectionContainer {
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    // Main MM:SS in Hero Instrument size
                                    ClickText(
                                        text = "${split.minutes}:${split.seconds}",
                                        type = Click.Typography.heroClock.copy(size = 52.sp),
                                        color = ClickColors.text,
                                        tabular = true,
                                    )
                                    // Precision sub-seconds (.SS / .S) in distinct accent tone
                                    ClickText(
                                        text = ".${split.subSeconds}",
                                        type = Click.Typography.instrumentTimer.copy(size = 30.sp),
                                        color = ClickColors.accent,
                                        tabular = true,
                                        modifier = Modifier.padding(bottom = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── Tactile Readout Mode & Precision Switchers ─────────────────
        item(key = "readout_switchers") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Mode switcher: LED Matrix vs Crisp Sans
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Click.Radius.pill))
                        .background(ClickColors.surfaceCard)
                        .border(
                            width = 1.dp,
                            color = ClickColors.hairline,
                            shape = RoundedCornerShape(Click.Radius.pill),
                        )
                        .clickPressable(
                            clickLabel = "Toggle LED dot matrix",
                            onClick = { dotMatrixMode = !dotMatrixMode },
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (dotMatrixMode) ClickColors.accent else ClickColors.textTertiary),
                    )
                    ClickText(
                        text = if (dotMatrixMode) "LED MATRIX" else "CRISP SANS",
                        type = Click.Typography.captionUpper,
                        color = if (dotMatrixMode) ClickColors.accent else ClickColors.textSecondary,
                    )
                }

                // Precision switcher: Hundredths vs Tenths
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Click.Radius.pill))
                        .background(ClickColors.surfaceCard)
                        .border(
                            width = 1.dp,
                            color = ClickColors.hairline,
                            shape = RoundedCornerShape(Click.Radius.pill),
                        )
                        .clickPressable(
                            clickLabel = "Toggle precision hundredths",
                            onClick = { viewModel.toggleHundredths() },
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (showHundredths) ClickColors.accent else ClickColors.textTertiary),
                    )
                    ClickText(
                        text = if (showHundredths) "0.01s" else "0.1s",
                        type = Click.Typography.captionUpper,
                        color = if (showHundredths) ClickColors.accent else ClickColors.textSecondary,
                    )
                }
            }
        }

        // ── Primary Actions (Button-in-Button CTA) ──────────────────────
        item(key = "primary_actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when {
                    isReset -> {
                        ButtonInButton(
                            text = stringResource(R.string.alarm_start).uppercase(locale),
                            onClick = { viewModel.start() },
                            innerGlyph = {
                                ClickIcon(
                                    imageVector = SolarIcons.Play,
                                    contentDescription = null,
                                    tint = ClickColors.onAccent,
                                    size = 20.dp,
                                )
                            },
                            innerDiscColor = ClickColors.accent,
                            outerContainerColor = ClickColors.surfaceCard,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    running -> {
                        // Secondary Disc Button: LAP
                        ClickDiscButton(
                            size = Click.Component.buttonHeight, // 56.dp
                            onClick = { viewModel.lap() },
                            clickLabel = stringResource(R.string.alarm_lap),
                        ) {
                            ClickIcon(
                                imageVector = SolarIcons.Flag,
                                contentDescription = stringResource(R.string.alarm_lap),
                                tint = ClickColors.text,
                                size = 22.dp,
                            )
                        }

                        // Primary Button-in-Button: PAUSE
                        ButtonInButton(
                            text = stringResource(R.string.alarm_pause).uppercase(locale),
                            onClick = { viewModel.pause() },
                            innerGlyph = {
                                ClickIcon(
                                    imageVector = SolarIcons.Pause,
                                    contentDescription = null,
                                    tint = ClickColors.onAccent,
                                    size = 20.dp,
                                )
                            },
                            innerDiscColor = ClickColors.accent,
                            outerContainerColor = ClickColors.surfaceCard,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    else -> {
                        // Secondary Disc Button: RESET
                        ClickDiscButton(
                            size = Click.Component.buttonHeight, // 56.dp
                            onClick = { viewModel.reset() },
                            clickLabel = stringResource(R.string.alarm_reset),
                        ) {
                            ClickIcon(
                                imageVector = SolarIcons.Restart,
                                contentDescription = stringResource(R.string.alarm_reset),
                                tint = ClickColors.textSecondary,
                                size = 22.dp,
                            )
                        }

                        // Primary Button-in-Button: RESUME
                        ButtonInButton(
                            text = stringResource(R.string.alarm_resume).uppercase(locale),
                            onClick = { viewModel.start() },
                            innerGlyph = {
                                ClickIcon(
                                    imageVector = SolarIcons.Play,
                                    contentDescription = null,
                                    tint = ClickColors.onAccent,
                                    size = 20.dp,
                                )
                            },
                            innerDiscColor = ClickColors.accent,
                            outerContainerColor = ClickColors.surfaceCard,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // ── Laps Bento Section ─────────────────────────────────────────
        item(key = "laps_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ClickText(
                        text = stringResource(R.string.alarm_laps).uppercase(locale),
                        type = Click.Typography.captionUpper,
                        color = ClickColors.accent,
                    )
                    if (laps.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(3.dp)
                                .clip(CircleShape)
                                .background(ClickColors.textTertiary),
                        )
                        ClickText(
                            text = "${laps.size} RECORDED",
                            type = Click.Typography.captionUpper,
                            color = ClickColors.textTertiary,
                        )
                    }
                }
            }
        }

        if (laps.isEmpty()) {
            // Empty State Card
            item(key = "empty_laps_card") {
                TactileCard(
                    variant = TactileCardVariant.Standard,
                    cornerRadius = Click.Radius.card,
                    contentPadding = 20.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ClickColors.surfaceRecessed),
                            contentAlignment = Alignment.Center,
                        ) {
                            ClickIcon(
                                imageVector = SolarIcons.Flag,
                                contentDescription = null,
                                tint = ClickColors.textTertiary,
                                size = 22.dp,
                            )
                        }
                        Column {
                            ClickText(
                                text = "NO LAPS RECORDED",
                                type = Click.Typography.cardHeader,
                                color = ClickColors.textSecondary,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            ClickText(
                                text = "Tap LAP while running to capture splits",
                                type = Click.Typography.body,
                                color = ClickColors.textTertiary,
                            )
                        }
                    }
                }
            }
        } else {
            // Laps Items (Descending order: newest lap at top for zero-scroll visibility)
            items(reversedLaps, key = { it.id }) { lap ->
                val originalIndex = lap.lapNumber - 1
                val isFastest = originalIndex == fastest
                val isSlowest = originalIndex == slowest

                TactileCard(
                    variant = TactileCardVariant.Standard,
                    cornerRadius = Click.Radius.compact, // 20.dp squircle
                    contentPadding = 14.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        // Left: Tactile Equalizer Meter (Archetype 5) + Lap number + Tag
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            // 3-bar Tactile Equalizer Lap Meter
                            val meterColor = when {
                                isFastest -> bestColor
                                isSlowest -> worstColor
                                else -> ClickColors.textTertiary.copy(alpha = 0.35f)
                            }
                            val h1 = if (isFastest) 14.dp else if (isSlowest) 6.dp else 8.dp
                            val h2 = if (isFastest) 20.dp else if (isSlowest) 16.dp else 12.dp
                            val h3 = if (isFastest) 16.dp else if (isSlowest) 8.dp else 10.dp

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 3.dp, height = h1)
                                        .clip(RoundedCornerShape(1.dp))
                                        .background(meterColor),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(width = 3.dp, height = h2)
                                        .clip(RoundedCornerShape(1.dp))
                                        .background(meterColor),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(width = 3.dp, height = h3)
                                        .clip(RoundedCornerShape(1.dp))
                                        .background(meterColor),
                                )
                            }

                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    ClickText(
                                        text = stringResource(R.string.alarm_lap) +
                                            " " + String.format(Locale.US, "%02d", lap.lapNumber),
                                        type = Click.Typography.cardHeader,
                                        color = ClickColors.text,
                                    )

                                    if (isFastest) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(Click.Radius.pill))
                                                .background(bestBg)
                                                .border(
                                                    width = 1.dp,
                                                    color = bestColor.copy(alpha = 0.40f),
                                                    shape = RoundedCornerShape(Click.Radius.pill),
                                                )
                                                .padding(horizontal = 7.dp, vertical = 2.dp),
                                        ) {
                                            ClickText(
                                                text = stringResource(R.string.alarm_fastest).uppercase(locale),
                                                type = Click.Typography.captionUpper.copy(size = 9.sp),
                                                color = bestColor,
                                            )
                                        }
                                    } else if (isSlowest) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(Click.Radius.pill))
                                                .background(worstBg)
                                                .border(
                                                    width = 1.dp,
                                                    color = worstColor.copy(alpha = 0.40f),
                                                    shape = RoundedCornerShape(Click.Radius.pill),
                                                )
                                                .padding(horizontal = 7.dp, vertical = 2.dp),
                                        ) {
                                            ClickText(
                                                text = stringResource(R.string.alarm_slowest).uppercase(locale),
                                                type = Click.Typography.captionUpper.copy(size = 9.sp),
                                                color = worstColor,
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))
                                ClickText(
                                    text = "TOTAL " + StopwatchMath.formatDuration(lap.totalMillis, showHundredths),
                                    type = Click.Typography.captionUpper,
                                    color = ClickColors.textTertiary,
                                    tabular = true,
                                )
                            }
                        }

                        // Right: Lap split duration + delta from previous lap
                        Column(
                            horizontalAlignment = Alignment.End,
                        ) {
                            ClickText(
                                text = StopwatchMath.formatDuration(lap.lapMillis, showHundredths),
                                type = Click.Typography.cardHeader,
                                color = when {
                                    isFastest -> bestColor
                                    isSlowest -> worstColor
                                    else -> ClickColors.text
                                },
                                tabular = true,
                            )

                            // Delta calculation from previous lap
                            val previousLap = laps.getOrNull(originalIndex - 1)
                            if (previousLap != null) {
                                val delta = lap.lapMillis - previousLap.lapMillis
                                Spacer(modifier = Modifier.height(2.dp))
                                ClickText(
                                    text = StopwatchMath.formatDelta(delta),
                                    type = Click.Typography.captionUpper,
                                    color = if (delta < 0) bestColor else ClickColors.textTertiary,
                                    tabular = true,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
