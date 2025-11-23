package com.example.mindtube.model

data class VideoItem(
    val type: String,        // "video", "playlist", or "channel"
    val title: String,
    val videoId: String,     // The ID you need for the player
    val viewCount: Long,
    val thumbnail: Thumbnail,
    val published: Long,
    val author: AuthorItem,
    val description: String?,
    val lengthSeconds: Int,
)

data class AuthorItem(
    val author: String,
    val authorId: String,
    val thumbnail: Thumbnail
)

data class Thumbnail(
    val width: Int,
    val height: Int,
    val url: String,
    val quality: String?, // "maxres", "high", "medium"
)