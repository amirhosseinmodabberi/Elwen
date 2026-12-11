package com.shinewhite.elwen.media

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Size
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ArtworkExtractor @Inject constructor(
    @ApplicationContext private val context: Context
) {

    // Returns null when the song has no artwork, so such songs keep the default cover
    suspend fun extract(songId: Long, contentUri: String): String? = withContext(Dispatchers.IO) {
        val bitmap = runCatching {
            context.contentResolver.loadThumbnail(
                Uri.parse(contentUri),
                Size(MAX_SIZE_PX, MAX_SIZE_PX),
                null
            )
        }.getOrElse {
            if (it is CancellationException) throw it
            return@withContext null
        }
        val directory = File(context.filesDir, DIRECTORY).apply { mkdirs() }
        val file = File(directory, "$songId.jpg")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }
        file.absolutePath
    }

    private companion object {
        const val DIRECTORY = "artwork"
        const val MAX_SIZE_PX = 1024
        const val JPEG_QUALITY = 90
    }
}