package com.shinewhite.elwen.ui.screens.home

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(
        val recentSongs: List<Song>,
        val allSongs: List<Song>
    ) : HomeUiState
    data class Error(val message: String) : HomeUiState
}