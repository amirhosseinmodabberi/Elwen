package com.shinewhite.elwen

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shinewhite.elwen.preferences.ThemeRepository
import com.shinewhite.elwen.ui.ElwenApp
import com.shinewhite.elwen.ui.theme.ElwenTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var themeRepository: ThemeRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applySystemBars(themeRepository.palette.value.isDark)
        setContent {
            val palette by themeRepository.palette.collectAsStateWithLifecycle()
            DisposableEffect(palette.isDark) {
                applySystemBars(palette.isDark)
                onDispose {}
            }
            ElwenTheme(palette) { ElwenApp() }
        }
    }

    private fun applySystemBars(isDark: Boolean) {
        val style = if (isDark) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
}