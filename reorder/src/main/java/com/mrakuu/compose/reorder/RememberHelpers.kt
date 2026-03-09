package com.mrakuu.compose.reorder

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * Creates and remembers a [ReorderListState] for [ReorderLayout.Row] or [ReorderLayout.Column].
 */
@Composable
fun rememberReorderListState(
    layout    : ReorderLayout,
    listState : LazyListState = rememberLazyListState(),
    onMove    : (from: Int, to: Int) -> Unit
): ReorderListState = remember(listState) {
    ReorderListState(listState, layout, onMove)
}

/**
 * Creates and remembers a [ReorderGridState] for [ReorderLayout.Grid].
 */
@Composable
fun rememberReorderGridState(
    gridState : LazyGridState = rememberLazyGridState(),
    onMove    : (from: Int, to: Int) -> Unit
): ReorderGridState = remember(gridState) {
    ReorderGridState(gridState, onMove)
}
