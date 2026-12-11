package com.shinewhite.elwen.ui.screens.home

import com.shinewhite.elwen.database.entity.SongEntity

fun SongEntity.toSong(): Song = Song(
    id = id,
    title = title,
    artist = artist,
    duration = formatDuration(durationMs),
    isFavorite = isFavorite,
    coverPath = coverPath ?: artworkPath
)

fun formatDuration(durationMs: Long): String {
    val totalSeconds = durationMs / 1000
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}