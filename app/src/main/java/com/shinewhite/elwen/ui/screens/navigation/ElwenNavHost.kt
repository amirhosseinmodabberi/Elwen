package com.shinewhite.elwen.ui.screens.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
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
import com.shinewhite.elwen.ui.screens.search.SearchScreen
import com.shinewhite.elwen.ui.screens.selection.SelectionScreen
import com.shinewhite.elwen.ui.screens.settings.SettingsScreen

private val detailRoutes = setOf(
    ElwenDestination.PlaylistDetail.route,
    ElwenDestination.RecentlyPlayed.route,
    ElwenDestination.Search.route,
    ElwenDestination.Selection.route
)

private fun NavBackStackEntry.isNowPlaying() =
    destination.route == ElwenDestination.NowPlaying.route

private fun NavBackStackEntry.isDetail() = destination.route in detailRoutes

@Composable
fun ElwenNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val openSearch: () -> Unit = {
        navController.navigate(ElwenDestination.Search.route) { launchSingleTop = true }
    }
    val openNowPlaying: () -> Unit = {
        navController.navigate(ElwenDestination.NowPlaying.route) { launchSingleTop = true }
    }

    NavHost(
        navController = navController,
        startDestination = ElwenDestination.Home.route,
        modifier = modifier,
        enterTransition = {
            when {
                targetState.isNowPlaying() ->
                    slideInVertically(tween(450, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(300))
                targetState.isDetail() ->
                    slideInHorizontally(tween(350, easing = FastOutSlowInEasing)) { it / 3 } + fadeIn(tween(350))
                else -> fadeIn(tween(300)) + scaleIn(initialScale = 0.97f, animationSpec = tween(300))
            }
        },
        exitTransition = {
            when {
                targetState.isNowPlaying() ->
                    fadeOut(tween(300)) + scaleOut(targetScale = 0.95f, animationSpec = tween(400))
                targetState.isDetail() ->
                    slideOutHorizontally(tween(350, easing = FastOutSlowInEasing)) { -it / 6 } + fadeOut(tween(250))
                else -> fadeOut(tween(200))
            }
        },
        popEnterTransition = {
            when {
                initialState.isNowPlaying() ->
                    fadeIn(tween(350)) + scaleIn(initialScale = 0.95f, animationSpec = tween(400))
                initialState.isDetail() ->
                    slideInHorizontally(tween(350, easing = FastOutSlowInEasing)) { -it / 6 } + fadeIn(tween(350))
                else -> fadeIn(tween(300))
            }
        },
        popExitTransition = {
            when {
                initialState.isNowPlaying() ->
                    slideOutVertically(tween(400, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(300))
                initialState.isDetail() ->
                    slideOutHorizontally(tween(350, easing = FastOutSlowInEasing)) { it / 3 } + fadeOut(tween(300))
                else -> fadeOut(tween(200))
            }
        }
    ) {
        composable(ElwenDestination.Home.route) {
            HomeScreen(
                onSearchClick = openSearch,
                onSeeAllClick = {
                    navController.navigate(ElwenDestination.RecentlyPlayed.route) { launchSingleTop = true }
                },
                onOpenNowPlaying = openNowPlaying
            )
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
        composable(ElwenDestination.Settings.route) { SettingsScreen(onSearchClick = openSearch) }
        composable(
            route = ElwenDestination.PlaylistDetail.route,
            arguments = listOf(
                navArgument(ElwenDestination.PlaylistDetail.ARG_PLAYLIST_ID) { type = NavType.LongType }
            )
        ) {
            PlaylistDetailScreen(
                onBackClick = { navController.popBackStack() },
                onAddSongsClick = { playlistId ->
                    navController.navigate(ElwenDestination.Selection.createRoute(playlistId = playlistId))
                }
            )
        }
        composable(ElwenDestination.Search.route) {
            SearchScreen(onBackClick = { navController.popBackStack() })
        }
        composable(ElwenDestination.RecentlyPlayed.route) {
            RecentlyPlayedScreen(
                onBackClick = { navController.popBackStack() },
                onOpenNowPlaying = openNowPlaying
            )
        }
        composable(
            route = ElwenDestination.Selection.route,
            arguments = listOf(
                navArgument(ElwenDestination.Selection.ARG_SONG_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                },
                navArgument(ElwenDestination.Selection.ARG_PLAYLIST_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) {
            SelectionScreen(
                onBackClick = { navController.popBackStack() },
                onPlaylistOpened = { playlistId ->
                    navController.navigate(ElwenDestination.PlaylistDetail.createRoute(playlistId)) {
                        popUpTo(ElwenDestination.Selection.route) { inclusive = true }
                    }
                }
            )
        }
        composable(ElwenDestination.NowPlaying.route) {
            NowPlayingScreen(onBackClick = { navController.popBackStack() })
        }
    }
}