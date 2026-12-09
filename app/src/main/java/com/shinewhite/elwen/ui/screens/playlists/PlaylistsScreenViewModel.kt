package com.shinewhite.elwen.ui.screens.playlists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shinewhite.elwen.database.repository.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistsScreenViewmodel @Inject constructor(
    private val playlistRepository: PlaylistRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PlaylistsUiState>(PlaylistsUiState.Loading)
    val uiState: StateFlow<PlaylistsUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            playlistRepository.observePlaylists()
                .catch {
                    _uiState.value =
                        PlaylistsUiState.Error(it.message ?: "Could not load playlists")
                }
                .collect { _uiState.value = PlaylistsUiState.Success(it) }
        }
    }

    fun onCreatePlaylist(name: String) {
        viewModelScope.launch {
            playlistRepository.createPlaylist(name)
                .onFailure {
                    _uiState.value =
                        PlaylistsUiState.Error(it.message ?: "Could not create playlist")
                }
        }
    }
}