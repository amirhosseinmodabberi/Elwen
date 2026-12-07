package com.shinewhite.elwen.ui.screens.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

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
    }
}

@Composable
fun SettingsScreen() {
    TODO("Not yet implemented")
}

@Composable
fun PlaylistsScreen() {
    TODO("Not yet implemented")
}

@Composable
fun FavoritesScreen() {
    TODO("Not yet implemented")
}

@Composable
fun HomeScreen() {
    TODO("Not yet implemented")
}