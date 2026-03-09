package com.mrakuu.compose.reorder

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

private val placementSpec = spring<IntOffset>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness    = Spring.StiffnessMedium
)

/**
 * # ReorderableLayout
 *
 * Drag-to-reorder lazy layout supporting **Row**, **Column**, and **Grid**.
 * Long-press any item to start dragging; release to commit the new position.
 *
 * ## Grid example
 * ```kotlin
 * val gridState = rememberReorderGridState { from, to -> items.move(from, to) }
 * ReorderableLayout(
 *     items     = items,
 *     key       = { it.id },
 *     layout    = ReorderLayout.Grid(columns = 2),
 *     gridState = gridState
 * ) { item, isDragging -> MyCard(item, isDragging) }
 * ```
 *
 * ## Row example
 * ```kotlin
 * val listState = rememberReorderListState(ReorderLayout.Row) { from, to -> items.move(from, to) }
 * ReorderableLayout(
 *     items     = items,
 *     key       = { it.id },
 *     layout    = ReorderLayout.Row,
 *     listState = listState
 * ) { item, isDragging -> MyChip(item, isDragging) }
 * ```
 *
 * @param items       Read-only list; mutations happen through [onMove] callbacks.
 * @param key         Stable unique key per item for animated recomposition.
 * @param layout      [ReorderLayout.Row] | [ReorderLayout.Column] | [ReorderLayout.Grid]
 * @param animatable  Enables spring-physics placement animation (default true).
 * @param listState   Required for [ReorderLayout.Row] and [ReorderLayout.Column].
 * @param gridState   Required for [ReorderLayout.Grid].
 * @param spacing     Gap between items in dp (default 12).
 * @param itemContent Composable slot — receives item and [isDragging] flag.
 */
@Composable
fun <T> ReorderableLayout(
    modifier    : Modifier = Modifier,
    items       : List<T>,
    key         : (T) -> Any,
    layout      : ReorderLayout,
    animatable  : Boolean = true,
    listState   : ReorderListState? = null,
    gridState   : ReorderGridState? = null,
    spacing     : Int = 12,
    itemContent : @Composable (item: T, isDragging: Boolean) -> Unit
) {
    when (layout) {
        ReorderLayout.Row    -> {
            checkNotNull(listState) { "listState is required for ReorderLayout.Row" }
            InternalRow(items, key, listState, modifier, animatable, spacing, itemContent)
        }
        ReorderLayout.Column -> {
            checkNotNull(listState) { "listState is required for ReorderLayout.Column" }
            InternalColumn(items, key, listState, animatable, modifier, spacing, itemContent)
        }
        is ReorderLayout.Grid -> {
            checkNotNull(gridState) { "gridState is required for ReorderLayout.Grid" }
            InternalGrid(items, key, layout, animatable, gridState, modifier, spacing, itemContent)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Internal implementations
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun <T> InternalRow(
    items: List<T>, key: (T) -> Any, state: ReorderListState,
    modifier: Modifier, animatable: Boolean, spacing: Int,
    content: @Composable (T, Boolean) -> Unit
) {
    LazyRow(
        state = state.listState,
        horizontalArrangement = Arrangement.spacedBy(spacing.dp),
        modifier = modifier.reorderListInput(state, items)
    ) {
        itemsIndexed(items, key = { _, item -> key(item) }) { index, item ->
            val dragging = index == state.draggingIndex
            Box(Modifier
                .animateItem(placementSpec = if (animatable) placementSpec else null)
                .zIndex(if (dragging) 1f else 0f)
                .graphicsLayer {
                    if (dragging) { translationX = state.dragOffset; scaleX = 1.08f; scaleY = 1.08f }
                }
            ) { content(item, dragging) }
        }
    }
}

@Composable
private fun <T> InternalColumn(
    items: List<T>, key: (T) -> Any, state: ReorderListState,
    animatable: Boolean, modifier: Modifier, spacing: Int,
    content: @Composable (T, Boolean) -> Unit
) {
    LazyColumn(
        state = state.listState,
        verticalArrangement = Arrangement.spacedBy(spacing.dp),
        modifier = modifier.reorderListInput(state, items)
    ) {
        itemsIndexed(items, key = { _, item -> key(item) }) { index, item ->
            val dragging = index == state.draggingIndex
            Box(Modifier
                .animateItem(placementSpec = if (animatable) placementSpec else null)
                .zIndex(if (dragging) 1f else 0f)
                .graphicsLayer {
                    if (dragging) { translationY = state.dragOffset; scaleX = 1.08f; scaleY = 1.08f }
                }
            ) { content(item, dragging) }
        }
    }
}

@Composable
private fun <T> InternalGrid(
    items: List<T>, key: (T) -> Any, layout: ReorderLayout.Grid,
    animatable: Boolean, state: ReorderGridState, modifier: Modifier, spacing: Int,
    content: @Composable (T, Boolean) -> Unit
) {
    val gridCells = if (layout.columns != null) GridCells.Fixed(layout.columns)
    else GridCells.Adaptive(layout.minSize.dp)

    LazyVerticalGrid(
        columns = gridCells,
        state   = state.gridState,
        horizontalArrangement = Arrangement.spacedBy(spacing.dp),
        verticalArrangement   = Arrangement.spacedBy(spacing.dp),
        modifier = modifier.reorderGridInput(state, items, layout)
    ) {
        itemsIndexed(items, key = { _, item -> key(item) }) { index, item ->
            val dragging = index == state.draggingIndex
            Box(Modifier
                .animateItem(placementSpec = if (animatable) placementSpec else null)
                .zIndex(if (dragging) 1f else 0f)
                .graphicsLayer {
                    if (dragging) {
                        translationX = state.dragOffsetX
                        translationY = state.dragOffsetY
                        scaleX = 1.08f; scaleY = 1.08f
                    }
                }
            ) { content(item, dragging) }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Pointer input
// ─────────────────────────────────────────────────────────────────────────────

private fun <T> Modifier.reorderListInput(state: ReorderListState, items: List<T>): Modifier =
    pointerInput(items) {
        detectDragGesturesAfterLongPress(
            onDragStart = { offset ->
                state.listState.layoutInfo.visibleItemsInfo.firstOrNull { info ->
                    if (state.layout == ReorderLayout.Row)
                        offset.x.toInt() in info.offset..(info.offset + info.size)
                    else
                        offset.y.toInt() in info.offset..(info.offset + info.size)
                }?.let { state.startDrag(it.index) }
            },
            onDrag = { change, dragAmount ->
                change.consume()
                val sz = state.listState.layoutInfo.visibleItemsInfo.firstOrNull()?.size
                    ?: return@detectDragGesturesAfterLongPress
                state.dragBy(dragAmount, sz)
            },
            onDragEnd    = { state.endDrag() },
            onDragCancel = { state.endDrag() }
        )
    }

private fun <T> Modifier.reorderGridInput(
    state: ReorderGridState, items: List<T>, layout: ReorderLayout.Grid
): Modifier = pointerInput(items) {
    detectDragGesturesAfterLongPress(
        onDragStart = { offset ->
            state.gridState.layoutInfo.visibleItemsInfo.firstOrNull { info ->
                offset.x.toInt() in info.offset.x..(info.offset.x + info.size.width) &&
                offset.y.toInt() in info.offset.y..(info.offset.y + info.size.height)
            }?.let { state.startDrag(it.index) }
        },
        onDrag = { change, dragAmount ->
            change.consume()
            val first   = state.gridState.layoutInfo.visibleItemsInfo.firstOrNull()
                ?: return@detectDragGesturesAfterLongPress
            val columns = layout.columns ?: (size.width / first.size.width).coerceAtLeast(1)
            state.dragBy(dragAmount, first.size.width, first.size.height, columns, items.size)
        },
        onDragEnd    = { state.endDrag() },
        onDragCancel = { state.endDrag() }
    )
}
