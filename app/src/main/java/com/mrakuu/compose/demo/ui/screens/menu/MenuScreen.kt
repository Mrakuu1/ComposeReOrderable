package com.mrakuu.compose.demo.ui.screens.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mrakuu.compose.demo.domain.model.MenuItem
import com.mrakuu.compose.reorder.ReorderLayout
import com.mrakuu.compose.reorder.ReorderableLayout
import com.mrakuu.compose.reorder.rememberReorderGridState
import kotlinx.coroutines.flow.collectLatest

/**
 * Demo Screen 1 — 2-column grid with drag-to-reorder.
 * Tap the FAB to toggle edit mode. Long-press any card to drag.
 */
@Composable
fun MenuScreen(viewModel: MenuViewModel = hiltViewModel()) {

    val state        by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHost = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is MenuEffect.ShowSnackbar -> snackbarHost.showSnackbar(effect.message)
                is MenuEffect.NavigateTo   -> { /* hook up NavController here */ }
            }
        }
    }

    val items = remember { mutableStateListOf<MenuItem>() }
    LaunchedEffect(state.items) { items.clear(); items.addAll(state.items) }

    val reorderState = rememberReorderGridState { from, to ->
        viewModel.onIntent(MenuIntent.ReorderItems(from, to))
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHost) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.onIntent(MenuIntent.ToggleEditMode) },
                icon    = { Icon(Icons.Default.Edit, contentDescription = null) },
                text    = { Text(if (state.isEditMode) "Done" else "Reorder") }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text(
                text       = if (state.isEditMode) "Long-press to drag & reorder" else "Menu",
                style      = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier   = Modifier.padding(bottom = 12.dp)
            )
            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                ReorderableLayout(
                    items      = items,
                    key        = { it.id },
                    layout     = ReorderLayout.Grid(columns = 2),
                    gridState  = reorderState,
                    animatable = true,
                    modifier   = Modifier.fillMaxWidth(),
                    spacing    = 12
                ) { item, isDragging ->
                    MenuItemCard(item, isDragging, state.isEditMode) {
                        viewModel.onIntent(MenuIntent.ItemClicked(item))
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuItemCard(
    item      : MenuItem,
    isDragging: Boolean,
    isEditMode: Boolean,
    onClick   : () -> Unit
) {
    val tint = Color(item.colorHex)
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .aspectRatio(1.2f)
            .clickable(onClick = onClick)
            .then(if (isEditMode) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp)) else Modifier),
        shape     = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(if (isDragging) 10.dp else 2.dp),
        colors    = CardDefaults.cardColors(containerColor = tint.copy(alpha = 0.12f))
    ) {
        Column(
            modifier            = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(tint.copy(alpha = 0.28f)),
                contentAlignment = Alignment.Center
            ) {
                Text(item.title.first().toString(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = tint, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            Text(item.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}
