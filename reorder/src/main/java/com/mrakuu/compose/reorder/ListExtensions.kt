package com.mrakuu.compose.reorder

/** Moves the element at [from] to [to] in-place. No-op if indices are equal. */
fun <T> MutableList<T>.move(from: Int, to: Int) {
    if (from == to) return
    add(to, removeAt(from))
}
