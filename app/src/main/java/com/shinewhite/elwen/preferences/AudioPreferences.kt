package com.shinewhite.elwen.preferences

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioPreferences @Inject constructor(
    @ApplicationContext context: Context
) {

    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    var speed: Float
        get() = preferences.getFloat(KEY_SPEED, 1f)
        set(value) = preferences.edit().putFloat(KEY_SPEED, value).apply()

    var pitch: Float
        get() = preferences.getFloat(KEY_PITCH, 1f)
        set(value) = preferences.edit().putFloat(KEY_PITCH, value).apply()

    var bandLevels: List<Int>
        get() = preferences.getString(KEY_BANDS, null)
            ?.split(",")
            ?.mapNotNull { it.toIntOrNull() }
            .orEmpty()
        set(value) = preferences.edit().putString(KEY_BANDS, value.joinToString(",")).apply()

    private companion object {
        const val FILE_NAME = "elwen_audio"
        const val KEY_SPEED = "playback_speed"
        const val KEY_PITCH = "playback_pitch"
        const val KEY_BANDS = "equalizer_bands"
    }
}