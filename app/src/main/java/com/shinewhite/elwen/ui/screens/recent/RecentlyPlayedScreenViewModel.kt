package com.shinewhite.elwen.ui.screens.recent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shinewhite.elwen.database.entity.SongEntity
import com.shinewhite.elwen.database.repository.SongRepository
import com.shinewhite.elwen.player.PlayerController
import com.shinewhite.elwen.ui.screens.home.Song
import com.shinewhite.elwen.ui.screens.home.toSong
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecentlyPlayedScreenViewmodel @Inject constructor(
    private val songRepository: SongRepository,
    private val playerController: PlayerController
) : ViewModel() {

    private val _uiState = MutableStateFlow<RecentlyPlayedUiState>(RecentlyPlayedUiState.Loading)
    val uiState: StateFlow<RecentlyPlayedUiState> = _uiState.asStateFlow()

    private var recentEntities: List<SongEntity> = emptyList()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                songRepository.observeRecentSongs(),
                playerController.state
            ) { recent, player ->
                recentEntities = recent
                RecentlyPlayedUiState.Success(
                    songs = recent.map { it.toSong() },
                    currentSongId = player.currentSongId,
                    isPlaying = player.isPlaying
                )
            }
                .catch { _uiState.value = RecentlyPlayedUiState.Error(it.message ?: "Could not load songs") }
                .collect { _uiState.value = it }
        }
    }

    fun onSongClick(song: Song) {
        if (song.id == playerController.state.value.currentSongId) {
            playerController.togglePlayPause()
            return
        }
        val index = recentEntities.indexOfFirst { it.id == song.id }
        if (index >= 0) playerController.play(recentEntities, index)
    }

    fun onFavoriteClick(song: Song) {
        viewModelScope.launch {
            songRepository.setFavorite(song.id, !song.isFavorite)
                .onFailure { _uiState.value = RecentlyPlayedUiState.Error(it.message ?: "Could not update favorite") }
        }
    }

    fun onRemoveFromRecent(song: Song) {
        viewModelScope.launch {
            songRepository.removeFromRecent(song.id)
                .onFailure { _uiState.value = RecentlyPlayedUiState.Error(it.message ?: "Could not remove the song") }
        }
    }

    fun onSongOpen(song: Song) {
        if (song.id == playerController.state.value.currentSongId) return
        val index = recentEntities.indexOfFirst { it.id == song.id }
        if (index >= 0) playerController.play(recentEntities, index)
    }
}