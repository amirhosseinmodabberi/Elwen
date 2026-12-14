package com.shinewhite.elwen.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CoverThemeExtractor @Inject constructor() {

    private val cache = LruCache<String, CoverTheme>(CACHE_SIZE)

    // Without an image the theme comes from the default gradient of the cover
    suspend fun themeFor(
        coverPath: String?,
        fallbackGradient: List<Color>,
        dark: Boolean = true
    ): CoverTheme = withContext(Dispatchers.Default) {
        val fallback =
            CoverTheme.fromColors(fallbackGradient.last(), fallbackGradient.first(), dark)
        if (coverPath == null) return@withContext fallback
        val cacheKey = "$coverPath|$dark"
        cache.get(cacheKey)?.let { return@withContext it }
        val bitmap = decodeSmall(coverPath) ?: return@withContext fallback
        val theme = runCatching { themeFromBitmap(bitmap, dark) }.getOrNull() ?: fallback
        cache.put(cacheKey, theme)
        theme
    }

    private fun themeFromBitmap(bitmap: Bitmap, dark: Boolean): CoverTheme? {
        val palette = Palette.from(bitmap).maximumColorCount(PALETTE_COLORS).generate()
        val first = palette.vibrantSwatch ?: palette.dominantSwatch ?: return null
        val swatches = listOfNotNull(
            palette.vibrantSwatch,
            palette.darkVibrantSwatch,
            palette.lightVibrantSwatch,
            palette.mutedSwatch,
            palette.darkMutedSwatch,
            palette.lightMutedSwatch,
            palette.dominantSwatch
        )
        // The second color is the one most different from the first, for a two-tone glow
        val second = swatches.maxByOrNull { colorDistance(it.rgb, first.rgb) } ?: first
        return CoverTheme.fromColors(Color(first.rgb), Color(second.rgb), dark)
    }

    private fun colorDistance(a: Int, b: Int): Int {
        val dr = (a shr 16 and 0xFF) - (b shr 16 and 0xFF)
        val dg = (a shr 8 and 0xFF) - (b shr 8 and 0xFF)
        val db = (a and 0xFF) - (b and 0xFF)
        return dr * dr + dg * dg + db * db
    }

    private fun decodeSmall(path: String): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0) return null
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= SAMPLE_TARGET_PX) sample *= 2
        return BitmapFactory.decodeFile(
            path,
            BitmapFactory.Options().apply { inSampleSize = sample })
    }

    private companion object {
        const val CACHE_SIZE = 32
        const val PALETTE_COLORS = 16
        const val SAMPLE_TARGET_PX = 128
    }
}