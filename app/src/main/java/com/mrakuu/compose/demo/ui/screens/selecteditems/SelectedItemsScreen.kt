package com.mrakuu.compose.demo.ui.screens.selecteditems

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mrakuu.compose.demo.domain.model.SelectableItem
import com.mrakuu.compose.reorder.ReorderLayout
import com.mrakuu.compose.reorder.ReorderableLayout
import com.mrakuu.compose.reorder.move
import com.mrakuu.compose.reorder.rememberReorderListState
import kotlinx.coroutines.flow.collectLatest

/**
 * Demo Screen 2 — horizontal row of selected chips, drag-to-reorder.
 * Select items from the list below; long-press any chip to reorder.
 */
@Composable
fun SelectedItemsScreen(viewModel: SelectedItemsViewModel = hiltViewModel()) {

    val state        by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHost = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { e ->
            if (e is SelectedItemsEffect.ShowMessage) snackbarHost.showSnackbar(e.text)
        }
    }

    val selectedItems = remember { mutableStateListOf<SelectableItem>() }
    LaunchedEffect(state.selectedItems) { selectedItems.clear(); selectedItems.addAll(state.selectedItems) }

    val reorderState = rememberReorderListState(ReorderLayout.Row) { from, to ->
        selectedItems.move(from, to)
        viewModel.onIntent(SelectedItemsIntent.ReorderSelected(from, to))
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHost) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Selected Tags", style = MaterialTheme.typography.headlineSmall)

            if (selectedItems.isNotEmpty()) {
                Text("Long-press a chip to drag & reorder",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.outline)

                ReorderableLayout(
                    items      = selectedItems,
                    key        = { it.id },
                    layout     = ReorderLayout.Row,
                    animatable = true,
                    listState  = reorderState,
                    modifier   = Modifier.fillMaxWidth()
                ) { item, isDragging ->
                    InputChip(
                        selected     = true,
                        onClick      = { viewModel.onIntent(SelectedItemsIntent.RemoveItem(item)) },
                        label        = { Text(item.label) },
                        trailingIcon = { Icon(Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp)) },
                        border       = if (isDragging) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                    )
                }
                HorizontalDivider()
            }

            Text("Available Tags", style = MaterialTheme.typography.titleMedium)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.allItems, key = { it.id }) { item ->
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(item.label, style = MaterialTheme.typography.bodyLarge)
                        FilterChip(
                            selected = item.isSelected,
                            onClick  = { viewModel.onIntent(SelectedItemsIntent.ToggleItem(item)) },
                            label    = { Text(if (item.isSelected) "Selected" else "Select") },
                            shape    = RoundedCornerShape(50)
                        )
                    }
                }
            }
        }
    }
}
