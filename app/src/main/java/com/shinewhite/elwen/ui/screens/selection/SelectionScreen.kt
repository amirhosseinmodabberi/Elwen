package com.shinewhite.elwen.ui.screens.selection

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shinewhite.elwen.ui.components.CreatePlaylistDialog
import com.shinewhite.elwen.ui.components.ElwenSearchField
import com.shinewhite.elwen.ui.components.GlassIconButton
import com.shinewhite.elwen.ui.components.SongActionsViewmodel
import com.shinewhite.elwen.ui.screens.home.Song
import com.shinewhite.elwen.ui.theme.ElwenDimens
import com.shinewhite.elwen.ui.theme.ElwenTheme

@Composable
fun SelectionScreen(
    onBackClick: () -> Unit,
    onPlaylistOpened: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SelectionViewmodel = hiltViewModel(),
    actionsViewModel: SongActionsViewmodel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    var showPlaylistSheet by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val deleteLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        actionsViewModel.onDeleteResult(result.resultCode == Activity.RESULT_OK)
    }

    when (val state = uiState) {
        SelectionUiState.Loading -> Box(
            modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        is SelectionUiState.Error -> Box(
            modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(text = state.message, color = MaterialTheme.colorScheme.onBackground)
        }

        is SelectionUiState.Success -> {
            // After adding, a library selection opens the playlist, a playlist picker goes back to it
            val onAdded: (Long) -> Unit = { playlistId ->
                if (state.mode == SelectionMode.AddToPlaylist) onBackClick() else onPlaylistOpened(
                    playlistId
                )
            }

            SelectionContent(
                state = state,
                query = query,
                onQueryChange = viewModel::onQueryChange,
                onCloseClick = onBackClick,
                onSelectAllClick = viewModel::onSelectAllVisibleClick,
                onToggle = viewModel::onToggle,
                onFavoriteClick = viewModel::onFavoriteClick,
                onAddToPlaylistClick = { showPlaylistSheet = true },
                onDeleteClick = { showDeleteDialog = true },
                onConfirmAddClick = { viewModel.onAddToTargetPlaylist(onAdded) },
                modifier = modifier
            )

            if (showPlaylistSheet) {
                PlaylistPickerSheet(
                    songCount = state.selectedIds.size,
                    playlists = state.playlists,
                    onPlaylistClick = { playlistId ->
                        showPlaylistSheet = false
                        viewModel.onAddToPlaylist(playlistId, onAdded)
                    },
                    onNewPlaylistClick = { showCreateDialog = true },
                    onDismiss = { showPlaylistSheet = false }
                )
            }
            if (showCreateDialog) {
                CreatePlaylistDialog(
                    onDismiss = { showCreateDialog = false },
                    onCreate = { name ->
                        showCreateDialog = false
                        showPlaylistSheet = false
                        viewModel.onCreatePlaylist(name, onAdded)
                    }
                )
            }
            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Delete ${state.selectedIds.size} songs?") },
                    text = {
                        Text("They will be permanently deleted from your device. This cannot be undone.")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showDeleteDialog = false
                                actionsViewModel.createDeleteRequest(viewModel.selectedSnapshot())
                                    .onSuccess {
                                        deleteLauncher.launch(
                                            IntentSenderRequest.Builder(
                                                it
                                            ).build()
                                        )
                                    }
                                    .onFailure {
                                        Toast.makeText(
                                            context,
                                            "Could not delete the songs",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) { Text("Delete") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
                    }
                )
            }
        }
    }
}

@Composable
private fun SelectionContent(
    state: SelectionUiState.Success,
    query: String,
    onQueryChange: (String) -> Unit,
    onCloseClick: () -> Unit,
    onSelectAllClick: () -> Unit,
    onToggle: (Long) -> Unit,
    onFavoriteClick: () -> Unit,
    onAddToPlaylistClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onConfirmAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val count = state.selectedIds.size
    val title = when {
        state.mode == SelectionMode.AddToPlaylist -> "Add songs"
        count == 0 -> "Select songs"
        else -> "$count selected"
    }
    val subtitle = if (state.mode == SelectionMode.AddToPlaylist) {
        state.targetPlaylistName?.let { "to $it" } ?: "to this playlist"
    } else {
        "Hold a song to start selecting"
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ElwenDimens.screenPadding, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Close",
                    onClick = onCloseClick
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onBackground
                    )
                }
                TextButton(onClick = onSelectAllClick) { Text("Select all") }
            }
            ElwenSearchField(
                query = query,
                onQueryChange = onQueryChange,
                placeholder = "Search your library",
                modifier = Modifier.padding(horizontal = ElwenDimens.screenPadding)
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    top = 12.dp,
                    bottom = ElwenDimens.bottomBarSpace
                )
            ) {
                items(state.songs, key = { it.id }) { song ->
                    SelectableSongRow(
                        song = song,
                        selected = song.id in state.selectedIds,
                        onToggle = { onToggle(song.id) },
                        modifier = Modifier
                            .animateItem()
                            .padding(horizontal = ElwenDimens.screenPadding / 2)
                    )
                }
            }
        }
        SelectionBottomBar(
            mode = state.mode,
            selectedCount = count,
            allFavorites = state.allSelectedAreFavorites,
            onFavoriteClick = onFavoriteClick,
            onAddToPlaylistClick = onAddToPlaylistClick,
            onDeleteClick = onDeleteClick,
            onConfirmAddClick = onConfirmAddClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding()
                .padding(ElwenDimens.bottomBarOuterPadding)
        )
    }
}

private val previewSongs = listOf(
    Song(1, "Midnight Drive", "Lunar Echo", "3:42", true),
    Song(2, "Ocean Eyes", "Nova Sky", "4:05", false),
    Song(3, "Golden Hour", "Kaya Rowe", "3:18", false)
)

@Preview(showBackground = true, backgroundColor = 0xFF051F20)
@Composable
private fun SelectionContentPreview() {
    ElwenTheme {
        SelectionContent(
            state = SelectionUiState.Success(
                mode = SelectionMode.Library,
                songs = previewSongs,
                selectedIds = setOf(1L, 3L),
                allSelectedAreFavorites = false,
                playlists = emptyList(),
                targetPlaylistName = null
            ),
            query = "",
            onQueryChange = {},
            onCloseClick = {},
            onSelectAllClick = {},
            onToggle = {},
            onFavoriteClick = {},
            onAddToPlaylistClick = {},
            onDeleteClick = {},
            onConfirmAddClick = {}
        )
    }
}