package com.shinewhite.elwen.ui.theme

import androidx.compose.ui.unit.dp

object ElwenDimens {
    val screenPadding = 20.dp
    val searchButtonSize = 44.dp
    val sectionSpacing = 16.dp

    val bottomBarHeight = 72.dp
    val bottomBarCorner = 36.dp
    val bottomBarOuterPadding = 20.dp
    // Extra bottom padding for scrollable content so it is not hidden behind the bar
    val bottomBarSpace = 112.dp

    val miniPlayerSpacing = 12.dp
    // Space below lists for the mini player (64.dp bar + spacing)
    val miniPlayerSpace = 76.dp

    val carouselSpacing = 16.dp
    val recentCardWidth = 260.dp
    val recentCardHeight = 280.dp
    val recentCardCorner = 32.dp
    val cardActionSize = 48.dp
    val playButtonSize = 60.dp

    val songCoverSize = 52.dp
    val songCoverCorner = 14.dp
    val songRowCorner = 22.dp

    val nowPlayingCoverSize = 300.dp
    val nowPlayingCoverCorner = 44.dp
    val playPauseButtonSize = 76.dp

    val pillCorner = 26.dp
    val playlistCardCorner = 26.dp
    val gridCardCorner = 24.dp
    val gridSpacing = 16.dp
    // Disc diameter relative to the cover; the disc center sits on the cover's edge, so half of it shows
    val discRatio = 0.88f
    val playlistDetailCoverSize = 180.dp
}