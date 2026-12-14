package com.shinewhite.elwen.ui.screens.playlists

import com.shinewhite.elwen.database.entity.SongEntity

enum class PlaylistSortOrder(val label: String) {
    Added("Playlist order"),
    Title("A–Z"),
    DateAdded("Date added"),
    PlayCount("Most played");

    fun sort(songs: List<SongEntity>): List<SongEntity> = when (this) {
        Added -> songs
        Title -> songs.sortedBy { it.title.lowercase() }
        DateAdded -> songs.sortedByDescending { it.dateAddedMs }
        PlayCount -> songs.sortedByDescending { it.playCount }
    }
}