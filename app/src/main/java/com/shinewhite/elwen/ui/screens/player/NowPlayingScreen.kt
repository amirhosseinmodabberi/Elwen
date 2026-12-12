package com.shinewhite.elwen.ui.screens.player

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shinewhite.elwen.player.RepeatMode
import com.shinewhite.elwen.ui.components.AddToPlaylistSheet
import com.shinewhite.elwen.ui.components.ChangeCoverSheet
import com.shinewhite.elwen.ui.components.ElwenCover
import com.shinewhite.elwen.ui.components.GlassIconButton
import com.shinewhite.elwen.ui.components.coverGradientFor
import com.shinewhite.elwen.ui.components.glass
import com.shinewhite.elwen.ui.screens.home.Song
import com.shinewhite.elwen.ui.screens.home.formatDuration
import com.shinewhite.elwen.ui.theme.ElwenDimens
import com.shinewhite.elwen.ui.theme.ElwenTheme

private enum class NowPlayingSheet { Playlist, Cover }

@Composable
fun NowPlayingScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlayerViewmodel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var activeSheet by remember { mutableStateOf<NowPlayingSheet?>(null) }

    NowPlayingContent(
        state = state,
        onBackClick = onBackClick,
        onFavoriteClick = viewModel::onFavoriteClick,
        onPlayPauseClick = viewModel::onPlayPauseClick,
        onNextClick = viewModel::onNextClick,
        onPreviousClick = viewModel::onPreviousClick,
        onShuffleClick = viewModel::onShuffleClick,
        onRepeatClick = viewModel::onRepeatClick,
        onSeek = viewModel::onSeek,
        onAddToPlaylistClick = { activeSheet = NowPlayingSheet.Playlist },
        onChangeCoverClick = { activeSheet = NowPlayingSheet.Cover },
        modifier = modifier
    )

    val songId = state.songId ?: return
    when (activeSheet) {
        NowPlayingSheet.Playlist -> AddToPlaylistSheet(
            song = Song(songId, state.title, state.artist, "", state.isFavorite),
            onDismiss = { activeSheet = null }
        )

        NowPlayingSheet.Cover -> ChangeCoverSheet(
            subtitle = "${state.title} · ${state.artist}",
            coverPath = state.coverPath,
            hasCustomCover = state.hasCustomCover,
            gradientColors = coverGradientFor(songId),
            onImagePicked = viewModel::onCoverPicked,
            onRemoveCover = viewModel::onCoverRemoved,
            onDismiss = { activeSheet = null }
        )

        null -> Unit
    }
}

@Composable
private fun NowPlayingContent(
    state: PlayerUiState,
    onBackClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onRepeatClick: () -> Unit,
    onSeek: (Float) -> Unit,
    onAddToPlaylistClick: () -> Unit,
    onChangeCoverClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val coverShape = RoundedCornerShape(ElwenDimens.nowPlayingCoverCorner)
    val coverColors = coverGradientFor(state.songId ?: 0L)

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ElwenDimens.screenPadding, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconButton(
                icon = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Close",
                onClick = onBackClick
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "PLAYING FROM",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primary
                )
                Text(
                    text = "Library",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onBackground
                )
            }
            // Keeps the title centered
            Spacer(Modifier.size(ElwenDimens.cardActionSize))
        }

        ElwenCover(
            coverPath = state.coverPath,
            gradientColors = coverColors,
            iconSize = 120.dp,
            modifier = Modifier
                .size(ElwenDimens.nowPlayingCoverSize)
                .shadow(
                    elevation = 40.dp,
                    shape = coverShape,
                    ambientColor = colors.primary,
                    spotColor = colors.primary
                )
                .clip(coverShape)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = state.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = state.artist,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            GlassIconButton(
                icon = if (state.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "Favorite",
                onClick = onFavoriteClick
            )
        }

        Column {
            PlayerProgressBar(progress = state.progress, onSeek = onSeek)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDuration(state.positionMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary
                )
                Text(
                    text = formatDuration(state.durationMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onShuffleClick) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (state.shuffleEnabled) colors.onBackground else colors.primary.copy(
                        alpha = 0.6f
                    )
                )
            }
            IconButton(onClick = onPreviousClick, modifier = Modifier.size(56.dp)) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous",
                    tint = colors.onBackground,
                    modifier = Modifier.size(36.dp)
                )
            }
            IconButton(
                onClick = onPlayPauseClick,
                modifier = Modifier
                    .size(ElwenDimens.playPauseButtonSize)
                    .background(colors.primary, CircleShape)
            ) {
                Crossfade(targetState = state.isPlaying, label = "play pause") { playing ->
                    Icon(
                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playing) "Pause" else "Play",
                        tint = colors.onPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
            IconButton(onClick = onNextClick, modifier = Modifier.size(56.dp)) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next",
                    tint = colors.onBackground,
                    modifier = Modifier.size(36.dp)
                )
            }
            IconButton(onClick = onRepeatClick) {
                Icon(
                    imageVector = if (state.repeatMode == RepeatMode.One) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    contentDescription = "Repeat",
                    tint = if (state.repeatMode == RepeatMode.Off) colors.primary.copy(alpha = 0.6f) else colors.onBackground
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .glass(RoundedCornerShape(28.dp), fillAlpha = 0.10f)
                .padding(horizontal = 32.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            NowPlayingAction(
                icon = Icons.Rounded.Add,
                label = "Playlist",
                onClick = onAddToPlaylistClick
            )
            NowPlayingAction(
                icon = Icons.Rounded.Image,
                label = "Cover",
                onClick = onChangeCoverClick
            )
        }
        state.errorMessage?.let {
            Text(text = it, style = MaterialTheme.typography.bodySmall, color = colors.error)
        }
    }
}

@Composable
private fun NowPlayingAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = colors.onBackground,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.primary
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF051F20)
@Composable
private fun NowPlayingContentPreview() {
    ElwenTheme {
        NowPlayingContent(
            state = PlayerUiState(
                songId = 1,
                title = "Midnight Drive",
                artist = "Lunar Echo",
                isFavorite = true,
                isPlaying = true,
                positionMs = 88_000,
                durationMs = 222_000,
                shuffleEnabled = true,
                repeatMode = RepeatMode.All
            ),
            onBackClick = {},
            onFavoriteClick = {},
            onPlayPauseClick = {},
            onNextClick = {},
            onPreviousClick = {},
            onShuffleClick = {},
            onRepeatClick = {},
            onSeek = {},
            onAddToPlaylistClick = {},
            onChangeCoverClick = {}
        )
    }
}