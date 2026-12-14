package com.shinewhite.elwen.ui.components

import androidx.compose.ui.graphics.Color
import com.shinewhite.elwen.ui.theme.ElwenPaletteState

fun recentCardGradientFor(index: Int): List<Color> {
    val gradients = ElwenPaletteState.current.cardGradients
    return gradients[index % gradients.size]
}