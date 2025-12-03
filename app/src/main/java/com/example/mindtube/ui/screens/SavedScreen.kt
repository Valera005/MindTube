package com.example.mindtube.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.mindtube.R
import com.example.mindtube.data.database.VideoRepository
import com.example.mindtube.ui.components.VideoCard

@Composable
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
fun SavedScreen(
    userId: Long? = null,
    onVideoClick: (String) -> Unit = {},
    paddingValues: PaddingValues = PaddingValues(0.dp)
) {
    val context = LocalContext.current
    val repository = VideoRepository.getInstance(context)

    if (userId == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.login_to_save),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val savedVideos by repository.getSavedVideosForUser(userId).collectAsState(initial = emptyList())

    if (savedVideos.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.no_saved_videos),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 100.dp)
                .padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            items(savedVideos) { savedVideo ->
                val videoItem = savedVideo.video.toVideoItem()
                VideoCard(
                    video = videoItem,
                    onVideoClick = { onVideoClick(it) },
                    userId = userId
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}