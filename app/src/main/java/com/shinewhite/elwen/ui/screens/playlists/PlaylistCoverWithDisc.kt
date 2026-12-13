package com.shinewhite.elwen.ui.screens.playlists

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.shinewhite.elwen.ui.components.ElwenCover
import com.shinewhite.elwen.ui.components.GlassIconButton
import com.shinewhite.elwen.ui.components.coverGradientFor
import com.shinewhite.elwen.ui.screens.player.SpinningDisc
import com.shinewhite.elwen.ui.theme.ElwenDimens

@Composable
fun PlaylistCoverWithDisc(
    playlistId: Long,
    coverPath: String?,
    discSongId: Long?,
    discCoverPath: String?,
    isPlaying: Boolean,
    onChangeCoverClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coverSize = ElwenDimens.playlistDetailCoverSize
    val discSize = coverSize * ElwenDimens.discRatio
    val discProgress by animateFloatAsState(
        targetValue = if (discSongId != null) 1f else 0f,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "playlist disc"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(coverSize)
    ) {
        // The cover and the half-visible disc stay centered as a group while the disc slides out
        val groupWidth = coverSize + discSize / 2 * discProgress
        val coverX = (maxWidth - groupWidth) / 2

        if (discProgress > 0f) {
            SpinningDisc(
                coverPath = discCoverPath,
                gradientColors = coverGradientFor(discSongId ?: 0L),
                isSpinning = isPlaying,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = coverX + (coverSize - discSize) / 2 + coverSize / 2 * discProgress)
                    .size(discSize)
                    .alpha(discProgress)
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = coverX)
                .size(coverSize)
        ) {
            ElwenCover(
                coverPath = coverPath,
                gradientColors = coverGradientFor(playlistId + 1),
                iconSize = 72.dp,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(ElwenDimens.playlistCardCorner))
            )
            GlassIconButton(
                icon = Icons.Rounded.Image,
                contentDescription = "Change cover",
                onClick = onChangeCoverClick,
                size = 40.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
            )
        }
    }
}