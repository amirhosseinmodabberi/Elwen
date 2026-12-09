package com.shinewhite.elwen.database.model

data class PlaylistSummary(
    val id: Long,
    val name: String,
    val coverPath: String?,
    val songCount: Int
)