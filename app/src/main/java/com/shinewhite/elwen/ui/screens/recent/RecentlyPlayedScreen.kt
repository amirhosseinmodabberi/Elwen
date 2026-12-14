package com.shinewhite.elwen.ui.screens.recent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shinewhite.elwen.ui.components.GlassIconButton
import com.shinewhite.elwen.ui.components.recentCardGradientFor
import com.shinewhite.elwen.ui.components.songCountText
import com.shinewhite.elwen.ui.screens.home.Song
import com.shinewhite.elwen.ui.theme.ElwenDimens
import com.shinewhite.elwen.ui.theme.ElwenTheme

@Composable
fun RecentlyPlayedScreen(
    onBackClick: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RecentlyPlayedScreenViewmodel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        RecentlyPlayedUiState.Loading -> Box(
            modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        is RecentlyPlayedUiState.Error -> Box(
            modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(text = state.message, color = MaterialTheme.colorScheme.onBackground)
        }

        is RecentlyPlayedUiState.Success -> RecentlyPlayedContent(
            songs = state.songs,
            currentSongId = state.currentSongId,
            isPlaying = state.isPlaying,
            onBackClick = onBackClick,
            onSongClick = viewModel::onSongClick,
            onFavoriteClick = viewModel::onFavoriteClick,
            onRemoveFromRecent = viewModel::onRemoveFromRecent,
            onSongOpen = viewModel::onSongOpen,
            onOpenNowPlaying = onOpenNowPlaying,
            modifier = modifier
        )
    }
}

@Composable
private fun RecentlyPlayedContent(
    songs: List<Song>,
    currentSongId: Long?,
    isPlaying: Boolean,
    onBackClick: () -> Unit,
    onSongClick: (Song) -> Unit,
    onOpenNowPlaying: () -> Unit,
    onSongOpen: (Song) -> Unit,
    onFavoriteClick: (Song) -> Unit,
    onRemoveFromRecent: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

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
        horizontalArrangement = Arrangement.spacedBy(ElwenDimens.gridSpacing),
        verticalArrangement = Arrangement.spacedBy(ElwenDimens.gridSpacing)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBackClick
                )
                Column {
                    Text(
                        text = songCountText(songs.size),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "Recently Played",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onBackground
                    )
                }
            }
        }
        if (songs.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) { EmptyRecentlyPlayed() }
        } else {
            itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
                RecentlyPlayedGridCard(
                    song = song,
                    gradientColors = recentCardGradientFor(index),
                    isCurrent = song.id == currentSongId,
                    isPlaying = isPlaying,
                    onPlayClick = { onSongClick(song) },
                    onRemoveFromRecent = { onRemoveFromRecent(song) },
                    onFavoriteClick = { onFavoriteClick(song) },
                    onClick = { onSongOpen(song); onOpenNowPlaying() },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

@Composable
private fun EmptyRecentlyPlayed() {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.History,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(64.dp)
        )
        Text(
            text = "Nothing played yet",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground
        )
        Text(
            text = "Songs show up here after you listen to them for 30 seconds.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

private val previewSongs = listOf(
    Song(1, "Midnight Drive", "Lunar Echo", "3:42", true),
    Song(2, "Ocean Eyes", "Nova Sky", "4:05", false),
    Song(3, "Golden Hour", "Kaya Rowe", "3:18", false),
    Song(4, "Afterglow", "The Velvet", "2:57", true)
)

@Preview(showBackground = true, backgroundColor = 0xFF051F20)
@Composable
private fun RecentlyPlayedContentPreview() {
    ElwenTheme {
        RecentlyPlayedContent(
            songs = previewSongs,
            currentSongId = 1,
            isPlaying = true,
            onBackClick = {},
            onSongClick = {},
            onSongOpen = {},
            onOpenNowPlaying = {},
            onFavoriteClick = {},
            onRemoveFromRecent = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF051F20)
@Composable
private fun RecentlyPlayedEmptyPreview() {
    ElwenTheme {
        RecentlyPlayedContent(
            songs = emptyList(),
            currentSongId = null,
            isPlaying = false,
            onBackClick = {},
            onSongClick = {},
            onSongOpen = {},
            onOpenNowPlaying = {},
            onFavoriteClick = {},
            onRemoveFromRecent = {}
        )
    }
}