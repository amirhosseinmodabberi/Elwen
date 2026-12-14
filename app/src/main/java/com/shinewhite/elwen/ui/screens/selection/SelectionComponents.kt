package com.shinewhite.elwen.ui.screens.selection

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shinewhite.elwen.ui.components.ElwenPillButton
import com.shinewhite.elwen.ui.components.coverGradientFor
import com.shinewhite.elwen.ui.components.glass
import com.shinewhite.elwen.ui.screens.home.Song
import com.shinewhite.elwen.ui.screens.home.SongCover
import com.shinewhite.elwen.ui.theme.ElwenDimens

@Composable
fun SelectionCheck(selected: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val fill by animateColorAsState(
        targetValue = if (selected) colors.primary else Color.Transparent,
        animationSpec = tween(200),
        label = "check fill"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(200),
        label = "check scale"
    )

    Box(
        modifier = modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(fill)
            .border(2.dp, colors.primary.copy(alpha = if (selected) 1f else 0.6f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = colors.onPrimary,
            modifier = Modifier
                .size(16.dp)
                .scale(scale)
        )
    }
}

@Composable
fun SelectableSongRow(
    song: Song,
    selected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(ElwenDimens.songRowCorner)
    val background = if (selected) Modifier.glass(shape) else Modifier.clip(shape)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(background)
            .clickable(onClick = onToggle)
            .padding(start = 14.dp, top = 10.dp, end = 14.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SelectionCheck(selected = selected)
        SongCover(gradientColors = coverGradientFor(song.id), coverPath = song.coverPath)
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
    }
}

// Replaces the main bottom bar while songs are being selected
@Composable
fun SelectionBottomBar(
    mode: SelectionMode,
    selectedCount: Int,
    allFavorites: Boolean,
    onFavoriteClick: () -> Unit,
    onAddToPlaylistClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onConfirmAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(ElwenDimens.bottomBarCorner)
    val enabled = selectedCount > 0

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(ElwenDimens.bottomBarHeight)
            .clip(shape)
            .background(colors.surfaceContainerHigh.copy(alpha = 0.96f))
            .border(1.dp, colors.onBackground.copy(alpha = 0.18f), shape)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (mode == SelectionMode.Library) {
            SelectionAction(
                icon = if (allFavorites) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                label = if (allFavorites) "Unfavorite" else "Favorite",
                enabled = enabled,
                onClick = onFavoriteClick
            )
            SelectionAction(
                icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                label = "Add to playlist",
                enabled = enabled,
                onClick = onAddToPlaylistClick
            )
            SelectionAction(
                icon = Icons.Rounded.Delete,
                label = "Delete",
                enabled = enabled,
                isDestructive = true,
                onClick = onDeleteClick
            )
        } else {
            ElwenPillButton(
                text = if (enabled) "Add $selectedCount songs" else "Select songs",
                icon = Icons.Rounded.Add,
                onClick = { if (enabled) onConfirmAddClick() },
                isAccent = true,
                modifier = Modifier
                    .weight(1f)
                    .alpha(if (enabled) 1f else 0.4f)
            )
        }
    }
}

@Composable
private fun SelectionAction(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val tint = if (isDestructive) colors.error else colors.onBackground

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .alpha(if (enabled) 1f else 0.4f)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint
        )
    }
}