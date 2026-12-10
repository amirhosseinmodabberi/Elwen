package com.shinewhite.elwen.ui.screens.recent

import com.shinewhite.elwen.ui.screens.home.Song

sealed interface RecentlyPlayedUiState {
    data object Loading : RecentlyPlayedUiState
    data class Success(
        val songs: List<Song>,
        val currentSongId: Long?,
        val isPlaying: Boolean
    ) : RecentlyPlayedUiState

    data class Error(val message: String) : RecentlyPlayedUiState
}