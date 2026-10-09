package com.click.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom animated sun/moon toggle for theme switching.
 * Pinterest skill: §4 Motion Tokens (BouncySpring 380/0.70, PressScale 0.96f)
 *
 * Morphs between a sun (circle + 8 rays) and a moon (circle + crescent cutout).
 * The transition is a single 0→1 Animatable driving:
 * - Ray length: full → 0
 * - Ray rotation: 0° → 45° (half-step twist for visual richness)
 * - Crescent cutout offset: far away → overlapping
 * - Core circle slight size change
 *
 * Wraps in a 48dp minimum touch target with reliable Compose clickable and
 * press spring scaling.
 */
@Composable
fun SunMoonToggle(
    isDark: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = ClickColors
    val haptics = LocalHapticFeedback.current
    val reducedMotion = LocalReducedMotion.current
    val currentOnToggle by rememberUpdatedState(onToggle)

    // 0f = sun (light mode), 1f = moon (dark mode)
    val progress = remember { Animatable(if (isDark) 1f else 0f) }

    val interactions = remember { MutableInteractionSource() }
    val isPressed by interactions.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) Click.Motion.PRESS_SCALE else 1f,
        animationSpec = if (reducedMotion) {
            tween(durationMillis = 100)
        } else {
            spring(
                dampingRatio = Click.Motion.crisp.dampingRatio,
                stiffness = Click.Motion.crisp.stiffness,
            )
        },
        label = "sun_moon_press_scale",
    )

    LaunchedEffect(isDark) {
        val target = if (isDark) 1f else 0f
        if (progress.value != target) {
            if (reducedMotion) {
                progress.snapTo(target)
            } else {
                progress.animateTo(
                    target,
                    spring(
                        dampingRatio = Click.Motion.bouncy.dampingRatio,
                        stiffness = Click.Motion.bouncy.stiffness,
                    ),
                )
            }
        }
    }

    val iconColor = if (isDark) palette.accent else palette.text

    Box(
        modifier = modifier
            .sizeIn(minWidth = Click.Touch.minTarget, minHeight = Click.Touch.minTarget)
            .scale(pressScale)
            .clickable(
                interactionSource = interactions,
                indication = null,
                role = Role.Button,
                onClickLabel = "Toggle theme",
                onClick = {
                    ClickFx.perform(haptics, Click.Feedback.COMMIT)
                    currentOnToggle()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .size(40.dp)
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                },
        ) {
            val p = progress.value
            val cx = size.width / 2f
            val cy = size.height / 2f
            val baseRadius = size.minDimension * 0.28f

            // Core circle (slightly larger as moon)
            val coreRadius = baseRadius * (1f + p * 0.08f)
            drawCircle(
                color = iconColor,
                radius = coreRadius,
                center = Offset(cx, cy),
            )

            // Sun rays (fade out as p → 1)
            val rayAlpha = (1f - p).coerceIn(0f, 1f)
            if (rayAlpha > 0.01f) {
                val rayCount = 8
                val rayLength = baseRadius * 0.5f * (1f - p)
                val rayWidth = baseRadius * 0.14f
                val rayStart = coreRadius + baseRadius * 0.15f
                val rotation = p * 45f // twist as rays retract

                rotate(rotation, Offset(cx, cy)) {
                    for (i in 0 until rayCount) {
                        val angle = (i * 360f / rayCount) * (Math.PI / 180f).toFloat()
                        val startX = cx + cos(angle) * rayStart
                        val startY = cy + sin(angle) * rayStart
                        val endX = cx + cos(angle) * (rayStart + rayLength)
                        val endY = cy + sin(angle) * (rayStart + rayLength)
                        drawLine(
                            color = iconColor.copy(alpha = rayAlpha),
                            start = Offset(startX, startY),
                            end = Offset(endX, endY),
                            strokeWidth = rayWidth,
                            cap = androidx.compose.ui.graphics.StrokeCap.Round,
                        )
                    }
                }
            }

            // Moon crescent cutout (grows in as p → 1)
            if (p > 0.01f) {
                val cutoutRadius = coreRadius * 0.85f
                // Cutout circle moves from far right to overlap
                val cutoutOffsetX = coreRadius * 0.8f * (1f - p) + coreRadius * 0.35f
                val cutoutOffsetY = -coreRadius * 0.2f
                drawCircle(
                    color = Color.Black,
                    radius = cutoutRadius * p,
                    center = Offset(cx + cutoutOffsetX, cy + cutoutOffsetY),
                    blendMode = BlendMode.DstOut,
                )
            }
        }
    }
}
