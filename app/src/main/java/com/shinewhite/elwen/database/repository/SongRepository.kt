package com.shinewhite.elwen.database.repository

import androidx.room.withTransaction
import com.shinewhite.elwen.database.ElwenDatabase
import com.shinewhite.elwen.database.dao.SongDao
import com.shinewhite.elwen.database.entity.SongEntity
import com.shinewhite.elwen.media.MediaStoreScanner
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SongRepository @Inject constructor(
    private val database: ElwenDatabase,
    private val songDao: SongDao,
    private val scanner: MediaStoreScanner
) {

    fun observeAllSongs(): Flow<List<SongEntity>> = songDao.observeAllSongs()

    fun observeRecentSongs(): Flow<List<SongEntity>> =
        songDao.observeRecentSongs(RECENT_SONGS_LIMIT)

    suspend fun setFavorite(songId: Long, isFavorite: Boolean): Result<Unit> =
        runCatching { songDao.setFavorite(songId, isFavorite) }

    suspend fun markPlayed(songId: Long): Result<Unit> =
        runCatching { songDao.setLastPlayed(songId, System.currentTimeMillis()) }

    suspend fun scanSongs(): Result<Unit> = runCatching {
        val scanned = scanner.scan()
        database.withTransaction {
            songDao.insertSongs(scanned)
            scanned.forEach {
                songDao.updateMetadata(it.id, it.title, it.artist, it.durationMs, it.contentUri)
            }
            // Songs deleted from the device are removed from the library
            val scannedIds = scanned.mapTo(HashSet()) { it.id }
            songDao.getAllIds()
                .filterNot { it in scannedIds }
                .chunked(DELETE_CHUNK_SIZE)
                .forEach { songDao.deleteByIds(it) }
        }
    }

    fun observeSong(songId: Long): Flow<SongEntity?> = songDao.observeSong(songId)

    fun observeFavoriteSongs(): Flow<List<SongEntity>> = songDao.observeFavoriteSongs()

    private companion object {
        const val RECENT_SONGS_LIMIT = 10
        const val DELETE_CHUNK_SIZE = 500
    }
}