package com.mrakuu.compose.demo.domain.usecase

import com.mrakuu.compose.demo.domain.model.SelectableItem
import javax.inject.Inject

class ReorderSelectableItemsUseCase @Inject constructor() {
    operator fun invoke(items: List<SelectableItem>, from: Int, to: Int): List<SelectableItem> {
        if (from == to || from !in items.indices || to !in items.indices) return items
        return items.toMutableList().also { it.add(to, it.removeAt(from)) }
    }
}
