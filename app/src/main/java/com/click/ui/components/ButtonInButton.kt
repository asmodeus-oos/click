package com.click.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickFx
import com.click.ui.theme.ClickText
import kotlinx.coroutines.launch

/**
 * Button-in-Button Nested CTA Architecture (Pinterest Pin ...152072 & ...151893).
 * Archetype 4 from click-design skill.
 *
 * Consists of an outer pill container and an embedded flush circular action disc.
 * Applies physics-based spring press scale (0.96f) with tactile commit haptic.
 */
@Composable
fun ButtonInButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    innerGlyph: @Composable () -> Unit,
    outerContainerColor: Color = Color.Unspecified,
    innerDiscColor: Color = Color.Unspecified,
    textColor: Color = Color.Unspecified,
    enabled: Boolean = true,
) {
    val haptics = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val scale = remember { Animatable(1f) }

    val resolvedOuter = if (outerContainerColor != Color.Unspecified) outerContainerColor else ClickColors.surfaceElevated
    val resolvedDisc = if (innerDiscColor != Color.Unspecified) innerDiscColor else ClickColors.accent
    val resolvedText = if (textColor != Color.Unspecified) textColor else ClickColors.text

    val isDark = ClickColors.isDark
    val rimColor = if (isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.85f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(Click.Component.buttonHeight) // 56.dp
            .scale(scale.value)
            .clip(RoundedCornerShape(Click.Radius.pill))
            .background(resolvedOuter)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(rimColor, Color.Transparent)
                ),
                shape = RoundedCornerShape(Click.Radius.pill)
            )
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = {
                        coroutineScope.launch {
                            scale.animateTo(
                                Click.Motion.PRESS_SCALE, // 0.96f
                                spring(
                                    stiffness = Click.Motion.crisp.stiffness,
                                    dampingRatio = Click.Motion.crisp.dampingRatio
                                )
                            )
                        }
                        val released = tryAwaitRelease()
                        coroutineScope.launch {
                            scale.animateTo(
                                1f,
                                spring(
                                    stiffness = Click.Motion.bouncy.stiffness,
                                    dampingRatio = Click.Motion.bouncy.dampingRatio
                                )
                            )
                        }
                        if (released) {
                            ClickFx.perform(haptics, Click.Feedback.COMMIT)
                            onClick()
                        }
                    }
                )
            }
            .padding(horizontal = Click.Component.innerDiscMargin), // 6.dp
        contentAlignment = Alignment.CenterStart
    ) {
        // Inner Flush Circular Disc (44.dp x 44.dp)
        Box(
            modifier = Modifier
                .size(Click.Component.innerDiscSize)
                .clip(CircleShape)
                .background(resolvedDisc),
            contentAlignment = Alignment.Center
        ) {
            innerGlyph()
        }

        // Center Action Label
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            ClickText(
                text = text,
                type = Click.Typography.label,
                color = resolvedText,
                align = TextAlign.Center
            )
        }
    }
}
