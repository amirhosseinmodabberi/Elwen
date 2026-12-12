package com.shinewhite.elwen.ui.screens.player

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private const val PLACEHOLDER_BARS = 60
private const val BAR_WIDTH_FRACTION = 0.56f

@Composable
fun WaveformSeekBar(
    progress: Float,
    waveform: List<Float>?,
    activeStart: Color,
    activeEnd: Color,
    inactiveColor: Color,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnSeek by rememberUpdatedState(onSeek)
    // Negative means "not active"
    val dragFraction = remember { mutableFloatStateOf(-1f) }
    val seekHold = remember { mutableFloatStateOf(-1f) }

    val animatedProgress = animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(500, easing = LinearEasing),
        label = "waveform progress"
    )
    val reveal = animateFloatAsState(
        targetValue = if (waveform != null) 1f else 0f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "waveform reveal"
    )
    val shimmer = rememberInfiniteTransition(label = "waveform shimmer").animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing)),
        label = "waveform shimmer phase"
    )

    // Keeps the bar at the seek target until the player reports the new position
    LaunchedEffect(progress) {
        if (seekHold.floatValue >= 0f && abs(progress - seekHold.floatValue) < 0.03f) {
            seekHold.floatValue = -1f
        }
    }
    LaunchedEffect(seekHold.floatValue) {
        if (seekHold.floatValue >= 0f) {
            delay(1_500)
            seekHold.floatValue = -1f
        }
    }

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val fraction = (offset.x / size.width).coerceIn(0f, 1f)
                    seekHold.floatValue = fraction
                    currentOnSeek(fraction)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { dragFraction.floatValue = (it.x / size.width).coerceIn(0f, 1f) },
                    onDragEnd = {
                        seekHold.floatValue = dragFraction.floatValue
                        currentOnSeek(dragFraction.floatValue)
                        dragFraction.floatValue = -1f
                    },
                    onDragCancel = { dragFraction.floatValue = -1f },
                    onHorizontalDrag = { change, _ ->
                        dragFraction.floatValue = (change.position.x / size.width).coerceIn(0f, 1f)
                    }
                )
            }
    ) {
        val shown = when {
            dragFraction.floatValue >= 0f -> dragFraction.floatValue
            seekHold.floatValue >= 0f -> seekHold.floatValue
            else -> animatedProgress.value
        }
        val count = waveform?.size ?: PLACEHOLDER_BARS
        val slot = size.width / count
        val barWidth = slot * BAR_WIDTH_FRACTION
        val minHeight = barWidth
        val playedX = size.width * shown
        val playedBrush = Brush.horizontalGradient(
            colors = listOf(activeStart, activeEnd),
            startX = 0f,
            endX = size.width
        )
        val inactiveBrush = SolidColor(inactiveColor)

        for (index in 0 until count) {
            val amplitude = waveform?.getOrNull(index) ?: 0f
            // Traveling wave shown while the real waveform is still being computed
            val placeholder = 0.22f + 0.12f * sin(index * 0.5f - shimmer.value)
            val value = lerp(placeholder, amplitude, reveal.value)
            val height = minHeight + (size.height - minHeight) * value
            val x = slot * index + (slot - barWidth) / 2f
            val isPlayed = x + barWidth / 2f <= playedX

            drawRoundRect(
                brush = if (isPlayed) playedBrush else inactiveBrush,
                topLeft = Offset(x, (size.height - height) / 2f),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(barWidth / 2f)
            )
        }
    }
}