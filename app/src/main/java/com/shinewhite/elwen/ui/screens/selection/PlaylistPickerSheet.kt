package com.shinewhite.elwen.ui.screens.selection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shinewhite.elwen.database.model.PlaylistSummary
import com.shinewhite.elwen.ui.components.songCountText
import com.shinewhite.elwen.ui.screens.playlists.NewPlaylistCard
import com.shinewhite.elwen.ui.screens.playlists.PlaylistCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistPickerSheet(
    songCount: Int,
    playlists: List<PlaylistSummary>,
    onPlaylistClick: (Long) -> Unit,
    onNewPlaylistClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = "Add to playlist",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground
            )
            Text(
                text = songCountText(songCount) + " selected",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.primary
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.heightIn(max = 520.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item { NewPlaylistCard(onClick = onNewPlaylistClick) }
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
    }
}