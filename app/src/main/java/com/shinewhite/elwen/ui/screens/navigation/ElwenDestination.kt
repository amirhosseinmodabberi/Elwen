package com.shinewhite.elwen.ui.screens.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class ElwenDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Home : ElwenDestination("home", "Home", Icons.Rounded.Home)
    data object Favorites : ElwenDestination("favorites", "Favorites", Icons.Rounded.Favorite)
    data object Playlists :
        ElwenDestination("playlists", "Playlists", Icons.AutoMirrored.Rounded.QueueMusic)

    data object Settings : ElwenDestination("settings", "Settings", Icons.Rounded.Settings)
    data object NowPlaying : ElwenDestination("now_playing", "Now Playing", Icons.Rounded.MusicNote)
    data object PlaylistDetail : ElwenDestination(
        "playlist/{playlistId}",
        "Playlist",
        Icons.AutoMirrored.Rounded.QueueMusic
    ) {
        const val ARG_PLAYLIST_ID = "playlistId"
        fun createRoute(playlistId: Long) = "playlist/$playlistId"
    }

    data object Search : ElwenDestination("search", "Search", Icons.Rounded.Search)

    companion object {
        val bottomBarItems by lazy { listOf(Home, Favorites, Playlists, Settings) }
    }

    data object RecentlyPlayed :
        ElwenDestination("recently_played", "Recently Played", Icons.Rounded.History)

    data object Selection : ElwenDestination(
        "selection?songId={songId}&playlistId={playlistId}",
        "Select",
        Icons.Rounded.Check
    ) {
        const val ARG_SONG_ID = "songId"
        const val ARG_PLAYLIST_ID = "playlistId"

        fun createRoute(songId: Long? = null, playlistId: Long? = null) =
            "selection?songId=${songId ?: -1}&playlistId=${playlistId ?: -1}"
    }
}