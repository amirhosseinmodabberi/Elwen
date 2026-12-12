package com.shinewhite.elwen.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.shinewhite.elwen.ui.theme.Green100
import com.shinewhite.elwen.ui.theme.Green300
import com.shinewhite.elwen.ui.theme.Green700
import com.shinewhite.elwen.ui.theme.Green800
import com.shinewhite.elwen.ui.theme.Green900

private val songCoverGradients = listOf(
    listOf(Green700, Green300),
    listOf(Green800, Green700),
    listOf(Green300, Green100),
    listOf(Green900, Green300),
    listOf(Green700, Green100)
)

fun coverGradientIndexFor(songId: Long): Int = (songId % songCoverGradients.size).toInt()

fun coverGradientAt(index: Int): List<Color> = songCoverGradients[index]

fun coverGradientFor(songId: Long): List<Color> = coverGradientAt(coverGradientIndexFor(songId))

// Dark icon on light covers so it stays readable
@Composable
fun coverIconTint(gradientColors: List<Color>): Color =
    if (gradientColors.last().luminance() > 0.5f) Green800 else MaterialTheme.colorScheme.onBackground