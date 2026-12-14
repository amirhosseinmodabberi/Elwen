package com.shinewhite.elwen.ui.screens.home

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shinewhite.elwen.ui.components.ElwenCover
import com.shinewhite.elwen.ui.components.LocalSongActions
import com.shinewhite.elwen.ui.components.SongContextAction
import com.shinewhite.elwen.ui.components.SongOptionsButton
import com.shinewhite.elwen.ui.components.glass
import com.shinewhite.elwen.ui.theme.ElwenDimens
import com.shinewhite.elwen.ui.theme.ElwenTheme
import com.shinewhite.elwen.ui.theme.Green300
import com.shinewhite.elwen.ui.theme.Green700
import com.shinewhite.elwen.ui.theme.Green800

@Composable
fun SongRow(
    song: Song,
    coverColors: List<Color>,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    contextAction: SongContextAction? = null,
    onContextAction: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(ElwenDimens.songRowCorner)
    val rowBackground = if (isPlaying) Modifier.glass(shape) else Modifier.clip(shape)
    val actions = LocalSongActions.current
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(rowBackground)
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    actions.onSelect(song)
                }
            )
            .padding(start = 10.dp, top = 10.dp, end = 4.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SongCover(gradientColors = coverColors, coverPath = song.coverPath)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${song.artist} · ${song.duration}",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onFavoriteClick) {
            Icon(
                imageVector = if (song.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "Favorite",
                tint = colors.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        SongOptionsButton(
            song = song,
            contextAction = contextAction,
            onContextAction = onContextAction
        )
    }
}

@Composable
fun SongCover(
    gradientColors: List<Color>,
    modifier: Modifier = Modifier,
    coverPath: String? = null,
    size: Dp = ElwenDimens.songCoverSize,
    iconSize: Dp = 22.dp
) {
    ElwenCover(
        coverPath = coverPath,
        gradientColors = gradientColors,
        iconSize = iconSize,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(ElwenDimens.songCoverCorner))
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF051F20)
@Composable
private fun SongRowPreview() {
    ElwenTheme {
        Column {
            SongRow(
                song = Song(1, "Midnight Drive", "Lunar Echo", "3:42", true),
                coverColors = listOf(Green700, Green300),
                isPlaying = false,
                onClick = {},
                onFavoriteClick = {},
            )
            SongRow(
                song = Song(2, "Ocean Eyes", "Nova Sky", "4:05", false),
                coverColors = listOf(Green800, Green700),
                isPlaying = true,
                onClick = {},
                onFavoriteClick = {},
            )
        }
    }
}