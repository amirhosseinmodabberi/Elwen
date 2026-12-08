package com.shinewhite.elwen.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.shinewhite.elwen.database.dao.SongDao
import com.shinewhite.elwen.database.entity.SongEntity

@Database(entities = [SongEntity::class], version = 1, exportSchema = false)
abstract class ElwenDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
}