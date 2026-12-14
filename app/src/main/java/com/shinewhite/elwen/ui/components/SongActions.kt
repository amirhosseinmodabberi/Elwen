package com.shinewhite.elwen.ui.components

import androidx.compose.runtime.compositionLocalOf
import com.shinewhite.elwen.ui.screens.home.Song

// Lets every song menu use actions hosted once in ElwenApp
class SongActions(
    val onAddToPlaylist: (Song) -> Unit,
    val onPlayNext: (Song) -> Unit,
    val onSelect: (Song) -> Unit,
    val onDelete: (Song) -> Unit
) {
    companion object {
        val Empty = SongActions(
            onAddToPlaylist = {},
            onPlayNext = {},
            onSelect = {},
            onDelete = {}
        )
    }
}

val LocalSongActions = compositionLocalOf { SongActions.Empty }

enum class SongContextAction(val label: String) {
    RemoveFromRecent("Remove from recently played"),
    RemoveFromFavorites("Remove from favorites"),
    RemoveFromPlaylist("Remove from playlist")
}