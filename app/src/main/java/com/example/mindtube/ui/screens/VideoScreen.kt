package com.example.mindtube.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.mindtube.R
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.mindtube.data.database.VideoRepository
import com.example.mindtube.model.VideoItem
import com.example.mindtube.network.RetrofitClient
import com.example.mindtube.network.api.toVideoCardItem
import com.example.mindtube.sensor.rememberAccelerometerState
import com.example.mindtube.ui.components.formatPublishedDate
import com.example.mindtube.ui.screens.formatViewCount
import com.example.mindtube.ui.state.SearchState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VideoScreen(
    videoId: String,
    fallbackVideoItem: VideoItem? = null,
    modifier: Modifier = Modifier,
    userId: Long? = null
) {
    val context = LocalContext.current
    val repository = VideoRepository.getInstance(context)
    val scope = rememberCoroutineScope()
    
    var video by remember(videoId) { mutableStateOf<VideoItem?>(fallbackVideoItem) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var watchHistoryAdded by remember(videoId) { mutableStateOf(false) }

    // Separate LaunchedEffect for adding to watch history
    // This runs whenever video or userId changes, but only once per videoId
    LaunchedEffect(video, userId) {
        val videoToAdd = video
        if (videoToAdd != null && userId != null && !watchHistoryAdded) {
            try {
                withContext(Dispatchers.IO) {
                    Log.d("VideoScreen", "Adding video ${videoToAdd.videoId} to watch history for user $userId")
                    repository.addToWatchHistory(userId, videoToAdd)
                    Log.d("VideoScreen", "Successfully added video ${videoToAdd.videoId} to watch history")
                }
                watchHistoryAdded = true
            } catch (e: Exception) {
                Log.e("VideoScreen", "Failed to add video ${videoToAdd.videoId} to watch history", e)
            }
        } else {
            if (videoToAdd == null) {
                Log.d("VideoScreen", "Video is null, cannot add to watch history")
            }
            if (userId == null) {
                Log.d("VideoScreen", "UserId is null, cannot add to watch history")
            }
        }
    }

    LaunchedEffect(videoId) {
        watchHistoryAdded = false // Reset when videoId changes
        val cached = SearchState.videoDetailsCache[videoId]
        if (cached != null) {
            val cachedVideo = cached.toVideoCardItem()
            video = cachedVideo
            return@LaunchedEffect
        }

        isLoading = true
        errorMessage = null
        try {
            val videoDetails = withContext(Dispatchers.IO) {
                RetrofitClient.youtubeApi.getVideoDetails(videoId)
            }
            SearchState.videoDetailsCache[videoId] = videoDetails
            val loadedVideo = videoDetails.toVideoCardItem()
            video = loadedVideo
        } catch (e: Exception) {
            errorMessage = "Failed to load video: ${e.message ?: ""}"
            Log.e("VideoScreen", "Error loading video", e)
            if (video == null && fallbackVideoItem != null) {
                video = fallbackVideoItem
                errorMessage = null
            }
        } finally {
            isLoading = false
        }
    }

    if (isLoading && video == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    if (video == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val displayError = if (errorMessage?.startsWith("Failed to load video:") == true) {
                val errorDetail = errorMessage?.substringAfter("Failed to load video: ") ?: ""
                stringResource(R.string.failed_to_load_video, errorDetail)
            } else {
                errorMessage ?: stringResource(R.string.video_not_found)
            }
            Text(
                text = displayError,
                color = MaterialTheme.colorScheme.error
            )
        }
        return
    }

    val videoItem = video!!
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isFaceDown = rememberAccelerometerState()
    
    val isSaved by if (userId != null) {
        repository.isVideoSaved(userId, videoItem.videoId).collectAsState(initial = false)
    } else {
        remember { mutableStateOf(false) }
    }

    if (isLandscape) {
        Row(
            modifier = modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                YoutubePlayerWeb4(videoId, Modifier.fillMaxSize(), isFaceDown = isFaceDown)
            }

            Column(
                modifier = Modifier
                    .width(320.dp)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Text(
                    text = videoItem.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .then(
                            if (userId != null) {
                                Modifier.pointerInput(userId, isSaved) {
                                    detectTapGestures(
                                        onDoubleTap = {
                                            scope.launch {
                                                if (isSaved) {
                                                    repository.unsaveVideo(userId, videoItem.videoId)
                                                } else {
                                                    repository.saveVideo(userId, videoItem)
                                                }
                                            }
                                        }
                                    )
                                }
                            } else {
                                Modifier
                            }
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = videoItem.author.thumbnail.url,
                        contentDescription = stringResource(
                            R.string.channel,
                            videoItem.author.author
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = videoItem.author.author,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        val views = formatViewCount(videoItem.viewCount)
                        val publishedText = formatPublishedDate(videoItem.published)

                        Text(
                            text = "$views • $publishedText",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                    
                    if (userId != null) {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    if (isSaved) {
                                        repository.unsaveVideo(userId, videoItem.videoId)
                                    } else {
                                        repository.saveVideo(userId, videoItem)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = if (isSaved) stringResource(R.string.unsave_video) else stringResource(R.string.save_video),
                                tint = if (isSaved) Color.Yellow else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (!videoItem.description.isNullOrBlank()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        thickness = DividerDefaults.Thickness,
                        color = DividerDefaults.color
                    )

                    Text(
                        text = stringResource(R.string.description),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = videoItem.description ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                    )
                }
            }
        }
    } else {
        Column(
            modifier = modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                YoutubePlayerWeb4(videoId, Modifier.fillMaxSize(), isFaceDown = isFaceDown)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Text(
                    text = videoItem.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .then(
                            if (userId != null) {
                                Modifier.pointerInput(userId, isSaved) {
                                    detectTapGestures(
                                        onDoubleTap = {
                                            scope.launch {
                                                if (isSaved) {
                                                    repository.unsaveVideo(userId, videoItem.videoId)
                                                } else {
                                                    repository.saveVideo(userId, videoItem)
                                                }
                                            }
                                        }
                                    )
                                }
                            } else {
                                Modifier
                            }
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = videoItem.author.thumbnail.url,
                        contentDescription = stringResource(
                            R.string.channel,
                            videoItem.author.author
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = videoItem.author.author,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        val views = formatViewCount(videoItem.viewCount)
                        val publishedText = formatPublishedDate(videoItem.published)

                        Text(
                            text = "$views • $publishedText",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                    
                    if (userId != null) {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    if (isSaved) {
                                        repository.unsaveVideo(userId, videoItem.videoId)
                                    } else {
                                        repository.saveVideo(userId, videoItem)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = if (isSaved) stringResource(R.string.unsave_video) else stringResource(R.string.save_video),
                                tint = if (isSaved) Color.Yellow else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (!videoItem.description.isNullOrBlank()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        thickness = DividerDefaults.Thickness,
                        color = DividerDefaults.color
                    )

                    Text(
                        text = stringResource(R.string.description),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = videoItem.description ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                    )
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YoutubePlayerWeb4(
    videoId: String, // e.g., "JfinxytTYFQ"
    modifier: Modifier = Modifier,
    isFaceDown: Boolean = false
) {
    val backgroundColor = MaterialTheme.colorScheme.background
    val rgb = (backgroundColor.value.toInt() and 0x00FFFFFF)
    val backgroundColorHex = String.format("#%06X", rgb)

    val context = LocalContext.current
    val view = LocalView.current
    val window = (context as? ComponentActivity)?.window
    var fullscreenView: View? by remember { mutableStateOf(null) }
    var customViewCallback: WebChromeClient.CustomViewCallback? by remember { mutableStateOf(null) }
    var isFullscreen by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val windowInfo = LocalWindowInfo.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    
    val iframeHeightPx = if (isLandscape) {
        val containerWidthPx = windowInfo.containerSize.height
        (containerWidthPx / 5.7f).toInt()
    } else {
        val containerHeightPx = windowInfo.containerSize.height
        (containerHeightPx / 11).toInt()
    }

    Log.d("VideoScreen", "YoutubePlayerWeb4 height: $iframeHeightPx")

    val html =
        """<iframe id="youtube-player" style="backgroundColor: $backgroundColorHex; margin: 0; padding: 0; border: none;" width="100%" height="${iframeHeightPx}px" src="https://www.youtube.com/embed/$videoId?enablejsapi=1" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin" allowfullscreen></iframe>
    """.trimIndent()

    // Pause video when face down is detected
    LaunchedEffect(isFaceDown) {
        if (isFaceDown && webViewRef != null) {
            val pauseScript = """
                (function() {
                    try {
                        var iframe = document.getElementById('youtube-player');
                        if (iframe && iframe.contentWindow) {
                            iframe.contentWindow.postMessage('{"event":"command","func":"pauseVideo","args":""}', 'https://www.youtube.com');
                        }
                    } catch(e) {
                        console.error('Error pausing video:', e);
                    }
                })();
            """.trimIndent()
            webViewRef?.evaluateJavascript(pauseScript, null)
            Log.d("YoutubePlayerWeb4", "Paused video due to face down detection")
        }
    }

    DisposableEffect(isFullscreen) {
        window?.let { w ->
            val insetsController = WindowInsetsControllerCompat(w, view)
            if (isFullscreen) {
                insetsController.hide(WindowInsetsCompat.Type.systemBars())
                insetsController.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                w.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
            } else {
                insetsController.show(WindowInsetsCompat.Type.systemBars())
                w.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
            }
        }
        onDispose { }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (isFullscreen) {
                fullscreenView?.let { view ->
                    val decorView = window?.decorView as? ViewGroup
                    decorView?.removeView(view)
                }
                customViewCallback?.onCustomViewHidden()
                fullscreenView = null
                customViewCallback = null
                window?.let { w ->
                    val insetsController = WindowInsetsControllerCompat(w, view)
                    insetsController.show(WindowInsetsCompat.Type.systemBars())
                    w.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                val webView = WebView(ctx).apply {
                    setBackgroundColor(android.graphics.Color.parseColor(backgroundColorHex))

                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadsImagesAutomatically = true
                    settings.mediaPlaybackRequiresUserGesture = false
//                    settings.loadWithOverviewMode = true
//                    settings.useWideViewPort = true

                    webViewRef = this

                    webChromeClient = object : WebChromeClient() {
                        override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                            if (view != null && callback != null) {
                                fullscreenView = view
                                customViewCallback = callback
                                isFullscreen = true

                                val decorView = window?.decorView as? ViewGroup
                                decorView?.addView(
                                    view,
                                    FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                )
                            }
                        }

                        override fun onHideCustomView() {
                            fullscreenView?.let { view ->
                                val decorView = window?.decorView as? ViewGroup
                                decorView?.removeView(view)
                                customViewCallback?.onCustomViewHidden()
                                fullscreenView = null
                                customViewCallback = null
                                isFullscreen = false
                            }
                        }
                    }

                    webViewClient = WebViewClient()

                    loadDataWithBaseURL(
                        "https://www.make.com",
                        html,
                        "text/html",
                        "utf-8",
                        null
                    )
                }
                webView
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}


