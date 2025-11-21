package com.example.mindtube.ui.state

import com.example.mindtube.model.VideoItem
import com.example.mindtube.network.api.VideoSearchResult

object SearchState {
    var lastSearchQuery: String = ""
    var selectedVideo: VideoItem? = null
    val videoDetailsCache = mutableMapOf<String, VideoSearchResult>()
    val videoListCache = mutableMapOf<String, List<VideoSearchResult>>()
}

