package com.shinewhite.elwen.ui.screens.playlists

import com.shinewhite.elwen.ui.screens.home.Song

sealed interface PlaylistDetailUiState {
    data object Loading : PlaylistDetailUiState
    data class Success(
        val name: String,
        val songs: List<Song>,
        val currentSongId: Long?
    ) : PlaylistDetailUiState

    data class Error(val message: String) : PlaylistDetailUiState
}