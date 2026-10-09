package com.click.ui.timer

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.LocalReducedMotion
import com.click.ui.theme.floatSpec

/**
 * Custom tactile linear progress bar (Phase 6).
 *
 * Mapped to Pinterest Design Skill:
 * - §3 Archetype 1: Tactile Chrono-Scrubber & Precision Indicators
 * - §4 Radii & Specular Rim: Rounded pill track with 1.2px directional top-rim lighting
 * - Motion: Critically damped spring fill (no overshoot on time readouts)
 */
@Composable
fun TimerLinearProgress(
    progress: Float, // 0..1 fraction elapsed
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
    trackColor: Color = ClickColors.surfaceRecessed,
    progressColor: Color = ClickColors.accent,
    showHeadPip: Boolean = true,
) {
    val isDark = ClickColors.isDark
    val reduced = LocalReducedMotion.current
    val fill = remember { Animatable(progress.coerceIn(0f, 1f)) }

    LaunchedEffect(progress) {
        val target = progress.coerceIn(0f, 1f)
        if (reduced) {
            fill.snapTo(target)
        } else {
            fill.animateTo(
                target,
                animationSpec = Click.Motion.uiDefault.floatSpec(),
            )
        }
    }

    val density = LocalDensity.current
    val heightPx = with(density) { height.toPx() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val r = h / 2f
            val corner = CornerRadius(r, r)

            // 1. Recessed Track Background
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(0f, 0f),
                size = Size(w, h),
                cornerRadius = corner,
            )

            // 2. Active Progress Fill
            val fillWidth = (w * fill.value).coerceIn(0f, w)
            if (fillWidth > 0f) {
                // Ambient glow behind the fill
                drawRoundRect(
                    color = progressColor.copy(alpha = 0.20f),
                    topLeft = Offset(0f, -1.dp.toPx()),
                    size = Size(fillWidth, h + 2.dp.toPx()),
                    cornerRadius = corner,
                )

                // Solid crisp active bar
                drawRoundRect(
                    color = progressColor,
                    topLeft = Offset(0f, 0f),
                    size = Size(fillWidth, h),
                    cornerRadius = corner,
                )

                // 3. Glowing Head Pip Indicator (Tactile Needle Tip)
                if (showHeadPip && fillWidth > r) {
                    val pipRadius = r * 1.3f
                    val pipCenter = Offset(fillWidth.coerceAtMost(w - r), h / 2f)

                    // Outer halo
                    drawCircle(
                        color = progressColor.copy(alpha = 0.35f),
                        radius = pipRadius * 1.5f,
                        center = pipCenter,
                    )
                    // Core pip
                    drawCircle(
                        color = progressColor,
                        radius = pipRadius,
                        center = pipCenter,
                    )
                    // Center specular reflection
                    drawCircle(
                        color = Color.White.copy(alpha = 0.85f),
                        radius = pipRadius * 0.45f,
                        center = pipCenter,
                    )
                }
            }

            // 4. Specular Top Rim (1.2px highlight along the track)
            drawRoundRect(
                color = Color.White.copy(alpha = if (isDark) 0.12f else 0.45f),
                topLeft = Offset(0f, 0f),
                size = Size(w, 1.2.dp.toPx()),
                cornerRadius = CornerRadius(1.2.dp.toPx(), 1.2.dp.toPx()),
            )
        }
    }
}
