package com.example.mindtube.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    suspend fun login(username: String, password: String): UserEntity?

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Long): UserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUser(userId: Long)
}

@Dao
interface VideoItemDao {
    @Query("SELECT * FROM video_items WHERE videoId = :videoId")
    suspend fun getVideoById(videoId: String): VideoItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideo(video: VideoItemEntity)

    @Query("DELETE FROM video_items WHERE videoId = :videoId")
    suspend fun deleteVideo(videoId: String)
}

@Dao
interface SavedVideoDao {
    @Transaction
    @Query("SELECT * FROM saved_videos WHERE userId = :userId ORDER BY savedAt DESC")
    fun getSavedVideosForUser(userId: Long): Flow<List<SavedVideoWithDetails>>

    @Query("SELECT EXISTS(SELECT 1 FROM saved_videos WHERE userId = :userId AND videoId = :videoId)")
    fun isVideoSaved(userId: Long, videoId: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM saved_videos WHERE userId = :userId AND videoId = :videoId)")
    suspend fun isVideoSavedSync(userId: Long, videoId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedVideo(savedVideo: SavedVideoEntity)

    @Query("DELETE FROM saved_videos WHERE userId = :userId AND videoId = :videoId")
    suspend fun deleteSavedVideo(userId: Long, videoId: String)

    @Query("DELETE FROM saved_videos WHERE userId = :userId")
    suspend fun deleteAllSavedVideosForUser(userId: Long)
}

@Dao
interface WatchHistoryDao {
    @Transaction
    @Query("SELECT * FROM watch_history WHERE userId = :userId ORDER BY watchedAt DESC LIMIT :limit")
    suspend fun getRecentWatchHistory(userId: Long, limit: Int = 3): List<WatchHistoryWithDetails>

    @Transaction
    @Query("SELECT * FROM watch_history WHERE userId = :userId ORDER BY watchedAt DESC")
    fun getWatchHistoryForUser(userId: Long): Flow<List<WatchHistoryWithDetails>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchHistory(watchHistory: WatchHistoryEntity)

    @Query("DELETE FROM watch_history WHERE userId = :userId AND videoId = :videoId")
    suspend fun deleteWatchHistory(userId: Long, videoId: String)

    @Query("DELETE FROM watch_history WHERE userId = :userId")
    suspend fun deleteAllWatchHistoryForUser(userId: Long)
}
