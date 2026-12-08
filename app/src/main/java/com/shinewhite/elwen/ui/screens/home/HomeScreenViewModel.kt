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

    private val isScanning = MutableStateFlow(false)
    private val scanError = MutableStateFlow<String?>(null)

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                songRepository.observeRecentSongs(),
                songRepository.observeAllSongs(),
                isScanning,
                scanError
            ) { recent, all, scanning, error ->
                HomeUiState.Success(
                    recentSongs = recent.map { it.toSong() },
                    allSongs = all.map { it.toSong() },
                    isScanning = scanning,
                    scanError = error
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
                .onFailure { _uiState.value = HomeUiState.Error(it.message ?: "Could not update favorite") }
        }
    }
}