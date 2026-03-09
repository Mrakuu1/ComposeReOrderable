package com.mrakuu.compose.demo.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mrakuu.compose.demo.ui.screens.menu.MenuScreen
import com.mrakuu.compose.demo.ui.screens.selecteditems.SelectedItemsScreen

sealed class Screen(val route: String) {
    data object Menu          : Screen("menu")
    data object SelectedItems : Screen("selected_items")
}

@Composable
fun AppNavGraph() {
    val nav = rememberNavController()
    NavHost(nav, startDestination = Screen.Menu.route) {
        composable(Screen.Menu.route)          { MenuScreen() }
        composable(Screen.SelectedItems.route) { SelectedItemsScreen() }
    }
}
