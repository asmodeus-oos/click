package com.click.nav

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import com.click.ui.theme.Click
import com.click.ui.theme.LocalPalette
import com.click.ui.theme.LocalReducedMotion
import com.click.ui.theme.floatSpec
import kotlin.math.cos
import kotlin.math.sin

/**
 * One grid (24dp), one stroke (2dp), round caps. Selection animates tint +
 * scale on the house spring, plus a per-icon living detail (clock second
 * hand, alarm clappers, timer crown fill, stopwatch hand sweep, gear spin).
 */
@Composable
fun TabGlyph(
    tab: ClickTab,
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = Click.Icon.grid,
) {
    val palette = LocalPalette.current
    val reduced = LocalReducedMotion.current
    val progress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = if (reduced) {
            tween(durationMillis = Click.Motion.CROSSFADE_REDUCED_MS)
        } else {
            Click.Motion.uiDefault.floatSpec()
        },
    )
    val tint = lerp(palette.textMuted, palette.accent, progress)
    val strokePx = with(LocalDensity.current) { Click.Icon.stroke.toPx() }
    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                val s = 1f + 0.12f * progress
                scaleX = s
                scaleY = s
            },
    ) {
        val c = center
        val r = size.toPx() / 2f - strokePx
        fun polar(angleDeg: Float, radius: Float): Offset {
            val a = Math.toRadians(angleDeg.toDouble())
            return Offset(
                c.x + (radius * sin(a)).toFloat(),
                c.y - (radius * cos(a)).toFloat(),
            )
        }
        when (tab) {
            ClickTab.CLOCK -> {
                drawCircle(tint, r, c, style = Stroke(strokePx, cap = StrokeCap.Round))
                drawLine(tint, c, polar(0f, r * 0.5f), strokePx, StrokeCap.Round)
                drawLine(tint, c, polar(90f, r * 0.75f), strokePx, StrokeCap.Round)
                // Living detail: second hand fades in when selected.
                if (progress > 0.02f) {
                    drawLine(
                        palette.accent.copy(alpha = progress),
                        c, polar(210f, r * 0.85f),
                        strokePx * 0.8f, StrokeCap.Round,
                    )
                }
            }
            ClickTab.ALARM -> {
                drawArc(
                    tint, 135f, 270f, false,
                    c - Offset(r, r),
                    androidx.compose.ui.geometry.Size(r * 2, r * 2),
                    style = Stroke(strokePx, cap = StrokeCap.Round),
                )
                // Clappers swing wider when selected.
                val swing = 1f + 0.35f * progress
                drawLine(
                    tint, polar(225f, r), polar(225f, r + r * 0.35f * swing),
                    strokePx, StrokeCap.Round,
                )
                drawLine(
                    tint, polar(135f, r), polar(135f, r + r * 0.35f * swing),
                    strokePx, StrokeCap.Round,
                )
                drawCircle(tint, strokePx * 0.9f, c + Offset(0f, r * 0.55f))
                drawLine(
                    tint, c + Offset(-r * 0.35f, r * 0.30f),
                    c + Offset(r * 0.35f, r * 0.30f), strokePx, StrokeCap.Round,
                )
            }
            ClickTab.TIMER -> {
                drawCircle(
                    tint, r, c + Offset(0f, strokePx * 0.5f),
                    style = Stroke(strokePx, cap = StrokeCap.Round),
                )
                drawLine(
                    tint, c + Offset(-r * 0.35f, -r - strokePx * 0.5f),
                    c + Offset(r * 0.35f, -r - strokePx * 0.5f), strokePx, StrokeCap.Round,
                )
                drawLine(
                    tint, c + Offset(0f, -r - strokePx * 0.5f),
                    c + Offset(0f, -r - strokePx * 1.5f), strokePx, StrokeCap.Round,
                )
                // Crown fills when selected.
                drawCircle(
                    tint.copy(alpha = 0.25f + 0.75f * progress),
                    strokePx * 1.1f, c + Offset(0f, -r - strokePx * 1.5f),
                )
                drawLine(tint, c + Offset(0f, -r * 0.2f), c + Offset(0f, r * 0.35f), strokePx, StrokeCap.Round)
            }
            ClickTab.STOPWATCH -> {
                drawCircle(
                    tint, r * 0.85f, c + Offset(0f, r * 0.15f),
                    style = Stroke(strokePx, cap = StrokeCap.Round),
                )
                drawLine(
                    tint, c + Offset(0f, -r * 0.7f), c + Offset(0f, -r * 1.0f),
                    strokePx, StrokeCap.Round,
                )
                drawLine(
                    tint, c + Offset(r * 0.45f, -r * 0.55f),
                    c + Offset(r * 0.7f, -r * 0.85f), strokePx, StrokeCap.Round,
                )
                // Hand sweeps with selection progress.
                val hc = c + Offset(0f, r * 0.15f)
                val handAngle = -90f + 300f * progress
                val tip = hc + Offset(
                    (r * 0.45f * cos(Math.toRadians(handAngle.toDouble()))).toFloat(),
                    (r * 0.45f * sin(Math.toRadians(handAngle.toDouble()))).toFloat(),
                )
                drawLine(tint, hc, tip, strokePx, StrokeCap.Round)
            }
        }
    }
}
