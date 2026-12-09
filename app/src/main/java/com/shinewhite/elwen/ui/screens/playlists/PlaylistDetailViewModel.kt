package com.shinewhite.elwen.ui.screens.playlists

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shinewhite.elwen.database.entity.SongEntity
import com.shinewhite.elwen.database.repository.PlaylistRepository
import com.shinewhite.elwen.player.PlayerController
import com.shinewhite.elwen.ui.screens.home.Song
import com.shinewhite.elwen.ui.screens.home.toSong
import com.shinewhite.elwen.ui.screens.navigation.ElwenDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistDetailViewmodel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val playlistRepository: PlaylistRepository,
    private val playerController: PlayerController
) : ViewModel() {

    private val playlistId: Long =
        checkNotNull(savedStateHandle.get<Long>(ElwenDestination.PlaylistDetail.ARG_PLAYLIST_ID))

    private val _uiState = MutableStateFlow<PlaylistDetailUiState>(PlaylistDetailUiState.Loading)
    val uiState: StateFlow<PlaylistDetailUiState> = _uiState.asStateFlow()

    private var songEntities: List<SongEntity> = emptyList()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                playlistRepository.observePlaylist(playlistId),
                playlistRepository.observePlaylistSongs(playlistId),
                playerController.state
            ) { playlist, songs, player ->
                songEntities = songs
                if (playlist == null) {
                    PlaylistDetailUiState.Loading
                } else {
                    PlaylistDetailUiState.Success(
                        name = playlist.name,
                        songs = songs.map { it.toSong() },
                        currentSongId = player.currentSongId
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
        if (index >= 0) playerController.play(songEntities, index)
    }

    fun onPlayAllClick() = playerController.playInOrder(songEntities)

    fun onShuffleClick() = playerController.playShuffled(songEntities)

    fun onFavoriteClick(song: Song, songRepository: Nothing? = null) = Unit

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
}