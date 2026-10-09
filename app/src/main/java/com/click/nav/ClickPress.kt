package com.click.nav

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import com.click.ui.theme.Click
import com.click.ui.theme.LocalPalette
import com.click.ui.theme.LocalReducedMotion
import com.click.ui.theme.floatSpec

/**
 * Single interaction pipeline for all tappables (§1 + §10):
 * press visuals on ACTION_DOWN (scale 0.97, press spring), 10dp hysteresis
 * with cancel-by-drag-away, commit only on touch-up, 48dp floor, 2dp focus
 * ring, 38% disabled alpha. One shared interaction source drives visuals,
 * focus and the accessible click together.
 */
@Composable
fun Modifier.clickPressable(
    enabled: Boolean = true,
    role: Role? = Role.Button,
    clickLabel: String? = null,
    onClick: () -> Unit,
): Modifier {
    val interactions = remember { MutableInteractionSource() }
    var pressed by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    val reduced = LocalReducedMotion.current
    val palette = LocalPalette.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) Click.Motion.PRESS_SCALE else 1f,
        animationSpec = if (reduced) {
            tween(durationMillis = 120)
        } else {
            Click.Motion.crisp.floatSpec()
        },
    )
    LaunchedEffect(interactions) {
        interactions.interactions.collect {
            when (it) {
                is FocusInteraction.Focus -> focused = true
                is FocusInteraction.Unfocus -> focused = false
                else -> Unit
            }
        }
    }
    val slopPx = with(LocalDensity.current) { Click.Touch.hitPadding.toPx() }
    return this
        .sizeIn(minWidth = Click.Touch.minTarget, minHeight = Click.Touch.minTarget)
        .alpha(if (enabled) 1f else 0.38f)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .then(
            if (focused && enabled) {
                Modifier.border(Click.Touch.focusRing, palette.accent, RoundedCornerShape(Click.Radius.m))
            } else {
                Modifier
            },
        )
        .pointerInput(enabled) {
            if (!enabled) return@pointerInput
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                pressed = true
                val origin = down.position
                var tracking = true
                while (tracking) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull()
                    if (change == null || event.changes.all { !it.pressed }) {
                        tracking = false
                    } else {
                        pressed = (change.position - origin).getDistance() <= slopPx
                    }
                }
                pressed = false
            }
        }
        .clickable(
            interactionSource = interactions,
            indication = null,
            enabled = enabled,
            role = role,
            onClickLabel = clickLabel,
            onClick = onClick,
        )
}
