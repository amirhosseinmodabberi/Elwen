package com.shinewhite.elwen.ui.screens.player

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shinewhite.elwen.database.repository.PlaylistRepository
import com.shinewhite.elwen.database.repository.SongRepository
import com.shinewhite.elwen.player.PlayerController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import okio.`-DeprecatedOkio`.source
import javax.inject.Inject

@HiltViewModel
class PlayerViewmodel @Inject constructor(
    private val playerController: PlayerController,
    private val songRepository: SongRepository,
    private val playlistRepository: PlaylistRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private val error = MutableStateFlow<String?>(null)

    init {
        observePlayer()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observePlayer() {
        // Keyed on the song id only, so position updates do not re-query the database
        val currentSong = playerController.state
            .map { it.currentSongId }
            .distinctUntilChanged()
            .flatMapLatest { songId ->
                if (songId == null) flowOf(null) else songRepository.observeSong(songId)
            }

        val playlist = playerController.state
            .map { it.playlistId }
            .distinctUntilChanged()
            .flatMapLatest { id ->
                if (id == null) flowOf(null) else playlistRepository.observePlaylist(id)
            }

        viewModelScope.launch {
            combine(
                playerController.state,
                currentSong,
                error,
                playlist,
                playerController.sleepRemainingMs
            ) { player, song, errorMessage, source, sleepMs ->
                PlayerUiState(
                    songId = player.currentSongId,
                    title = player.title,
                    artist = player.artist,
                    isFavorite = song?.isFavorite == true,
                    isPlaying = player.isPlaying,
                    positionMs = player.positionMs,
                    durationMs = player.durationMs,
                    shuffleEnabled = player.shuffleEnabled,
                    repeatMode = player.repeatMode,
                    coverPath = song?.coverPath ?: song?.artworkPath,
                    hasCustomCover = song?.coverPath != null,
                    errorMessage = errorMessage,
                    playlistId = source?.id,
                    playlistCoverPath = source?.coverPath,
                    sleepRemainingMs = sleepMs,
                    coverVideoPath = song?.coverVideoPath,
                    lyrics = song?.lyrics,
                )
            }.collect { _uiState.value = it }
        }
    }

    fun onPlayPauseClick() = playerController.togglePlayPause()

    fun onNextClick() = playerController.skipToNext()

    fun onPreviousClick() = playerController.skipToPrevious()

    fun onShuffleClick() = playerController.toggleShuffle()

    fun onRepeatClick() = playerController.cycleRepeatMode()

    fun onSeek(fraction: Float) {
        playerController.seekTo((fraction * _uiState.value.durationMs).toLong())
    }

    fun onFavoriteClick() {
        val state = _uiState.value
        val songId = state.songId ?: return
        viewModelScope.launch {
            songRepository.setFavorite(songId, !state.isFavorite)
        }
    }

    fun onCoverPicked(uri: Uri) {
        val songId = _uiState.value.songId ?: return
        error.value = null
        viewModelScope.launch {
            songRepository.setCover(songId, uri)
                .onFailure { error.value = it.message ?: "Could not set the cover" }
        }
    }

    fun onCoverRemoved() {
        val songId = _uiState.value.songId ?: return
        error.value = null
        viewModelScope.launch {
            songRepository.removeCover(songId)
                .onFailure { error.value = it.message ?: "Could not remove the cover" }
        }
    }

    fun onStartSleepTimer(durationMs: Long) = playerController.startSleepTimer(durationMs)

    fun onCancelSleepTimer() = playerController.cancelSleepTimer()

    fun onVideoCoverPicked(uri: Uri) {
        val songId = _uiState.value.songId ?: return
        error.value = null
        viewModelScope.launch {
            songRepository.setVideoCover(songId, uri)
                .onFailure { error.value = it.message ?: "Could not set the video" }
        }
    }

    fun onLyricsSaved(text: String?) {
        val songId = _uiState.value.songId ?: return
        error.value = null
        viewModelScope.launch {
            songRepository.setLyrics(songId, text?.trim()?.takeIf { it.isNotEmpty() })
                .onFailure { error.value = it.message ?: "Could not save the lyrics" }
        }
    }
}