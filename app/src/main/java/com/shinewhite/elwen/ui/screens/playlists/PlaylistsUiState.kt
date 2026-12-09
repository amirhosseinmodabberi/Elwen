package com.shinewhite.elwen.ui.screens.playlists

import com.shinewhite.elwen.database.model.PlaylistSummary

sealed interface PlaylistsUiState {
    data object Loading : PlaylistsUiState
    data class Success(val playlists: List<PlaylistSummary>) : PlaylistsUiState
    data class Error(val message: String) : PlaylistsUiState
}