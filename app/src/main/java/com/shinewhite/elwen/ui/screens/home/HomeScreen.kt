package com.shinewhite.elwen.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.shinewhite.elwen.ui.components.ElwenScreenHeader
import com.shinewhite.elwen.ui.components.ElwenSectionHeader
import com.shinewhite.elwen.ui.theme.ElwenDimens
import com.shinewhite.elwen.ui.theme.Green700
import com.shinewhite.elwen.ui.theme.Green800
import com.shinewhite.elwen.ui.theme.Green900

// Temporary sample data until the database is connected
private val sampleRecentSongs = listOf(
    RecentSong(1, "Midnight Drive", "Lunar Echo", "3:42", true),
    RecentSong(2, "Ocean Eyes", "Nova Sky", "4:05", false),
    RecentSong(3, "Golden Hour", "Kaya Rowe", "3:18", false)
)

private val recentCardGradients = listOf(
    listOf(Green800, Green700),
    listOf(Green900, Green700),
    listOf(Green700, Green800)
)

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        ElwenScreenHeader(
            subtitle = "Offline library · 248 songs",
            title = "Your Music",
            onSearchClick = {},
            modifier = Modifier.padding(horizontal = ElwenDimens.screenPadding)
        )
        ElwenSectionHeader(
            title = "Recently Played",
            actionText = "See all",
            modifier = Modifier.padding(horizontal = ElwenDimens.screenPadding)
        )
        Spacer(Modifier.height(ElwenDimens.sectionSpacing))
        LazyRow(
            contentPadding = PaddingValues(horizontal = ElwenDimens.screenPadding),
            horizontalArrangement = Arrangement.spacedBy(ElwenDimens.carouselSpacing)
        ) {
            itemsIndexed(sampleRecentSongs, key = { _, song -> song.id }) { index, song ->
                RecentlyPlayedCard(
                    song = song,
                    gradientColors = recentCardGradients[index % recentCardGradients.size],
                    onPlayClick = {},
                    onFavoriteClick = {}
                )
            }
        }
    }
}