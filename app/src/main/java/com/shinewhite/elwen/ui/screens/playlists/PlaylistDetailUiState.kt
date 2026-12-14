package com.shinewhite.elwen.ui.screens.playlists

import com.shinewhite.elwen.ui.components.CoverTheme
import com.shinewhite.elwen.ui.screens.home.Song

sealed interface PlaylistDetailUiState {
    data object Loading : PlaylistDetailUiState
    data class Success(
        val playlistId: Long,
        val name: String,
        val songs: List<Song>,
        val currentSongId: Long?,
        val coverPath: String?,
        val errorMessage: String?,
        val theme: CoverTheme,
        val isPlaying: Boolean,
        val discSongId: Long?,
        val discCoverPath: String?,
        val sortOrder: PlaylistSortOrder
    ) : PlaylistDetailUiState

    data class Error(val message: String) : PlaylistDetailUiState
}