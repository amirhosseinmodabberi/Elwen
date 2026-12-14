package com.shinewhite.elwen.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import com.shinewhite.elwen.ui.theme.ElwenPaletteState

data class CoverTheme(
    val base: Color,
    val glowA: Color,
    val glowB: Color,
    val accentA: Color,
    val accentB: Color
) {
    companion object {
        val Default: CoverTheme
            get() = ElwenPaletteState.current.let { fromColors(it.accent, it.container) }

        // Builds a theme from the two main colors of a cover; "dark" picks a dark or a light base
        fun fromColors(first: Color, second: Color, dark: Boolean = true): CoverTheme =
            if (dark) {
                CoverTheme(
                    base = adjust(
                        lerp(first, second, 0.5f),
                        saturationMax = 0.55f,
                        lightness = 0.07f
                    ),
                    glowA = adjust(first, saturationMin = 0.35f, lightness = 0.38f),
                    glowB = adjust(second, saturationMin = 0.35f, lightness = 0.32f),
                    accentA = adjust(first, saturationMin = 0.4f, lightness = 0.62f),
                    accentB = adjust(second, saturationMin = 0.4f, lightness = 0.68f)
                )
            } else {
                CoverTheme(
                    base = adjust(
                        lerp(first, second, 0.5f),
                        saturationMax = 0.35f,
                        lightness = 0.95f
                    ),
                    glowA = adjust(first, saturationMin = 0.3f, lightness = 0.80f),
                    glowB = adjust(second, saturationMin = 0.3f, lightness = 0.82f),
                    accentA = adjust(first, saturationMin = 0.4f, lightness = 0.40f),
                    accentB = adjust(second, saturationMin = 0.4f, lightness = 0.45f)
                )
            }
    }
}

private fun adjust(
    color: Color,
    saturationMin: Float = 0f,
    saturationMax: Float = 1f,
    lightness: Float
): Color {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color.toArgb(), hsl)
    hsl[1] = hsl[1].coerceIn(saturationMin, saturationMax)
    hsl[2] = lightness
    return Color(ColorUtils.HSLToColor(hsl))
}

@Composable
fun rememberAnimatedCoverTheme(target: CoverTheme): CoverTheme {
    val spec = tween<Color>(durationMillis = 700)
    val base by animateColorAsState(target.base, spec, label = "theme base")
    val glowA by animateColorAsState(target.glowA, spec, label = "theme glow a")
    val glowB by animateColorAsState(target.glowB, spec, label = "theme glow b")
    val accentA by animateColorAsState(target.accentA, spec, label = "theme accent a")
    val accentB by animateColorAsState(target.accentB, spec, label = "theme accent b")
    return CoverTheme(base, glowA, glowB, accentA, accentB)
}

// Dark base with two colored glows, like the cover-colored player background in the reference
fun Modifier.coverThemeBackground(theme: CoverTheme): Modifier = drawBehind {
    drawRect(theme.base)
    drawRect(
        Brush.radialGradient(
            colors = listOf(theme.glowB.copy(alpha = 0.65f), Color.Transparent),
            center = Offset(size.width * 0.95f, size.height * 0.05f),
            radius = size.width * 1.1f
        )
    )
    drawRect(
        Brush.radialGradient(
            colors = listOf(theme.glowA.copy(alpha = 0.6f), Color.Transparent),
            center = Offset(0f, size.height * 0.75f),
            radius = size.width * 1.2f
        )
    )
}