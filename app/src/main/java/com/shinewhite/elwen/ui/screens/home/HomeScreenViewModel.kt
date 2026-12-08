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

@HiltViewModel
class HomeScreenViewmodel @Inject constructor(
    private val songRepository: SongRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        seedSampleData()
        loadData()
    }

    private fun seedSampleData() {
        viewModelScope.launch {
            songRepository.seedSampleSongsIfEmpty()
                .onFailure { _uiState.value = HomeUiState.Error(it.message ?: "Could not load songs") }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                songRepository.observeRecentSongs(),
                songRepository.observeAllSongs()
            ) { recent, all ->
                HomeUiState.Success(
                    recentSongs = recent.map { it.toSong() },
                    allSongs = all.map { it.toSong() }
                )
            }
                .catch { _uiState.value = HomeUiState.Error(it.message ?: "Could not load songs") }
                .collect { _uiState.value = it }
        }
    }

    fun onFavoriteClick(song: Song) {
        viewModelScope.launch {
            songRepository.setFavorite(song.id, !song.isFavorite)
                .onFailure { _uiState.value = HomeUiState.Error(it.message ?: "Could not update favorite") }
        }
    }
}