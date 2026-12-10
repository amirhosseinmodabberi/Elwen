package com.shinewhite.elwen.ui.screens.search

import com.shinewhite.elwen.ui.screens.home.Song

sealed interface SearchUiState {
    data object Loading : SearchUiState
    data class Success(
        val query: String,
        val songs: List<Song>,
        val currentSongId: Long?
    ) : SearchUiState
    data class Error(val message: String) : SearchUiState
}