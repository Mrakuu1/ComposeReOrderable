package com.mrakuu.compose.demo.ui.screens.selecteditems

import com.mrakuu.compose.demo.domain.model.SelectableItem
import com.mrakuu.compose.demo.mvi.UiEffect
import com.mrakuu.compose.demo.mvi.UiIntent
import com.mrakuu.compose.demo.mvi.UiState

data class SelectedItemsState(
    val allItems      : List<SelectableItem> = emptyList(),
    val selectedItems : List<SelectableItem> = emptyList()
) : UiState

sealed interface SelectedItemsIntent : UiIntent {
    data object LoadItems                                      : SelectedItemsIntent
    data class  ToggleItem(val item: SelectableItem)           : SelectedItemsIntent
    data class  ReorderSelected(val from: Int, val to: Int)    : SelectedItemsIntent
    data class  RemoveItem(val item: SelectableItem)           : SelectedItemsIntent
}

sealed interface SelectedItemsEffect : UiEffect {
    data class ShowMessage(val text: String) : SelectedItemsEffect
}
