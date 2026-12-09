package com.shinewhite.elwen.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shinewhite.elwen.ui.screens.home.Song
import com.shinewhite.elwen.ui.screens.home.SongCover
import com.shinewhite.elwen.ui.theme.ElwenTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToPlaylistSheet(
    song: Song,
    onDismiss: () -> Unit,
    viewModel: AddToPlaylistViewmodel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(song.id) { viewModel.setSong(song.id) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)
    ) {
        AddToPlaylistContent(
            songTitle = song.title,
            state = state,
            onNewPlaylistClick = { showCreateDialog = true },
            onPlaylistClick = viewModel::onPlaylistClick,
            onDoneClick = onDismiss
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
private fun AddToPlaylistContent(
    songTitle: String,
    state: AddToPlaylistUiState,
    onNewPlaylistClick: () -> Unit,
    onPlaylistClick: (AddToPlaylistItem) -> Unit,
    onDoneClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Add to playlist",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground
            )
            Text(
                text = songTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onNewPlaylistClick),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = colors.onPrimary,
                modifier = Modifier
                    .size(52.dp)
                    .background(colors.primary, CircleShape)
                    .padding(14.dp)
            )
            Text(
                text = "New playlist",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.onBackground
            )
        }

        LazyColumn(
            modifier = Modifier.heightIn(max = 320.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.playlists, key = { it.id }) { item ->
                PlaylistCheckRow(item = item, onClick = { onPlaylistClick(item) })
            }
        }

        state.error?.let {
            Text(text = it, style = MaterialTheme.typography.bodySmall, color = colors.error)
        }

        ElwenPillButton(
            text = "Done",
            icon = Icons.Rounded.Check,
            onClick = onDoneClick,
            isAccent = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PlaylistCheckRow(item: AddToPlaylistItem, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SongCover(
            gradientColors = coverGradientFor(item.id + 1),
            coverPath = item.coverPath,
            size = 52.dp
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = songCountText(item.songCount),
                style = MaterialTheme.typography.bodySmall,
                color = colors.primary
            )
        }
        val checkModifier = if (item.containsSong) {
            Modifier.background(colors.primary, CircleShape)
        } else {
            Modifier.border(2.dp, colors.primary, CircleShape)
        }
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = if (item.containsSong) "Remove from playlist" else "Add to playlist",
            tint = if (item.containsSong) colors.onPrimary else androidx.compose.ui.graphics.Color.Transparent,
            modifier = checkModifier
                .size(28.dp)
                .padding(5.dp)
        )
    }
}

fun songCountText(count: Int): String = if (count == 1) "1 song" else "$count songs"

//@Preview(showBackground = true, backgroundColor = 0xFF0B2B26)
//@Composable
//private fun AddToPlaylistContentPreview() {
//    ElwenTheme {
//        AddToPlaylistContent(
//            songTitle = "Midnight Drive",
//            state = AddToPlaylistUiState(
//                playlists = listOf(
//                    AddToPlaylistItem(1, "Chill Vibes", 24, true),
//                    AddToPlaylistItem(2, "Road Trip", 18, true),
//                    AddToPlaylistItem(3, "Workout", 32, false)
//                )
//            ),
//            onNewPlaylistClick = {},
//            onPlaylistClick = {},
//            onDoneClick = {}
//        )
//    }
//}
