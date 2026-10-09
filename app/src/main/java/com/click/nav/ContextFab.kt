package com.click.nav

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.click.icon.ClickIcon
import com.click.icon.SolarIcons
import com.click.ui.components.TactileFab
import com.click.ui.components.TactileFabVariant
import com.click.ui.theme.Click
import com.click.ui.theme.LocalReducedMotion
import com.click.ui.theme.floatSpec

/**
 * Context-aware Add/New FAB floating above the navigation bar dock.
 *
 * Directives:
 * - Tab-aware icon and action morphing:
 *   - Alarm: New Alarm (SolarIcons.Add)
 *   - Clock: Add City (SolarIcons.Location)
 *   - Timer: New Timer (SolarIcons.Hourglass)
 *   - Stopwatch: Smoothly scales to 0 and hides
 * - Smooth physics-based spring morphs and scaling
 * - Built on custom TactileFab primitive (zero Material)
 */
@Composable
fun ContextFab(
    activeTab: ClickTab,
    onAddAlarm: () -> Unit,
    onAddCity: () -> Unit,
    onAddTimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = LocalReducedMotion.current
    val isVisible = activeTab != ClickTab.STOPWATCH

    // Scale animation driven by bouncy spring
    val fabScale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = if (reducedMotion) {
            tween(durationMillis = Click.Motion.CROSSFADE_REDUCED_MS)
        } else {
            Click.Motion.bouncy.floatSpec()
        },
        label = "context_fab_scale",
    )

    val fabAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 150),
        label = "context_fab_alpha",
    )

    if (fabScale < 0.01f && !isVisible) {
        return
    }

    val currentAction: () -> Unit = {
        when (activeTab) {
            ClickTab.ALARM -> onAddAlarm()
            ClickTab.CLOCK -> onAddCity()
            ClickTab.TIMER -> onAddTimer()
            ClickTab.STOPWATCH -> Unit
        }
    }

    val contentDescription = when (activeTab) {
        ClickTab.ALARM -> "New Alarm"
        ClickTab.CLOCK -> "Add City"
        ClickTab.TIMER -> "New Timer"
        ClickTab.STOPWATCH -> null
    }

    Box(
        modifier = modifier
            .navigationBarsPadding()
            .padding(
                end = Click.Component.dockMarginH,
                // dockHeight(64) + dockMarginBottom(24) + clearance(16) = 104dp
                bottom = Click.Component.dockHeight + Click.Component.dockMarginBottom + 16.dp,
            ),
        contentAlignment = Alignment.BottomEnd,
    ) {
        TactileFab(
            onClick = currentAction,
            enabled = isVisible,
            variant = TactileFabVariant.Accent,
            contentDescription = contentDescription,
            modifier = Modifier
                .scale(fabScale)
                .alpha(fabAlpha),
        ) {
            val targetIcon = when (activeTab) {
                ClickTab.ALARM -> SolarIcons.Add
                ClickTab.CLOCK -> SolarIcons.Location
                ClickTab.TIMER -> SolarIcons.Add
                ClickTab.STOPWATCH -> SolarIcons.Add
            }
            // Icon morph crossfade (only triggers when icon changes)
            AnimatedContent(
                targetState = targetIcon,
                transitionSpec = {
                    fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(120))
                },
                label = "context_fab_icon",
            ) { icon ->
                ClickIcon(
                    imageVector = icon,
                    contentDescription = null,
                    size = 24.dp,
                    tint = Color.White,
                )
            }
        }
    }
}
