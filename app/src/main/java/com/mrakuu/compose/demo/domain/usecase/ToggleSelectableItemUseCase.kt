package com.mrakuu.compose.demo.domain.usecase

import com.mrakuu.compose.demo.domain.model.SelectableItem
import javax.inject.Inject

class ToggleSelectableItemUseCase @Inject constructor() {
    operator fun invoke(
        allItems      : List<SelectableItem>,
        selectedItems : List<SelectableItem>,
        item          : SelectableItem
    ): Pair<List<SelectableItem>, List<SelectableItem>> =
        if (item.isSelected) {
            allItems.map { if (it.id == item.id) it.copy(isSelected = false) else it } to
                selectedItems.filter { it.id != item.id }
        } else {
            allItems.map { if (it.id == item.id) it.copy(isSelected = true) else it } to
                (selectedItems + item.copy(isSelected = true))
        }
}
