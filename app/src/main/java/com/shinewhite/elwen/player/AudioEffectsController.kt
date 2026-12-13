package com.shinewhite.elwen.player

import android.media.audiofx.Equalizer
import androidx.media3.common.C
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.shinewhite.elwen.preferences.AudioPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

data class EqBand(
    val index: Int,
    val label: String,
    val levelMb: Int
)

data class AudioEffectsState(
    val isEqAvailable: Boolean = false,
    val bands: List<EqBand> = emptyList(),
    val minLevelMb: Int = -1500,
    val maxLevelMb: Int = 1500,
    val speed: Float = 1f,
    val pitch: Float = 1f
) {
    val isDefault: Boolean
        get() = bands.all { it.levelMb == 0 } && speed == 1f && pitch == 1f
}

// Lives in the playback service process: the service attaches its player here
@Singleton
class AudioEffectsController @Inject constructor(
    private val preferences: AudioPreferences
) {

    private var player: ExoPlayer? = null
    private var equalizer: Equalizer? = null

    private val _state = MutableStateFlow(
        AudioEffectsState(speed = preferences.speed, pitch = preferences.pitch)
    )
    val state: StateFlow<AudioEffectsState> = _state.asStateFlow()

    private val sessionListener = object : Player.Listener {
        override fun onAudioSessionIdChanged(audioSessionId: Int) {
            if (audioSessionId != C.AUDIO_SESSION_ID_UNSET) setupEqualizer(audioSessionId)
        }
    }

    fun attach(newPlayer: ExoPlayer) {
        player = newPlayer
        newPlayer.addListener(sessionListener)
        applyPlaybackParameters(newPlayer)
        setupEqualizer(newPlayer.audioSessionId)
    }

    fun detach(oldPlayer: ExoPlayer) {
        if (player !== oldPlayer) return
        oldPlayer.removeListener(sessionListener)
        releaseEqualizer()
        player = null
        _state.update { it.copy(isEqAvailable = false, bands = emptyList()) }
    }

    fun setBandLevel(index: Int, levelMb: Int) {
        val eq = equalizer ?: return
        runCatching { eq.setBandLevel(index.toShort(), levelMb.toShort()) }
        val bands = _state.value.bands.map { if (it.index == index) it.copy(levelMb = levelMb) else it }
        // The effect stays off while every band is flat
        runCatching { eq.setEnabled(bands.any { it.levelMb != 0 }) }
        preferences.bandLevels = bands.map { it.levelMb }
        _state.update { it.copy(bands = bands) }
    }

    fun setSpeed(speed: Float) {
        val value = speed.coerceIn(MIN_SPEED, MAX_SPEED)
        preferences.speed = value
        _state.update { it.copy(speed = value) }
        player?.let { applyPlaybackParameters(it) }
    }

    fun setPitch(pitch: Float) {
        val value = pitch.coerceIn(MIN_PITCH, MAX_PITCH)
        preferences.pitch = value
        _state.update { it.copy(pitch = value) }
        player?.let { applyPlaybackParameters(it) }
    }

    fun reset() {
        _state.value.bands.forEach { setBandLevel(it.index, 0) }
        setSpeed(1f)
        setPitch(1f)
    }

    private fun applyPlaybackParameters(target: ExoPlayer) {
        val current = _state.value
        // Speed and pitch are independent, so the song can be faster without sounding higher
        target.playbackParameters = PlaybackParameters(current.speed, current.pitch)
    }

    private fun setupEqualizer(audioSessionId: Int) {
        releaseEqualizer()
        val eq = runCatching { Equalizer(0, audioSessionId) }.getOrNull()
        if (eq == null) {
            _state.update { it.copy(isEqAvailable = false, bands = emptyList()) }
            return
        }
        equalizer = eq
        val range = eq.bandLevelRange
        val minLevel = range[0].toInt()
        val maxLevel = range[1].toInt()
        val saved = preferences.bandLevels
        val bands = (0 until eq.numberOfBands.toInt()).map { index ->
            val level = (saved.getOrNull(index) ?: 0).coerceIn(minLevel, maxLevel)
            eq.setBandLevel(index.toShort(), level.toShort())
            EqBand(index, formatFrequency(eq.getCenterFreq(index.toShort()) / 1000), level)
        }
        eq.setEnabled(bands.any { it.levelMb != 0 })
        _state.update {
            it.copy(isEqAvailable = true, bands = bands, minLevelMb = minLevel, maxLevelMb = maxLevel)
        }
    }

    private fun releaseEqualizer() {
        runCatching { equalizer?.release() }
        equalizer = null
    }

    private fun formatFrequency(hz: Int): String {
        if (hz < 1000) return "$hz Hz"
        val khz = hz / 1000f
        return if (khz % 1f == 0f) "${khz.toInt()} kHz" else String.format(Locale.US, "%.1f kHz", khz)
    }

    private companion object {
        const val MIN_SPEED = 0.5f
        const val MAX_SPEED = 2f
        const val MIN_PITCH = 0.5f
        const val MAX_PITCH = 1.5f
    }
}