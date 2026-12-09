package com.shinewhite.elwen.ui.screens.home

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val duration: String,
    val isFavorite: Boolean,
    val coverPath: String? = null
)