package com.shinewhite.elwen.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.shinewhite.elwen.database.entity.SongEntity
import com.shinewhite.elwen.database.model.ArtworkTarget
import com.shinewhite.elwen.database.model.CoverFiles
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {

    @Query("SELECT * FROM songs ORDER BY title COLLATE NOCASE ASC")
    fun observeAllSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE lastPlayedAt IS NOT NULL ORDER BY lastPlayedAt DESC LIMIT :limit")
    fun observeRecentSongs(limit: Int): Flow<List<SongEntity>>

    @Query("UPDATE songs SET isFavorite = :isFavorite WHERE id = :songId")
    suspend fun setFavorite(songId: Long, isFavorite: Boolean)

    // IGNORE keeps favorites and play history of songs that already exist
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSongs(songs: List<SongEntity>)

    @Query(
        "UPDATE songs SET title = :title, artist = :artist, durationMs = :durationMs, " +
                "contentUri = :contentUri, dateAddedMs = :dateAddedMs WHERE id = :id"
    )
    suspend fun updateMetadata(
        id: Long,
        title: String,
        artist: String,
        durationMs: Long,
        contentUri: String,
        dateAddedMs: Long
    )

    @Query("SELECT id FROM songs")
    suspend fun getAllIds(): List<Long>

    @Query("DELETE FROM songs WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Query("UPDATE songs SET lastPlayedAt = :playedAt, playCount = playCount + 1 WHERE id = :songId")
    suspend fun recordPlay(songId: Long, playedAt: Long)

    @Query("SELECT * FROM songs WHERE id = :songId")
    fun observeSong(songId: Long): Flow<SongEntity?>

    @Query("SELECT * FROM songs WHERE isFavorite = 1 ORDER BY title COLLATE NOCASE ASC")
    fun observeFavoriteSongs(): Flow<List<SongEntity>>

    @Query("SELECT coverPath FROM songs WHERE id = :songId")
    suspend fun getCoverPath(songId: Long): String?

    @Query("UPDATE songs SET coverPath = :coverPath WHERE id = :songId")
    suspend fun setCoverPath(songId: Long, coverPath: String?)

    @Query(
        "SELECT * FROM songs WHERE title LIKE '%' || :query || '%' ESCAPE '\\' " +
                "OR artist LIKE '%' || :query || '%' ESCAPE '\\' " +
                "ORDER BY title COLLATE NOCASE ASC"
    )
    fun searchSongs(query: String): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs ORDER BY dateAddedMs DESC, title COLLATE NOCASE ASC")
    fun observeSongsByDateAdded(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs ORDER BY playCount DESC, title COLLATE NOCASE ASC")
    fun observeSongsByPlayCount(): Flow<List<SongEntity>>

    @Query("SELECT id, contentUri FROM songs WHERE artworkChecked = 0")
    suspend fun getSongsWithoutArtworkCheck(): List<ArtworkTarget>

    @Query("UPDATE songs SET artworkPath = :artworkPath, artworkChecked = 1 WHERE id = :songId")
    suspend fun setArtwork(songId: Long, artworkPath: String?)

    @Query("SELECT * FROM songs WHERE id = :songId")
    suspend fun getSong(songId: Long): SongEntity?

    @Query("UPDATE songs SET lastPlayedAt = NULL WHERE id = :songId")
    suspend fun clearLastPlayed(songId: Long)

    @Query("SELECT coverPath, coverVideoPath FROM songs WHERE id = :songId")
    suspend fun getCoverFiles(songId: Long): CoverFiles?

    @Query("UPDATE songs SET coverPath = :coverPath, coverVideoPath = :coverVideoPath WHERE id = :songId")
    suspend fun setCovers(songId: Long, coverPath: String?, coverVideoPath: String?)

    @Query("UPDATE songs SET lyrics = :lyrics WHERE id = :songId")
    suspend fun setLyrics(songId: Long, lyrics: String?)

    @Query("UPDATE songs SET isFavorite = :isFavorite WHERE id IN (:songIds)")
    suspend fun setFavorites(songIds: List<Long>, isFavorite: Boolean)
}