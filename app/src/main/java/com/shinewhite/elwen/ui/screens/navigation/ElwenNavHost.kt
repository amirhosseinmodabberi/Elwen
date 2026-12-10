package com.shinewhite.elwen.ui.screens.navigation

import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.shinewhite.elwen.ui.screens.favorites.FavoritesScreen
import com.shinewhite.elwen.ui.screens.home.HomeScreen
import com.shinewhite.elwen.ui.screens.player.NowPlayingScreen
import com.shinewhite.elwen.ui.screens.playlists.PlaylistDetailScreen
import com.shinewhite.elwen.ui.screens.playlists.PlaylistsScreen
import com.shinewhite.elwen.ui.screens.recent.RecentlyPlayedScreen
import com.shinewhite.elwen.ui.screens.settings.SettingsScreen
import com.shinewhite.elwen.ui.screens.search.SearchScreen

@Composable
fun ElwenNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val openSearch: () -> Unit = {
        navController.navigate(ElwenDestination.Search.route) { launchSingleTop = true }
    }
    NavHost(
        navController = navController,
        startDestination = ElwenDestination.Home.route,
        modifier = modifier
    ) {
        composable(ElwenDestination.Home.route) {
            HomeScreen(
                onSearchClick = openSearch,
                onSeeAllClick = {
                    navController.navigate(ElwenDestination.RecentlyPlayed.route) { launchSingleTop = true }
                }
            )
        }
        composable(ElwenDestination.RecentlyPlayed.route) {
            RecentlyPlayedScreen(onBackClick = { navController.popBackStack() })
        }
        composable(ElwenDestination.Favorites.route) { FavoritesScreen(onSearchClick = openSearch) }
        composable(ElwenDestination.Playlists.route) {
            PlaylistsScreen(
                onPlaylistClick = { id ->
                    navController.navigate(ElwenDestination.PlaylistDetail.createRoute(id))
                },
                onSearchClick = openSearch
            )
        }
        composable(ElwenDestination.Search.route) {
            SearchScreen(onBackClick = { navController.popBackStack() })
        }
        composable(
            route = ElwenDestination.PlaylistDetail.route,
            arguments = listOf(
                navArgument(ElwenDestination.PlaylistDetail.ARG_PLAYLIST_ID) { type = NavType.LongType }
            )
        ) {
            PlaylistDetailScreen(onBackClick = { navController.popBackStack() })
        }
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