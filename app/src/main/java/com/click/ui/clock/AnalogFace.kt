package com.click.ui.clock

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.click.ui.theme.LocalPalette
import java.time.ZonedDateTime
import kotlin.math.cos
import kotlin.math.sin

/**
 * Analog face sharing the dial hand language (§4 rotate family — here hands
 * are state-driven; time itself is the animation). 60 minor ticks, 12
 * majors, short heavy hour hand, long light minute hand, amber second hand.
 */
@Composable
fun AnalogFace(
    time: ZonedDateTime,
    modifier: Modifier = Modifier,
    size: Dp = 264.dp,
    showSeconds: Boolean = true,
) {
    val palette = LocalPalette.current
    val strokePx = with(LocalDensity.current) { 2.dp.toPx() }
    Box(modifier = modifier.size(size)) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val c = center
            val r = size.toPx() / 2f - strokePx * 3
            fun polar(angleDeg: Double, radius: Float): Offset =
                Offset(
                    c.x + (radius * sin(angleDeg)).toFloat(),
                    c.y - (radius * cos(angleDeg)).toFloat(),
                )

            // Concentric outer instrument rim
            drawCircle(
                color = palette.text.copy(alpha = 0.07f),
                radius = r + strokePx * 2,
                center = c,
                style = Stroke(strokePx * 0.8f)
            )

            // Inner instrument dial track
            drawCircle(
                color = palette.text.copy(alpha = 0.04f),
                radius = r * 0.65f,
                center = c,
                style = Stroke(strokePx * 0.5f)
            )

            val majorDotRadius = strokePx * 1.6f
            val majorDotDist = r - strokePx * 4
            val minorLen = strokePx * 3.5f
            val minorInnerDist = r - minorLen
            val minorStroke = strokePx * 0.8f
            val majorColor = palette.text.copy(alpha = 0.95f)
            val minorColor = palette.textSecondary.copy(alpha = 0.35f)

            for (i in 0 until 60) {
                val s = TICK_SIN[i]
                val cVal = TICK_COS[i]
                if (i % 5 == 0) {
                    drawCircle(
                        color = majorColor,
                        radius = majorDotRadius,
                        center = Offset(c.x + majorDotDist * s, c.y - majorDotDist * cVal)
                    )
                } else {
                    drawLine(
                        color = minorColor,
                        start = Offset(c.x + minorInnerDist * s, c.y - minorInnerDist * cVal),
                        end = Offset(c.x + r * s, c.y - r * cVal),
                        strokeWidth = minorStroke,
                        cap = StrokeCap.Round,
                    )
                }
            }

            val second = time.second + time.nano / 1_000_000_000f
            val minute = time.minute + second / 60f
            val hour = (time.hour % 12) + minute / 60f

            // Hour hand (heavy precision wand)
            drawLine(
                palette.text, c, polar(Math.toRadians(hour / 12.0 * 360.0), r * 0.52f),
                strokePx * 3.2f, StrokeCap.Round,
            )

            // Minute hand (sleek instrument pointer)
            drawLine(
                palette.text.copy(alpha = 0.90f), c, polar(Math.toRadians(minute / 60.0 * 360.0), r * 0.78f),
                strokePx * 2.2f, StrokeCap.Round,
            )

            // Vermilion Second hand with tail counterbalance disc
            if (showSeconds) {
                val secAngle = Math.toRadians(second / 60.0 * 360.0)
                val secTip = polar(secAngle, r * 0.88f)
                val secTail = polar(secAngle + Math.PI, r * 0.22f)

                drawLine(
                    palette.accent,
                    secTail,
                    secTip,
                    strokePx * 1.4f,
                    StrokeCap.Round,
                )
                // Tail counterbalance circular disc
                drawCircle(palette.accent, strokePx * 2.2f, secTail)
            }

            // Central horological pinion cap
            drawCircle(palette.background, strokePx * 3.2f, c)
            drawCircle(palette.accent, strokePx * 3.2f, c, style = Stroke(strokePx * 1.2f))
            drawCircle(palette.text, strokePx * 1.2f, c)
        }
    }
}

private val TICK_SIN = FloatArray(60) { i -> sin(Math.toRadians(i * 6.0)).toFloat() }
private val TICK_COS = FloatArray(60) { i -> cos(Math.toRadians(i * 6.0)).toFloat() }

