package com.shinewhite.elwen.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur

@Composable
fun Modifier.glass(
    shape: Shape,
    fillAlpha: Float = 0.10f,
    tint: Color = MaterialTheme.colorScheme.onBackground
): Modifier = this
    .clip(shape)
    .background(tint.copy(alpha = fillAlpha))
    .border(1.dp, tint.copy(alpha = 0.18f), shape)

@Composable
fun Modifier.glassBlur(hazeState: HazeState, shape: Shape): Modifier {
    val tint = MaterialTheme.colorScheme.onBackground
    return this
        .clip(shape)
        .hazeBlur(
            input = HazeInput.Sources(hazeState),
            style = HazeBlurStyle {
                blurRadius(24.dp)
                noiseFactor(0.05f)
                colorEffects(listOf(HazeColorEffect.tint(tint.copy(alpha = 0.10f))))
            }
        )
        .border(1.dp, tint.copy(alpha = 0.18f), shape)
}