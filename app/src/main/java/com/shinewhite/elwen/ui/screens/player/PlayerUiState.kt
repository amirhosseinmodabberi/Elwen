package com.shinewhite.elwen.ui.screens.player

import com.shinewhite.elwen.player.RepeatMode

data class PlayerUiState(
    val songId: Long? = null,
    val title: String = "",
    val artist: String = "",
    val isFavorite: Boolean = false,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.Off,
    val coverPath: String? = null,
    val hasCustomCover: Boolean = false,
    val errorMessage: String? = null,
    val playlistId: Long? = null,
    val playlistCoverPath: String? = null,
    val sleepRemainingMs: Long? = null,
    val coverVideoPath: String? = null,
    val lyrics: String? = null
) {
    val progress: Float
        get() = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
}