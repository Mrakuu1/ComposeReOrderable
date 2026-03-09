package com.mrakuu.compose.demo.ui.screens.menu

import androidx.lifecycle.viewModelScope
import com.mrakuu.compose.demo.data.repository.MenuRepository
import com.mrakuu.compose.demo.domain.usecase.ReorderMenuItemsUseCase
import com.mrakuu.compose.demo.mvi.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MenuViewModel @Inject constructor(
    private val repository   : MenuRepository,
    private val reorderItems : ReorderMenuItemsUseCase
) : BaseViewModel<MenuState, MenuIntent, MenuEffect>(MenuState()) {

    init { onIntent(MenuIntent.LoadItems) }

    override suspend fun handleIntent(intent: MenuIntent) {
        when (intent) {
            MenuIntent.LoadItems -> viewModelScope.launch {
                runCatching { repository.getMenuItems() }
                    .onSuccess { setState { copy(items = it, isLoading = false) } }
                    .onFailure {
                        setState { copy(isLoading = false, error = it.message) }
                        sendEffect(MenuEffect.ShowSnackbar("Failed to load items"))
                    }
            }
            is MenuIntent.ReorderItems  ->
                setState { copy(items = reorderItems(items, intent.from, intent.to)) }
            MenuIntent.ToggleEditMode   ->
                setState { copy(isEditMode = !isEditMode) }
            is MenuIntent.ItemClicked   ->
                if (!currentState.isEditMode) sendEffect(MenuEffect.NavigateTo(intent.item.id))
        }
    }
}
