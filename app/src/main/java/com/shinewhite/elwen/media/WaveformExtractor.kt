package com.shinewhite.elwen.media

import android.content.Context
import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteOrder
import java.nio.ShortBuffer
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

@Singleton
class WaveformExtractor @Inject constructor(
    @ApplicationContext private val context: Context
) {

    // Returns BAR_COUNT values between 0 and 1, or null when the file cannot be decoded
    suspend fun load(songId: Long, contentUri: String, durationMs: Long): List<Float>? =
        withContext(Dispatchers.IO) {
            readCache(songId)?.let { return@withContext it }
            val bars = decode(Uri.parse(contentUri), durationMs * 1000) ?: return@withContext null
            writeCache(songId, bars)
            bars
        }

    private suspend fun decode(uri: Uri, durationUs: Long): List<Float>? {
        if (durationUs <= 0) return null
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        try {
            extractor.setDataSource(context, uri, null)
            val trackIndex = (0 until extractor.trackCount).firstOrNull {
                extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME)
                    ?.startsWith("audio/") == true
            } ?: return null
            extractor.selectTrack(trackIndex)
            val format = extractor.getTrackFormat(trackIndex)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return null
            format.setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)

            val decoder = MediaCodec.createDecoderByType(mime)
            codec = decoder
            decoder.configure(format, null, null, 0)
            decoder.start()

            var channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
            var sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            val sumSquares = DoubleArray(BAR_COUNT)
            val counts = LongArray(BAR_COUNT)
            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var idleLoops = 0

            while (true) {
                currentCoroutineContext().ensureActive()
                var progressed = false

                if (!inputDone) {
                    val inputIndex = decoder.dequeueInputBuffer(TIMEOUT_US)
                    if (inputIndex >= 0) {
                        val buffer = decoder.getInputBuffer(inputIndex) ?: return null
                        val size = extractor.readSampleData(buffer, 0)
                        if (size < 0) {
                            decoder.queueInputBuffer(
                                inputIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM
                            )
                            inputDone = true
                        } else {
                            decoder.queueInputBuffer(inputIndex, 0, size, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                        progressed = true
                    }
                }

                val outputIndex = decoder.dequeueOutputBuffer(info, TIMEOUT_US)
                when {
                    outputIndex >= 0 -> {
                        progressed = true
                        if (info.size > 0) {
                            decoder.getOutputBuffer(outputIndex)?.let { output ->
                                output.position(info.offset)
                                output.limit(info.offset + info.size)
                                accumulate(
                                    samples = output.order(ByteOrder.nativeOrder()).asShortBuffer(),
                                    startUs = info.presentationTimeUs,
                                    channels = channels,
                                    sampleRate = sampleRate,
                                    durationUs = durationUs,
                                    sumSquares = sumSquares,
                                    counts = counts
                                )
                            }
                        }
                        decoder.releaseOutputBuffer(outputIndex, false)
                        if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) break
                    }

                    outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        progressed = true
                        val output = decoder.outputFormat
                        channels = output.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                        sampleRate = output.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                    }
                }

                idleLoops = if (progressed) 0 else idleLoops + 1
                if (idleLoops > MAX_IDLE_LOOPS) return null
            }
            return normalize(sumSquares, counts)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return null
        } finally {
            runCatching { codec?.stop() }
            runCatching { codec?.release() }
            extractor.release()
        }
    }

    // Adds the loudness of each sampled frame to the bar that matches its time in the song
    private fun accumulate(
        samples: ShortBuffer,
        startUs: Long,
        channels: Int,
        sampleRate: Int,
        durationUs: Long,
        sumSquares: DoubleArray,
        counts: LongArray
    ) {
        val channelCount = channels.coerceAtLeast(1)
        val frames = samples.remaining() / channelCount
        var frame = 0
        while (frame < frames) {
            val timeUs = startUs + frame * 1_000_000L / sampleRate
            val bar = (timeUs * BAR_COUNT / durationUs).toInt().coerceIn(0, BAR_COUNT - 1)
            val sample = samples.get(frame * channelCount).toDouble()
            sumSquares[bar] += sample * sample
            counts[bar]++
            frame += FRAME_STRIDE
        }
    }

    private fun normalize(sumSquares: DoubleArray, counts: LongArray): List<Float>? {
        val rms = FloatArray(BAR_COUNT) {
            if (counts[it] > 0) sqrt(sumSquares[it] / counts[it]).toFloat() else 0f
        }
        if (rms.max() <= 0f) return null
        // Averaging neighbours keeps the shape soft
        val smooth = FloatArray(BAR_COUNT) { i ->
            (rms[maxOf(i - 1, 0)] + 2f * rms[i] + rms[minOf(i + 1, BAR_COUNT - 1)]) / 4f
        }
        val peak = smooth.max()
        return smooth.map { (it / peak).pow(0.75f).coerceIn(MIN_BAR, 1f) }
    }

    private fun cacheFile(songId: Long): File {
        val directory = File(context.filesDir, DIRECTORY).apply { mkdirs() }
        return File(directory, "${songId}_$BAR_COUNT.wf")
    }

    private fun readCache(songId: Long): List<Float>? {
        val file = cacheFile(songId)
        if (!file.exists()) return null
        val bytes = file.readBytes()
        if (bytes.size != BAR_COUNT) return null
        return bytes.map { (it.toInt() and 0xFF) / 255f }
    }

    private fun writeCache(songId: Long, bars: List<Float>) {
        runCatching {
            val bytes =
                ByteArray(bars.size) { (bars[it] * 255f).roundToInt().coerceIn(0, 255).toByte() }
            cacheFile(songId).writeBytes(bytes)
        }
    }

    companion object {
        const val BAR_COUNT = 60
        private const val DIRECTORY = "waveforms"
        private const val TIMEOUT_US = 10_000L
        private const val FRAME_STRIDE = 32
        private const val MAX_IDLE_LOOPS = 500
        private const val MIN_BAR = 0.06f
    }
}