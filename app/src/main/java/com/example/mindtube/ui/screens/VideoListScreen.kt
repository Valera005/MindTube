package com.example.mindtube.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.mindtube.R
import com.example.mindtube.model.VideoItem
import com.example.mindtube.network.RetrofitClient
import com.example.mindtube.network.api.VideoSearchResult
import com.example.mindtube.network.api.toVideoCardItem
import com.example.mindtube.ui.components.CompactSearchBar
import com.example.mindtube.ui.components.VideoCard
import com.example.mindtube.ui.state.SearchState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun formatViewCount(views: Long): String {
    return when {
        views >= 1_000_000 -> String.format("%.1f %s", views / 1_000_000.0, stringResource(R.string.m_views))
        views >= 1_000 -> String.format("%.1f %s", views / 1_000.0, stringResource(R.string.k_views))
        else -> "$views ${stringResource(R.string.views)}"
    }
}

@Composable
fun VideoListScreen(
    prompt: String,
    onVideoClick: (VideoItem) -> Unit,
    onSearchAction: (String) -> Unit,
    modifier: Modifier = Modifier,
    paddingValues: PaddingValues = PaddingValues(0.dp),
    userId: Long? = null
) {
    var videos by remember(prompt) { mutableStateOf<List<VideoSearchResult>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(prompt) {
        if (prompt.isNotBlank()) {
            val cached = SearchState.videoListCache[prompt]
            if (cached != null) {
                videos = cached
                return@LaunchedEffect
            }

            isLoading = true
            errorMessage = null
            try {
                videos = withContext(Dispatchers.IO) {
                    RetrofitClient.youtubeApi.search(prompt, type = "video", sort = "relevance")
                }
                SearchState.videoListCache[prompt] = videos
                Log.d("VideoListScreen", "Videos: $videos")
            } catch (e: Exception) {
                errorMessage = "Failed to load videos: ${e.message ?: ""}"
                videos = emptyList()
            } finally {
                isLoading = false
            }
        }
    }

    // 2. The List
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        // Search bar at the top
        item {
            CompactSearchBar(
                initialValue = prompt,
                onSearchAction = onSearchAction,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }

        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        } else if (errorMessage != null) {
            item {
                val displayError = if (errorMessage?.startsWith("Failed to load videos:") == true) {
                    val errorDetail = errorMessage?.substringAfter("Failed to load videos: ") ?: ""
                    stringResource(R.string.failed_to_load_videos, errorDetail)
                } else {
                    errorMessage ?: stringResource(R.string.unknown_error)
                }
                Text(
                    text = displayError,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else if (videos.isEmpty() && prompt.isNotBlank()) {
            item {
                Text(
                    text = stringResource(R.string.no_videos_found),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        items(videos) { video ->
            val videoItem = video.toVideoCardItem()
            VideoCard(
                video = videoItem,
                onVideoClick = {
                    onVideoClick(videoItem)
                },
                userId = userId
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

}