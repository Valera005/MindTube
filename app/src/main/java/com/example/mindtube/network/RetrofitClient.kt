package com.example.mindtube.network

import com.example.mindtube.network.api.InvidiousApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val INDIVIDIOUS_BASE_URL = "https://inv.perditum.com/"

    val youtubeApi: InvidiousApiService = Retrofit.Builder()
        .baseUrl(INDIVIDIOUS_BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(InvidiousApiService::class.java)

}

