package com.example.mindtube.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mindtube.network.RetrofitClient
import com.example.mindtube.network.api.VideoSearchResult
import com.example.mindtube.network.api.toVideoCardItem
import com.example.mindtube.ui.components.CompactSearchBar
import com.example.mindtube.ui.components.VideoCard
import com.example.mindtube.ui.state.SearchState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun formatViewCount(views: Long): String {
    return when {
        views >= 1_000_000 -> String.format("%.1fM views", views / 1_000_000.0)
        views >= 1_000 -> String.format("%.1fK views", views / 1_000.0)
        else -> "$views views"
    }
}

@Composable
fun VideoListScreen(
    prompt: String,
    onVideoClick: (com.example.mindtube.model.VideoItem) -> Unit,
    onSearchAction: (String) -> Unit,
    modifier: Modifier = Modifier,
    paddingValues: PaddingValues = PaddingValues(0.dp),
) {
    // State to hold the videos
    var videos by remember(prompt) { mutableStateOf<List<VideoSearchResult>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Fetch data when prompt changes
    LaunchedEffect(prompt) {
        if (prompt.isNotBlank()) {
            isLoading = true
            errorMessage = null
            try {
                videos = withContext(Dispatchers.IO) {
                    RetrofitClient.youtubeApi.search(prompt, type = "video", sort = "relevance")
                }
                SearchState.currentVideoList = videos.map { it.toVideoCardItem() }
                Log.d("VideoListScreen", "Videos: $videos")
            } catch (e: Exception) {
                errorMessage = "Failed to load videos: ${e.message}"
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

        // Optional: Add a header showing what we searched for
        if (prompt.isNotBlank()) {
            item {
                Text(
                    text = "Results for \"$prompt\"",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

            // Show loading or error state
            if (isLoading) {
                item {
                    Text(
                        text = "Loading...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else if (errorMessage != null) {
                item {
                    Text(
                        text = errorMessage ?: "Unknown error",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else if (videos.isEmpty() && prompt.isNotBlank()) {
                item {
                    Text(
                        text = "No videos found",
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
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

}