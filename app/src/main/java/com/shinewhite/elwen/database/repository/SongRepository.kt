package com.shinewhite.elwen.database.repository

import com.shinewhite.elwen.database.dao.SongDao
import com.shinewhite.elwen.database.entity.SongEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SongRepository @Inject constructor(
    private val songDao: SongDao
) {

    fun observeAllSongs(): Flow<List<SongEntity>> = songDao.observeAllSongs()

    fun observeRecentSongs(): Flow<List<SongEntity>> =
        songDao.observeRecentSongs(RECENT_SONGS_LIMIT)

    suspend fun setFavorite(songId: Long, isFavorite: Boolean): Result<Unit> =
        runCatching { songDao.setFavorite(songId, isFavorite) }

    // Temporary: remove once songs are scanned from the device
    suspend fun seedSampleSongsIfEmpty(): Result<Unit> = runCatching {
        if (songDao.count() == 0) songDao.insertSongs(sampleSongs())
    }

    private fun sampleSongs(): List<SongEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            SongEntity(1, "Midnight Drive", "Lunar Echo", 222_000, "", true, now),
            SongEntity(2, "Ocean Eyes", "Nova Sky", 245_000, "", false, now - 1_000),
            SongEntity(3, "Golden Hour", "Kaya Rowe", 198_000, "", false, now - 2_000),
            SongEntity(4, "Afterglow", "The Velvet", 177_000, "", true),
            SongEntity(5, "Slow Motion", "Aria Bloom", 213_000, "", false),
            SongEntity(6, "Northern Lights", "Echo Valley", 261_000, "", false),
            SongEntity(7, "Paper Planes", "Juno", 189_000, "", false)
        )
    }

    private companion object {
        const val RECENT_SONGS_LIMIT = 10
    }
}