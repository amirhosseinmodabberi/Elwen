package com.shinewhite.elwen.ui.screens.player

import androidx.lifecycle.ViewModel
import com.shinewhite.elwen.player.AudioEffectsController
import com.shinewhite.elwen.player.AudioEffectsState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class EqualizerViewmodel @Inject constructor(
    private val audioEffects: AudioEffectsController
) : ViewModel() {

    val uiState: StateFlow<AudioEffectsState> = audioEffects.state

    fun onBandChange(index: Int, levelMb: Int) = audioEffects.setBandLevel(index, levelMb)

    fun onSpeedChange(speed: Float) = audioEffects.setSpeed(speed)

    fun onPitchChange(pitch: Float) = audioEffects.setPitch(pitch)

    fun onResetClick() = audioEffects.reset()
}