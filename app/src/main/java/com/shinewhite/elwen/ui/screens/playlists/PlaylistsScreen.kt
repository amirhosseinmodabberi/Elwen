package com.shinewhite.elwen.ui.screens.playlists

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shinewhite.elwen.database.model.PlaylistSummary
import com.shinewhite.elwen.ui.components.CreatePlaylistDialog
import com.shinewhite.elwen.ui.components.ElwenScreenHeader
import com.shinewhite.elwen.ui.theme.ElwenDimens
import com.shinewhite.elwen.ui.theme.ElwenTheme

@Composable
fun PlaylistsScreen(
    onPlaylistClick: (Long) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlaylistsScreenViewmodel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }

    when (val state = uiState) {
        PlaylistsUiState.Loading -> Box(
            modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        is PlaylistsUiState.Error -> Box(
            modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(text = state.message, color = MaterialTheme.colorScheme.onBackground)
        }

        is PlaylistsUiState.Success -> PlaylistsContent(
            playlists = state.playlists,
            onPlaylistClick = onPlaylistClick,
            onCreateClick = { showCreateDialog = true },
            onSearchClick = onSearchClick,
            modifier = modifier
        )
    }

    if (showCreateDialog) {
        CreatePlaylistDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = {
                viewModel.onCreatePlaylist(it)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun PlaylistsContent(
    playlists: List<PlaylistSummary>,
    onPlaylistClick: (Long) -> Unit,
    onSearchClick: () -> Unit,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = ElwenDimens.screenPadding,
            end = ElwenDimens.screenPadding,
            bottom = ElwenDimens.bottomBarSpace + ElwenDimens.miniPlayerSpace
        ),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            ElwenScreenHeader(
                subtitle = "${playlists.size} playlists",
                title = "Playlists",
                onSearchClick = onSearchClick
            )
        }
        item { NewPlaylistCard(onClick = onCreateClick) }
        items(playlists, key = { it.id }) { playlist ->
            PlaylistCard(
                playlistId = playlist.id,
                name = playlist.name,
                songCount = playlist.songCount,
                coverPath = playlist.coverPath,
                onClick = { onPlaylistClick(playlist.id) }
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF051F20)
@Composable
private fun PlaylistsContentPreview() {
    ElwenTheme {
        PlaylistsContent(
            playlists = listOf(
                PlaylistSummary(1, "Chill Vibes", null, 24),
                PlaylistSummary(2, "Road Trip", null, 18),
                PlaylistSummary(3, "Workout", null, 32)
            ),
            onPlaylistClick = {},
            onSearchClick = {},
            onCreateClick = {}
        )
    }
}