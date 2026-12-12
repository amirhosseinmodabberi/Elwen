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
    onSurfaceVariant = Green300,
    surfaceContainerLowest = Green950,
    surfaceContainerLow = Green900,
    surfaceContainer = Green900,
    surfaceContainerHigh = Green800,
    surfaceContainerHighest = Green700,
    outlineVariant = Green100.copy(alpha = 0.18f)
)

@Composable
fun ElwenTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ElwenColorScheme, content = content)
}