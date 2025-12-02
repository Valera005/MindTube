package com.example.mindtube.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.example.mindtube.R
import com.example.mindtube.data.database.VideoRepository
import com.example.mindtube.model.VideoItem
import com.example.mindtube.ui.screens.formatViewCount
import java.util.concurrent.TimeUnit
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.launch

@Composable
fun VideoCard(
    video: VideoItem,
    onVideoClick: (String) -> Unit,
    userId: Long? = null
) {
    val context = LocalContext.current
    val repository = VideoRepository.getInstance(context)
    val scope = rememberCoroutineScope()

    val isSaved by if (userId != null) {
        repository.isVideoSaved(userId, video.videoId).collectAsState(initial = false)
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onVideoClick(video.videoId) }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AsyncImage(
                    model = video.thumbnail.url,
                    contentDescription = stringResource(R.string.video_thumbnail, video.title),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .background(
                            Color.Black.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = formatVideoLength(video.lengthSeconds),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                if (video.author != null) {
                    AsyncImage(
                        model = video.author.thumbnail.url,
                        contentDescription = stringResource(R.string.channel, video.author.author),
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary)
                    ) {
                        Text(
                            text = video.description?.take(1)?.uppercase() ?: "A",
                            color = MaterialTheme.colorScheme.onSecondary,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = MaterialTheme.typography.titleMedium.lineHeight
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val channelName = video.author?.author ?: stringResource(R.string.unknown_channel)
                    val views = formatViewCount(video.viewCount)
                    val publishedText = formatPublishedDate(video.published)

                    Text(
                        text = "$channelName • $views • $publishedText",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }

                if (userId != null) {
                    IconButton(
                        onClick = {
                            scope.launch {
                                if (isSaved) {
                                    repository.unsaveVideo(userId, video.videoId)
                                } else {
                                    repository.saveVideo(userId, video)
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = if (isSaved) stringResource(R.string.unsave_video) else stringResource(R.string.save_video),
                            tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun formatVideoLength(lengthSeconds: Int): String {
    val minutes = lengthSeconds / 60
    val seconds = lengthSeconds % 60
    return String.format("%d:%02d", minutes, seconds)
}

@Composable
fun formatPublishedDate(publishedTimestamp: Long): String {
    val nowSeconds = System.currentTimeMillis() / 1000
    val diffSeconds = nowSeconds - publishedTimestamp
    
    val minutes = diffSeconds / 60
    val hours = diffSeconds / 3600
    val days = diffSeconds / 86400
    val weeks = days / 7
    val months = days / 30
    val years = days / 365
    
    return when {
        diffSeconds < 60 -> stringResource(R.string.just_now)
        minutes < 60 -> if (minutes == 1L) 
            stringResource(R.string.minute_ago, minutes.toInt())
        else 
            stringResource(R.string.minutes_ago, minutes.toInt())
        hours < 24 -> if (hours == 1L)
            stringResource(R.string.hour_ago, hours.toInt())
        else
            stringResource(R.string.hours_ago, hours.toInt())
        days < 7 -> if (days == 1L)
            stringResource(R.string.day_ago, days.toInt())
        else
            stringResource(R.string.days_ago, days.toInt())
        weeks < 4 -> if (weeks == 1L)
            stringResource(R.string.week_ago, weeks.toInt())
        else
            stringResource(R.string.weeks_ago, weeks.toInt())
        months < 12 -> if (months == 1L)
            stringResource(R.string.month_ago, months.toInt())
        else
            stringResource(R.string.months_ago, months.toInt())
        else -> if (years == 1L)
            stringResource(R.string.year_ago, years.toInt())
        else
            stringResource(R.string.years_ago, years.toInt())
    }
}