package com.shinewhite.elwen.database.repository

import android.net.Uri
import androidx.room.withTransaction
import com.shinewhite.elwen.database.ElwenDatabase
import com.shinewhite.elwen.database.dao.PlaylistDao
import com.shinewhite.elwen.database.entity.PlaylistEntity
import com.shinewhite.elwen.database.entity.PlaylistSongCrossRef
import com.shinewhite.elwen.database.entity.SongEntity
import com.shinewhite.elwen.database.model.PlaylistSummary
import com.shinewhite.elwen.media.CoverStorage
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaylistRepository @Inject constructor(
    private val database: ElwenDatabase,
    private val playlistDao: PlaylistDao,
    private val coverStorage: CoverStorage
) {

    fun observePlaylists(): Flow<List<PlaylistSummary>> = playlistDao.observePlaylists()

    fun observePlaylist(playlistId: Long): Flow<PlaylistEntity?> =
        playlistDao.observePlaylist(playlistId)

    fun observePlaylistSongs(playlistId: Long): Flow<List<SongEntity>> =
        playlistDao.observePlaylistSongs(playlistId)

    fun observePlaylistIdsForSong(songId: Long): Flow<List<Long>> =
        playlistDao.observePlaylistIdsForSong(songId)

    suspend fun createPlaylist(name: String, firstSongId: Long? = null): Result<Long> =
        runCatching {
            val trimmed = name.trim()
            require(trimmed.isNotEmpty()) { "Playlist name cannot be empty" }
            val now = System.currentTimeMillis()
            database.withTransaction {
                val id = playlistDao.insertPlaylist(PlaylistEntity(name = trimmed, createdAt = now))
                if (firstSongId != null) {
                    playlistDao.addSong(PlaylistSongCrossRef(id, firstSongId, now))
                }
                id
            }
        }

    suspend fun addSong(playlistId: Long, songId: Long): Result<Unit> = runCatching {
        playlistDao.addSong(PlaylistSongCrossRef(playlistId, songId, System.currentTimeMillis()))
    }

    suspend fun removeSong(playlistId: Long, songId: Long): Result<Unit> =
        runCatching { playlistDao.removeSong(playlistId, songId) }

    suspend fun deletePlaylist(playlistId: Long): Result<Unit> = runCatching {
        val coverPath = playlistDao.getCoverPath(playlistId)
        playlistDao.deletePlaylist(playlistId)
        coverStorage.delete(coverPath)
    }

    suspend fun setCover(playlistId: Long, source: Uri): Result<Unit> = runCatching {
        val oldPath = playlistDao.getCoverPath(playlistId)
        val newPath = coverStorage.saveCover(source, "playlist_$playlistId")
        playlistDao.setCoverPath(playlistId, newPath)
        coverStorage.delete(oldPath)
    }

    suspend fun removeCover(playlistId: Long): Result<Unit> = runCatching {
        val oldPath = playlistDao.getCoverPath(playlistId)
        playlistDao.setCoverPath(playlistId, null)
        coverStorage.delete(oldPath)
    }

    suspend fun addSongs(playlistId: Long, songIds: List<Long>): Result<Unit> = runCatching {
        val now = System.currentTimeMillis()
        database.withTransaction {
            // Increasing times keep the order the songs were picked in
            songIds.forEachIndexed { index, songId ->
                playlistDao.addSong(PlaylistSongCrossRef(playlistId, songId, now + index))
            }
        }
    }

    suspend fun createPlaylistWithSongs(name: String, songIds: List<Long>): Result<Long> =
        runCatching {
            val trimmed = name.trim()
            require(trimmed.isNotEmpty()) { "Playlist name cannot be empty" }
            val now = System.currentTimeMillis()
            database.withTransaction {
                val id = playlistDao.insertPlaylist(PlaylistEntity(name = trimmed, createdAt = now))
                songIds.forEachIndexed { index, songId ->
                    playlistDao.addSong(PlaylistSongCrossRef(id, songId, now + index))
                }
                id
            }
        }
}