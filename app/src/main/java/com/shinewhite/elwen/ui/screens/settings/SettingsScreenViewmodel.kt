package com.shinewhite.elwen.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shinewhite.elwen.preferences.ThemeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SettingsScreenViewmodel @Inject constructor(
    private val themeRepository: ThemeRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = themeRepository.palette
        .map { SettingsUiState(selectedThemeId = it.id) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState(selectedThemeId = themeRepository.palette.value.id)
        )

    fun onThemeSelected(id: String) = themeRepository.setPalette(id)
}