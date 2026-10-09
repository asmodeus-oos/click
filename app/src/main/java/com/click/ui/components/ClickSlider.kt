package com.click.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickFx
import com.click.ui.theme.ClickText
import com.click.ui.theme.LocalPalette
import com.click.ui.theme.SwitzerFamily
import kotlin.math.roundToInt

/**
 * Pinterest / TouchWiz Tactile Capsule Slider.
 *
 * Characteristics:
 * - Generous 44dp tactile pill container: never misses a touch.
 * - Debossed recessed well background with 1dp specular top-rim gradient.
 * - Fluid rounded progress fill bar expanding smoothly with thumb drag.
 * - Tactile vertical pill thumb notch indicator.
 * - Direct tap anywhere to seek + smooth drag tracking.
 * - Haptic TICK along travel and SNAP at boundaries.
 */
/**
 * Ranged overload for ClickSlider (e.g. 4h..12h or 5m..60m with discrete step detents).
 */
@Composable
fun ClickSlider(
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    step: Float? = null,
    onCommit: () -> Unit = {},
    label: String = "",
    valueText: String? = null,
    accentColor: Color? = null,
    enabled: Boolean = true,
) {
    val fraction = if (range.endInclusive > range.start) {
        ((value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
    } else 0f

    ClickSlider(
        value = fraction,
        onValueChange = { frac ->
            var raw = range.start + frac * (range.endInclusive - range.start)
            if (step != null && step > 0f) {
                raw = (raw / step).roundToInt() * step
            }
            onValueChange(raw.coerceIn(range.start, range.endInclusive))
        },
        onCommit = onCommit,
        label = label,
        modifier = modifier,
        enabled = enabled,
        valueText = valueText,
        accentColor = accentColor,
    )
}

@Composable
fun ClickSlider(
    value: Float, // 0..1
    onValueChange: (Float) -> Unit,
    onCommit: () -> Unit = {},
    label: String = "",
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueText: String? = null,
    accentColor: Color? = null,
) {
    val palette = LocalPalette.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    var trackPx by remember { mutableIntStateOf(0) }
    val capsuleHeight = 44.dp
    val capsuleShape = RoundedCornerShape(22.dp)

    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnCommit by rememberUpdatedState(onCommit)

    var isDragging by remember { mutableStateOf(false) }
    var internalDragValue by remember { mutableFloatStateOf(value) }

    LaunchedEffect(value) {
        if (!isDragging) {
            internalDragValue = value
        }
    }

    val displayValue = if (isDragging) internalDragValue else value.coerceIn(0f, 1f)
    val effectiveAccent = accentColor ?: palette.accent

    Column(modifier = modifier.fillMaxWidth()) {
        if (label.isNotEmpty() || valueText != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (label.isNotEmpty()) {
                    ClickText(
                        text = label.uppercase(),
                        type = Click.Typography.captionUpper,
                        color = palette.textSecondary,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
                if (valueText != null) {
                    BasicText(
                        text = valueText,
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = SwitzerFamily,
                            color = effectiveAccent,
                        ),
                    )
                }
            }
        }

        // 44dp TouchWiz capsule scrubber
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(capsuleHeight)
                .onSizeChanged { trackPx = it.width }
                .clip(capsuleShape)
                .background(palette.surfaceRecessed)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            if (palette.isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.80f),
                            Color.Transparent,
                        ),
                    ),
                    shape = capsuleShape,
                )
                .progressSemantics(displayValue * 100f, 0f..100f)
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    detectTapGestures { offset ->
                        val target = if (trackPx > 0) (offset.x / trackPx.toFloat()).coerceIn(0f, 1f) else 0f
                        if ((target == 0f || target == 1f) && target != displayValue) {
                            ClickFx.perform(haptics, Click.Feedback.SNAP)
                        } else {
                            ClickFx.perform(haptics, Click.Feedback.TICK)
                        }
                        internalDragValue = target
                        currentOnValueChange(target)
                        currentOnCommit()
                    }
                }
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            val target = if (trackPx > 0) (offset.x / trackPx.toFloat()).coerceIn(0f, 1f) else 0f
                            internalDragValue = target
                            currentOnValueChange(target)
                        },
                        onDragEnd = {
                            isDragging = false
                            currentOnCommit()
                        },
                        onDragCancel = {
                            isDragging = false
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            if (trackPx > 0) {
                                val delta = dragAmount / trackPx.toFloat()
                                val next = (internalDragValue + delta).coerceIn(0f, 1f)
                                if ((next == 0f || next == 1f) && next != internalDragValue) {
                                    ClickFx.perform(haptics, Click.Feedback.SNAP)
                                } else if ((next * 20).toInt() != (internalDragValue * 20).toInt()) {
                                    ClickFx.perform(haptics, Click.Feedback.TICK)
                                }
                                internalDragValue = next
                                currentOnValueChange(next)
                            }
                        },
                    )
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            // Fluid filled progress bar inside the capsule
            if (displayValue > 0.005f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(displayValue)
                        .fillMaxHeight()
                        .clip(capsuleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    effectiveAccent.copy(alpha = 0.85f),
                                    effectiveAccent,
                                ),
                            ),
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.35f),
                                    Color.Transparent,
                                ),
                            ),
                            shape = capsuleShape,
                        ),
                )
            }
        }
    }
}
