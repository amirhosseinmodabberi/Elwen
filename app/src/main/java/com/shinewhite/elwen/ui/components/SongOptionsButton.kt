package com.shinewhite.elwen.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.QueuePlayNext
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shinewhite.elwen.ui.screens.home.Song

@Composable
fun SongOptionsButton(
    song: Song,
    modifier: Modifier = Modifier,
    contextAction: SongContextAction? = null,
    onContextAction: () -> Unit = {},
    isGlass: Boolean = false,
    glassSize: Dp = 40.dp
) {
    val actions = LocalSongActions.current
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        if (isGlass) {
            GlassIconButton(
                icon = Icons.Rounded.MoreHoriz,
                contentDescription = "More",
                onClick = { expanded = true },
                size = glassSize
            )
        } else {
            IconButton(onClick = { expanded = true }) {
                Icon(
                    imageVector = Icons.Rounded.MoreHoriz,
                    contentDescription = "More",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        ElwenDropdownMenu(expanded = expanded, onDismiss = { expanded = false }) {
            ElwenMenuItem(
                text = "Add to playlist",
                icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                onClick = {
                    expanded = false
                    actions.onAddToPlaylist(song)
                }
            )
            ElwenMenuItem(
                text = "Play next",
                icon = Icons.Rounded.QueuePlayNext,
                onClick = {
                    expanded = false
                    actions.onPlayNext(song)
                }
            )
            if (contextAction != null) {
                ElwenMenuItem(
                    text = contextAction.label,
                    icon = Icons.Rounded.RemoveCircleOutline,
                    onClick = {
                        expanded = false
                        onContextAction()
                    }
                )
            }
            ElwenMenuItem(
                text = "Delete",
                icon = Icons.Rounded.Delete,
                isDestructive = true,
                onClick = {
                    expanded = false
                    actions.onDelete(song)
                }
            )
        }
    }
}