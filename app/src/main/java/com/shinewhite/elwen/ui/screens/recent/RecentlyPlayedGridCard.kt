package com.shinewhite.elwen.ui.screens.recent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.shinewhite.elwen.ui.components.GlassIconButton
import com.shinewhite.elwen.ui.components.SongContextAction
import com.shinewhite.elwen.ui.components.SongOptionsButton
import com.shinewhite.elwen.ui.components.recentCardGradientFor
import com.shinewhite.elwen.ui.screens.home.Song
import com.shinewhite.elwen.ui.theme.ElwenDimens
import com.shinewhite.elwen.ui.theme.ElwenTheme
import java.io.File

@Composable
fun RecentlyPlayedGridCard(
    song: Song,
    gradientColors: List<Color>,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onPlayClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onRemoveFromRecent: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(ElwenDimens.gridCardCorner)
    val borderColor = if (isCurrent) colors.primary else colors.onBackground.copy(alpha = 0.12f)

    Box(
        modifier = modifier
            .aspectRatio(0.85f)
            .clip(shape)
            .background(Brush.verticalGradient(gradientColors))
            .border(if (isCurrent) 2.dp else 1.dp, borderColor, shape)
            .clickable(onClick = onClick)
    ) {
        if (song.coverPath != null) {
            AsyncImage(
                model = File(song.coverPath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Dark layer keeps the text readable on any photo
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                colors.background.copy(alpha = 0.7f),
                                colors.background.copy(alpha = 0.35f),
                                colors.background.copy(alpha = 0.6f)
                            )
                        )
                    )
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.padding(end = 44.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onBackground.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (song.coverPath == null) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = colors.primary.copy(alpha = 0.35f),
                    modifier = Modifier
                        .size(44.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassIconButton(
                    icon = if (song.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorite",
                    onClick = onFavoriteClick,
                    size = 40.dp
                )
                IconButton(
                    onClick = onPlayClick,
                    modifier = Modifier
                        .size(48.dp)
                        .background(colors.onBackground, CircleShape)
                ) {
                    val showPause = isCurrent && isPlaying
                    Icon(
                        imageVector = if (showPause) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (showPause) "Pause" else "Play",
                        tint = colors.background,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        SongOptionsButton(
            song = song,
            contextAction = SongContextAction.RemoveFromRecent,
            onContextAction = onRemoveFromRecent,
            isGlass = true,
            glassSize = 36.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF051F20)
@Composable
private fun RecentlyPlayedGridCardPreview() {
    ElwenTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            RecentlyPlayedGridCard(
                song = Song(1, "Midnight Drive", "Lunar Echo", "3:42", true),
                gradientColors = recentCardGradientFor(0),
                isCurrent = true,
                isPlaying = true,
                onClick = {},
                onPlayClick = {},
                onFavoriteClick = {},
                onRemoveFromRecent = {},
                modifier = Modifier.weight(1f)
            )
            RecentlyPlayedGridCard(
                song = Song(2, "Ocean Eyes", "Nova Sky", "4:05", false),
                gradientColors = recentCardGradientFor(1),
                isCurrent = false,
                isPlaying = false,
                onClick = {},
                onPlayClick = {},
                onFavoriteClick = {},
                onRemoveFromRecent = {},
                modifier = Modifier.weight(1f)
            )
        }
    }
}