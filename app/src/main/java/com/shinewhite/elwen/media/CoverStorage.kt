package com.shinewhite.elwen.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.core.graphics.scale
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

data class VideoCover(val videoPath: String, val thumbnailPath: String)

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

    // Saves a video of at most 30 seconds plus one frame of it, which every static cover uses
    suspend fun saveVideoCover(source: Uri, key: String): VideoCover = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, source)
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()
                ?: throw IllegalArgumentException("Could not read the video")
            require(durationMs <= MAX_VIDEO_MS) { "The video must be 30 seconds or shorter" }
            val frameTimeUs = minOf(durationMs / 2, 1_000L) * 1_000
            val frame =
                retriever.getFrameAtTime(frameTimeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: throw IllegalArgumentException("Could not read the video")

            val directory = File(context.filesDir, DIRECTORY).apply { mkdirs() }
            val stamp = System.currentTimeMillis()
            val thumbnail = File(directory, "${key}_$stamp.jpg")
            thumbnail.outputStream()
                .use { scaled(frame).compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }
            val video = File(directory, "${key}_$stamp.mp4")
            context.contentResolver.openInputStream(source)?.use { input ->
                video.outputStream().use { input.copyTo(it) }
            } ?: throw IllegalArgumentException("Could not read the video")
            VideoCover(video.absolutePath, thumbnail.absolutePath)
        } finally {
            retriever.release()
        }
    }

    private fun scaled(bitmap: Bitmap): Bitmap {
        val longest = maxOf(bitmap.width, bitmap.height)
        if (longest <= MAX_SIZE_PX) return bitmap
        val scale = MAX_SIZE_PX.toFloat() / longest
        return bitmap.scale(
            (bitmap.width * scale).roundToInt(),
            (bitmap.height * scale).roundToInt()
        )
    }

    private companion object {
        const val DIRECTORY = "covers"
        const val MAX_SIZE_PX = 1024
        const val JPEG_QUALITY = 90

        const val MAX_VIDEO_MS = 30_500L
    }
}