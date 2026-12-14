package com.shinewhite.elwen.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.net.Uri
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.PathParser
import com.shinewhite.elwen.ui.components.coverGradientIndexFor
import com.shinewhite.elwen.ui.theme.ElwenPalette
import com.shinewhite.elwen.ui.theme.ElwenPaletteState
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

// Draws the same gradient and note used by the in-app default cover, as an image
// the notification can show
@Singleton
class DefaultCoverStore @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun uriFor(songId: Long): Uri {
        val palette = ElwenPaletteState.current
        val index = coverGradientIndexFor(songId)
        val directory = File(context.filesDir, DIRECTORY).apply { mkdirs() }
        val file = File(directory, "default_${palette.id}_$index.png")
        if (!file.exists()) render(palette, index, file)
        return Uri.fromFile(file)
    }

    private fun render(palette: ElwenPalette, index: Int, file: File) {
        val colors = palette.coverGradients[index]
        val size = SIZE_PX.toFloat()
        val bitmap = Bitmap.createBitmap(SIZE_PX, SIZE_PX, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        paint.shader = LinearGradient(
            0f, 0f, size, 0f,
            colors.first().toArgb(), colors.last().toArgb(),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, size, size, paint)

        val note = PathParser.createPathFromPathData(NOTE_PATH)
        val scale = size * ICON_FRACTION / ICON_VIEWPORT
        val offset = (size - ICON_VIEWPORT * scale) / 2f
        note.transform(Matrix().apply {
            setScale(scale, scale)
            postTranslate(offset, offset)
        })
        paint.shader = null
        paint.color = if (colors.last().luminance() > 0.5f) {
            palette.iconOnLight.toArgb()
        } else {
            palette.iconOnDark.toArgb()
        }
        canvas.drawPath(note, paint)

        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private companion object {
        const val DIRECTORY = "default_covers"
        const val SIZE_PX = 512
        const val ICON_VIEWPORT = 24f
        const val ICON_FRACTION = 0.4f
        const val NOTE_PATH =
            "M12,3v10.55c-0.59,-0.34 -1.27,-0.55 -2,-0.55 -2.21,0 -4,1.79 -4,4s1.79,4 4,4 4,-1.79 4,-4V7h4V3h-6z"
    }
}