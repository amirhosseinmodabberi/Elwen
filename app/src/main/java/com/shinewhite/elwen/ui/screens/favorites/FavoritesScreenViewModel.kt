package com.shinewhite.elwen.ui.screens.favorites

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
class FavoritesScreenViewmodel @Inject constructor(
    private val songRepository: SongRepository,
    private val playerController: PlayerController
) : ViewModel() {

    private val _uiState = MutableStateFlow<FavoritesUiState>(FavoritesUiState.Loading)
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    private var favoriteEntities: List<SongEntity> = emptyList()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                songRepository.observeFavoriteSongs(),
                playerController.state
            ) { favorites, player ->
                favoriteEntities = favorites
                FavoritesUiState.Success(
                    songs = favorites.map { it.toSong() },
                    currentSongId = player.currentSongId
                )
            }
                .catch {
                    _uiState.value =
                        FavoritesUiState.Error(it.message ?: "Could not load favorites")
                }
                .collect { _uiState.value = it }
        }
    }

    fun onSongClick(song: Song) {
        if (song.id == playerController.state.value.currentSongId) {
            playerController.togglePlayPause()
            return
        }
        val index = favoriteEntities.indexOfFirst { it.id == song.id }
        if (index >= 0) playerController.play(favoriteEntities, index)
    }

    fun onPlayAllClick() = playerController.playInOrder(favoriteEntities)

    fun onShuffleClick() = playerController.playShuffled(favoriteEntities)

    fun onFavoriteClick(song: Song) {
        viewModelScope.launch {
            songRepository.setFavorite(song.id, !song.isFavorite)
                .onFailure {
                    _uiState.value =
                        FavoritesUiState.Error(it.message ?: "Could not update favorite")
                }
        }
    }
}