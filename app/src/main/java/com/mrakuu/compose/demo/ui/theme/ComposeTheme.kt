package com.mrakuu.compose.demo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary    = Color(0xFF5AB2F0),
    onPrimary  = Color.White,
    surface    = Color.White,
    background = Color(0xFFF5F5F5)
)

@Composable
fun ComposeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}
