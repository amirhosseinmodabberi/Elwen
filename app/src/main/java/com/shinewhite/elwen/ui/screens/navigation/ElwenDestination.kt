package com.shinewhite.elwen.ui.screens.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class ElwenDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Home : ElwenDestination("home", "Home", Icons.Rounded.Home)
    data object Favorites : ElwenDestination("favorites", "Favorites", Icons.Rounded.Favorite)
    data object Playlists : ElwenDestination("playlists", "Playlists", Icons.AutoMirrored.Rounded.QueueMusic)
    data object Settings : ElwenDestination("settings", "Settings", Icons.Rounded.Settings)
    data object NowPlaying : ElwenDestination("now_playing", "Now Playing", Icons.Rounded.MusicNote)

    companion object {
        val bottomBarItems by lazy { listOf(Home, Favorites, Playlists, Settings) }
    }
}