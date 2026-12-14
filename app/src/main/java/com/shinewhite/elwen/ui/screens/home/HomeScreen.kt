package com.shinewhite.elwen.ui.screens.home

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shinewhite.elwen.database.model.SongSortOrder
import com.shinewhite.elwen.ui.components.ElwenScreenHeader
import com.shinewhite.elwen.ui.components.ElwenSectionHeader
import com.shinewhite.elwen.ui.components.coverGradientFor
import com.shinewhite.elwen.ui.components.recentCardGradientFor
import com.shinewhite.elwen.ui.theme.ElwenDimens
import com.shinewhite.elwen.ui.theme.ElwenTheme

@Composable
fun HomeScreen(
    onSearchClick: () -> Unit,
    onSeeAllClick: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeScreenViewmodel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var hasPermission by remember { mutableStateOf(context.hasAudioPermission()) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    // The user may grant the permission from the system settings screen
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        hasPermission = context.hasAudioPermission()
    }
    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            viewModel.scanSongs()
            // Needed on Android 13+ to show the playback notification
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    when (val state = uiState) {
        HomeUiState.Loading -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        is HomeUiState.Error -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = state.message, color = MaterialTheme.colorScheme.onBackground)
        }

        is HomeUiState.Success -> when {
            state.allSongs.isEmpty() && !hasPermission -> AudioPermissionContent(
                onAllowClick = { permissionLauncher.launch(audioPermission) },
                onOpenSettingsClick = { context.openAppSettings() },
                modifier = modifier
            )

            state.allSongs.isEmpty() && state.isScanning -> Box(
                modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            state.allSongs.isEmpty() -> EmptyLibraryContent(state.scanError, modifier)
            else -> HomeContent(
                recentSongs = state.recentSongs,
                allSongs = state.allSongs,
                currentSongId = state.currentSongId,
                isPlaying = state.isPlaying,
                onSongOpen = viewModel::onSongOpen,
                onOpenNowPlaying = onOpenNowPlaying,
                onSongClick = viewModel::onSongClick,
                onFavoriteClick = viewModel::onFavoriteClick,
                onSearchClick = onSearchClick,
                sortOrder = state.sortOrder,
                onSortOrderSelected = viewModel::onSortOrderSelected,
                onSeeAllClick = onSeeAllClick,
                onRemoveFromRecent = viewModel::onRemoveFromRecent,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun EmptyLibraryContent(errorMessage: String?, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = errorMessage ?: "No songs found on this device",
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun HomeContent(
    recentSongs: List<Song>,
    allSongs: List<Song>,
    currentSongId: Long?,
    isPlaying: Boolean,
    onSongOpen: (Song) -> Unit,
    onOpenNowPlaying: () -> Unit,
    onSongClick: (Song) -> Unit,
    onFavoriteClick: (Song) -> Unit,
    onSearchClick: () -> Unit,
    sortOrder: SongSortOrder,
    onSortOrderSelected: (SongSortOrder) -> Unit,
    onSeeAllClick: () -> Unit,
    onRemoveFromRecent: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = ElwenDimens.bottomBarSpace + ElwenDimens.miniPlayerSpace)
    ) {
        item {
            ElwenScreenHeader(
                subtitle = "Offline library · ${allSongs.size} songs",
                title = "Your Music",
                onSearchClick = onSearchClick,
                modifier = Modifier.padding(horizontal = ElwenDimens.screenPadding)
            )
        }
        if (recentSongs.isNotEmpty()) {
            item {
                ElwenSectionHeader(
                    title = "Recently Played",
                    actionText = "See all",
                    onActionClick = onSeeAllClick,
                    modifier = Modifier.padding(horizontal = ElwenDimens.screenPadding)
                )
            }
            item { Spacer(Modifier.height(ElwenDimens.sectionSpacing)) }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = ElwenDimens.screenPadding),
                    horizontalArrangement = Arrangement.spacedBy(ElwenDimens.carouselSpacing)
                ) {
                    itemsIndexed(recentSongs, key = { _, song -> song.id }) { index, song ->
                        RecentlyPlayedCard(
                            song = song,
                            gradientColors = recentCardGradientFor(index),
                            isPlaying = isPlaying && song.id == currentSongId,
                            onClick = { onSongOpen(song); onOpenNowPlaying() },
                            onPlayClick = { onSongClick(song) },
                            onFavoriteClick = { onFavoriteClick(song) },
                            onRemoveFromRecent = { onRemoveFromRecent(song) }
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(ElwenDimens.sectionSpacing)) }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ElwenDimens.screenPadding),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "All Songs",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                SortOrderMenu(current = sortOrder, onSelected = onSortOrderSelected)
            }
        }
        item { Spacer(Modifier.height(ElwenDimens.sectionSpacing)) }
        items(allSongs, key = { it.id }) { song ->
            SongRow(
                song = song,
                isPlaying = song.id == currentSongId,
                coverColors = coverGradientFor(song.id),
                onClick = { onSongClick(song) },
                onFavoriteClick = { onFavoriteClick(song) },
                modifier = Modifier
                    .padding(horizontal = ElwenDimens.screenPadding / 2)
                    .animateItem()
            )
        }
    }
}

private val previewSongs = listOf(
    Song(1, "Midnight Drive", "Lunar Echo", "3:42", true),
    Song(2, "Ocean Eyes", "Nova Sky", "4:05", false),
    Song(3, "Golden Hour", "Kaya Rowe", "3:18", false),
    Song(4, "Afterglow", "The Velvet", "2:57", true)
)

@Preview(showBackground = true, backgroundColor = 0xFF051F20)
@Composable
private fun HomeScreenPreview() {
    ElwenTheme {
        HomeContent(
            recentSongs = previewSongs.take(3),
            allSongs = previewSongs,
            currentSongId = 2,
            onFavoriteClick = {},
            isPlaying = true,
            onSongOpen = {},
            onOpenNowPlaying = {},
            onSongClick = {},
            sortOrder = SongSortOrder.Title,
            onSortOrderSelected = {},
            onSeeAllClick = {},
            onSearchClick = {},
            onRemoveFromRecent = {},
        )
    }
}