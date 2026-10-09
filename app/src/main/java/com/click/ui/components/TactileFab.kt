package com.click.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickFx
import com.click.ui.theme.LocalReducedMotion

/**
 * Tactile Floating Action Button (FAB).
 * Pinterest skill: Archetype 3 (Tactile Floating Discs) & Archetype 4.
 *
 * 100% Foundation primitives:
 * - Circular disc (default 56.dp, supports 40.dp with 48.dp touch target floor)
 * - Directional specular rim highlight
 * - Ultra-diffuse ambient penumbra shadow (NO harsh drop shadows)
 * - Physics-based spring press scale (0.96f) with tactile commit haptic
 * - Zero Material, zero ripple
 */
enum class TactileFabVariant {
    Accent,   // Vermilion #FF5500 with white icon (Primary Add action)
    Surface,  // Elevated surface with text/icon tint (Settings / secondary action)
}

@Composable
fun TactileFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = Click.Component.fabSize, // 56.dp
    variant: TactileFabVariant = TactileFabVariant.Accent,
    enabled: Boolean = true,
    contentDescription: String? = null,
    icon: @Composable () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val reducedMotion = LocalReducedMotion.current
    val currentOnClick by rememberUpdatedState(onClick)

    val isDark = ClickColors.isDark
    val backgroundColor = when (variant) {
        TactileFabVariant.Accent -> ClickColors.accent
        TactileFabVariant.Surface -> ClickColors.surfaceElevated
    }

    val rimColor = when (variant) {
        TactileFabVariant.Accent -> Color.White.copy(alpha = 0.35f)
        TactileFabVariant.Surface -> if (isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.90f)
    }

    val shadowColor = if (isDark) {
        Color.Black.copy(alpha = Click.Shadow.dockAlpha)
    } else {
        Color.Black.copy(alpha = Click.Shadow.ambientAlphaLight)
    }

    val interactions = remember { MutableInteractionSource() }
    val isPressed by interactions.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) Click.Motion.PRESS_SCALE else 1f,
        animationSpec = if (reducedMotion) {
            tween(durationMillis = 100)
        } else {
            spring(
                dampingRatio = Click.Motion.crisp.dampingRatio,
                stiffness = Click.Motion.crisp.stiffness,
            )
        },
        label = "fab_press_scale",
    )

    // Outer touch target wrapper guaranteeing 48dp floor
    Box(
        modifier = modifier
            .sizeIn(minWidth = Click.Touch.minTarget, minHeight = Click.Touch.minTarget)
            .clickable(
                interactionSource = interactions,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = {
                    ClickFx.perform(haptics, Click.Feedback.COMMIT)
                    currentOnClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Visual Disc
        Box(
            modifier = Modifier
                .size(size)
                .scale(pressScale)
                .drawWithCache {
                    val paint = Paint().apply {
                        asFrameworkPaint().apply {
                            color = shadowColor.toArgb()
                            setShadowLayer(
                                24.dp.toPx(),
                                0f,
                                8.dp.toPx(),
                                shadowColor.toArgb(),
                            )
                        }
                    }
                    val rPx = size.toPx() / 2f
                    onDrawBehind {
                        drawIntoCanvas { canvas ->
                            canvas.drawCircle(
                                center = center,
                                radius = rPx,
                                paint = paint,
                            )
                        }
                    }
                }
                .clip(CircleShape)
                .background(backgroundColor)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(rimColor, Color.Transparent),
                        startY = 0f,
                        endY = with(androidx.compose.ui.platform.LocalDensity.current) { size.toPx() },
                    ),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
    }
}
