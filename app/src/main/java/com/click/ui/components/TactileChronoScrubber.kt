package com.click.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.click.nav.clickPressable
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickFx
import com.click.ui.theme.ClickText
import com.click.ui.theme.SwitzerFamily
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Tactile Chrono-Scrubber Ruler (Pinterest Archetype 1 Master Reference).
 *
 * Physical 24h horizontal instrument timeline:
 * - Continuous tick ruler: alternating 11dp minor ticks and 22dp major ticks
 * - Instrument needle: bright vermilion (#FF5500) with rounded cap & indicator pin
 * - Active range wash: semi-transparent wash spanning between base and current offset
 * - 1:1 drag scrubbing with haptic tick cadence
 * - Reset-to-now pill button
 */
@Composable
fun TactileChronoScrubber(
    currentOffsetMinutes: Int,
    onOffsetChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
    activeNeedleColor: Color = ClickColors.accent,
) {
    val haptics = LocalHapticFeedback.current
    var scrubDragPx by remember { mutableFloatStateOf(0f) }
    var lastHapticDetent by remember { mutableIntStateOf(currentOffsetMinutes / 30) }
    val isDark = ClickColors.isDark

    val cardShape = RoundedCornerShape(Click.Radius.card) // 32.dp
    val cardBg = if (isDark) Click.Dark.surfaceCard else Click.Light.surfaceCard
    val rimColor = if (isDark) {
        Color.White.copy(alpha = Click.SpecularRim.darkStrength)
    } else {
        Color.White.copy(alpha = Click.SpecularRim.lightStrength)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(cardBg)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(rimColor, Color.Transparent),
                ),
                shape = cardShape,
            )
            .padding(horizontal = 18.dp, vertical = 14.dp),
    ) {
        // Top Header Row with Scrub Status & Reset Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(activeNeedleColor),
                )
                ClickText(
                    text = if (currentOffsetMinutes == 0) {
                        "LIVE CHRONO-SCRUBBER"
                    } else {
                        val sign = if (currentOffsetMinutes > 0) "+" else "−"
                        val h = abs(currentOffsetMinutes) / 60
                        val m = abs(currentOffsetMinutes) % 60
                        "OFFSET: $sign${h}H ${m}M"
                    },
                    type = Click.Typography.captionUpper,
                    color = if (currentOffsetMinutes == 0) activeNeedleColor else ClickColors.textSecondary,
                )
            }

            if (currentOffsetMinutes != 0) {
                Box(
                    modifier = Modifier
                        .height(26.dp)
                        .clip(RoundedCornerShape(9999.dp))
                        .background(activeNeedleColor.copy(alpha = 0.14f))
                        .border(
                            1.dp,
                            activeNeedleColor.copy(alpha = 0.40f),
                            RoundedCornerShape(9999.dp),
                        )
                        .clickPressable(
                            role = Role.Button,
                            clickLabel = "Reset Timeline",
                            onClick = {
                                ClickFx.perform(haptics, Click.Feedback.COMMIT)
                                onOffsetChanged(0)
                            },
                        )
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = "RESET TO NOW",
                        style = TextStyle(
                            color = activeNeedleColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = SwitzerFamily,
                            letterSpacing = 0.5.sp,
                        ),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Time Scale Callout Markers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            ClickText(text = "NOW", type = Click.Typography.captionUpper, color = ClickColors.textSecondary)
            ClickText(text = "+6H", type = Click.Typography.captionUpper, color = ClickColors.textSecondary)
            ClickText(text = "+12H", type = Click.Typography.captionUpper, color = ClickColors.textSecondary)
            ClickText(text = "+18H", type = Click.Typography.captionUpper, color = ClickColors.textSecondary)
            ClickText(text = "+24H", type = Click.Typography.captionUpper, color = ClickColors.textSecondary)
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Canvas Ruler with Ticks, Range Wash, and Needles
        val tickTrackColor = ClickColors.text.copy(alpha = 0.20f)
        val centerAnchorColor = ClickColors.text.copy(alpha = 0.40f)
        val activeFillColor = activeNeedleColor.copy(alpha = 0.18f)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDrag = { change, dragAmount ->
                            change.consume()
                            scrubDragPx += dragAmount.x
                            // 100px drag = 60 minutes
                            val deltaMinutes = (dragAmount.x / 2.5f).roundToInt()
                            if (deltaMinutes != 0) {
                                val newOffset = (currentOffsetMinutes + deltaMinutes).coerceIn(-720, 720)
                                if (newOffset != currentOffsetMinutes) {
                                    val currentDetent = newOffset / 30
                                    if (currentDetent != lastHapticDetent) {
                                        lastHapticDetent = currentDetent
                                        ClickFx.perform(haptics, Click.Feedback.TICK)
                                    }
                                    onOffsetChanged(newOffset)
                                }
                            }
                        },
                    )
                },
        ) {
            val width = size.width
            val height = size.height
            val totalTicks = 48 // Each tick = 30 minutes over 24h
            val tickStep = width / totalTicks

            // 1. Draw Active Range Wash Span
            val centerRatio = 0.5f + (currentOffsetMinutes.toFloat() / (24f * 60f))
            val currentIndicatorX = (centerRatio * width).coerceIn(12f, width - 12f)
            val baseIndicatorX = 0.5f * width

            val leftX = minOf(baseIndicatorX, currentIndicatorX)
            val rightX = maxOf(baseIndicatorX, currentIndicatorX)

            if (rightX > leftX + 2f) {
                drawRect(
                    color = activeFillColor,
                    topLeft = Offset(leftX, height * 0.20f),
                    size = Size(rightX - leftX, height * 0.60f),
                )
            }

            // 2. Draw Ruler Ticks (alternating 11dp and 22dp)
            val majorTickHeight = 22.dp.toPx()
            val minorTickHeight = 11.dp.toPx()
            val majorTickStroke = 1.5.dp.toPx()
            val minorTickStroke = 1.dp.toPx()
            val halfHeight = height / 2f
            val yStartMajor = halfHeight - majorTickHeight / 2f
            val yEndMajor = halfHeight + majorTickHeight / 2f
            val yStartMinor = halfHeight - minorTickHeight / 2f
            val yEndMinor = halfHeight + minorTickHeight / 2f

            for (i in 0..totalTicks) {
                val x = i * tickStep
                val isMajor = i % 4 == 0
                val tickStroke = if (isMajor) majorTickStroke else minorTickStroke
                val yStart = if (isMajor) yStartMajor else yStartMinor
                val yEnd = if (isMajor) yEndMajor else yEndMinor

                val isWithinActiveSpan = x in leftX..rightX
                drawLine(
                    color = if (isWithinActiveSpan) activeNeedleColor.copy(alpha = 0.65f) else tickTrackColor,
                    start = Offset(x, yStart),
                    end = Offset(x, yEnd),
                    strokeWidth = tickStroke,
                    cap = StrokeCap.Round,
                )
            }

            // 3. Draw Center / Base Anchor Tick
            drawLine(
                color = centerAnchorColor,
                start = Offset(baseIndicatorX, height * 0.15f),
                end = Offset(baseIndicatorX, height * 0.85f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )

            // 4. Draw Indicator Needle with Accent Glow
            drawNeedle(x = currentIndicatorX, height = height, color = activeNeedleColor)
        }
    }
}

private fun DrawScope.drawNeedle(x: Float, height: Float, color: Color) {
    // Vertical indicator line
    drawLine(
        color = color,
        start = Offset(x, height * 0.08f),
        end = Offset(x, height * 0.92f),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round,
    )
    // Top Glowing Indicator Pin Head
    drawCircle(
        color = color,
        radius = 4.5.dp.toPx(),
        center = Offset(x, height * 0.12f),
    )
}
