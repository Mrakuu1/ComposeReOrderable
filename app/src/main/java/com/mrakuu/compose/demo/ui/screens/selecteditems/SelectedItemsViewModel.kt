package com.mrakuu.compose.demo.ui.screens.selecteditems

import com.mrakuu.compose.demo.domain.model.SelectableItem
import com.mrakuu.compose.demo.domain.usecase.ReorderSelectableItemsUseCase
import com.mrakuu.compose.demo.domain.usecase.ToggleSelectableItemUseCase
import com.mrakuu.compose.demo.mvi.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SelectedItemsViewModel @Inject constructor(
    private val reorderItems : ReorderSelectableItemsUseCase,
    private val toggleItem   : ToggleSelectableItemUseCase
) : BaseViewModel<SelectedItemsState, SelectedItemsIntent, SelectedItemsEffect>(
    SelectedItemsState()
) {
    init { onIntent(SelectedItemsIntent.LoadItems) }

    override suspend fun handleIntent(intent: SelectedItemsIntent) {
        when (intent) {
            SelectedItemsIntent.LoadItems -> setState {
                copy(allItems = listOf(
                    "Kotlin", "Jetpack Compose", "MVI", "Hilt", "Coroutines",
                    "Flow", "Navigation", "Room", "Retrofit", "Coil"
                ).mapIndexed { i, label -> SelectableItem("item_$i", label) })
            }
            is SelectedItemsIntent.ToggleItem -> {
                val (a, s) = toggleItem(currentState.allItems, currentState.selectedItems, intent.item)
                setState { copy(allItems = a, selectedItems = s) }
                val msg = if (intent.item.isSelected) "Removed ${intent.item.label}" else "Added ${intent.item.label}"
                sendEffect(SelectedItemsEffect.ShowMessage(msg))
            }
            is SelectedItemsIntent.ReorderSelected ->
                setState { copy(selectedItems = reorderItems(selectedItems, intent.from, intent.to)) }
            is SelectedItemsIntent.RemoveItem -> {
                val (a, s) = toggleItem(currentState.allItems, currentState.selectedItems, intent.item.copy(isSelected = true))
                setState { copy(allItems = a, selectedItems = s) }
            }
        }
    }
}
