package com.shinewhite.elwen.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.shinewhite.elwen.database.entity.PlaylistEntity
import com.shinewhite.elwen.database.entity.PlaylistSongCrossRef
import com.shinewhite.elwen.database.entity.SongEntity
import com.shinewhite.elwen.database.model.PlaylistSummary
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {

    @Query(
        "SELECT p.id AS id, p.name AS name, p.coverPath AS coverPath, COUNT(ps.songId) AS songCount " +
                "FROM playlists p LEFT JOIN playlist_songs ps ON ps.playlistId = p.id " +
                "GROUP BY p.id ORDER BY p.createdAt DESC"
    )
    fun observePlaylists(): Flow<List<PlaylistSummary>>

    @Query("SELECT * FROM playlists WHERE id = :playlistId")
    fun observePlaylist(playlistId: Long): Flow<PlaylistEntity?>

    @Query(
        "SELECT s.* FROM songs s INNER JOIN playlist_songs ps ON ps.songId = s.id " +
                "WHERE ps.playlistId = :playlistId ORDER BY ps.addedAt ASC"
    )
    fun observePlaylistSongs(playlistId: Long): Flow<List<SongEntity>>

    @Query("SELECT playlistId FROM playlist_songs WHERE songId = :songId")
    fun observePlaylistIdsForSong(songId: Long): Flow<List<Long>>

    @Insert
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addSong(crossRef: PlaylistSongCrossRef)

    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId AND songId = :songId")
    suspend fun removeSong(playlistId: Long, songId: Long)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Long)

    @Query("SELECT coverPath FROM playlists WHERE id = :playlistId")
    suspend fun getCoverPath(playlistId: Long): String?

    @Query("UPDATE playlists SET coverPath = :coverPath WHERE id = :playlistId")
    suspend fun setCoverPath(playlistId: Long, coverPath: String?)
}