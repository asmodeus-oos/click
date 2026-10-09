package com.click.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.click.nav.clickPressable
import com.click.ui.theme.Click
import com.click.ui.theme.ClickFx
import kotlin.math.roundToInt

import com.click.ui.theme.ClickColors

/**
 * Tactile Switch Component (Pinterest Pin ...798263102753244004 & ...151804).
 *
 * Physical debossed/elevated capsule toggle with sliding circular disc thumb
 * and crisp spring physics.
 */
@Composable
fun TactileSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    activeColor: Color = Color.Unspecified,
    inactiveColor: Color = Color.Unspecified,
    thumbColor: Color = Color.White,
) {
    val haptics = LocalHapticFeedback.current
    val travelPx = with(LocalDensity.current) { 20.dp.toPx() }
    val insetPx = with(LocalDensity.current) { 3.dp.toPx() }
    val isDark = ClickColors.isDark
    val resolvedActive = if (activeColor != Color.Unspecified) activeColor else ClickColors.accent
    val resolvedInactive = if (inactiveColor != Color.Unspecified) inactiveColor else ClickColors.surfaceRecessed

    val travel by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(
            stiffness = Click.Motion.crisp.stiffness,
            dampingRatio = Click.Motion.crisp.dampingRatio
        ),
        label = "switchTravel"
    )

    val capsuleShape = RoundedCornerShape(Click.Radius.pill)

    Box(
        modifier = modifier
            .size(width = 50.dp, height = 30.dp)
            .clip(capsuleShape)
            .background(if (checked) resolvedActive else resolvedInactive)
            .border(
                1.dp,
                if (checked) {
                    Color.White.copy(alpha = 0.25f)
                } else {
                    if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.08f)
                },
                capsuleShape
            )
            .clickPressable(
                enabled = enabled,
                role = Role.Switch,
                clickLabel = if (checked) "Switch Off" else "Switch On",
                onClick = {
                    ClickFx.perform(haptics, Click.Feedback.COMMIT)
                    onCheckedChange(!checked)
                }
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset((insetPx + travel * travelPx).roundToInt(), 0) }
                .size(24.dp)
                .clip(CircleShape)
                .background(thumbColor)
                .border(0.5.dp, Color.Black.copy(alpha = 0.15f), CircleShape)
        )
    }
}
