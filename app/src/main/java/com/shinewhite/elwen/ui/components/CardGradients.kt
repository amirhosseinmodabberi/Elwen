package com.shinewhite.elwen.ui.components

import androidx.compose.ui.graphics.Color
import com.shinewhite.elwen.ui.theme.Green700
import com.shinewhite.elwen.ui.theme.Green800
import com.shinewhite.elwen.ui.theme.Green900

private val recentCardGradients = listOf(
    listOf(Green800, Green700),
    listOf(Green900, Green700),
    listOf(Green700, Green800)
)

fun recentCardGradientFor(index: Int): List<Color> =
    recentCardGradients[index % recentCardGradients.size]