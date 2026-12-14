package com.shinewhite.elwen.ui.screens.playlists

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shinewhite.elwen.ui.components.ChangeCoverSheet
import com.shinewhite.elwen.ui.components.CoverTheme
import com.shinewhite.elwen.ui.components.ElwenPillButton
import com.shinewhite.elwen.ui.components.GlassIconButton
import com.shinewhite.elwen.ui.components.SongContextAction
import com.shinewhite.elwen.ui.components.coverGradientFor
import com.shinewhite.elwen.ui.components.coverThemeBackground
import com.shinewhite.elwen.ui.components.rememberAnimatedCoverTheme
import com.shinewhite.elwen.ui.components.songCountText
import com.shinewhite.elwen.ui.screens.home.Song
import com.shinewhite.elwen.ui.screens.home.SongRow
import com.shinewhite.elwen.ui.theme.ElwenDimens
import com.shinewhite.elwen.ui.theme.ElwenTheme

@Composable
fun PlaylistDetailScreen(
    onBackClick: () -> Unit,
    onAddSongsClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlaylistDetailViewmodel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCoverSheet by remember { mutableStateOf(false) }

    when (val state = uiState) {
        PlaylistDetailUiState.Loading -> Box(
            modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        is PlaylistDetailUiState.Error -> Box(
            modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(text = state.message, color = MaterialTheme.colorScheme.onBackground)
        }

        is PlaylistDetailUiState.Success -> PlaylistDetailContent(
            name = state.name,
            songs = state.songs,
            currentSongId = state.currentSongId,
            onBackClick = onBackClick,
            onDeleteConfirmed = { viewModel.onDeleteConfirmed(onDeleted = onBackClick) },
            onSongClick = viewModel::onSongClick,
            onPlayAllClick = viewModel::onPlayAllClick,
            onShuffleClick = viewModel::onShuffleClick,
            playlistId = state.playlistId,
            coverPath = state.coverPath,
            errorMessage = state.errorMessage,
            onChangeCoverClick = { showCoverSheet = true },
            onRemoveFromPlaylist = viewModel::onRemoveFromPlaylist,
            theme = state.theme,
            modifier = modifier,
            isPlaying = state.isPlaying,
            discSongId = state.discSongId,
            discCoverPath = state.discCoverPath,
            sortOrder = state.sortOrder,
            onSortOrderSelected = viewModel::onSortOrderSelected,
            onAddSongsClick = { onAddSongsClick(state.playlistId) },
        )
    }


    val successState = uiState as? PlaylistDetailUiState.Success
    if (showCoverSheet && successState != null) {
        ChangeCoverSheet(
            subtitle = successState.name,
            coverPath = successState.coverPath,
            hasCustomCover = successState.coverPath != null,
            gradientColors = coverGradientFor(successState.playlistId + 1),
            onImagePicked = viewModel::onCoverPicked,
            onRemoveCover = viewModel::onCoverRemoved,
            onDismiss = { showCoverSheet = false }
        )
    }
}

@Composable
private fun PlaylistDetailContent(
    name: String,
    songs: List<Song>,
    currentSongId: Long?,
    onBackClick: () -> Unit,
    onDeleteConfirmed: () -> Unit,
    onSongClick: (Song) -> Unit,
    onPlayAllClick: () -> Unit,
    onShuffleClick: () -> Unit,
    playlistId: Long,
    coverPath: String?,
    errorMessage: String?,
    onChangeCoverClick: () -> Unit,
    onRemoveFromPlaylist: (Song) -> Unit,
    theme: CoverTheme,
    modifier: Modifier = Modifier,
    discSongId: Long?,
    isPlaying: Boolean,
    discCoverPath: String?,
    sortOrder: PlaylistSortOrder,
    onSortOrderSelected: (PlaylistSortOrder) -> Unit,
    onAddSongsClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var showDeleteDialog by remember { mutableStateOf(false) }
    val animatedTheme = rememberAnimatedCoverTheme(theme)

    Box(
        modifier = modifier
            .fillMaxSize()
            .coverThemeBackground(animatedTheme)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = ElwenDimens.bottomBarSpace + ElwenDimens.miniPlayerSpace)
        ) {
            // ...the existing items stay unchanged
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ElwenDimens.screenPadding, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBackClick
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = songCountText(songs.size),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant
                        )
                        Text(
                            text = name,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    GlassIconButton(
                        icon = Icons.Rounded.Delete,
                        contentDescription = "Delete playlist",
                        onClick = { showDeleteDialog = true }
                    )
                }
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box {
                        PlaylistCoverWithDisc(
                            playlistId = playlistId,
                            coverPath = coverPath,
                            discSongId = discSongId,
                            discCoverPath = discCoverPath,
                            isPlaying = isPlaying,
                            onChangeCoverClick = onChangeCoverClick
                        )
                    }
                    errorMessage?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.error
                        )
                    }
                }
            }
            if (songs.isNotEmpty()) {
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
                item { Spacer(Modifier.height(12.dp)) }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ElwenDimens.screenPadding),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ElwenPillButton(
                        text = "Add songs",
                        icon = Icons.Rounded.Add,
                        onClick = onAddSongsClick,
                        modifier = Modifier.weight(1f)
                    )
                    PlaylistSortButton(current = sortOrder, onSelected = onSortOrderSelected)
                }
            }
            item { Spacer(Modifier.height(ElwenDimens.sectionSpacing)) }
            if (songs.isEmpty()) {
                item {
                    Text(
                        text = "This playlist is empty.\nTap \"Add songs\" to fill it.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ElwenDimens.screenPadding, vertical = 48.dp)
                    )
                }
            } else {
                items(songs, key = { it.id }) { song ->
                    SongRow(
                        song = song,
                        coverColors = coverGradientFor(song.id),
                        isPlaying = song.id == currentSongId,
                        onClick = { onSongClick(song) },
                        onFavoriteClick = {},
                        contextAction = SongContextAction.RemoveFromPlaylist,
                        onContextAction = { onRemoveFromPlaylist(song) },
                        modifier = Modifier
                            .animateItem()
                            .padding(horizontal = ElwenDimens.screenPadding / 2)
                    )
                }
            }
        }
    }
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete playlist?") },
            text = { Text("The playlist is removed. Your songs stay on the device.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDeleteConfirmed()
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF051F20)
@Composable
private fun PlaylistDetailContentPreview() {
    ElwenTheme {
        PlaylistDetailContent(
            name = "Chill Vibes",
            songs = listOf(
                Song(1, "Midnight Drive", "Lunar Echo", "3:42", true),
                Song(2, "Ocean Eyes", "Nova Sky", "4:05", false)
            ),
            currentSongId = 1,
            onBackClick = {},
            onDeleteConfirmed = {},
            onSongClick = {},
            onPlayAllClick = {},
            onShuffleClick = {},
            playlistId = 1,
            coverPath = null,
            errorMessage = null,
            onChangeCoverClick = {},
            theme = CoverTheme.Default,
            onRemoveFromPlaylist = {},
            isPlaying = true,
            discSongId = 1,
            discCoverPath = null,
            sortOrder = PlaylistSortOrder.Added,
            onSortOrderSelected = {},
            onAddSongsClick = {},
        )
    }
}