package com.example.mindtube.network

import com.example.mindtube.model.Thumbnail
import com.example.mindtube.model.VideoItem
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

private const val BASE_URL = "https://yewtu.be"

object YouTubeApi {

    val videos = listOf<VideoItem>(
        VideoItem(
            "video", "Python Full Course for Beginners [2025]",
            "K5KVEU3aaeQ", 4333108L,
            listOf(Thumbnail(1280, 720, "https://yewtu.be/vi/K5KVEU3aaeQ/maxresdefault.jpg", null)),
            "Programming with Mosh", null
        ),
        VideoItem(
            "video", "Python Full Course for Beginners [2025]",
            "K5KVEU3aaeQ", 4333108L,
            listOf(Thumbnail(1280, 720, "https://yewtu.be/vi/K5KVEU3aaeQ/maxresdefault.jpg", null)),
            "Programming with Mosh", null
        ),
        VideoItem(
            "video", "Python Full Course for Beginners [2025]",
            "K5KVEU3aaeQ", 4333108L,
            listOf(Thumbnail(1280, 720, "https://yewtu.be/vi/K5KVEU3aaeQ/maxresdefault.jpg", null)),
            "Programming with Mosh", null
        ),
        VideoItem(
            "video", "Python Full Course for Beginners [2025]",
            "K5KVEU3aaeQ", 4333108L,
            listOf(Thumbnail(1280, 720, "https://yewtu.be/vi/K5KVEU3aaeQ/maxresdefault.jpg", null)),
            "Programming with Mosh", null
        ),
        VideoItem(
            "video", "Python Full Course for Beginners [2025]",
            "K5KVEU3aaeQ", 4333108L,
            listOf(Thumbnail(1280, 720, "https://yewtu.be/vi/K5KVEU3aaeQ/maxresdefault.jpg", null)),
            "Programming with Mosh", null
        ),
    );


    fun searchVideos(query: String): List<VideoItem> {

        return videos;
    }

    // This function must be suspended because it performs blocking network I/O
//   suspend fun searchVideos(query: String): List<VideoItem> {
////
////        // 1. Construct the complete URL for the search query
////        val encodedQuery = java.net.URLEncoder.encode(query, "UTF-8")
////        val fullUrlString = "$BASE_URL/api/v1/search?q=$encodedQuery&type=video&sort=relevance"
////        val url = URL(fullUrlString)
////
////        // 2. Wrap the blocking call in withContext(Dispatchers.IO)
////        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
////
////            var connection: HttpURLConnection? = null
////            try {
////                // Open the connection
////                connection = url.openConnection() as HttpURLConnection
////                connection.requestMethod = "GET"
////
////                // Read the response stream
////                val responseCode = connection.responseCode
////                if (responseCode == HttpURLConnection.HTTP_OK) {
////                    val reader = BufferedReader(InputStreamReader(connection.inputStream))
////                    val response = reader.readText()
////
////                    // 3. Parse the JSON (This is the tricky part)
////                    return@withContext parseJson(response)
////
////                } else {
////                    throw Exception("HTTP Error: $responseCode")
////                }
////            } finally {
////                connection?.disconnect()
////            }
////        }
////    }
}