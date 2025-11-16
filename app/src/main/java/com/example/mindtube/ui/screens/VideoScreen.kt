package com.example.mindtube.ui.screens

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.util.Log
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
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
import com.example.mindtube.model.VideoItem
import com.example.mindtube.network.RetrofitClient
import com.example.mindtube.network.api.toVideoCardItem
import com.example.mindtube.ui.components.formatPublishedDate
import com.example.mindtube.ui.screens.formatViewCount
import com.example.mindtube.ui.state.SearchState
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VideoScreen(
    videoId: String,
    modifier: Modifier = Modifier
) {
    var video by remember(videoId) { mutableStateOf<VideoItem?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(videoId) {
        val cached = SearchState.videoDetailsCache[videoId]
        if (cached != null) {
            video = cached.toVideoCardItem()
            return@LaunchedEffect
        }

        isLoading = true
        errorMessage = null
        try {
            val videoDetails = withContext(Dispatchers.IO) {
                RetrofitClient.youtubeApi.getVideoDetails(videoId)
            }
            SearchState.videoDetailsCache[videoId] = videoDetails
            video = videoDetails.toVideoCardItem()
        } catch (e: Exception) {
            errorMessage = "Failed to load video: ${e.message ?: ""}"
            Log.e("VideoScreen", "Error loading video", e)
        } finally {
            isLoading = false
        }
    }

    if (isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    if (errorMessage != null || video == null) {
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

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {

            YouTubeWebPlayer2(videoId, modifier.fillMaxSize())
        }


        Column(
            modifier = Modifier
                .fillMaxWidth()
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
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = videoItem.author.thumbnail.url,
                    contentDescription = stringResource(R.string.channel, videoItem.author.author),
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

/**
 * A reusable Jetpack Compose wrapper for the Android YouTube Player.
 * * Features:
 * - Automatically handles Lifecycle (pauses when app backgrounded).
 * - clean state management.
 * - Rounded corners for aesthetics.
 */
@Composable
fun YouTubePlayerScreen(
    videoId: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // We keep track of the initialization state to prevent reloading on recompositions
    var isPlayerReady by remember { mutableStateOf(false) }

    // Create the YouTubePlayerView programmatically
    val youTubePlayerView = remember {
        YouTubePlayerView(context).apply {
            // Add the lifecycle observer to automatically handle pause/resume
            lifecycleOwner.lifecycle.addObserver(this)

            addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
                override fun onReady(youTubePlayer: YouTubePlayer) {
                    isPlayerReady = true
                    // loadVideo loads and plays.
                    // cueVideo just loads the thumbnail and waits for user input.
                    youTubePlayer.loadVideo(videoId, 0f)
                }
            })
        }
    }

    // Ensure we clean up the lifecycle observer when this composable is removed
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_DESTROY) {
                // The library handles release() internally if the lifecycle is observed,
                // but explicit cleanup is good practice.
                youTubePlayerView.release()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            // If the View is detached from the composition, we release it
            youTubePlayerView.release()
        }
    }

    // Render the View
    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clip(RoundedCornerShape(16.dp)), // Adds nice rounded corners
        factory = { youTubePlayerView }
    )
}


val html = """
    <!DOCTYPE html>
    <html>
    <body style="margin:0; padding:0; background:black;">

    <div id="player"></div>

    <script>
        var tag = document.createElement('script');
        tag.src = "https://www.youtube.com/iframe_api";
        var firstScriptTag = document.getElementsByTagName('script')[0];
        firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

        var player;

        function onYouTubeIframeAPIReady() {
            player = new YT.Player('player', {
                height: '100%',
                width: '100%',
                videoId: '%VIDEO_ID%',
                playerVars: {
                    'autoplay': 0,
                    'controls': 1,
                    'modestbranding': 1,
                    'playsinline': 1
                },
                events: {
                    'onReady': onPlayerReady
                }
            });
        }

        function onPlayerReady(event) {
            // Player is ready
        }
    </script>
    </body>
    </html>
""".trimIndent()


@Composable
fun YouTubeWebPlayer(
    videoId: String,
    modifier: Modifier = Modifier
) {
    val htmlContent = remember(videoId) {
        html.replace("%VIDEO_ID%", videoId)
    }

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.loadsImagesAutomatically = true
                settings.mediaPlaybackRequiresUserGesture = false

                webChromeClient = WebChromeClient()
                webViewClient = WebViewClient()

                loadDataWithBaseURL(
                    "https://www.youtube.com",
                    htmlContent,
                    "text/html",
                    "UTF-8",
                    null
                )
            }
        }
    )
}


@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeWebPlayer2(
    videoId: String,
    modifier: Modifier = Modifier
) {
    val embedUrl = "https://inv.perditum.com/embed/${videoId}"
//    val embedUrl = "https://www.youtube.com/embed/${videoId}"

    Log.d("VideoScreen", "Loading video: $embedUrl")

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        url: String?
                    ): Boolean {
                        return false
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        Log.d("VideoScreen", "Page finished loading: $url")
                    }

                    override fun onReceivedError(
                        view: WebView?,
                        errorCode: Int,
                        description: String?,
                        failingUrl: String?
                    ) {
                        super.onReceivedError(view, errorCode, description, failingUrl)
                        Log.e("VideoScreen", "WebView error: $errorCode - $description - $failingUrl")
                    }
                }
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    setSupportZoom(false)
                    builtInZoomControls = false
                    displayZoomControls = false
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    mediaPlaybackRequiresUserGesture = false
                    allowFileAccess = true
                    allowContentAccess = true
                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    javaScriptCanOpenWindowsAutomatically = true
                    setSupportMultipleWindows(false)
                    loadsImagesAutomatically = true
                    blockNetworkImage = false
                    blockNetworkLoads = false
                }
                loadUrl(embedUrl)
            }
        },
        modifier = modifier.fillMaxSize()
    )
}

