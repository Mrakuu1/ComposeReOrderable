package com.mrakuu.compose.reorder

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset

/**
 * Drag state for [ReorderLayout.Row] and [ReorderLayout.Column].
 *
 * @param listState  Underlying [LazyListState].
 * @param layout     Must be [ReorderLayout.Row] or [ReorderLayout.Column].
 * @param onMove     Fired every time two adjacent items swap during a drag.
 */
class ReorderListState(
    val listState : LazyListState,
    val layout    : ReorderLayout,
    val onMove    : (from: Int, to: Int) -> Unit
) {
    var draggingIndex: Int?  by mutableStateOf(null);  private set
    var dragOffset   : Float by mutableFloatStateOf(0f); private set

    fun startDrag(index: Int) { draggingIndex = index; dragOffset = 0f }

    fun dragBy(delta: Offset, itemSize: Int) {
        dragOffset += if (layout == ReorderLayout.Row) delta.x else delta.y
        val index  = draggingIndex ?: return
        val move   = (dragOffset / itemSize).toInt()
        if (move != 0) {
            val newIndex = (index + move).coerceIn(0, listState.layoutInfo.totalItemsCount - 1)
            if (newIndex != index) {
                onMove(index, newIndex)
                draggingIndex = newIndex
                dragOffset   -= move * itemSize
            }
        }
    }

    fun endDrag() { draggingIndex = null; dragOffset = 0f }
}
