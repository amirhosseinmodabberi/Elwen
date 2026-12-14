package com.shinewhite.elwen.preferences

import android.content.Context
import com.shinewhite.elwen.ui.theme.ElwenPalette
import com.shinewhite.elwen.ui.theme.ElwenPaletteState
import com.shinewhite.elwen.ui.theme.ElwenPalettes
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemeRepository @Inject constructor(
    @ApplicationContext context: Context
) {

    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    private val _palette =
        MutableStateFlow(ElwenPalettes.byId(preferences.getString(KEY_THEME, null)))
    val palette: StateFlow<ElwenPalette> = _palette.asStateFlow()

    init {
        ElwenPaletteState.current = _palette.value
    }

    fun setPalette(id: String) {
        val palette = ElwenPalettes.byId(id)
        preferences.edit().putString(KEY_THEME, palette.id).apply()
        ElwenPaletteState.current = palette
        _palette.value = palette
    }

    private companion object {
        const val FILE_NAME = "elwen_appearance"
        const val KEY_THEME = "theme_id"
    }
}