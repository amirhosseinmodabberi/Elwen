package com.shinewhite.elwen.ui.components

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shinewhite.elwen.database.repository.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.contains

data class AddToPlaylistItem(
    val id: Long,
    val name: String,
    val songCount: Int,
    val coverPath: String? = null,
    val containsSong: Boolean
)

data class AddToPlaylistUiState(
    val playlists: List<AddToPlaylistItem> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class AddToPlaylistViewmodel @Inject constructor(
    private val playlistRepository: PlaylistRepository
) : ViewModel() {

    private val songId = MutableStateFlow<Long?>(null)
    private val error = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<AddToPlaylistUiState> = combine(
        playlistRepository.observePlaylists(),
        songId.flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else playlistRepository.observePlaylistIdsForSong(id)
        },
        error
    ) { playlists, memberIds, errorMessage ->
        AddToPlaylistUiState(
            playlists = playlists.map {
                AddToPlaylistItem(it.id, it.name, it.songCount, containsSong = it.id in memberIds, coverPath = it.coverPath)
            },
            error = errorMessage
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AddToPlaylistUiState())

    fun setSong(id: Long) {
        songId.value = id
        error.value = null
    }

    fun onPlaylistClick(item: AddToPlaylistItem) {
        val id = songId.value ?: return
        viewModelScope.launch {
            val result = if (item.containsSong) {
                playlistRepository.removeSong(item.id, id)
            } else {
                playlistRepository.addSong(item.id, id)
            }
            result.onFailure { error.value = it.message ?: "Could not update playlist" }
        }
    }

    fun onCreatePlaylist(name: String) {
        val id = songId.value ?: return
        viewModelScope.launch {
            playlistRepository.createPlaylist(name, id)
                .onFailure { error.value = it.message ?: "Could not create playlist" }
        }
    }
}