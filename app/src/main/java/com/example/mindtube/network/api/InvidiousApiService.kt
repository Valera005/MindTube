package com.example.mindtube.network.api

import retrofit2.http.GET
import retrofit2.http.Query


interface InvidiousApiService {
    /**
     * Search for videos, playlists, channels, or hashtags
     * 
     * @param q Search query string
     * @param page Page number (optional)
     * @param sort Sort order: "relevance", "rating", "date", "views" (optional)
     * @param date Date filter: "hour", "today", "week", "month", "year" (optional)
     * @param duration Duration filter: "short", "long", "medium" (optional)
     * @param type Type filter: "video", "playlist", "channel", "movie", "show", "all" (optional, default: "all")
     * @param features Comma-separated features: "hd", "subtitles", "creative_commons", "3d", "live", "purchased", "4k", "360", "location", "hdr", "vr180" (optional)
     * @param region ISO 3166 country code (optional, default: "US")
     * @return List of JsonElement representing search results (can be VideoSearchResult, PlaylistSearchResult, ChannelSearchResult, or HashtagSearchResult)
     */
    @GET("api/v1/search")
    suspend fun search(
        @Query("q") q: String,
        @Query("page") page: Int? = null,
        @Query("sort") sort: String? = null,
        @Query("date") date: String? = null,
        @Query("duration") duration: String? = null,
        @Query("type") type: String? = null,
        @Query("features") features: String? = null,
        @Query("region") region: String? = null
    ): List<VideoSearchResult>
}

