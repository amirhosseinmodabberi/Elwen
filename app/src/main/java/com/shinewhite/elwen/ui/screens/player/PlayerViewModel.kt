package com.shinewhite.elwen.ui.screens.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shinewhite.elwen.database.repository.SongRepository
import com.shinewhite.elwen.player.PlayerController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewmodel @Inject constructor(
    private val playerController: PlayerController,
    private val songRepository: SongRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    init {
        observePlayer()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observePlayer() {
        // Keyed on the song id only, so position updates do not re-query the database
        val isFavorite = playerController.state
            .map { it.currentSongId }
            .distinctUntilChanged()
            .flatMapLatest { songId ->
                if (songId == null) {
                    flowOf(false)
                } else {
                    songRepository.observeSong(songId).map { it?.isFavorite == true }
                }
            }

        viewModelScope.launch {
            combine(playerController.state, isFavorite) { player, favorite ->
                PlayerUiState(
                    songId = player.currentSongId,
                    title = player.title,
                    artist = player.artist,
                    isFavorite = favorite,
                    isPlaying = player.isPlaying,
                    positionMs = player.positionMs,
                    durationMs = player.durationMs,
                    shuffleEnabled = player.shuffleEnabled,
                    repeatMode = player.repeatMode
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
}