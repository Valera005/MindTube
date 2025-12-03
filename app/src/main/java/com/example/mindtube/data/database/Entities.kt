package com.example.mindtube.data.database

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.mindtube.model.AuthorItem
import com.example.mindtube.model.Thumbnail
import com.example.mindtube.model.VideoItem

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val username: String,
    val password: String
)

@Entity(tableName = "video_items")
data class VideoItemEntity(
    @PrimaryKey
    val videoId: String,
    val type: String,
    val title: String,
    val viewCount: Long,
    val thumbnailWidth: Int,
    val thumbnailHeight: Int,
    val thumbnailUrl: String,
    val thumbnailQuality: String?,
    val published: Long,
    val authorName: String,
    val authorId: String,
    val authorThumbnailWidth: Int,
    val authorThumbnailHeight: Int,
    val authorThumbnailUrl: String,
    val authorThumbnailQuality: String?,
    val description: String?,
    val lengthSeconds: Int
) {
    fun toVideoItem(): VideoItem {
        return VideoItem(
            type = type,
            title = title,
            videoId = videoId,
            viewCount = viewCount,
            thumbnail = Thumbnail(
                width = thumbnailWidth,
                height = thumbnailHeight,
                url = thumbnailUrl,
                quality = thumbnailQuality
            ),
            published = published,
            author = AuthorItem(
                author = authorName,
                authorId = authorId,
                thumbnail = Thumbnail(
                    width = authorThumbnailWidth,
                    height = authorThumbnailHeight,
                    url = authorThumbnailUrl,
                    quality = authorThumbnailQuality
                )
            ),
            description = description,
            lengthSeconds = lengthSeconds
        )
    }

    companion object {
        fun fromVideoItem(video: VideoItem): VideoItemEntity {
            return VideoItemEntity(
                videoId = video.videoId,
                type = video.type,
                title = video.title,
                viewCount = video.viewCount,
                thumbnailWidth = video.thumbnail.width,
                thumbnailHeight = video.thumbnail.height,
                thumbnailUrl = video.thumbnail.url,
                thumbnailQuality = video.thumbnail.quality,
                published = video.published,
                authorName = video.author.author,
                authorId = video.author.authorId,
                authorThumbnailWidth = video.author.thumbnail.width,
                authorThumbnailHeight = video.author.thumbnail.height,
                authorThumbnailUrl = video.author.thumbnail.url,
                authorThumbnailQuality = video.author.thumbnail.quality,
                description = video.description,
                lengthSeconds = video.lengthSeconds
            )
        }
    }
}

@Entity(
    tableName = "saved_videos",
    primaryKeys = ["userId", "videoId"],
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = VideoItemEntity::class,
            parentColumns = ["videoId"],
            childColumns = ["videoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId"), Index("videoId")]
)
data class SavedVideoEntity(
    val userId: Long,
    val videoId: String,
    val savedAt: Long
)

data class SavedVideoWithDetails(
    @Embedded val savedVideo: SavedVideoEntity,
    @Relation(
        parentColumn = "videoId",
        entityColumn = "videoId"
    )
    val video: VideoItemEntity
)

@Entity(
    tableName = "watch_history",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = VideoItemEntity::class,
            parentColumns = ["videoId"],
            childColumns = ["videoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId"), Index("videoId")]
)
data class WatchHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Long,
    val videoId: String,
    val watchedAt: Long
)

data class WatchHistoryWithDetails(
    @Embedded val watchHistory: WatchHistoryEntity,
    @Relation(
        parentColumn = "videoId",
        entityColumn = "videoId"
    )
    val video: VideoItemEntity
)
