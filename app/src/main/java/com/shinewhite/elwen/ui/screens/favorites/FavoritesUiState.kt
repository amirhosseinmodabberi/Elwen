package com.shinewhite.elwen.ui.screens.favorites

import com.shinewhite.elwen.ui.screens.home.Song

sealed interface FavoritesUiState {
    data object Loading : FavoritesUiState
    data class Success(
        val songs: List<Song>,
        val currentSongId: Long?
    ) : FavoritesUiState

    data class Error(val message: String) : FavoritesUiState
}