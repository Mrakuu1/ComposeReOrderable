package com.mrakuu.compose.demo.ui.screens.menu

import com.mrakuu.compose.demo.domain.model.MenuItem
import com.mrakuu.compose.demo.mvi.UiEffect
import com.mrakuu.compose.demo.mvi.UiIntent
import com.mrakuu.compose.demo.mvi.UiState

data class MenuState(
    val items      : List<MenuItem> = emptyList(),
    val isLoading  : Boolean        = true,
    val isEditMode : Boolean        = false,
    val error      : String?        = null
) : UiState

sealed interface MenuIntent : UiIntent {
    data object LoadItems                                 : MenuIntent
    data class  ReorderItems(val from: Int, val to: Int) : MenuIntent
    data object ToggleEditMode                            : MenuIntent
    data class  ItemClicked(val item: MenuItem)           : MenuIntent
}

sealed interface MenuEffect : UiEffect {
    data class NavigateTo(val route: String)     : MenuEffect
    data class ShowSnackbar(val message: String) : MenuEffect
}
