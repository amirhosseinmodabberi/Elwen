package com.shinewhite.elwen.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import java.io.File

// The caller sets the size and the clip shape through the modifier
@Composable
fun ElwenCover(
    coverPath: String?,
    gradientColors: List<Color>,
    modifier: Modifier = Modifier,
    iconSize: Dp = 22.dp
) {
    Box(
        modifier = modifier.background(Brush.horizontalGradient(gradientColors)),
        contentAlignment = Alignment.Center
    ) {
        if (coverPath == null) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = coverIconTint(gradientColors),
                modifier = Modifier.size(iconSize)
            )
        } else {
            AsyncImage(
                model = File(coverPath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}