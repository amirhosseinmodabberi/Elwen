package com.shinewhite.elwen.ui.screens.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shinewhite.elwen.ui.components.ElwenCover
import com.shinewhite.elwen.ui.components.coverGradientFor
import com.shinewhite.elwen.ui.theme.ElwenTheme

private const val SPIN_DURATION_MS = 9_000

@Composable
fun SpinningDisc(
    coverPath: String?,
    gradientColors: List<Color>,
    isSpinning: Boolean,
    modifier: Modifier = Modifier,
    iconSize: Dp = 72.dp
) {
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(isSpinning) {
        if (isSpinning) {
            while (true) {
                rotation.animateTo(
                    targetValue = rotation.value + 360f,
                    animationSpec = tween(SPIN_DURATION_MS, easing = LinearEasing)
                )
                rotation.snapTo(rotation.value % 360f)
            }
        }
    }

    Box(
        modifier = modifier
            .graphicsLayer { rotationZ = rotation.value }
            .clip(CircleShape)
    ) {
        ElwenCover(
            coverPath = coverPath,
            gradientColors = gradientColors,
            iconSize = iconSize,
            modifier = Modifier.fillMaxSize()
        )

        val holeColor = MaterialTheme.colorScheme.background

        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            listOf(0.93f, 0.82f, 0.71f, 0.6f, 0.49f).forEach { fraction ->
                drawCircle(
                    color = Color.Black.copy(alpha = 0.16f),
                    radius = radius * fraction,
                    style = Stroke(1.dp.toPx())
                )
            }
            drawCircle(
                color = Color.Black.copy(alpha = 0.35f),
                radius = radius - 1.5.dp.toPx(),
                style = Stroke(3.dp.toPx())
            )
            drawCircle(color = Color.Black.copy(alpha = 0.28f), radius = radius * 0.24f)
            drawCircle(color = holeColor, radius = radius * 0.1f)
            drawCircle(
                color = Color.White.copy(alpha = 0.45f),
                radius = radius * 0.1f,
                style = Stroke(1.5.dp.toPx())
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF051F20)
@Composable
private fun SpinningDiscPreview() {
    ElwenTheme {
        SpinningDisc(
            coverPath = null,
            gradientColors = coverGradientFor(2),
            isSpinning = false,
            modifier = Modifier.size(200.dp)
        )
    }
}