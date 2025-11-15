package com.example.mindtube.ui.state

import com.example.mindtube.model.VideoItem

object SearchState {
    var lastSearchQuery: String = ""
    var currentVideoList: List<VideoItem> = emptyList()
    var selectedVideo: VideoItem? = null
}

