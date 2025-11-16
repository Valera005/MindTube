package com.example.mindtube.network.api

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface InvidiousApiService {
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

    @GET("api/v1/videos/{id}")
    suspend fun getVideoDetails(
        @Path("id") videoId: String
    ): VideoSearchResult
}

