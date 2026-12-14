package com.shinewhite.elwen.database.repository

import android.net.Uri
import androidx.room.withTransaction
import com.shinewhite.elwen.database.ElwenDatabase
import com.shinewhite.elwen.database.dao.SongDao
import com.shinewhite.elwen.database.entity.SongEntity
import com.shinewhite.elwen.database.model.CoverFiles
import com.shinewhite.elwen.database.model.SongSortOrder
import com.shinewhite.elwen.media.ArtworkExtractor
import com.shinewhite.elwen.media.CoverStorage
import com.shinewhite.elwen.media.MediaStoreScanner
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SongRepository @Inject constructor(
    private val database: ElwenDatabase,
    private val songDao: SongDao,
    private val scanner: MediaStoreScanner,
    private val coverStorage: CoverStorage,
    private val artworkExtractor: ArtworkExtractor
) {

    fun observeAllSongs(sortOrder: SongSortOrder = SongSortOrder.Title): Flow<List<SongEntity>> =
        when (sortOrder) {
            SongSortOrder.Title -> songDao.observeAllSongs()
            SongSortOrder.DateAdded -> songDao.observeSongsByDateAdded()
            SongSortOrder.PlayCount -> songDao.observeSongsByPlayCount()
        }

    fun observeRecentSongs(limit: Int = RECENT_SONGS_LIMIT): Flow<List<SongEntity>> =
        songDao.observeRecentSongs(limit)

    suspend fun setFavorite(songId: Long, isFavorite: Boolean): Result<Unit> =
        runCatching { songDao.setFavorite(songId, isFavorite) }

    suspend fun setCover(songId: Long, source: Uri): Result<Unit> = runCatching {
        val old = songDao.getCoverFiles(songId)
        val newPath = coverStorage.saveCover(source, "song_$songId")
        songDao.setCovers(songId, newPath, null)
        deleteCoverFiles(old)
    }

    suspend fun setVideoCover(songId: Long, source: Uri): Result<Unit> = runCatching {
        val old = songDao.getCoverFiles(songId)
        val saved = coverStorage.saveVideoCover(source, "song_$songId")
        songDao.setCovers(songId, saved.thumbnailPath, saved.videoPath)
        deleteCoverFiles(old)
    }

    suspend fun removeCover(songId: Long): Result<Unit> = runCatching {
        val old = songDao.getCoverFiles(songId)
        songDao.setCovers(songId, null, null)
        deleteCoverFiles(old)
    }

    private fun deleteCoverFiles(files: CoverFiles?) {
        coverStorage.delete(files?.coverPath)
        coverStorage.delete(files?.coverVideoPath)
    }

    suspend fun setLyrics(songId: Long, lyrics: String?): Result<Unit> =
        runCatching { songDao.setLyrics(songId, lyrics) }

    suspend fun setFavorites(songIds: List<Long>, isFavorite: Boolean): Result<Unit> = runCatching {
        // SQLite limits how many values one query can take
        songIds.chunked(500).forEach { songDao.setFavorites(it, isFavorite) }
    }

    suspend fun getSong(songId: Long): SongEntity? = songDao.getSong(songId)

    suspend fun removeSongRecords(songIds: List<Long>): Result<Unit> = runCatching {
        songIds.forEach { removeSongRecord(it).getOrThrow() }
    }

    suspend fun markPlayed(songId: Long): Result<Unit> =
        runCatching { songDao.recordPlay(songId, System.currentTimeMillis()) }

    suspend fun scanSongs(): Result<Unit> = runCatching {
        val scanned = scanner.scan()
        database.withTransaction {
            songDao.insertSongs(scanned)
            scanned.forEach {
                songDao.updateMetadata(
                    it.id,
                    it.title,
                    it.artist,
                    it.durationMs,
                    it.contentUri,
                    it.dateAddedMs
                )
            }
            // Songs deleted from the device are removed from the library
            val scannedIds = scanned.mapTo(HashSet()) { it.id }
            songDao.getAllIds()
                .filterNot { it in scannedIds }
                .chunked(DELETE_CHUNK_SIZE)
                .forEach { songDao.deleteByIds(it) }
        }
        extractMissingArtwork()
    }

    fun observeSong(songId: Long): Flow<SongEntity?> = songDao.observeSong(songId)

    fun observeFavoriteSongs(): Flow<List<SongEntity>> = songDao.observeFavoriteSongs()

    fun searchSongs(query: String): Flow<List<SongEntity>> {
        // Escapes the LIKE wildcards so a typed % or _ is searched literally
        val escaped = query.trim()
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")
        return songDao.searchSongs(escaped)
    }

    private companion object {
        const val RECENT_SONGS_LIMIT = 30
        const val DELETE_CHUNK_SIZE = 500
        const val ARTWORK_BATCH_SIZE = 25
    }

    private suspend fun extractMissingArtwork() {
        songDao.getSongsWithoutArtworkCheck().chunked(ARTWORK_BATCH_SIZE).forEach { batch ->
            val results = batch.map { it.id to artworkExtractor.extract(it.id, it.contentUri) }
            // One transaction per batch, so the lists refresh once per batch
            database.withTransaction {
                results.forEach { (id, path) -> songDao.setArtwork(id, path) }
            }
        }
    }

    suspend fun removeFromRecent(songId: Long): Result<Unit> =
        runCatching { songDao.clearLastPlayed(songId) }

    // Removes the library record and the image files of a song already deleted from the device
    suspend fun removeSongRecord(songId: Long): Result<Unit> = runCatching {
        val song = songDao.getSong(songId)
        songDao.deleteByIds(listOf(songId))
        coverStorage.delete(song?.coverPath)
        coverStorage.delete(song?.coverVideoPath)
        coverStorage.delete(song?.artworkPath)
    }
}