package com.shinewhite.elwen.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

@Immutable
data class ElwenPalette(
    val id: String,
    val name: String,
    val isDark: Boolean,
    // The raw colors, shown as preview circles in Settings
    val swatches: List<Color>,
    val base: Color,
    val surface: Color,
    val raised: Color,
    val container: Color,
    val accent: Color,
    val text: Color,
    val onAccent: Color,
    val glowTop: Color,
    val glowSide: Color,
    val glowBottom: Color,
    val iconOnLight: Color,
    val iconOnDark: Color,
    val coverGradients: List<List<Color>>,
    val cardGradients: List<List<Color>>
)

// Holds the active palette. Plain functions (like cover gradients) read it directly,
// and composables that read it update by themselves when the theme changes
object ElwenPaletteState {
    var current by mutableStateOf(ForestPalette)
}

object ElwenPalettes {
    val all = listOf(ForestPalette, RougePalette, OceanPalette, MidnightPalette, PastelPalette)

    fun byId(id: String?): ElwenPalette = all.firstOrNull { it.id == id } ?: ForestPalette
}

// Colors in order: base, surface, raised, container, accent, text (dark to light)
private fun darkPalette(
    id: String,
    name: String,
    c: List<Color>,
    topGlow: Color = c[3]
) = ElwenPalette(
    id = id,
    name = name,
    isDark = true,
    swatches = c,
    base = c[0],
    surface = c[1],
    raised = c[2],
    container = c[3],
    accent = c[4],
    text = c[5],
    onAccent = c[0],
    glowTop = topGlow.copy(alpha = 0.55f),
    glowSide = c[4].copy(alpha = 0.20f),
    glowBottom = c[5].copy(alpha = 0.12f),
    iconOnLight = c[2],
    iconOnDark = c[5],
    coverGradients = listOf(
        listOf(c[3], c[4]),
        listOf(c[2], c[3]),
        listOf(c[4], c[5]),
        listOf(c[1], c[4]),
        listOf(c[3], c[5])
    ),
    cardGradients = listOf(
        listOf(c[2], c[3]),
        listOf(c[1], c[3]),
        listOf(c[3], c[2])
    )
)

val ForestPalette = darkPalette(
    id = "forest",
    name = "Forest",
    c = listOf(Green950, Green900, Green800, Green700, Green300, Green100)
)

val RougePalette = darkPalette(
    id = "rouge",
    name = "Rouge",
    c = listOf(
        Color(0xFF1F0610),
        Color(0xFF2E0A19),
        Color(0xFF4B0F2A),
        Color(0xFF7B1A3B),
        Color(0xFFE05C85),
        Color(0xFFFFE6EC)
    )
)

val OceanPalette = darkPalette(
    id = "ocean",
    name = "Ocean",
    c = listOf(
        Color(0xFF050B1C),
        Color(0xFF0A1633),
        Color(0xFF11244D),
        Color(0xFF1D3A7A),
        Color(0xFF6AA6FF),
        Color(0xFFE3EEFF)
    )
)

val MidnightPalette = darkPalette(
    id = "midnight",
    name = "Midnight",
    c = listOf(
        Color(0xFF06141B),
        Color(0xFF11212D),
        Color(0xFF253745),
        Color(0xFF4A5C6A),
        Color(0xFF9BA8AB),
        Color(0xFFCCD0CF)
    )
)

private val PastelPink = Color(0xFFF7CBCA)
private val PastelGrey = Color(0xFFDDD3D3)
private val PastelWhite = Color(0xFFF1F7F7)
private val PastelMist = Color(0xFFD5E5E5)
private val PastelBlue = Color(0xFFBDD7D8)
private val PastelInk = Color(0xFF5D6B6B)

val PastelPalette = ElwenPalette(
    id = "pastel",
    name = "Pastel",
    isDark = false,
    swatches = listOf(PastelPink, PastelGrey, PastelWhite, PastelMist, PastelBlue, PastelInk),
    base = PastelWhite,
    surface = PastelMist,
    raised = PastelPink,
    container = PastelBlue,
    accent = PastelInk,
    text = PastelInk,
    onAccent = PastelWhite,
    glowTop = PastelPink.copy(alpha = 0.70f),
    glowSide = PastelBlue.copy(alpha = 0.60f),
    glowBottom = PastelPink.copy(alpha = 0.45f),
    iconOnLight = PastelInk,
    iconOnDark = PastelWhite,
    coverGradients = listOf(
        listOf(PastelPink, PastelBlue),
        listOf(PastelBlue, PastelMist),
        listOf(PastelGrey, PastelPink),
        listOf(PastelMist, PastelPink),
        listOf(PastelPink, PastelWhite)
    ),
    cardGradients = listOf(
        listOf(PastelPink, PastelMist),
        listOf(PastelGrey, PastelBlue),
        listOf(PastelBlue, PastelPink)
    )
)