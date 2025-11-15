package com.example.mindtube.network.api

import com.example.mindtube.model.AuthorItem
import com.example.mindtube.model.Thumbnail
import com.example.mindtube.model.VideoItem


/**
 * Video search result
 */
data class VideoSearchResult(
    val type: String = "video",
    val title: String,
    val videoId: String,
    val author: String,
    val authorId: String,
    val authorUrl: String,
    val videoThumbnails: List<Thumbnail>,
    val authorThumbnails: List<Thumbnail>,
    val description: String,
    val descriptionHtml: String,
    val viewCount: Long,
    val published: Long,
    val publishedText: String,
    val lengthSeconds: Int,
    val liveNow: Boolean,
    val paid: Boolean,
    val premium: Boolean
)

fun VideoSearchResult.toVideoCardItem(): VideoItem {

    // Pick best video thumbnail: prefer maxres, otherwise first available
    val mainThumb = videoThumbnails.firstOrNull { it.quality == "maxres" }
        ?: videoThumbnails.firstOrNull()

    // Pick auto thumbnail for author: width 512 preferred
    val authorThumb = authorThumbnails.firstOrNull { it.width == 512 }
        ?: videoThumbnails.firstOrNull()

    val thumbnail = mainThumb?.let {
        Thumbnail(
            width = it.width,
            height = it.height,
            url = it.url,
            quality = it.quality
        )
    }

    val authorThumbnail = authorThumb?.let {
        Thumbnail(
            width = it.width,
            height = it.height,
            url = it.url,
            quality = it.quality
        )
    }

    val authorItem = AuthorItem(
        author = author,
        authorId = authorId,
        thumbnail = authorThumbnail!!
    )

    return VideoItem(
        type = type,
        title = title,
        videoId = videoId,
        viewCount = viewCount,
        published = published,
        author = authorItem,
        thumbnail = thumbnail!!,
        description = description,
    )
}


