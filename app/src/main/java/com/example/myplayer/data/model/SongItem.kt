package com.example.myplayer.data.model

data class SongItem(
    val id: String,
    val title: String,
    val artist: String,
    val thumbnailUrl: String? = null,
    val durationText: String? = null,
    val streamUrl: String? = null
)
