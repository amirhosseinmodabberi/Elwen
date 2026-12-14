package com.shinewhite.elwen.ui.screens.settings

import com.shinewhite.elwen.ui.theme.ElwenPalette
import com.shinewhite.elwen.ui.theme.ElwenPalettes

data class SettingsUiState(
    val selectedThemeId: String,
    val themes: List<ElwenPalette> = ElwenPalettes.all
)