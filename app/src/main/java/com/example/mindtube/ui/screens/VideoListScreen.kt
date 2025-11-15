package com.example.mindtube.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.mindtube.R
import com.example.mindtube.network.YouTubeApi
import com.example.mindtube.ui.components.SearchBar
import com.example.mindtube.ui.components.VideoItemCard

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
    onVideoClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // 1. Fetch data (In real app, this comes from ViewModel)
    // using 'remember' to ensure we don't re-fetch on every small recomposition
    val videos = remember(prompt) { YouTubeApi.searchVideos(prompt) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->

        // 2. The List
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Optional: Add a header showing what we searched for
            item {
                Text(
                    text = "Results for \"$prompt\"",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(16.dp)
                )
            }

            // The Video Items
            items(videos) { video ->
                VideoItemCard(
                    video = video,
                    onVideoClick = onVideoClick
                )

                // Optional: Divider between items (YouTube doesn't usually use lines, just space)
                // HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}