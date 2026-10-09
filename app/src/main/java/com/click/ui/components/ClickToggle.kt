package com.click.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.click.R
import com.click.nav.clickPressable
import com.click.ui.theme.Click
import com.click.ui.theme.ClickText
import com.click.ui.theme.LocalPalette
import com.click.ui.theme.LocalReducedMotion
import com.click.ui.theme.floatSpec
import kotlin.math.roundToInt

/**
 * Custom switch. Thumb travel rides a re-targetable spring (grab it
 * mid-settle and it follows from live, §3); flip commits haptic + tick on
 * the same frame (§13).
 */
@Composable
fun ClickToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = LocalPalette.current
    val reduced = LocalReducedMotion.current
    val travelPx = with(LocalDensity.current) { 20.dp.toPx() }
    val insetPx = with(LocalDensity.current) { 4.dp.toPx() }
    val onText = stringResource(R.string.alarm_switch_on)
    val offText = stringResource(R.string.alarm_switch_off)
    val travel by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (reduced) {
            tween(durationMillis = Click.Motion.CROSSFADE_REDUCED_MS)
        } else {
            Click.Motion.uiDefault.floatSpec()
        },
    )
    Row(
        modifier = modifier
            .clickPressable(
                enabled = enabled,
                role = Role.Switch,
                clickLabel = label,
                onClick = { onCheckedChange(!checked) },
            )
            .semantics {
                role = Role.Switch
                stateDescription = if (checked) onText else offText
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ClickText(
            text = label,
            type = Click.Typography.body,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(Click.Space.l))
        Box(
            modifier = Modifier
                .size(width = 52.dp, height = 32.dp)
                .background(
                    if (checked) palette.accent else palette.text.copy(alpha = 0.18f),
                    RoundedCornerShape(50),
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset { IntOffset((insetPx + travel * travelPx).roundToInt(), 0) }
                    .size(24.dp)
                    .background(
                        if (checked) palette.onAccent else palette.text,
                        CircleShape,
                    ),
            )
        }
    }
}
