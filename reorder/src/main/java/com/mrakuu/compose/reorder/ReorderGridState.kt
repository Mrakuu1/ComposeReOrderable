package com.mrakuu.compose.reorder

import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset

/**
 * Drag state for [ReorderLayout.Grid].
 *
 * @param gridState  Underlying [LazyGridState].
 * @param onMove     Fired every time two items swap during a drag.
 */
class ReorderGridState(
    val gridState : LazyGridState,
    val onMove    : (from: Int, to: Int) -> Unit
) {
    var draggingIndex: Int?  by mutableStateOf(null);    private set
    var dragOffsetX  : Float by mutableFloatStateOf(0f); private set
    var dragOffsetY  : Float by mutableFloatStateOf(0f); private set

    fun startDrag(index: Int) { draggingIndex = index; dragOffsetX = 0f; dragOffsetY = 0f }

    fun dragBy(delta: Offset, itemWidth: Int, itemHeight: Int, columnCount: Int, totalItems: Int) {
        dragOffsetX += delta.x; dragOffsetY += delta.y
        val index   = draggingIndex ?: return
        val colMove = (dragOffsetX / itemWidth).toInt()
        val rowMove = (dragOffsetY / itemHeight).toInt()
        val linMove = rowMove * columnCount + colMove
        if (linMove != 0) {
            val newIndex = (index + linMove).coerceIn(0, totalItems - 1)
            if (newIndex != index) {
                onMove(index, newIndex)
                draggingIndex = newIndex
                dragOffsetX  -= colMove * itemWidth
                dragOffsetY  -= rowMove * itemHeight
            }
        }
    }

    fun endDrag() { draggingIndex = null; dragOffsetX = 0f; dragOffsetY = 0f }
}
