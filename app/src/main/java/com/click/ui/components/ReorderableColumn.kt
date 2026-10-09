package com.click.ui.components

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalHapticFeedback
import com.click.ui.theme.Click
import com.click.ui.theme.ClickFx
import com.click.ui.theme.LocalReducedMotion

/**
 * Drag-to-reorder list (§2: the row stays glued to the finger via its grab
 * offset; order commits live so siblings animate aside). Drag from the
 * handle only, so row swipe and reorder never fight. No auto-scroll (lists
 * here are short); reordering is a committed order the moment the row
 * crosses a boundary, with a TICK chord per hop (§13).
 */
@Composable
fun <T> ReorderableColumn(
    items: List<T>,
    key: (T) -> Any,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit,
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    itemContent: @Composable (item: T, handle: Modifier) -> Unit,
) {
    var draggingId by remember { mutableStateOf<Any?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val haptics = LocalHapticFeedback.current
    val reduced = LocalReducedMotion.current
    // Item center Y positions in list space, refreshed on every placement.
    val centers = remember { mutableMapOf<Any, Float>() }

    LazyColumn(modifier = modifier, state = state) {
        itemsIndexed(items, key = { _, item -> key(item) }) { index, item ->
            val id = key(item)
            val isDragged = draggingId == id
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coords ->
                        centers[id] = coords.positionInParent().y + coords.size.height / 2f
                    }
                    .graphicsLayer {
                        if (isDragged) {
                            translationY = dragOffsetY
                            scaleX = 1.03f
                            scaleY = 1.03f
                        }
                    }
                    .then(
                        if (reduced) Modifier
                        else Modifier.animateItem(),
                    ),
            ) {
                val handle = Modifier.reorderHandle(
                    onDragStart = {
                        draggingId = id
                        dragOffsetY = 0f
                    },
                    onDrag = { deltaPx ->
                        dragOffsetY += deltaPx
                        val draggedCenter = (centers[id] ?: return@reorderHandle) + dragOffsetY
                        // Nearest slot wins; commit immediately so the list
                        // animates siblings aside under the finger.
                        val target = centers.entries
                            .minByOrNull { kotlin.math.abs(it.value - draggedCenter) }
                            ?.let { entry ->
                                items.indexOfFirst { key(it) == entry.key }
                            } ?: index
                        if (target != index) {
                            onMove(index, target)
                            ClickFx.perform(haptics, Click.Feedback.TICK)
                            // Re-anchor: the row now lives at the new slot.
                            dragOffsetY = draggedCenter - (centers[id] ?: draggedCenter)
                        }
                    },
                    onDragStop = {
                        draggingId = null
                        dragOffsetY = 0f
                    },
                )
                itemContent(item, handle)
            }
        }
    }
}

/** Vertical drag handle. 1:1 tracking; the list commits order live. */
@Composable
fun Modifier.reorderHandle(
    onDragStart: () -> Unit,
    onDrag: (deltaPx: Float) -> Unit,
    onDragStop: () -> Unit,
): Modifier {
    val currentDrag by androidx.compose.runtime.rememberUpdatedState(onDrag)
    val currentStart by androidx.compose.runtime.rememberUpdatedState(onDragStart)
    val currentStop by androidx.compose.runtime.rememberUpdatedState(onDragStop)
    val state = androidx.compose.foundation.gestures.rememberDraggableState { onDelta ->
        currentDrag(onDelta)
    }
    return this.draggable(
        state = state,
        orientation = Orientation.Vertical,
        onDragStarted = { currentStart() },
        onDragStopped = { currentStop() },
    )
}
