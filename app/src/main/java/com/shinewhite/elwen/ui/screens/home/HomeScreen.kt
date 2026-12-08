package com.shinewhite.elwen.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.shinewhite.elwen.ui.components.ElwenScreenHeader
import com.shinewhite.elwen.ui.components.ElwenSectionHeader
import com.shinewhite.elwen.ui.theme.ElwenDimens
import com.shinewhite.elwen.ui.theme.Green100
import com.shinewhite.elwen.ui.theme.Green300
import com.shinewhite.elwen.ui.theme.Green700
import com.shinewhite.elwen.ui.theme.Green800
import com.shinewhite.elwen.ui.theme.Green900

// Temporary sample data until the database is connected
private val sampleSongs = listOf(
    Song(1, "Midnight Drive", "Lunar Echo", "3:42", true),
    Song(2, "Ocean Eyes", "Nova Sky", "4:05", false),
    Song(3, "Golden Hour", "Kaya Rowe", "3:18", false),
    Song(4, "Afterglow", "The Velvet", "2:57", true),
    Song(5, "Slow Motion", "Aria Bloom", "3:33", false),
    Song(6, "Northern Lights", "Echo Valley", "4:21", false),
    Song(7, "Paper Planes", "Juno", "3:09", false)
)

private const val sampleCurrentSongId = 2L

private val recentCardGradients = listOf(
    listOf(Green800, Green700),
    listOf(Green900, Green700),
    listOf(Green700, Green800)
)

private val songCoverGradients = listOf(
    listOf(Green700, Green300),
    listOf(Green800, Green700),
    listOf(Green300, Green100),
    listOf(Green900, Green300),
    listOf(Green700, Green100)
)

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = ElwenDimens.bottomBarSpace)
    ) {
        item {
            ElwenScreenHeader(
                subtitle = "Offline library · 248 songs",
                title = "Your Music",
                onSearchClick = {},
                modifier = Modifier.padding(horizontal = ElwenDimens.screenPadding)
            )
        }
        item {
            ElwenSectionHeader(
                title = "Recently Played",
                actionText = "See all",
                modifier = Modifier.padding(horizontal = ElwenDimens.screenPadding)
            )
        }
        item { Spacer(Modifier.height(ElwenDimens.sectionSpacing)) }
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = ElwenDimens.screenPadding),
                horizontalArrangement = Arrangement.spacedBy(ElwenDimens.carouselSpacing)
            ) {
                itemsIndexed(sampleSongs.take(3), key = { _, song -> song.id }) { index, song ->
                    RecentlyPlayedCard(
                        song = song,
                        gradientColors = recentCardGradients[index % recentCardGradients.size],
                        onPlayClick = {},
                        onFavoriteClick = {}
                    )
                }
            }
        }
        item { Spacer(Modifier.height(ElwenDimens.sectionSpacing)) }
        item {
            ElwenSectionHeader(
                title = "All Songs",
                actionText = "Sort: A–Z",
                modifier = Modifier.padding(horizontal = ElwenDimens.screenPadding)
            )
        }
        item { Spacer(Modifier.height(ElwenDimens.sectionSpacing)) }
        items(sampleSongs, key = { it.id }) { song ->
            SongRow(
                song = song,
                coverColors = songCoverGradients[(song.id % songCoverGradients.size).toInt()],
                isPlaying = song.id == sampleCurrentSongId,
                onClick = {},
                onFavoriteClick = {},
                onMoreClick = {},
                modifier = Modifier.padding(horizontal = ElwenDimens.screenPadding / 2)
            )
        }
    }
}