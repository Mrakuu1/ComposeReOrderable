package com.mrakuu.compose.demo.domain.model

data class MenuItem(
    val id       : String,
    val title    : String,
    val iconRes  : Int,
    val colorHex : Long,
    val position : Int
)
