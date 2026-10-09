package com.click.ui.bedtime

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.click.bedtime.BedtimeMath
import com.click.ui.formatHourMinute
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickFx
import com.click.ui.theme.ClickText
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Physical-Digital Tactile 24-Hour Sleep Chrono-Dial.
 *
 * Designed from Braun / Dieter Rams horological instrumentation:
 * - 24-hour circular tick ring with distinct major and minor detents.
 * - Glowing active sleep range arc between bedtime and wake time.
 * - Draggable tactile disc handles for Bedtime (Moon) and Wake (Sun).
 * - Haptic detent feedback on every 15-minute adjustment.
 */
@Composable
fun TactileSleepChronoDial(
    bedHour: Int,
    bedMinute: Int,
    wakeHour: Int,
    wakeMinute: Int,
    targetSleepHours: Float,
    use24h: Boolean,
    onBedtimeChanged: (Int, Int) -> Unit,
    onWakeTimeChanged: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    dialSize: Dp = 300.dp,
) {
    val haptics = LocalHapticFeedback.current
    val isDark = ClickColors.isDark

    // Track which handle is being dragged (0 = none, 1 = bed, 2 = wake)
    var dragHandle by remember { mutableIntStateOf(0) }
    var lastHapticMinute by remember { mutableIntStateOf(-1) }

    val sleepDuration = BedtimeMath.sleepDurationMinutes(bedHour, bedMinute, wakeHour, wakeMinute)
    val sleepDurationFormatted = BedtimeMath.formatSleepDurationShort(sleepDuration)
    val goalDelta = BedtimeMath.sleepGoalDeltaMinutes(sleepDuration, targetSleepHours)

    val bedTimeStr = formatHourMinute(bedHour, bedMinute, use24h)
    val wakeTimeStr = formatHourMinute(wakeHour, wakeMinute, use24h)

    val bedAngle = BedtimeMath.angleForTime(bedHour, bedMinute)
    val wakeAngle = BedtimeMath.angleForTime(wakeHour, wakeMinute)

    // Palette tokens: Dynamic horological accent & nocturnal sleep arc
    val tickMajorColor = if (isDark) Color.White.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.30f)
    val tickMinorColor = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.10f)
    val trackBgColor = if (isDark) Color(0xFF14181F) else Color(0xFFE8E2D9)
    val bedPinColor = Color(0xFF282C40) // Deep nocturnal obsidian
    val wakePinColor = ClickColors.accent // Dynamic app accent
    val vermilionGlow = ClickColors.accent
    val amberGlow = ClickColors.accentGlow

    Box(
        modifier = modifier.size(dialSize),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val radius = (size.width.coerceAtMost(size.height) / 2f) - 36f

                            // Compute handle center coordinates
                            val bedRad = Math.toRadians((bedAngle - 90f).toDouble())
                            val bedX = cx + radius * cos(bedRad).toFloat()
                            val bedY = cy + radius * sin(bedRad).toFloat()

                            val wakeRad = Math.toRadians((wakeAngle - 90f).toDouble())
                            val wakeX = cx + radius * cos(wakeRad).toFloat()
                            val wakeY = cy + radius * sin(wakeRad).toFloat()

                            val distBed = hypot(offset.x - bedX, offset.y - bedY)
                            val distWake = hypot(offset.x - wakeX, offset.y - wakeY)

                            // Hit radius 48dp (approx 120px)
                            val hitThreshold = 120f
                            dragHandle = when {
                                distBed <= hitThreshold && distBed <= distWake -> 1
                                distWake <= hitThreshold -> 2
                                else -> 0
                            }
                        },
                        onDrag = { change, _ ->
                            if (dragHandle == 0) return@detectDragGestures
                            change.consume()
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val angle = BedtimeMath.touchToAngle(change.position.x, change.position.y, cx, cy)
                            val (h, m) = BedtimeMath.timeForAngle(angle, snapMinutes = 5)

                            if (m != lastHapticMinute) {
                                if (m % 15 == 0) {
                                    ClickFx.perform(haptics, Click.Feedback.SNAP)
                                } else {
                                    ClickFx.perform(haptics, Click.Feedback.TICK)
                                }
                                lastHapticMinute = m
                            }

                            if (dragHandle == 1) {
                                onBedtimeChanged(h, m)
                            } else if (dragHandle == 2) {
                                onWakeTimeChanged(h, m)
                            }
                        },
                        onDragEnd = {
                            dragHandle = 0
                            lastHapticMinute = -1
                        },
                        onDragCancel = {
                            dragHandle = 0
                            lastHapticMinute = -1
                        },
                    )
                },
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val dialRadius = (size.width.coerceAtMost(size.height) / 2f) - 28f
            val handleTrackRadius = dialRadius

            // 1. Draw 24-hour background tick ruler (precomputed static unit vectors)
            for (i in 0 until TOTAL_TICKS) {
                val tick = PRECOMPUTED_TICKS[i]
                val color = if (tick.isMajorHour) tickMajorColor else tickMinorColor

                val rOuter = dialRadius - 4f
                val rInner = rOuter - tick.tickLength

                val startX = cx + rOuter * tick.cosVal
                val startY = cy + rOuter * tick.sinVal
                val endX = cx + rInner * tick.cosVal
                val endY = cy + rInner * tick.sinVal

                drawLine(
                    color = color,
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = tick.strokeWidth,
                    cap = StrokeCap.Round,
                )
            }

            // 2. Draw circular track guide
            drawCircle(
                color = trackBgColor,
                radius = handleTrackRadius,
                center = Offset(cx, cy),
                style = Stroke(width = 12f),
            )

            // 3. Draw active sleep range arc in Warm Vermilion / Amber Glow
            var sweepAngle = wakeAngle - bedAngle
            if (sweepAngle < 0f) sweepAngle += 360f

            val arcRect = Size(handleTrackRadius * 2, handleTrackRadius * 2)
            val arcTopLeft = Offset(cx - handleTrackRadius, cy - handleTrackRadius)

            // Outer diffused ambient bloom glow (Warm Amber/Vermilion)
            drawArc(
                brush = Brush.sweepGradient(
                    0.0f to vermilionGlow.copy(alpha = 0.30f),
                    0.5f to amberGlow.copy(alpha = 0.35f),
                    1.0f to vermilionGlow.copy(alpha = 0.30f),
                    center = Offset(cx, cy),
                ),
                startAngle = bedAngle - 90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcRect,
                style = Stroke(width = 30f, cap = StrokeCap.Round),
            )

            // Mid-layer warm intensity arc
            drawArc(
                brush = Brush.sweepGradient(
                    0.0f to vermilionGlow.copy(alpha = 0.70f),
                    0.5f to amberGlow.copy(alpha = 0.85f),
                    1.0f to vermilionGlow.copy(alpha = 0.70f),
                    center = Offset(cx, cy),
                ),
                startAngle = bedAngle - 90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcRect,
                style = Stroke(width = 16f, cap = StrokeCap.Round),
            )

            // Sharp illuminated core arc in warm vermilion to amber
            drawArc(
                brush = Brush.sweepGradient(
                    0.0f to vermilionGlow,
                    0.5f to amberGlow,
                    1.0f to vermilionGlow,
                    center = Offset(cx, cy),
                ),
                startAngle = bedAngle - 90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcRect,
                style = Stroke(width = 8f, cap = StrokeCap.Round),
            )

            // 4. Draw tactile dual pins (Bedtime Moon Pin & Wake-up Sun Pin)
            drawHandle(
                cx = cx,
                cy = cy,
                radius = handleTrackRadius,
                angleDeg = bedAngle,
                fillColor = bedPinColor,
                iconType = HandleIcon.MOON,
                isDragging = dragHandle == 1,
            )

            drawHandle(
                cx = cx,
                cy = cy,
                radius = handleTrackRadius,
                angleDeg = wakeAngle,
                fillColor = wakePinColor,
                iconType = HandleIcon.SUN,
                isDragging = dragHandle == 2,
            )
        }

        // 5. Center Information Cluster
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ClickText(
                text = "SLEEP TIME",
                type = Click.Typography.captionUpper,
                color = ClickColors.textMuted,
            )
            Spacer(Modifier.height(4.dp))
            ClickText(
                text = sleepDurationFormatted,
                type = Click.Typography.headline.copy(size = 32.sp),
                color = ClickColors.text,
            )
            Spacer(Modifier.height(4.dp))
            ClickText(
                text = "$bedTimeStr  —  $wakeTimeStr",
                type = Click.Typography.body,
                color = ClickColors.textSecondary,
            )
            Spacer(Modifier.height(6.dp))

            // Ultradian 90-minute sleep cycle indicator
            val isOptimalCycle = BedtimeMath.isOptimalCycleWake(sleepDuration)
            val cycleText = BedtimeMath.formatSleepCycles(sleepDuration)
            val cycleColor = if (isOptimalCycle) Color(0xFF10B981) else Color(0xFFF59E0B)

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(cycleColor.copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center,
            ) {
                ClickText(
                    text = cycleText,
                    type = Click.Typography.captionUpper.copy(size = 9.sp),
                    color = cycleColor,
                )
            }
        }
    }
}

private enum class HandleIcon { MOON, SUN }

private fun DrawScope.drawHandle(
    cx: Float,
    cy: Float,
    radius: Float,
    angleDeg: Float,
    fillColor: Color,
    iconType: HandleIcon,
    isDragging: Boolean,
) {
    val rad = Math.toRadians((angleDeg - 90f).toDouble())
    val hx = cx + radius * cos(rad).toFloat()
    val hy = cy + radius * sin(rad).toFloat()
    val discRadius = if (isDragging) 22f else 18f

    // Ambient shadow
    drawCircle(
        color = Color.Black.copy(alpha = 0.35f),
        radius = discRadius + 4f,
        center = Offset(hx, hy + 2f),
    )

    // Outer tactile disc body
    drawCircle(
        color = fillColor,
        radius = discRadius,
        center = Offset(hx, hy),
    )

    // Specular top rim highlight
    drawCircle(
        color = Color.White.copy(alpha = 0.40f),
        radius = discRadius,
        center = Offset(hx, hy),
        style = Stroke(width = 2f),
    )

    // Inner icon representation
    if (iconType == HandleIcon.MOON) {
        // Warm amber crescent moon silhouette on nocturnal pin
        drawCircle(
            color = Color(0xFFFFB300),
            radius = discRadius * 0.48f,
            center = Offset(hx, hy),
        )
        drawCircle(
            color = fillColor,
            radius = discRadius * 0.44f,
            center = Offset(hx + 3.5f, hy - 2f),
        )
    } else {
        // Radiant sun center disc and rays on vermilion pin
        drawCircle(
            color = Color.White,
            radius = discRadius * 0.34f,
            center = Offset(hx, hy),
        )
        // 4 cardinal mini rays (zero dynamic trig or object allocations)
        val r0 = discRadius * 0.45f
        val r1 = discRadius * 0.68f
        var rayIdx = 0
        while (rayIdx < CARDINAL_RAY_DELTAS.size) {
            val dx = CARDINAL_RAY_DELTAS[rayIdx++]
            val dy = CARDINAL_RAY_DELTAS[rayIdx++]
            drawLine(
                color = Color.White,
                start = Offset(hx + r0 * dx, hy + r0 * dy),
                end = Offset(hx + r1 * dx, hy + r1 * dy),
                strokeWidth = 2f,
                cap = StrokeCap.Round,
            )
        }
    }
}

private const val TOTAL_TICKS = 96

private class PrecomputedTick(
    val cosVal: Float,
    val sinVal: Float,
    val tickLength: Float,
    val strokeWidth: Float,
    val isMajorHour: Boolean,
)

private val CARDINAL_RAY_DELTAS = floatArrayOf(
    1f, 0f,   // 0 deg
    0f, 1f,   // 90 deg
    -1f, 0f,  // 180 deg
    0f, -1f,  // 270 deg
)

private val PRECOMPUTED_TICKS: Array<PrecomputedTick> = Array(TOTAL_TICKS) { i ->
    val tickAngleDeg = (i.toFloat() / TOTAL_TICKS.toFloat()) * 360f
    val rad = Math.toRadians((tickAngleDeg - 90f).toDouble())
    val isMajorHour = (i % 4 == 0)
    val isQuarterDay = (i % 24 == 0)
    val tickLength = if (isQuarterDay) 14f else if (isMajorHour) 9f else 5f
    val strokeWidth = if (isQuarterDay) 2.2f else if (isMajorHour) 1.5f else 1.0f
    PrecomputedTick(
        cosVal = cos(rad).toFloat(),
        sinVal = sin(rad).toFloat(),
        tickLength = tickLength,
        strokeWidth = strokeWidth,
        isMajorHour = isMajorHour,
    )
}
