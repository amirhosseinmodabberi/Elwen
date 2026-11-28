package com.shinewhite.elwen.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ElwenColorScheme = darkColorScheme(
    primary = Green300,
    onPrimary = Green950,
    primaryContainer = Green700,
    onPrimaryContainer = Green100,
    background = Green950,
    onBackground = Green100,
    surface = Green900,
    onSurface = Green100,
    surfaceVariant = Green800,
    onSurfaceVariant = Green300
)

@Composable
fun ElwenTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ElwenColorScheme, content = content)
}