package com.shinewhite.elwen.ui

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.shinewhite.elwen.ui.components.AddToPlaylistSheet
import com.shinewhite.elwen.ui.components.GlassBottomBar
import com.shinewhite.elwen.ui.components.LocalSongActions
import com.shinewhite.elwen.ui.components.MiniPlayer
import com.shinewhite.elwen.ui.components.SongActions
import com.shinewhite.elwen.ui.components.SongActionsViewmodel
import com.shinewhite.elwen.ui.components.elwenBackground
import com.shinewhite.elwen.ui.screens.home.Song
import com.shinewhite.elwen.ui.screens.navigation.ElwenDestination
import com.shinewhite.elwen.ui.screens.navigation.ElwenNavHost
import com.shinewhite.elwen.ui.screens.player.PlayerViewmodel
import com.shinewhite.elwen.ui.theme.ElwenDimens
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun ElwenApp(
    playerViewModel: PlayerViewmodel = hiltViewModel(),
    actionsViewModel: SongActionsViewmodel = hiltViewModel()
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val hazeState = rememberHazeState()
    val playerState by playerViewModel.uiState.collectAsStateWithLifecycle()
    val showBars = currentRoute != ElwenDestination.NowPlaying.route &&
            currentRoute != ElwenDestination.Search.route &&
            currentRoute != ElwenDestination.Selection.route
            currentRoute != ElwenDestination.Search.route
    val selectedRoute = when (currentRoute) {
        ElwenDestination.PlaylistDetail.route -> ElwenDestination.Playlists.route
        ElwenDestination.RecentlyPlayed.route -> ElwenDestination.Home.route
        else -> currentRoute
    }

    var playlistSong by remember { mutableStateOf<Song?>(null) }
    var deleteSong by remember { mutableStateOf<Song?>(null) }
    val songActions = remember {
        SongActions(
            onAddToPlaylist = { playlistSong = it },
            onPlayNext = { song ->
                actionsViewModel.playNext(song.id)
                Toast.makeText(context, "\"${song.title}\" will play next", Toast.LENGTH_SHORT).show()
            },
            onSelect = { song ->
                navController.navigate(ElwenDestination.Selection.createRoute(songId = song.id)) {
                    launchSingleTop = true
                }
            },
            onDelete = { deleteSong = it }
        )
    }
    val deleteLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        actionsViewModel.onDeleteResult(result.resultCode == Activity.RESULT_OK)
    }

    CompositionLocalProvider(LocalSongActions provides songActions) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(hazeState)
                    .elwenBackground()
            ) {
                ElwenNavHost(navController = navController)
            }
            AnimatedVisibility(
                visible = showBars,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(tween(350, easing = FastOutSlowInEasing)) { it } + fadeIn(
                    tween(300)
                ),
                exit = slideOutVertically(
                    tween(
                        300,
                        easing = FastOutSlowInEasing
                    )
                ) { it } + fadeOut(tween(200))
            ) {
                Column(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(ElwenDimens.bottomBarOuterPadding),
                    verticalArrangement = Arrangement.spacedBy(ElwenDimens.miniPlayerSpacing)
                ) {
                    AnimatedVisibility(
                        visible = playerState.songId != null,
                        enter = slideInVertically(tween(350)) { it / 2 } + expandVertically() + fadeIn(),
                        exit = slideOutVertically(tween(250)) { it / 2 } + shrinkVertically() + fadeOut()
                    ) {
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

    playlistSong?.let { song ->
        AddToPlaylistSheet(song = song, onDismiss = { playlistSong = null })
    }

    deleteSong?.let { song ->
        AlertDialog(
            onDismissRequest = { deleteSong = null },
            title = { Text("Delete song?") },
            text = {
                Text("\"${song.title}\" will be permanently deleted from your device. This cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteSong = null
                        actionsViewModel.createDeleteRequest(listOf(song.id))
                            .onSuccess {
                                deleteLauncher.launch(
                                    IntentSenderRequest.Builder(it).build()
                                )
                            }
                            .onFailure {
                                Toast.makeText(
                                    context,
                                    "Could not delete the song",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleteSong = null }) { Text("Cancel") }
            }
        )
    }
}