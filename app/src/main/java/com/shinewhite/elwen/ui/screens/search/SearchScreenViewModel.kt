package com.shinewhite.elwen.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shinewhite.elwen.database.entity.SongEntity
import com.shinewhite.elwen.database.repository.SongRepository
import com.shinewhite.elwen.player.PlayerController
import com.shinewhite.elwen.ui.screens.home.Song
import com.shinewhite.elwen.ui.screens.home.toSong
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchScreenViewmodel @Inject constructor(
    private val songRepository: SongRepository,
    private val playerController: PlayerController
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Loading)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var resultEntities: List<SongEntity> = emptyList()

    init {
        loadData()
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private fun loadData() {
        viewModelScope.launch {
            // Waits for a short pause in typing before querying the database
            val results = _query
                .debounce(SEARCH_DEBOUNCE_MS)
                .map { it.trim() }
                .distinctUntilChanged()
                .flatMapLatest { text ->
                    if (text.isEmpty()) {
                        flowOf(text to emptyList())
                    } else {
                        songRepository.searchSongs(text).map { text to it }
                    }
                }

            combine(results, playerController.state) { (text, songs), player ->
                resultEntities = songs
                SearchUiState.Success(
                    query = text,
                    songs = songs.map { it.toSong() },
                    currentSongId = player.currentSongId
                )
            }
                .catch { _uiState.value = SearchUiState.Error(it.message ?: "Could not search songs") }
                .collect { _uiState.value = it }
        }
    }

    fun onQueryChange(text: String) {
        _query.value = text
    }

    fun onSongClick(song: Song) {
        if (song.id == playerController.state.value.currentSongId) {
            playerController.togglePlayPause()
            return
        }
        val index = resultEntities.indexOfFirst { it.id == song.id }
        if (index >= 0) playerController.play(resultEntities, index)
    }

    fun onFavoriteClick(song: Song) {
        viewModelScope.launch {
            songRepository.setFavorite(song.id, !song.isFavorite)
                .onFailure { _uiState.value = SearchUiState.Error(it.message ?: "Could not update favorite") }
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 200L
    }
}