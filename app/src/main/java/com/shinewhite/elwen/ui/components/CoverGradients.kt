package com.shinewhite.elwen.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.shinewhite.elwen.ui.theme.ElwenPaletteState

fun coverGradientIndexFor(songId: Long): Int =
    (songId % ElwenPaletteState.current.coverGradients.size).toInt()

fun coverGradientAt(index: Int): List<Color> = ElwenPaletteState.current.coverGradients[index]

fun coverGradientFor(songId: Long): List<Color> = coverGradientAt(coverGradientIndexFor(songId))

// Dark icon on light covers so it stays readable
@Composable
fun coverIconTint(gradientColors: List<Color>): Color {
    val palette = ElwenPaletteState.current
    return if (gradientColors.last().luminance() > 0.5f) palette.iconOnLight else palette.iconOnDark
}