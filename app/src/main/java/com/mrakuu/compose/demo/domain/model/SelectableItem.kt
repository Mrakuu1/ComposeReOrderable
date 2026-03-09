package com.mrakuu.compose.demo.domain.model

data class SelectableItem(
    val id         : String,
    val label      : String,
    val isSelected : Boolean = false
)
