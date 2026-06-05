package com.example.thenewsapp.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = NewsRed,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = NewsRedDark,
    secondary = NewsInk,
    tertiary = NewsAccent,
    error = ErrorRed,
    background = SurfaceLight
)

@Composable
fun TheNewsAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
