package com.shinewhite.elwen.ui.screens.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shinewhite.elwen.database.entity.PlaylistEntity
import com.shinewhite.elwen.database.entity.SongEntity
import com.shinewhite.elwen.database.repository.PlaylistRepository
import com.shinewhite.elwen.database.repository.SongRepository
import com.shinewhite.elwen.media.WaveformExtractor
import com.shinewhite.elwen.player.PlayerController
import com.shinewhite.elwen.ui.components.CoverTheme
import com.shinewhite.elwen.ui.components.CoverThemeExtractor
import com.shinewhite.elwen.ui.components.coverGradientFor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class NowPlayingExtras(
    val theme: CoverTheme = CoverTheme.Default,
    val waveform: List<Float>? = null,
    val playlistId: Long? = null,
    val playlistName: String? = null,
    val playlistCoverPath: String? = null
)

private data class ThemeKey(val songId: Long, val path: String?)

private data class WaveformKey(val songId: Long, val contentUri: String, val durationMs: Long)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NowPlayingViewmodel @Inject constructor(
    playerController: PlayerController,
    songRepository: SongRepository,
    playlistRepository: PlaylistRepository,
    themeExtractor: CoverThemeExtractor,
    waveformExtractor: WaveformExtractor
) : ViewModel() {

    private val currentSong: Flow<SongEntity?> = playerController.state
        .map { it.currentSongId }
        .distinctUntilChanged()
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else songRepository.observeSong(id)
        }

    private val theme: Flow<CoverTheme> = currentSong
        .map { ThemeKey(it?.id ?: 0L, it?.coverPath ?: it?.artworkPath) }
        .distinctUntilChanged()
        .map { themeExtractor.themeFor(it.path, coverGradientFor(it.songId)) }

    // Emits null first, so the previous song's waveform never stays on screen
    private val waveform: Flow<List<Float>?> = currentSong
        .map { song -> song?.let { WaveformKey(it.id, it.contentUri, it.durationMs) } }
        .distinctUntilChanged()
        .flatMapLatest { key ->
            if (key == null) {
                flowOf(null)
            } else {
                flow {
                    emit(null)
                    emit(waveformExtractor.load(key.songId, key.contentUri, key.durationMs))
                }
            }
        }

    private val playlist: Flow<PlaylistEntity?> = playerController.state
        .map { it.playlistId }
        .distinctUntilChanged()
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else playlistRepository.observePlaylist(id)
        }

    val uiState: StateFlow<NowPlayingExtras> =
        combine(theme, waveform, playlist) { songTheme, bars, source ->
            NowPlayingExtras(
                theme = songTheme,
                waveform = bars,
                playlistId = source?.id,
                playlistName = source?.name,
                playlistCoverPath = source?.coverPath
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NowPlayingExtras())
}