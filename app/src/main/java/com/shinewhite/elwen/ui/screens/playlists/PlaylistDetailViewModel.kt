package com.shinewhite.elwen.ui.screens.playlists

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shinewhite.elwen.database.entity.SongEntity
import com.shinewhite.elwen.database.repository.PlaylistRepository
import com.shinewhite.elwen.player.PlayerController
import com.shinewhite.elwen.ui.components.CoverThemeExtractor
import com.shinewhite.elwen.ui.components.coverGradientFor
import com.shinewhite.elwen.ui.screens.home.Song
import com.shinewhite.elwen.ui.screens.home.toSong
import com.shinewhite.elwen.ui.screens.navigation.ElwenDestination
import com.shinewhite.elwen.ui.theme.ElwenPaletteState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistDetailViewmodel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val playlistRepository: PlaylistRepository,
    private val playerController: PlayerController,
    private val themeExtractor: CoverThemeExtractor
) : ViewModel() {

    private val playlistId: Long =
        checkNotNull(savedStateHandle.get<Long>(ElwenDestination.PlaylistDetail.ARG_PLAYLIST_ID))

    private val _uiState = MutableStateFlow<PlaylistDetailUiState>(PlaylistDetailUiState.Loading)
    val uiState: StateFlow<PlaylistDetailUiState> = _uiState.asStateFlow()

    private var songEntities: List<SongEntity> = emptyList()

    // Recomputed only when the playlist cover changes
    private val themeFlow = playlistRepository.observePlaylist(playlistId)
        .map { it?.coverPath }
        .distinctUntilChanged()
        .map { path ->
            themeExtractor.themeFor(
                path,
                coverGradientFor(playlistId + 1),
                ElwenPaletteState.current.isDark
            )
        }

    private val error = MutableStateFlow<String?>(null)

    private val sortOrder = MutableStateFlow(PlaylistSortOrder.Added)

    private val sortedSongs = combine(
        playlistRepository.observePlaylistSongs(playlistId),
        sortOrder
    ) { songs, order -> order to order.sort(songs) }

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                playlistRepository.observePlaylist(playlistId),
                sortedSongs,
                playerController.state,
                error,
                themeFlow
            ) { playlist, (order, songs), player, errorMessage, theme ->
                songEntities = songs
                if (playlist == null) {
                    PlaylistDetailUiState.Loading
                } else {
                    val playingSong = if (player.playlistId == playlistId) {
                        songs.firstOrNull { it.id == player.currentSongId }
                    } else {
                        null
                    }
                    PlaylistDetailUiState.Success(
                        playlistId = playlist.id,
                        name = playlist.name,
                        songs = songs.map { it.toSong() },
                        currentSongId = player.currentSongId,
                        coverPath = playlist.coverPath,
                        errorMessage = errorMessage,
                        theme = theme,
                        isPlaying = player.isPlaying,
                        discSongId = playingSong?.id,
                        discCoverPath = playingSong?.let { it.coverPath ?: it.artworkPath },
                        sortOrder = order
                    )
                }
            }
                .catch {
                    _uiState.value =
                        PlaylistDetailUiState.Error(it.message ?: "Could not load playlist")
                }
                .collect { _uiState.value = it }
        }
    }

    fun onSongClick(song: Song) {
        if (song.id == playerController.state.value.currentSongId) {
            playerController.togglePlayPause()
            return
        }
        val index = songEntities.indexOfFirst { it.id == song.id }
        if (index >= 0) playerController.play(songEntities, index, playlistId)
    }

    fun onPlayAllClick() = playerController.playInOrder(songEntities, playlistId)

    fun onShuffleClick() = playerController.playShuffled(songEntities, playlistId)

    fun onCoverPicked(uri: Uri) {
        error.value = null
        viewModelScope.launch {
            playlistRepository.setCover(playlistId, uri)
                .onFailure { error.value = it.message ?: "Could not set the cover" }
        }
    }

    fun onCoverRemoved() {
        error.value = null
        viewModelScope.launch {
            playlistRepository.removeCover(playlistId)
                .onFailure { error.value = it.message ?: "Could not remove the cover" }
        }
    }

    fun onDeleteConfirmed(onDeleted: () -> Unit) {
        viewModelScope.launch {
            playlistRepository.deletePlaylist(playlistId)
                .onSuccess { onDeleted() }
                .onFailure {
                    _uiState.value =
                        PlaylistDetailUiState.Error(it.message ?: "Could not delete playlist")
                }
        }
    }

    fun onRemoveFromPlaylist(song: Song) {
        viewModelScope.launch {
            playlistRepository.removeSong(playlistId, song.id)
                .onFailure { error.value = it.message ?: "Could not remove the song" }
        }
    }

    fun onSortOrderSelected(order: PlaylistSortOrder) {
        sortOrder.value = order
    }
}