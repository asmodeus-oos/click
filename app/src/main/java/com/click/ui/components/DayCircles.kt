package com.click.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.click.nav.clickPressable
import com.click.ui.theme.Click
import com.click.ui.theme.ClickText
import com.click.ui.theme.LocalPalette
import com.click.ui.theme.LocalReducedMotion
import com.click.ui.theme.floatSpec
import com.click.ui.rememberAppLocale
import java.util.Calendar

/**
 * Repeat-day circles in locale order. Works on Calendar-day sets, never raw
 * bit positions (internal Mon-fixed order coincides only with Monday-first
 * locales — mapping positions would corrupt Sunday-first ones).
 */
@Composable
fun DayCircles(
    selected: Set<Int>, // Calendar.SUNDAY..SATURDAY
    onToggle: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = LocalPalette.current
    val reduced = LocalReducedMotion.current
    val locale = rememberAppLocale()
    val order = remember(locale) {
        val first = Calendar.getInstance(locale).firstDayOfWeek
        List(7) { ((first - Calendar.SUNDAY + it) % 7) + Calendar.SUNDAY }
    }
    val names = remember(locale) {
        val cal = Calendar.getInstance(locale)
        order.associateWith { day ->
            cal.set(Calendar.DAY_OF_WEEK, day)
            cal.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, locale)
                ?.take(1)?.uppercase(locale) ?: "?"
        }
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        order.forEach { day ->
            val on = day in selected
            val scale by animateFloatAsState(
                targetValue = if (on) 1f else 0.92f,
                animationSpec = if (reduced) {
                    tween(durationMillis = Click.Motion.CROSSFADE_REDUCED_MS)
                } else {
                    Click.Motion.press.floatSpec()
                },
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .background(
                        if (on) palette.accent else palette.text.copy(alpha = 0.08f),
                        CircleShape,
                    )
                    .clickPressable(
                        enabled = enabled,
                        role = Role.Checkbox,
                        clickLabel = names.getValue(day),
                        onClick = { onToggle(day) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                ClickText(
                    text = names.getValue(day),
                    type = Click.Typography.label.copy(weight = 600),
                    color = if (on) palette.onAccent else palette.textMuted,
                    align = TextAlign.Center,
                )
            }
        }
    }
}
