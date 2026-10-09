package com.click.ui.timer

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.click.ui.theme.Click
import com.click.ui.theme.LocalPalette
import com.click.ui.theme.LocalReducedMotion
import com.click.ui.theme.floatSpec

/**
 * Progress ring. Progress rides the critically-damped spring (no overshoot
 * on a readout — bounce is for flicks, §4); reduced motion jumps.
 * Compositor-only properties throughout (§11).
 */
@Composable
fun TimerRing(
    progress: Float, // 0..1 elapsed
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    trackWidth: Dp = 7.dp,
    animated: Boolean = true,
    content: @Composable () -> Unit = {},
) {
    val palette = LocalPalette.current
    val reduced = LocalReducedMotion.current
    val sweep = remember { Animatable(progress.coerceIn(0f, 1f)) }
    if (animated) {
        LaunchedEffect(progress) {
            if (reduced) {
                sweep.snapTo(progress.coerceIn(0f, 1f))
            } else {
                sweep.animateTo(
                    progress.coerceIn(0f, 1f),
                    animationSpec = Click.Motion.uiDefault.floatSpec(),
                )
            }
        }
    }
    val currentSweep = if (animated && !reduced) sweep.value else progress.coerceIn(0f, 1f)
    val trackPx = with(LocalDensity.current) { trackWidth.toPx() }
    val isLargeDial = size >= 120.dp

    Box(modifier = modifier.size(size)) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val c = center
            val inset = trackPx / 2f + 4f
            val arcSize = Size(size.toPx() - inset * 2, size.toPx() - inset * 2)
            val topLeft = Offset(inset, inset)
            val radius = size.toPx() / 2f - inset

            // Concentric Instrument Outer Rim (for large dials)
            if (isLargeDial) {
                drawCircle(
                    color = palette.text.copy(alpha = 0.05f),
                    radius = radius + trackPx * 1.5f,
                    center = c,
                    style = Stroke(1.dp.toPx())
                )
                drawCircle(
                    color = palette.text.copy(alpha = 0.03f),
                    radius = radius - trackPx * 1.5f,
                    center = c,
                    style = Stroke(1.dp.toPx())
                )
            }

            // Subtle Background Track
            drawArc(
                palette.text.copy(alpha = 0.10f),
                0f, 360f, false, topLeft, arcSize,
                style = Stroke(trackPx, cap = StrokeCap.Round),
            )

            // Perimeter LED Dot Markers (Pin ...206328)
            if (isLargeDial) {
                val dotRadius = 1.8.dp.toPx()
                val activeDotRadius = dotRadius * 1.2f
                val dotTrackRadius = radius + trackPx * 1.1f
                val inactiveColor = palette.text.copy(alpha = 0.08f)
                val activeColor = palette.accent

                for (i in 0 until 60) {
                    val dotCenter = Offset(
                        c.x + (dotTrackRadius * TIMER_DOT_COS[i]),
                        c.y + (dotTrackRadius * TIMER_DOT_SIN[i]),
                    )
                    val isDotActive = (i.toFloat() / 60f) <= currentSweep
                    drawCircle(
                        color = if (isDotActive) activeColor else inactiveColor,
                        radius = if (isDotActive) activeDotRadius else dotRadius,
                        center = dotCenter,
                    )
                }
            }

            val s = currentSweep * 360f
            if (s > 0.5f) {
                // Ambient Outer Glow Arc
                drawArc(
                    palette.accent.copy(alpha = 0.20f),
                    -90f, s, false, topLeft, arcSize,
                    style = Stroke(trackPx * 2.2f, cap = StrokeCap.Round),
                )
                // Crisp Illuminated Arc
                drawArc(
                    palette.accent,
                    -90f, s, false, topLeft, arcSize,
                    style = Stroke(trackPx, cap = StrokeCap.Round),
                )

                // Head Pip Indicator Circle (Tactile Needle Head)
                if (isLargeDial) {
                    val headAngleRad = Math.toRadians((-90f + s).toDouble())
                    val headCenter = Offset(
                        c.x + (radius * Math.cos(headAngleRad)).toFloat(),
                        c.y + (radius * Math.sin(headAngleRad)).toFloat()
                    )
                    drawCircle(
                        color = palette.accent,
                        radius = trackPx * 0.9f,
                        center = headCenter
                    )
                    drawCircle(
                        color = palette.background,
                        radius = trackPx * 0.4f,
                        center = headCenter
                    )
                }
            }
        }
        content()
    }
}

private val TIMER_DOT_COS = FloatArray(60) { i ->
    Math.cos(Math.toRadians(-90.0 + (i.toDouble() / 60.0 * 360.0))).toFloat()
}

private val TIMER_DOT_SIN = FloatArray(60) { i ->
    Math.sin(Math.toRadians(-90.0 + (i.toDouble() / 60.0 * 360.0))).toFloat()
}

