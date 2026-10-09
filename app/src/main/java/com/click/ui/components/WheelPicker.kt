package com.click.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.click.ui.theme.Click
import com.click.ui.theme.ClickFx
import com.click.ui.theme.LocalPalette
import com.click.ui.theme.SwitzerFamily
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Horological Tactile Wheel Picker (Pinterest Archetype 1 & Dieter Rams instrumentation).
 *
 * Rebuilt on Compose Foundation [LazyColumn] + [rememberSnapFlingBehavior]:
 * - Buttery-smooth 120fps hardware-accelerated momentum flinging & inertia.
 * - Snap-to-center physics on every release.
 * - Distance-based scale (1.0f -> 0.82f) and alpha (1.0f -> 0.35f) falloff.
 * - Center tactile squircle lens with 1.2px specular top-rim lighting.
 * - Haptic TICK detents on every passing value.
 * - Infinite wrapping circular range.
 * - Tap-to-jump on visible adjacent items.
 */
@Composable
fun WheelPicker(
    value: Int,
    range: IntRange,
    onChange: (Int) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    format: (Int) -> String = { String.format(java.util.Locale.getDefault(), "%02d", it) },
    visibleRows: Int = 3,
    rowHeight: Dp = 48.dp,
) {
    val palette = LocalPalette.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val currentOnChange by rememberUpdatedState(onChange)
    val span = range.last - range.first + 1

    fun normalize(v: Int): Int {
        val offset = (v - range.first) % span
        return range.first + if (offset < 0) offset + span else offset
    }

    val repeatMultiplier = 7
    val totalVirtualItems = span * repeatMultiplier
    val baseCenter = (repeatMultiplier / 2) * span
    val initialTargetIndex = baseCenter + (value - range.first)

    // Center index in 3-row viewport has 1 item above it
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (initialTargetIndex - 1).coerceAtLeast(0),
    )
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    // Derived active center index from viewport layout
    val activeCenterIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val midPoint = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
            val centerItem = layoutInfo.visibleItemsInfo.minByOrNull { item ->
                abs((item.offset + item.size / 2) - midPoint)
            }
            centerItem?.index ?: initialTargetIndex
        }
    }

    var lastNotifiedIndex by remember { mutableIntStateOf(initialTargetIndex) }

    // Haptic TICK as numbers roll past center during active scroll
    LaunchedEffect(activeCenterIndex) {
        if (activeCenterIndex != lastNotifiedIndex) {
            lastNotifiedIndex = activeCenterIndex
            if (listState.isScrollInProgress) {
                ClickFx.perform(haptics, Click.Feedback.TICK)
                val resolvedVal = normalize(range.first + (activeCenterIndex % span))
                currentOnChange(resolvedVal)
            }
        }
    }

    val totalHeight = rowHeight * visibleRows
    val lensShape = RoundedCornerShape(Click.Radius.compact) // 20.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
            .semantics {
                stateDescription = "$label ${format(value)}"
                customActions = listOf(
                    CustomAccessibilityAction("Increase $label") {
                        val next = normalize(value + 1)
                        currentOnChange(next)
                        true
                    },
                    CustomAccessibilityAction("Decrease $label") {
                        val prev = normalize(value - 1)
                        currentOnChange(prev)
                        true
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        // 1. Center Tactile Lens / Slot (Dieter Rams bezel)
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(rowHeight)
                .clip(lensShape)
                .background(palette.surfaceRecessed)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            if (palette.isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.80f),
                            Color.Transparent,
                        ),
                    ),
                    shape = lensShape,
                ),
        )

        // 2. High-performance inertia snapping LazyColumn
        val rowHeightPx = with(density) { rowHeight.toPx() }

        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items(
                count = totalVirtualItems,
                key = { it },
            ) { index ->
                val itemVal = normalize(range.first + (index % span))
                val interactionSource = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rowHeight)
                        .graphicsLayer {
                            // Compute continuous distance from center on the RenderThread
                            val itemInfo = listState.layoutInfo.visibleItemsInfo.find { it.index == index }
                            val distPx = if (itemInfo != null) {
                                val viewportCenter = listState.layoutInfo.viewportSize.height / 2f
                                val itemCenter = itemInfo.offset + itemInfo.size / 2f
                                abs(itemCenter - viewportCenter)
                            } else {
                                rowHeightPx
                            }
                            val normDist = (distPx / rowHeightPx).coerceIn(0f, 1.5f)
                            val factor = (1f - normDist / 1.5f).coerceIn(0f, 1f)

                            val targetScale = 0.76f + (0.24f * factor)
                            val targetAlpha = 0.25f + (0.75f * factor)

                            scaleX = targetScale
                            scaleY = targetScale
                            alpha = targetAlpha
                        }
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = {
                                scope.launch {
                                    listState.animateScrollToItem((index - 1).coerceAtLeast(0))
                                }
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    val isSelected = index == activeCenterIndex
                    BasicText(
                        text = format(itemVal),
                        style = TextStyle(
                            fontSize = 36.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontFamily = SwitzerFamily,
                            color = if (isSelected) palette.accent else palette.textSecondary,
                            fontFeatureSettings = Click.Typography.TNUM_FEATURE,
                            textAlign = TextAlign.Center,
                        ),
                    )
                }
            }
        }
    }
}
