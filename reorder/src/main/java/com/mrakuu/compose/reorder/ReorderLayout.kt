package com.mrakuu.compose.reorder

/**
 * Selects which lazy-layout variant [ReorderableLayout] renders.
 */
sealed class ReorderLayout {
    /** Horizontal scrolling row */
    data object Row : ReorderLayout()

    /** Vertical scrolling column */
    data object Column : ReorderLayout()

    /**
     * Vertical grid.
     * @param columns Fixed column count. Null → [GridCells.Adaptive] with [minSize] dp.
     */
    data class Grid(
        val columns: Int? = 2,
        val minSize: Int  = 120
    ) : ReorderLayout()
}
