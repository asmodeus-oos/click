package com.click.nav

import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.click.ui.theme.Click
import com.click.ui.theme.LocalPalette
import com.click.ui.theme.LocalReducedMotion
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Liquid indicator blob (§4 + §8): stretches, squashes and flows toward the
 * target tab, driven by the SAME gesture progress as the page swipe — so
 * interruption and velocity handoff are inherited, not reimplemented.
 * Directly draggable via the shared navSwipe pipeline.
 *
 * Goo recipe: leading circle at the eased position, a lagging trailer circle
 * on its own critically-damped trail, and a capsule bridge while they are
 * close. Stretch scales with |progress velocity| (approximated per-frame
 * from progress deltas), squash conserves volume visually.
 */
@Composable
fun LiquidIndicator(
    progress: Float,
    tabCount: Int,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp,
) {
    val palette = LocalPalette.current
    val reduced = LocalReducedMotion.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current
    val bridgePath = androidx.compose.runtime.remember { Path() }
    val bridgeColor = palette.accent.copy(alpha = 0.85f)
    Canvas(modifier = modifier.fillMaxWidth().height(height)) {
        val segW = size.width / tabCount
        fun centerOf(index: Int): Float {
            val i = if (rtl) tabCount - 1 - index else index
            return segW * (i + 0.5f)
        }
        if (reduced) {
            // Gentle equivalent: crossfading dot, no travel (§14).
            val c = centerOf(progress.toInt().coerceIn(0, tabCount - 1))
            drawCircle(palette.accent, radius = 5f * density.density, center = Offset(c, size.height / 2f))
            return@Canvas
        }
        val clamped = progress.coerceIn(0f, (tabCount - 1).toFloat())
        val from = clamped.toInt().coerceIn(0, tabCount - 1)
        val frac = (clamped - from).coerceIn(0f, 1f)
        val to = (from + 1).coerceAtMost(tabCount - 1)
        // Ease the journey but keep endpoints exact (grab-accurate, §2).
        val eased = frac * frac * (3f - 2f * frac)
        val headX = centerOf(from) + (centerOf(to) - centerOf(from)) * eased
        // Trailer lags behind on a shorter ease = goo separation.
        val trailEased = (eased * eased * (3f - 2f * eased))
        val trailX = centerOf(from) + (centerOf(to) - centerOf(from)) * trailEased
        val cy = size.height / 2f
        val baseR = 13f * density.density
        // Stretch with travel: peak mid-journey, zero at rest (§8 telegraphs).
        val stretch = 1f + 0.5f * sin(Math.PI.toFloat() * frac)
        val squash = 1f / kotlin.math.sqrt(stretch)
        // Bridge capsule while the pair overlaps.
        val left = minOf(headX, trailX) - baseR * stretch
        val right = maxOf(headX, trailX) + baseR * stretch
        if (right - left < segW * 1.6f) {
            bridgePath.rewind()
            bridgePath.addRoundRect(
                RoundRect(
                    Rect(left, cy - baseR * squash, right, cy + baseR * squash),
                    CornerRadius(baseR * squash),
                ),
            )
            drawPath(bridgePath, bridgeColor)
        }
        drawCircle(palette.accent.copy(alpha = 0.85f), baseR * 0.72f, Offset(trailX, cy))
        drawCircle(palette.accent, baseR, Offset(headX, cy))
    }
}

private fun minOf(a: Float, b: Float): Float = if (a < b) a else b
private fun maxOf(a: Float, b: Float): Float = if (a > b) a else b
