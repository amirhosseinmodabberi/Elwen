package com.shinewhite.elwen.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.shinewhite.elwen.database.dao.PlaylistDao
import com.shinewhite.elwen.database.dao.SongDao
import com.shinewhite.elwen.database.entity.PlaylistEntity
import com.shinewhite.elwen.database.entity.PlaylistSongCrossRef
import com.shinewhite.elwen.database.entity.SongEntity

@Database(
    entities = [SongEntity::class, PlaylistEntity::class, PlaylistSongCrossRef::class],
    version = 5,
    exportSchema = false
)
abstract class ElwenDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
    abstract fun playlistDao(): PlaylistDao
}