package com.shinewhite.elwen.player

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.shinewhite.elwen.database.entity.SongEntity
import com.shinewhite.elwen.database.repository.SongRepository
import com.shinewhite.elwen.media.DefaultCoverStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayerController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val songRepository: SongRepository,
    private val defaultCoverStore: DefaultCoverStore
) {
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mainScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var progressJob: Job? = null

    private var sleepJob: Job? = null
    private val _sleepRemainingMs = MutableStateFlow<Long?>(null)
    val sleepRemainingMs: StateFlow<Long?> = _sleepRemainingMs.asStateFlow()
    private var sourcePlaylistId: Long? = null
    private var artworkJob: Job? = null
    private var listenedMs = 0L
    private var playCounted = false
    private var controller: MediaController? = null

    private val _state = MutableStateFlow(PlayerState())
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            publish(player)
            trackProgress(player)
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            // Every start of a song, including a repeat, begins a fresh listening count
            listenedMs = 0L
            playCounted = false
            observeArtwork(mediaItem?.mediaId?.toLongOrNull())
        }
    }

    init {
        connect()
    }

    fun play(songs: List<SongEntity>, startIndex: Int, playlistId: Long? = null) {
        val player = controller ?: return
        sourcePlaylistId = playlistId
        player.setMediaItems(songs.map { it.toMediaItem() }, startIndex, 0L)
        player.prepare()
        player.play()
    }

    fun togglePlayPause() {
        val player = controller ?: return
        if (player.isPlaying) player.pause() else player.play()
    }

    fun removeFromQueue(songId: Long) {
        val player = controller ?: return
        for (index in player.mediaItemCount - 1 downTo 0) {
            if (player.getMediaItemAt(index).mediaId == songId.toString()) {
                player.removeMediaItem(index)
            }
        }
    }

    // Inserts the song right after the current one, so playback continues from it afterwards
    fun playNext(song: SongEntity) {
        val player = controller ?: return
        if (player.mediaItemCount == 0) {
            play(listOf(song), 0)
            return
        }
        player.addMediaItem(player.currentMediaItemIndex + 1, song.toMediaItem())
    }

    fun skipToNext() {
        controller?.seekToNext()
    }

    fun skipToPrevious() {
        controller?.seekToPrevious()
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs)
    }

    fun toggleShuffle() {
        val player = controller ?: return
        player.shuffleModeEnabled = !player.shuffleModeEnabled
    }

    fun cycleRepeatMode() {
        val player = controller ?: return
        player.repeatMode = when (player.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    private fun connect() {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            runCatching { future.get() }.onSuccess { connected ->
                controller = connected
                connected.addListener(listener)
                publish(connected)
                trackProgress(connected)
                observeArtwork(connected.currentMediaItem?.mediaId?.toLongOrNull())
            }
        }, ContextCompat.getMainExecutor(context))
    }

    // The player has no position callback, so the position is polled while playing
    private fun trackProgress(player: Player) {
        progressJob?.cancel()
        if (!player.isPlaying) return
        progressJob = mainScope.launch {
            var lastTickAt = SystemClock.elapsedRealtime()
            while (true) {
                publish(player)
                delay(PROGRESS_INTERVAL_MS)
                val now = SystemClock.elapsedRealtime()
                registerListening(player, now - lastTickAt)
                lastTickAt = now
            }
        }
    }

    // Counts only time the song was really playing, so seeking or pausing never adds to it
    private fun registerListening(player: Player, elapsedMs: Long) {
        if (playCounted || !player.isPlaying) return
        listenedMs += elapsedMs
        if (listenedMs < PLAY_THRESHOLD_MS) return
        val songId = player.currentMediaItem?.mediaId?.toLongOrNull() ?: return
        playCounted = true
        ioScope.launch { songRepository.markPlayed(songId) }
    }

    private fun publish(player: Player) {
        val item = player.currentMediaItem
        _state.value = PlayerState(
            currentSongId = item?.mediaId?.toLongOrNull(),
            title = item?.mediaMetadata?.title?.toString().orEmpty(),
            artist = item?.mediaMetadata?.artist?.toString().orEmpty(),
            isPlaying = player.isPlaying,
            positionMs = player.currentPosition,
            durationMs = player.duration.takeIf { it != C.TIME_UNSET } ?: 0L,
            shuffleEnabled = player.shuffleModeEnabled,
            repeatMode = player.repeatMode.toRepeatMode(),
            playlistId = sourcePlaylistId
        )
    }

    private fun Int.toRepeatMode(): RepeatMode = when (this) {
        Player.REPEAT_MODE_ALL -> RepeatMode.All
        Player.REPEAT_MODE_ONE -> RepeatMode.One
        else -> RepeatMode.Off
    }

    private fun SongEntity.toMediaItem(): MediaItem {
        val uri = Uri.parse(contentUri)
        val artworkUri = (coverPath ?: artworkPath)?.let { Uri.fromFile(File(it)) }
        return MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(uri)
            .setRequestMetadata(MediaItem.RequestMetadata.Builder().setMediaUri(uri).build())
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .setArtworkUri(artworkUri)
                    .build()
            )
            .build()
    }

    fun playInOrder(songs: List<SongEntity>, playlistId: Long? = null) {
        val player = controller ?: return
        if (songs.isEmpty()) return
        player.shuffleModeEnabled = false
        play(songs, 0, playlistId)
    }

    fun playShuffled(songs: List<SongEntity>, playlistId: Long? = null) {
        val player = controller ?: return
        if (songs.isEmpty()) return
        player.shuffleModeEnabled = true
        play(songs, songs.indices.random(), playlistId)
    }

    private companion object {
        const val PROGRESS_INTERVAL_MS = 500L
        const val PLAY_THRESHOLD_MS = 30_000L
        const val SLEEP_FADE_MS = 10_000L
        const val SLEEP_TICK_MS = 500L
    }

    // Keeps the notification artwork in sync when the cover of the playing song changes
    private fun observeArtwork(songId: Long?) {
        artworkJob?.cancel()
        if (songId == null) return
        artworkJob = mainScope.launch {
            songRepository.observeSong(songId)
                .map { song -> song?.let { it.coverPath ?: it.artworkPath } }
                .distinctUntilChanged()
                .collect { updateArtwork(songId, it) }
        }
    }

    private fun updateArtwork(songId: Long, artworkPath: String?) {
        val player = controller ?: return
        val artworkUri = artworkUriFor(songId, artworkPath)
        for (index in 0 until player.mediaItemCount) {
            val item = player.getMediaItemAt(index)
            if (item.mediaId != songId.toString() || item.mediaMetadata.artworkUri == artworkUri) continue
            val metadata = item.mediaMetadata.buildUpon().setArtworkUri(artworkUri).build()
            player.replaceMediaItem(index, item.buildUpon().setMediaMetadata(metadata).build())
        }
    }

    private fun artworkUriFor(songId: Long, path: String?): Uri =
        if (path != null) Uri.fromFile(File(path)) else defaultCoverStore.uriFor(songId)

    // The volume fades out during the last seconds, then the music pauses
    fun startSleepTimer(durationMs: Long) {
        sleepJob?.cancel()
        sleepJob = mainScope.launch {
            val endsAt = SystemClock.elapsedRealtime() + durationMs
            while (true) {
                val remaining = endsAt - SystemClock.elapsedRealtime()
                if (remaining <= 0) break
                _sleepRemainingMs.value = remaining
                controller?.volume =
                    if (remaining < SLEEP_FADE_MS) remaining.toFloat() / SLEEP_FADE_MS else 1f
                delay(SLEEP_TICK_MS)
            }
            controller?.pause()
            controller?.volume = 1f
            _sleepRemainingMs.value = null
        }
    }

    fun cancelSleepTimer() {
        sleepJob?.cancel()
        sleepJob = null
        controller?.volume = 1f
        _sleepRemainingMs.value = null
    }
}