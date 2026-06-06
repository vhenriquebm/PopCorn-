package com.example.popcorn.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object PopCornColors {
    val Background = Color(0xFFECF0F1)
    val Surface = Color(0xFF34495E)
    val Accent = Color(0xFFD35400)
    val OnSurface = Color.White
}

@Composable
fun PopCornTheme(content: @Composable () -> Unit) {
    val colors = darkColorScheme(
        background = PopCornColors.Background,
        surface = PopCornColors.Surface,
        primary = PopCornColors.Accent,
        onPrimary = Color.White,
        onBackground = Color(0xFF2C3E50),
        onSurface = PopCornColors.OnSurface
    )
    MaterialTheme(colorScheme = colors, content = content)
}
