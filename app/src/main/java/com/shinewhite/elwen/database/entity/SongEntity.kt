package com.shinewhite.elwen.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val contentUri: String,
    val isFavorite: Boolean = false,
    val lastPlayedAt: Long? = null,
    val coverPath: String? = null,
    @ColumnInfo(defaultValue = "0") val dateAddedMs: Long = 0,
    @ColumnInfo(defaultValue = "0") val playCount: Int = 0,
    val artworkPath: String? = null,
    @ColumnInfo(defaultValue = "0") val artworkChecked: Boolean = false,
    val coverVideoPath: String? = null,
    val lyrics: String? = null
)