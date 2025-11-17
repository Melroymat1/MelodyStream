package com.melodystream.data

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val duration: Long, // in milliseconds
    val url: String,
    val imageUrl: String
)