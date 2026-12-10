package com.shinewhite.elwen.ui.screens.home

import com.shinewhite.elwen.database.model.SongSortOrder

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(
        val recentSongs: List<Song>,
        val allSongs: List<Song>,
        val isScanning: Boolean,
        val scanError: String?,
        val currentSongId: Long?,
        val isPlaying: Boolean,
        val sortOrder: SongSortOrder
    ) : HomeUiState
    data class Error(val message: String) : HomeUiState
}