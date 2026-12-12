package com.shinewhite.elwen.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.shinewhite.elwen.ui.theme.Green100
import com.shinewhite.elwen.ui.theme.Green300
import com.shinewhite.elwen.ui.theme.Green700
import com.shinewhite.elwen.ui.theme.Green900
import com.shinewhite.elwen.ui.theme.Green950

// Dark base with soft light haze, like the glow spots in the Figma design
fun Modifier.elwenBackground(): Modifier = drawBehind {
    drawRect(Brush.verticalGradient(listOf(Green950, Green900)))
    drawRect(
        Brush.radialGradient(
            colors = listOf(Green700.copy(alpha = 0.55f), Color.Transparent),
            center = Offset(size.width * 0.95f, size.height * 0.02f),
            radius = size.width * 0.9f
        )
    )
    drawRect(
        Brush.radialGradient(
            colors = listOf(Green300.copy(alpha = 0.20f), Color.Transparent),
            center = Offset(0f, size.height * 0.62f),
            radius = size.width * 0.85f
        )
    )
    drawRect(
        Brush.radialGradient(
            colors = listOf(Green100.copy(alpha = 0.12f), Color.Transparent),
            center = Offset(size.width * 0.9f, size.height * 0.92f),
            radius = size.width * 0.7f
        )
    )
}