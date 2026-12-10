package com.shinewhite.elwen.ui.screens.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shinewhite.elwen.ui.components.AddToPlaylistSheet
import com.shinewhite.elwen.ui.components.ElwenPillButton
import com.shinewhite.elwen.ui.components.ElwenScreenHeader
import com.shinewhite.elwen.ui.components.coverGradientFor
import com.shinewhite.elwen.ui.screens.home.Song
import com.shinewhite.elwen.ui.screens.home.SongRow
import com.shinewhite.elwen.ui.theme.ElwenDimens
import com.shinewhite.elwen.ui.theme.ElwenTheme

@Composable
fun FavoritesScreen(
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavoritesScreenViewmodel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var sheetSong by remember { mutableStateOf<Song?>(null) }

    when (val state = uiState) {
        FavoritesUiState.Loading -> Box(
            modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        is FavoritesUiState.Error -> Box(
            modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(text = state.message, color = MaterialTheme.colorScheme.onBackground)
        }

        is FavoritesUiState.Success -> FavoritesContent(
            songs = state.songs,
            currentSongId = state.currentSongId,
            onSongClick = viewModel::onSongClick,
            onMoreClick = { song ->
                sheetSong = song
            },
            onFavoriteClick = viewModel::onFavoriteClick,
            onPlayAllClick = viewModel::onPlayAllClick,
            onShuffleClick = viewModel::onShuffleClick,
            onSearchClick = onSearchClick,
            modifier = modifier
        )
    }
    sheetSong?.let { song ->
        AddToPlaylistSheet(
            song = song,
            onDismiss = { sheetSong = null }
        )
    }
}

@Composable
private fun FavoritesContent(
    songs: List<Song>,
    currentSongId: Long?,
    onSongClick: (Song) -> Unit,
    onMoreClick: (Song) -> Unit,
    onFavoriteClick: (Song) -> Unit,
    onPlayAllClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = ElwenDimens.bottomBarSpace + ElwenDimens.miniPlayerSpace)
    ) {
        item {
            ElwenScreenHeader(
                subtitle = "${songs.size} songs · Offline",
                title = "Favorites",
                onSearchClick = onSearchClick,
                modifier = Modifier.padding(horizontal = ElwenDimens.screenPadding)
            )
        }
        if (songs.isEmpty()) {
            item { EmptyFavorites() }
        } else {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ElwenDimens.screenPadding),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ElwenPillButton(
                        text = "Play all",
                        icon = Icons.Rounded.PlayArrow,
                        onClick = onPlayAllClick,
                        isAccent = true,
                        modifier = Modifier.weight(1f)
                    )
                    ElwenPillButton(
                        text = "Shuffle",
                        icon = Icons.Rounded.Shuffle,
                        onClick = onShuffleClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item { Spacer(Modifier.height(ElwenDimens.sectionSpacing)) }
            items(songs, key = { it.id }) { song ->
                SongRow(
                    song = song,
                    coverColors = coverGradientFor(song.id),
                    isPlaying = song.id == currentSongId,
                    onClick = { onSongClick(song) },
                    onFavoriteClick = { onFavoriteClick(song) },
                    onMoreClick = { onMoreClick(song) },
                    modifier = Modifier.padding(horizontal = ElwenDimens.screenPadding / 2)
                )
            }
        }
    }
}

@Composable
private fun EmptyFavorites() {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ElwenDimens.screenPadding, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.FavoriteBorder,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(64.dp)
        )
        Text(
            text = "No favorites yet",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground
        )
        Text(
            text = "Tap the heart on any song to add it here.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

private val previewSongs = listOf(
    Song(1, "Midnight Drive", "Lunar Echo", "3:42", true),
    Song(4, "Afterglow", "The Velvet", "2:57", true),
    Song(2, "Ocean Eyes", "Nova Sky", "4:05", true)
)

@Preview(showBackground = true, backgroundColor = 0xFF051F20)
@Composable
private fun FavoritesContentPreview() {
    ElwenTheme {
        FavoritesContent(
            songs = previewSongs,
            currentSongId = 1,
            onSongClick = {},
            onMoreClick = {},
            onFavoriteClick = {},
            onPlayAllClick = {},
            onShuffleClick = {},
            onSearchClick = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF051F20)
@Composable
private fun FavoritesEmptyPreview() {
    ElwenTheme {
        FavoritesContent(
            songs = emptyList(),
            currentSongId = null,
            onSongClick = {},
            onMoreClick = {},
            onFavoriteClick = {},
            onPlayAllClick = {},
            onShuffleClick = {},
            onSearchClick = {}
        )
    }
}