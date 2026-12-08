package com.shinewhite.elwen.ui.screens.navigation

import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.shinewhite.elwen.ui.screens.favorites.FavoritesScreen
import com.shinewhite.elwen.ui.screens.home.HomeScreen
import com.shinewhite.elwen.ui.screens.player.NowPlayingScreen
import com.shinewhite.elwen.ui.screens.playlists.PlaylistsScreen
import com.shinewhite.elwen.ui.screens.settings.SettingsScreen

@Composable
fun ElwenNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = ElwenDestination.Home.route,
        modifier = modifier
    ) {
        composable(ElwenDestination.Home.route) { HomeScreen() }
        composable(ElwenDestination.Favorites.route) { FavoritesScreen() }
        composable(ElwenDestination.Playlists.route) { PlaylistsScreen() }
        composable(ElwenDestination.Settings.route) { SettingsScreen() }
        composable(
            route = ElwenDestination.NowPlaying.route,
            enterTransition = { slideInVertically(initialOffsetY = { it }) },
            popExitTransition = { slideOutVertically(targetOffsetY = { it }) }
        ) {
            NowPlayingScreen(onBackClick = { navController.popBackStack() })
        }
    }
}