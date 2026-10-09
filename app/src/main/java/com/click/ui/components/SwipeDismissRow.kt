package com.click.ui.components

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.click.nav.clickPressable
import com.click.ui.theme.Click
import com.click.ui.theme.ClickFx
import com.click.ui.theme.LocalPalette
import com.click.ui.theme.LocalReducedMotion
import com.click.ui.theme.floatSpec
import java.util.ArrayDeque
import kotlin.math.abs

private class Trail {
    private val samples = ArrayDeque<Pair<Long, Float>>()
    fun reset() = samples.clear()
    fun add(v: Float) {
        val t = SystemClock.uptimeMillis()
        samples.addLast(t to v)
        while (samples.size > 2 && t - samples.first().first > 100) samples.removeFirst()
    }

    fun velocity(): Float {
        if (samples.size < 2) return 0f
        val (t0, v0) = samples.first()
        val (t1, v1) = samples.last()
        return (v1 - v0) / (t1 - t0).coerceAtLeast(1).toFloat() * 1000f
    }
}

/**
 * Swipe-to-reveal row (§2 grab-preserving 1:1 track, §5 velocity handoff,
 * §6 projection snap, §9 rubber-banded overshoot, §3 clean interrupts).
 * Destructive action needs the caller's confirm-or-undo (§16 Agency);
 * this component only reveals and fires.
 */
@Composable
fun SwipeDismissRow(
    onDelete: () -> Unit,
    deleteLabel: String,
    modifier: Modifier = Modifier,
    actionWidth: Dp = 76.dp,
    content: @Composable RowScope.() -> Unit,
) {
    val palette = LocalPalette.current
    val reduced = LocalReducedMotion.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val revealPx = with(density) { actionWidth.toPx() }
    val offset = remember { Animatable(0f) }
    var live by remember { mutableFloatStateOf(0f) }
    var settling by remember { mutableStateOf(false) }
    val tracker = remember { Trail() }

    val settleRow: suspend kotlinx.coroutines.CoroutineScope.(Float) -> Unit = { _ ->
        val v = tracker.velocity()
        val projected = live + Click.Motion.project(v)
        val target = when {
            v < -400f || projected < -revealPx / 2f -> -revealPx
            else -> 0f
        }
        if (target < 0f) ClickFx.perform(haptics, Click.Feedback.SNAP)
        settling = true
        offset.snapTo(live)
        offset.animateTo(
            target,
            animationSpec = if (reduced) {
                tween(durationMillis = Click.Motion.CROSSFADE_REDUCED_MS)
            } else if (abs(v) > 800f) {
                Click.Motion.flick.floatSpec()
            } else {
                Click.Motion.uiDefault.floatSpec()
            },
            initialVelocity = v,
        )
        live = target
    }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .matchParentSize()
                .background(palette.surface),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .width(actionWidth)
                    .fillMaxHeight()
                    .background(palette.danger.copy(alpha = 0.16f))
                    .clickPressable(clickLabel = deleteLabel, onClick = onDelete),
                contentAlignment = Alignment.Center,
            ) {
                TrashGlyph(tint = palette.danger)
            }
        }
        Box(
            modifier = Modifier
                .graphicsLayer { translationX = if (settling) offset.value else live }
                .draggable(
                    state = rememberImmediateRowDrag { delta ->
                        tracker.add(live)
                        val next = live + delta
                        live = when {
                            next < -revealPx ->
                                -revealPx - Click.Motion.rubberband(-(next + revealPx), revealPx)
                            next > 0f -> Click.Motion.rubberband(next, revealPx)
                            else -> next
                        }
                    },
                    orientation = Orientation.Horizontal,
                    onDragStarted = {
                        settling = false
                        tracker.reset()
                        live = offset.value
                    },
                    onDragStopped = settleRow,
                )
                .semantics {
                    customActions = listOf(
                        CustomAccessibilityAction(deleteLabel) { onDelete(); true },
                    )
                }
                .background(palette.background),
        ) {
            Row(content = content)
        }
    }
}

@Composable
private fun TrashGlyph(tint: Color) {
    val stroke = with(LocalDensity.current) { 2.dp.toPx() }
    Canvas(modifier = Modifier.size(24.dp)) {
        val c = center
        val r = size.minDimension / 2f - stroke
        drawLine(tint, c + Offset(-r * 0.45f, -r * 0.55f), c + Offset(r * 0.45f, -r * 0.55f), stroke, StrokeCap.Round)
        drawRect(
            tint, c + Offset(-r * 0.35f, -r * 0.35f), Size(r * 0.7f, r * 0.95f),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
        drawLine(tint, c + Offset(-r * 0.1f, -r * 0.15f), c + Offset(-r * 0.1f, r * 0.4f), stroke * 0.8f, StrokeCap.Round)
        drawLine(tint, c + Offset(r * 0.1f, -r * 0.15f), c + Offset(r * 0.1f, r * 0.4f), stroke * 0.8f, StrokeCap.Round)
    }
}

private class ImmediateRowDrag(
    private val onDelta: (Float) -> Unit,
) : androidx.compose.foundation.gestures.DraggableState {
    override suspend fun drag(
        dragPriority: androidx.compose.foundation.MutatePriority,
        block: suspend androidx.compose.foundation.gestures.DragScope.() -> Unit,
    ) {
    }

    override fun dispatchRawDelta(delta: Float) {
        onDelta(delta)
    }
}

@Composable
private fun rememberImmediateRowDrag(onDelta: (Float) -> Unit): ImmediateRowDrag {
    val current by androidx.compose.runtime.rememberUpdatedState(onDelta)
    return remember { ImmediateRowDrag { current(it) } }
}
