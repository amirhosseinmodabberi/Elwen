package com.shinewhite.elwen.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

@Composable
fun ElwenTheme(
    palette: ElwenPalette = ElwenPaletteState.current,
    content: @Composable () -> Unit
) {
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            primaryContainer = palette.container,
            onPrimaryContainer = palette.text,
            background = palette.base,
            onBackground = palette.text,
            surface = palette.surface,
            onSurface = palette.text,
            surfaceVariant = palette.raised,
            onSurfaceVariant = palette.accent,
            surfaceContainerLowest = palette.base,
            surfaceContainerLow = palette.surface,
            surfaceContainer = palette.surface,
            surfaceContainerHigh = palette.raised,
            surfaceContainerHighest = palette.container,
            outlineVariant = palette.text.copy(alpha = 0.18f)
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            primaryContainer = palette.container,
            onPrimaryContainer = palette.text,
            background = palette.base,
            onBackground = palette.text,
            surface = palette.surface,
            onSurface = palette.text,
            surfaceVariant = palette.raised,
            onSurfaceVariant = palette.accent,
            surfaceContainerLowest = palette.base,
            surfaceContainerLow = palette.surface,
            surfaceContainer = palette.surface,
            surfaceContainerHigh = palette.raised,
            surfaceContainerHighest = palette.container,
            outlineVariant = palette.text.copy(alpha = 0.18f)
        )
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}