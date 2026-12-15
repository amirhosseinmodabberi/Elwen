package com.shinewhite.elwen.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shinewhite.elwen.database.repository.SongRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.shinewhite.elwen.database.entity.SongEntity
import com.shinewhite.elwen.database.model.SongSortOrder
import com.shinewhite.elwen.player.PlayerController
import com.shinewhite.elwen.preferences.SortPreferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

private const val HOME_RECENT_LIMIT = 10

@HiltViewModel
class HomeScreenViewmodel @Inject constructor(
    private val songRepository: SongRepository,
    private val playerController: PlayerController,
    private val sortPreferences: SortPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val isScanning = MutableStateFlow(false)
    private val scanError = MutableStateFlow<String?>(null)
    private var libraryEntities: List<SongEntity> = emptyList()

    init {
        loadData()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun loadData() {
        viewModelScope.launch {
            val sortedSongs = sortPreferences.sortOrder.flatMapLatest { order ->
                songRepository.observeAllSongs(order).map { order to it }
            }
            combine(
                songRepository.observeRecentSongs(HOME_RECENT_LIMIT),
                sortedSongs,
                isScanning,
                scanError,
                playerController.state
            ) { recent, (order, all), scanning, error, player ->
                libraryEntities = all
                HomeUiState.Success(
                    recentSongs = recent.map { it.toSong() },
                    allSongs = all.map { it.toSong() },
                    isScanning = scanning,
                    scanError = error,
                    currentSongId = player.currentSongId,
                    isPlaying = player.isPlaying,
                    sortOrder = order
                )
            }
                .catch { _uiState.value = HomeUiState.Error(it.message ?: "Could not load songs") }
                .collect { _uiState.value = it }
        }
    }

    fun scanSongs() {
        if (isScanning.value) return
        viewModelScope.launch {
            isScanning.value = true
            scanError.value = null
            songRepository.scanSongs()
                .onFailure { scanError.value = it.message ?: "Could not scan songs" }
            isScanning.value = false
        }
    }

    fun onFavoriteClick(song: Song) {
        viewModelScope.launch {
            songRepository.setFavorite(song.id, !song.isFavorite)
                .onFailure {
                    _uiState.value = HomeUiState.Error(it.message ?: "Could not update favorite")
                }
        }
    }

    fun onSongClick(song: Song) {
        if (song.id == playerController.state.value.currentSongId) {
            playerController.togglePlayPause()
            return
        }
        val index = libraryEntities.indexOfFirst { it.id == song.id }
        if (index >= 0) playerController.play(libraryEntities, index)
    }

    fun onSortOrderSelected(order: SongSortOrder) = sortPreferences.setSortOrder(order)

    fun onRemoveFromRecent(song: Song) {
        viewModelScope.launch { songRepository.removeFromRecent(song.id) }
    }

    // Opens a song without toggling it, used when a card is tapped
    fun onSongOpen(song: Song) {
        if (song.id == playerController.state.value.currentSongId) return
        val index = libraryEntities.indexOfFirst { it.id == song.id }
        if (index >= 0) playerController.play(libraryEntities, index)
    }
}