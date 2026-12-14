package com.shinewhite.elwen.ui.screens.selection

import com.shinewhite.elwen.database.model.PlaylistSummary
import com.shinewhite.elwen.ui.screens.home.Song

enum class SelectionMode { Library, AddToPlaylist }

sealed interface SelectionUiState {
    data object Loading : SelectionUiState
    data class Success(
        val mode: SelectionMode,
        val songs: List<Song>,
        val selectedIds: Set<Long>,
        val allSelectedAreFavorites: Boolean,
        val playlists: List<PlaylistSummary>,
        val targetPlaylistName: String?
    ) : SelectionUiState

    data class Error(val message: String) : SelectionUiState
}