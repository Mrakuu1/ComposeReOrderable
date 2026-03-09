# Compose — Drag-to-Reorder MVI

Multi-module Android project for [github.com/Mrakuu1/Compose](https://github.com/Mrakuu1/Compose).

---

## Modules

| Module | Package | Purpose |
|---|---|---|
| `:reorder` | `com.mrakuu.compose.reorder` | Reusable library — pure Compose, zero Hilt/ViewModel |
| `:app` | `com.mrakuu.compose.demo` | Demo app — MVI + Hilt consuming `:reorder` |

---

## :reorder — Public API

```
ReorderLayout           sealed class: Row / Column / Grid(columns, minSize)
ReorderListState        drag state for Row & Column
ReorderGridState        drag state for Grid
rememberReorderListState()
rememberReorderGridState()
ReorderableLayout()     single composable entry-point
MutableList<T>.move()   in-place swap helper
```

### Grid (2 columns)
```kotlin
val gridState = rememberReorderGridState { from, to ->
    viewModel.onIntent(MenuIntent.ReorderItems(from, to))
}
ReorderableLayout(
    items     = items,
    key       = { it.id },
    layout    = ReorderLayout.Grid(columns = 2),
    gridState = gridState,
    animatable = true
) { item, isDragging -> MyCard(item, isDragging) }
```

### Horizontal Row
```kotlin
val listState = rememberReorderListState(ReorderLayout.Row) { from, to ->
    viewModel.onIntent(MyIntent.Reorder(from, to))
}
ReorderableLayout(
    items     = items,
    key       = { it.id },
    layout    = ReorderLayout.Row,
    listState = listState
) { item, isDragging -> MyChip(item, isDragging) }
```

---

## :app — MVI Architecture

```
Screen ──intent──► ViewModel ──setState──► UiState ──► Screen
                       └──sendEffect──► UiEffect ──► LaunchedEffect
```

### Demo screens
| Screen | Layout | Shows |
|---|---|---|
| `MenuScreen` | 2-col Grid | Grid reorder + edit-mode FAB |
| `SelectedItemsScreen` | Horizontal Row | Chip reorder + select/deselect |

---

## Setup

```bash
git clone https://github.com/Mrakuu1/Compose.git
cd Compose
# Copy reorder/ and app/ folders from this zip
# Add to settings.gradle.kts: include(":reorder") include(":app")
```

Min SDK 26 · Compose BOM 2024.09 · Kotlin 2.0 · Hilt 2.52
