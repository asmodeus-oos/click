package com.click.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.click.ui.theme.Click
import com.click.ui.theme.ClickFx
import com.click.ui.theme.ClickText
import com.click.ui.theme.LocalPalette
import com.click.ui.theme.LocalReducedMotion
import com.click.ui.theme.floatSpec

/**
 * Tactile segmented switcher (Pinterest Neu-Minimalist Debossed Well & Pill Capsule).
 * - Instant geometry calculation via BoxWithConstraints (zero measurement race conditions).
 * - Animated sliding indicator with physics spring.
 * - Reliable touch handling with tactile SNAP feedback.
 */
@Composable
fun ClickSegmented(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (options.isEmpty()) return

    val palette = LocalPalette.current
    val haptics = LocalHapticFeedback.current
    val reduced = LocalReducedMotion.current
    val pillShape = RoundedCornerShape(Click.Radius.pill)

    BoxWithConstraints(
        modifier = Modifier
            .height(38.dp)
            .then(modifier)
            .clip(pillShape)
            .background(palette.surfaceRecessed)
            .border(
                width = 1.dp,
                color = palette.hairline,
                shape = pillShape,
            )
            .padding(4.dp),
    ) {
        val count = options.size
        val totalWidthPx = constraints.maxWidth.toFloat()
        val segWidthPx = totalWidthPx / count
        val segWidthDp = maxWidth / count

        val clampedSelected = selected.coerceIn(0, count - 1)
        val targetX = clampedSelected * segWidthPx

        val spec = if (reduced) {
            tween<Float>(durationMillis = Click.Motion.CROSSFADE_REDUCED_MS)
        } else {
            Click.Motion.crisp.floatSpec()
        }
        val animX by animateFloatAsState(targetValue = targetX, animationSpec = spec, label = "segX")

        // Sliding elevated active pill
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(segWidthDp)
                .graphicsLayer { translationX = animX }
                .clip(pillShape)
                .background(palette.surfaceCard)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            if (palette.isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.90f),
                            Color.Transparent,
                        ),
                    ),
                    shape = pillShape,
                ),
        )

        // Interactive touch labels
        Row(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEachIndexed { index, option ->
                val isSelected = index == clampedSelected
                val interactionSource = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(pillShape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            enabled = enabled,
                            role = Role.RadioButton,
                            onClick = {
                                if (index != selected) {
                                    ClickFx.perform(haptics, Click.Feedback.SNAP)
                                    onSelect(index)
                                }
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    ClickText(
                        text = option,
                        type = Click.Typography.cardHeader,
                        color = if (isSelected) palette.text else palette.textSecondary,
                        align = TextAlign.Center,
                    )
                }
            }
        }
    }
}
