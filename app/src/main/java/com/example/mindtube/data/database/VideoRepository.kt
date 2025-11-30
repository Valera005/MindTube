package com.example.mindtube.data.database

import android.content.Context
import com.example.mindtube.model.VideoItem
import kotlinx.coroutines.flow.Flow

class VideoRepository private constructor(context: Context) {
    private val database = AppDatabase.getDatabase(context)
    private val userDao = database.userDao()
    private val videoItemDao = database.videoItemDao()
    private val savedVideoDao = database.savedVideoDao()

    suspend fun login(username: String, password: String): UserEntity? {
        return userDao.login(username, password)
    }

    suspend fun register(username: String, password: String): Long? {
        val existingUser = userDao.getUserByUsername(username)
        if (existingUser != null) return null
        return try {
            userDao.insertUser(UserEntity(username = username, password = password))
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getUserById(userId: Long): UserEntity? {
        return userDao.getUserById(userId)
    }

    fun getSavedVideosForUser(userId: Long): Flow<List<SavedVideoWithDetails>> {
        return savedVideoDao.getSavedVideosForUser(userId)
    }

    fun isVideoSaved(userId: Long, videoId: String): Flow<Boolean> {
        return savedVideoDao.isVideoSaved(userId, videoId)
    }

    suspend fun isVideoSavedSync(userId: Long, videoId: String): Boolean {
        return savedVideoDao.isVideoSavedSync(userId, videoId)
    }

    suspend fun saveVideo(userId: Long, video: VideoItem) {
        videoItemDao.insertVideo(VideoItemEntity.fromVideoItem(video))
        savedVideoDao.insertSavedVideo(
            SavedVideoEntity(
                userId = userId,
                videoId = video.videoId,
                savedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun unsaveVideo(userId: Long, videoId: String) {
        savedVideoDao.deleteSavedVideo(userId, videoId)
    }

    suspend fun deleteAllSavedVideosForUser(userId: Long) {
        savedVideoDao.deleteAllSavedVideosForUser(userId)
    }

    companion object {
        @Volatile
        private var INSTANCE: VideoRepository? = null

        fun getInstance(context: Context): VideoRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = VideoRepository(context)
                INSTANCE = instance
                instance
            }
        }
    }
}
