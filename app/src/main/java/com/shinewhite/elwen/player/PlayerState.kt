package com.shinewhite.elwen.player

enum class RepeatMode { Off, All, One }

data class PlayerState(
    val currentSongId: Long? = null,
    val title: String = "",
    val artist: String = "",
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.Off,
    val playlistId: Long? = null
)