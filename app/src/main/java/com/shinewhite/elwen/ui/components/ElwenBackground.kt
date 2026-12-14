package com.shinewhite.elwen.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.shinewhite.elwen.ui.theme.ElwenPaletteState

// Base gradient with soft light haze, like the glow spots in the Figma design
fun Modifier.elwenBackground(): Modifier = drawBehind {
    val palette = ElwenPaletteState.current
    drawRect(Brush.verticalGradient(listOf(palette.base, palette.surface)))
    drawRect(
        Brush.radialGradient(
            colors = listOf(palette.glowTop, Color.Transparent),
            center = Offset(size.width * 0.95f, size.height * 0.02f),
            radius = size.width * 0.9f
        )
    )
    drawRect(
        Brush.radialGradient(
            colors = listOf(palette.glowSide, Color.Transparent),
            center = Offset(0f, size.height * 0.62f),
            radius = size.width * 0.85f
        )
    )
    drawRect(
        Brush.radialGradient(
            colors = listOf(palette.glowBottom, Color.Transparent),
            center = Offset(size.width * 0.9f, size.height * 0.92f),
            radius = size.width * 0.7f
        )
    )
}