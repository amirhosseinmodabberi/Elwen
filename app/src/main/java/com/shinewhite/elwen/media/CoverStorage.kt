package com.shinewhite.elwen.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
class CoverStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {

    // Copies the picked image into app storage, because picker URIs are not permanent
    suspend fun saveCover(source: Uri, key: String): String = withContext(Dispatchers.IO) {
        val bitmap = ImageDecoder.decodeBitmap(
            ImageDecoder.createSource(context.contentResolver, source)
        ) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val longest = maxOf(info.size.width, info.size.height)
            if (longest > MAX_SIZE_PX) {
                val scale = MAX_SIZE_PX.toFloat() / longest
                decoder.setTargetSize(
                    (info.size.width * scale).roundToInt(),
                    (info.size.height * scale).roundToInt()
                )
            }
        }
        val directory = File(context.filesDir, DIRECTORY).apply { mkdirs() }
        // A new name per save, so image caches never show the old cover
        val file = File(directory, "${key}_${System.currentTimeMillis()}.jpg")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }
        file.absolutePath
    }

    fun delete(path: String?) {
        if (path != null) File(path).delete()
    }

    private companion object {
        const val DIRECTORY = "covers"
        const val MAX_SIZE_PX = 1024
        const val JPEG_QUALITY = 90
    }
}