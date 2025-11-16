package com.example.mindtube.ui.state

import com.example.mindtube.network.api.VideoSearchResult

object SearchState {
    var lastSearchQuery: String = ""
    val videoDetailsCache = mutableMapOf<String, VideoSearchResult>()
    val videoListCache = mutableMapOf<String, List<VideoSearchResult>>()
}

