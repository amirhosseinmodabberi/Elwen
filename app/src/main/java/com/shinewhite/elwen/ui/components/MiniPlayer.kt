package com.shinewhite.elwen.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import com.shinewhite.elwen.ui.theme.ElwenTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shinewhite.elwen.ui.screens.home.SongCover
import com.shinewhite.elwen.ui.screens.player.PlayerUiState
import com.shinewhite.elwen.ui.screens.player.SpinningDisc
import com.shinewhite.elwen.ui.theme.ElwenDimens
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun MiniPlayer(
    state: PlayerUiState,
    hazeState: HazeState,
    onClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .glassBlur(hazeState, RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
            .padding(start = 8.dp, top = 8.dp, end = 14.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MiniPlayerArtwork(state)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = state.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = state.artist,
                style = MaterialTheme.typography.bodySmall,
                color = colors.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onNextClick, modifier = Modifier.size(36.dp)) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = "Next",
                tint = colors.onBackground,
                modifier = Modifier.size(22.dp)
            )
        }
        IconButton(
            onClick = onPlayPauseClick,
            modifier = Modifier
                .size(40.dp)
                .background(colors.primary, CircleShape)
        ) {
            Crossfade(targetState = state.isPlaying, label = "play pause") { playing ->
                Icon(
                    imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (playing) "Pause" else "Play",
                    tint = colors.onPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniPlayerArtwork(state: PlayerUiState) {
    val coverSize = 48.dp
    val discSize = coverSize * ElwenDimens.discRatio
    val discProgress by animateFloatAsState(
        targetValue = if (state.playlistId != null) 1f else 0f,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "mini disc"
    )

    // The box grows by half of the disc, so the text moves aside when the disc appears
    Box(
        modifier = Modifier
            .width(coverSize + discSize / 2 * discProgress)
            .height(coverSize)
    ) {
        if (discProgress > 0f) {
            SpinningDisc(
                coverPath = state.playlistCoverPath,
                gradientColors = coverGradientFor((state.playlistId ?: 0L) + 1),
                isSpinning = state.isPlaying,
                iconSize = 18.dp,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = (coverSize - discSize) / 2 + coverSize / 2 * discProgress)
                    .size(discSize)
                    .alpha(discProgress)
            )
        }
        SongCover(
            gradientColors = coverGradientFor(state.songId ?: 0L),
            coverPath = state.coverPath,
            size = coverSize
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF051F20)
@Composable
private fun MiniPlayerPreview() {
    ElwenTheme {
        MiniPlayer(
            state = PlayerUiState(
                songId = 1,
                title = "Midnight Drive",
                artist = "Lunar Echo",
                isPlaying = true
            ),
            hazeState = rememberHazeState(),
            onClick = {},
            onPlayPauseClick = {},
            onNextClick = {}
        )
    }
}