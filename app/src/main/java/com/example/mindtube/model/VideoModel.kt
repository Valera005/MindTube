package com.example.mindtube.model

data class VideoItem(
    val type: String,        // "video", "playlist", or "channel"
    val title: String,
    val videoId: String,     // The ID you need for the player
    val viewCount: Long,
    val thumbnails: List<Thumbnail>,
    val description: String?,
    val author: AuthorItem?,
)

data class AuthorItem(
    val author: String,
    val authorId: String,
    val thumbnails: List<Thumbnail>
)

data class Thumbnail(
    val width: Int,
    val height: Int,
    val url: String,
    val quality: String?, // e.g., "maxres", "high", "medium"
)