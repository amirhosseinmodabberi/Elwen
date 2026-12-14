package com.shinewhite.elwen.ui.screens.selection

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shinewhite.elwen.database.entity.SongEntity
import com.shinewhite.elwen.database.model.SongSortOrder
import com.shinewhite.elwen.database.repository.PlaylistRepository
import com.shinewhite.elwen.database.repository.SongRepository
import com.shinewhite.elwen.ui.screens.home.toSong
import com.shinewhite.elwen.ui.screens.navigation.ElwenDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SelectionViewmodel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val songRepository: SongRepository,
    private val playlistRepository: PlaylistRepository
) : ViewModel() {

    private val initialSongId: Long? =
        savedStateHandle.get<Long>(ElwenDestination.Selection.ARG_SONG_ID)?.takeIf { it >= 0 }
    private val targetPlaylistId: Long? =
        savedStateHandle.get<Long>(ElwenDestination.Selection.ARG_PLAYLIST_ID)?.takeIf { it >= 0 }

    // The search text has its own flow, so typing never waits for the database
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val selectedIds = MutableStateFlow(setOfNotNull(initialSongId))

    private val _uiState = MutableStateFlow<SelectionUiState>(SelectionUiState.Loading)
    val uiState: StateFlow<SelectionUiState> = _uiState.asStateFlow()

    private var currentSelection: List<Long> = emptyList()
    private var visibleIds: List<Long> = emptyList()
    private var allSelectedAreFavorites = false

    init {
        loadData()
    }

    private fun loadData() {
        val librarySongs: Flow<List<SongEntity>> = if (targetPlaylistId == null) {
            songRepository.observeAllSongs(SongSortOrder.Title)
        } else {
            combine(
                songRepository.observeAllSongs(SongSortOrder.Title),
                playlistRepository.observePlaylistSongs(targetPlaylistId)
            ) { all, inPlaylist ->
                val existing = inPlaylist.mapTo(HashSet()) { it.id }
                all.filterNot { it.id in existing }
            }
        }
        val targetName: Flow<String?> = if (targetPlaylistId == null) {
            flowOf(null)
        } else {
            playlistRepository.observePlaylist(targetPlaylistId).map { it?.name }
        }

        viewModelScope.launch {
            combine(
                librarySongs,
                _query,
                selectedIds,
                playlistRepository.observePlaylists(),
                targetName
            ) { songs, text, selected, playlists, name ->
                val ids = songs.mapTo(HashSet()) { it.id }
                val validSelected = selected.filter { it in ids }.toSet()
                val needle = text.trim()
                val visible = if (needle.isEmpty()) {
                    songs
                } else {
                    songs.filter {
                        it.title.contains(needle, ignoreCase = true) ||
                                it.artist.contains(needle, ignoreCase = true)
                    }
                }
                currentSelection = validSelected.toList()
                visibleIds = visible.map { it.id }
                allSelectedAreFavorites = validSelected.isNotEmpty() &&
                        songs.filter { it.id in validSelected }.all { it.isFavorite }
                SelectionUiState.Success(
                    mode = if (targetPlaylistId == null) SelectionMode.Library else SelectionMode.AddToPlaylist,
                    songs = visible.map { it.toSong() },
                    selectedIds = validSelected,
                    allSelectedAreFavorites = allSelectedAreFavorites,
                    playlists = playlists,
                    targetPlaylistName = name
                )
            }
                .catch { _uiState.value = SelectionUiState.Error(it.message ?: "Could not load songs") }
                .collect { _uiState.value = it }
        }
    }

    fun onQueryChange(text: String) {
        _query.value = text
    }

    fun onToggle(songId: Long) {
        selectedIds.update { if (songId in it) it - songId else it + songId }
    }

    fun onSelectAllVisibleClick() {
        selectedIds.update { current ->
            if (visibleIds.all { it in current }) current - visibleIds.toSet() else current + visibleIds
        }
    }

    fun selectedSnapshot(): List<Long> = currentSelection

    fun onFavoriteClick() {
        val ids = currentSelection
        if (ids.isEmpty()) return
        val makeFavorite = !allSelectedAreFavorites
        viewModelScope.launch {
            songRepository.setFavorites(ids, makeFavorite)
                .onFailure { _uiState.value = SelectionUiState.Error(it.message ?: "Could not update favorites") }
        }
    }

    fun onAddToPlaylist(playlistId: Long, onDone: (Long) -> Unit) {
        val ids = currentSelection
        if (ids.isEmpty()) return
        viewModelScope.launch {
            playlistRepository.addSongs(playlistId, ids)
                .onSuccess { onDone(playlistId) }
                .onFailure { _uiState.value = SelectionUiState.Error(it.message ?: "Could not add the songs") }
        }
    }

    fun onAddToTargetPlaylist(onDone: (Long) -> Unit) {
        targetPlaylistId?.let { onAddToPlaylist(it, onDone) }
    }

    fun onCreatePlaylist(name: String, onDone: (Long) -> Unit) {
        val ids = currentSelection
        if (ids.isEmpty()) return
        viewModelScope.launch {
            playlistRepository.createPlaylistWithSongs(name, ids)
                .onSuccess(onDone)
                .onFailure { _uiState.value = SelectionUiState.Error(it.message ?: "Could not create the playlist") }
        }
    }
}