package com.click.nav

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.DragScope
import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.click.ui.theme.Click
import com.click.ui.theme.ClickFx
import com.click.ui.theme.LocalReducedMotion
import com.click.ui.theme.floatSpec
import java.util.ArrayDeque
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/** Pure gesture math (unit-tested in NavMathTest). */
object NavMath {
    /** Tactile momentum projection applied to page offsets per Pinterest physics specification. */
    fun projectedOffset(offset: Float, velocityPagesPerSec: Float): Float =
        offset + Click.Motion.project(velocityPagesPerSec)

    /**
     * Release target: velocity sign wins past the fling threshold, else the
     * page nearest the *projected* endpoint, clamped to range.
     */
    fun settleTarget(
        offset: Float,
        velocityPagesPerSec: Float,
        pageCount: Int,
        flingThreshold: Float = 1.2f,
    ): Int {
        val last = (pageCount - 1).coerceAtLeast(0)
        if (velocityPagesPerSec < -flingThreshold) return (offset.roundToInt() - 1).coerceIn(0, last)
        if (velocityPagesPerSec > flingThreshold) return (offset.roundToInt() + 1).coerceIn(0, last)
        return projectedOffset(offset, velocityPagesPerSec).roundToInt().coerceIn(0, last)
    }

    /** Rubber-band overshoot past either end. */
    fun rubberbanded(offset: Float, last: Float): Float = when {
        offset < 0f -> -Click.Motion.rubberband(-offset, last.coerceAtLeast(1f))
        offset > last -> last + Click.Motion.rubberband(offset - last, last.coerceAtLeast(1f))
        else -> offset
    }
}

/**
 * 100 ms pixel trail for release handoff. Tracks raw pixels;
 * pages/sec conversion happens at release with the live pager width.
 */
private class PageVelocity {
    private val samples = ArrayDeque<Pair<Long, Float>>()
    private var base = 0f

    fun reset() {
        samples.clear()
        base = 0f
    }

    fun addDelta(deltaPx: Float) {
        base += deltaPx
        val t = SystemClock.uptimeMillis()
        samples.addLast(t to base)
        while (samples.size > 2 && t - samples.first().first > 100) samples.removeFirst()
    }

    /** Pixels per second over the trailing window. */
    fun velocityPxPerSec(): Float {
        if (samples.size < 2) return 0f
        val (t0, v0) = samples.first()
        val (t1, v1) = samples.last()
        return (v1 - v0) / (t1 - t0).coerceAtLeast(1).toFloat() * 1000f
    }
}

/**
 * Pager state: fractional page offset, 1:1 finger tracking, projection
 * landing, rubber-banded ends, interruptible springs with velocity handoff.
 * Both page content and the floating dock indicator drive this single source of truth.
 */
@Stable
class NavPagerState(val pageCount: Int, initialPage: Int = 0) {
    private val settle = Animatable(initialPage.toFloat())
    var live by mutableFloatStateOf(initialPage.toFloat())
        private set
    var settling by mutableStateOf(false)
        private set

    /** Fractional offset in page units. The single source of truth. */
    val progress: Float get() = if (settling) settle.value else live

    internal fun beginDrag() {
        settling = false
        live = settle.value
    }

    internal fun dragTo(value: Float) {
        val last = (pageCount - 1).toFloat()
        live = NavMath.rubberbanded(value, last)
    }

    internal suspend fun release(
        velocityPagesPerSec: Float,
        haptics: HapticFeedback,
        reducedMotion: Boolean,
        onSettled: (Int) -> Unit,
    ) {
        val target = NavMath.settleTarget(live, velocityPagesPerSec, pageCount).toFloat()
        if (target.roundToInt() != live.roundToInt()) {
            ClickFx.perform(haptics, Click.Feedback.SNAP)
        }
        settling = true
        settle.snapTo(live)
        val spec = if (reducedMotion) {
            tween(durationMillis = Click.Motion.CROSSFADE_REDUCED_MS)
        } else if (abs(velocityPagesPerSec) > 2.5f) {
            Click.Motion.bouncy.floatSpec()
        } else {
            Click.Motion.crisp.floatSpec()
        }
        settle.animateTo(target, animationSpec = spec, initialVelocity = velocityPagesPerSec)
        live = target
        onSettled(target.roundToInt())
    }

    suspend fun animateToPage(
        page: Int,
        haptics: HapticFeedback,
        reducedMotion: Boolean,
        onSettled: (Int) -> Unit = {},
    ) {
        val target = page.coerceIn(0, pageCount - 1).toFloat()
        settling = true
        settle.snapTo(live)
        ClickFx.perform(haptics, Click.Feedback.COMMIT)
        settle.animateTo(
            target,
            animationSpec = if (reducedMotion) {
                tween(durationMillis = Click.Motion.CROSSFADE_REDUCED_MS)
            } else {
                Click.Motion.crisp.floatSpec()
            },
        )
        live = target
        onSettled(target.roundToInt())
    }
}

@Composable
fun rememberNavPagerState(
    pageCount: Int = ClickTab.entries.size,
    initialPage: Int = 0,
): NavPagerState = remember(pageCount) { NavPagerState(pageCount, initialPage) }

/**
 * Horizontal drag handler for the page content area:
 * 1:1 finger tracking, velocity tracking, projection landing.
 *
 * @param widthPx live pager width in px.
 */
@Composable
fun Modifier.navSwipe(
    state: NavPagerState,
    widthPx: () -> Float,
    onSettled: (Int) -> Unit = {},
): Modifier {
    val haptics = LocalHapticFeedback.current
    val reduced = LocalReducedMotion.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val scope = rememberCoroutineScope()
    val tracker = remember { PageVelocity() }
    var lastDetent by remember { mutableIntStateOf(state.live.roundToInt()) }
    val widthNow by rememberUpdatedState(widthPx)
    return this.draggable(
        state = remember {
            ImmediateDragState { deltaPx ->
                val w = widthNow().coerceAtLeast(1f)
                val dir = if (rtl) -1f else 1f
                tracker.addDelta(deltaPx)
                val next = state.live + dir * deltaPx / w
                state.dragTo(next)
                val detent = next.roundToInt()
                if (detent != lastDetent) {
                    lastDetent = detent
                    ClickFx.perform(haptics, Click.Feedback.TICK)
                }
            }
        },
        orientation = Orientation.Horizontal,
        onDragStarted = {
            tracker.reset()
            state.beginDrag()
            lastDetent = state.live.roundToInt()
        },
        onDragStopped = { velocityPxPerSec ->
            val w = widthNow().coerceAtLeast(1f)
            val dir = if (rtl) -1f else 1f
            val trail = dir * tracker.velocityPxPerSec() / w
            val fling = dir * velocityPxPerSec / w
            val vPages = if (abs(fling) > abs(trail) * 2f) fling else trail
            scope.launch {
                state.release(vPages, haptics, reduced, onSettled)
            }
        },
    )
}

/**
 * Direct indicator drag handler for the bottom dock bar:
 * Dragging across one tab slot (dockWidth / tabCount) moves the indicator
 * by exactly 1.0 page unit, providing seamless 1:1 direct manipulation of the indicator.
 */
@Composable
fun Modifier.dockSwipe(
    state: NavPagerState,
    dockWidthPx: () -> Float,
    tabCount: Int = ClickTab.entries.size,
    onSettled: (Int) -> Unit = {},
): Modifier {
    val haptics = LocalHapticFeedback.current
    val reduced = LocalReducedMotion.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val scope = rememberCoroutineScope()
    val tracker = remember { PageVelocity() }
    var lastDetent by remember { mutableIntStateOf(state.live.roundToInt()) }
    val widthNow by rememberUpdatedState(dockWidthPx)
    return this.draggable(
        state = remember {
            ImmediateDragState { deltaPx ->
                val tabW = (widthNow() / tabCount).coerceAtLeast(1f)
                val dir = if (rtl) -1f else 1f
                tracker.addDelta(deltaPx)
                val next = state.live + dir * deltaPx / tabW
                state.dragTo(next)
                val detent = next.roundToInt()
                if (detent != lastDetent) {
                    lastDetent = detent
                    ClickFx.perform(haptics, Click.Feedback.TICK)
                }
            }
        },
        orientation = Orientation.Horizontal,
        onDragStarted = {
            tracker.reset()
            state.beginDrag()
            lastDetent = state.live.roundToInt()
        },
        onDragStopped = { velocityPxPerSec ->
            val tabW = (widthNow() / tabCount).coerceAtLeast(1f)
            val dir = if (rtl) -1f else 1f
            val trail = dir * tracker.velocityPxPerSec() / tabW
            val fling = dir * velocityPxPerSec / tabW
            val vPages = if (abs(fling) > abs(trail) * 2f) fling else trail
            scope.launch {
                state.release(vPages, haptics, reduced, onSettled)
            }
        },
    )
}

/**
 * Immediate synchronous drag delivery: deltas apply to a plain float
 * because Animatable.snapTo is suspend-only. Zero suspend overhead per move.
 */
private class ImmediateDragState(
    private val onDelta: (Float) -> Unit,
) : DraggableState {
    override suspend fun drag(
        dragPriority: MutatePriority,
        block: suspend DragScope.() -> Unit,
    ) {
    }

    override fun dispatchRawDelta(delta: Float) {
        onDelta(delta)
    }
}
