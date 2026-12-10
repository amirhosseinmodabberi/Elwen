package com.shinewhite.elwen.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.shinewhite.elwen.ui.components.GlassBottomBar
import com.shinewhite.elwen.ui.components.MiniPlayer
import com.shinewhite.elwen.ui.screens.navigation.ElwenDestination
import com.shinewhite.elwen.ui.screens.navigation.ElwenNavHost
import com.shinewhite.elwen.ui.screens.player.PlayerViewmodel
import com.shinewhite.elwen.ui.theme.ElwenDimens
import com.shinewhite.elwen.ui.theme.Green900
import com.shinewhite.elwen.ui.theme.Green950
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun ElwenApp(playerViewModel: PlayerViewmodel = hiltViewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val hazeState = rememberHazeState()
    val playerState by playerViewModel.uiState.collectAsStateWithLifecycle()
    val showBars = currentRoute != ElwenDestination.NowPlaying.route &&
            currentRoute != ElwenDestination.Search.route
    val selectedRoute = when (currentRoute) {
        ElwenDestination.PlaylistDetail.route -> ElwenDestination.Playlists.route
        ElwenDestination.RecentlyPlayed.route -> ElwenDestination.Home.route
        else -> currentRoute
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(hazeState)
                .background(Brush.verticalGradient(listOf(Green950, Green900)))
        ) {
            ElwenNavHost(navController = navController)
        }
        if (showBars) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(ElwenDimens.bottomBarOuterPadding),
                verticalArrangement = Arrangement.spacedBy(ElwenDimens.miniPlayerSpacing)
            ) {
                if (playerState.songId != null) {
                    MiniPlayer(
                        state = playerState,
                        hazeState = hazeState,
                        onClick = {
                            navController.navigate(ElwenDestination.NowPlaying.route) {
                                launchSingleTop = true
                            }
                        },
                        onPlayPauseClick = playerViewModel::onPlayPauseClick,
                        onNextClick = playerViewModel::onNextClick
                    )
                }
                GlassBottomBar(
                    currentRoute = selectedRoute,
                    hazeState = hazeState,
                    onItemClick = { destination ->
                        if (destination.route == selectedRoute && currentRoute != destination.route) {
                            // Tapping the active tab inside a detail screen returns to the tab root
                            navController.popBackStack(destination.route, inclusive = false)
                        } else {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    }
}