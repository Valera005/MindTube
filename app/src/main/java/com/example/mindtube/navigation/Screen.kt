package com.example.mindtube.navigation

sealed class Screen(val route: String) {
    object Home : Screen("Home")
    object Saved : Screen("Saved")
    object Profile : Screen("Profile")
    object VideoList : Screen("VideoList/{prompt}") {
        fun createRoute(prompt: String) = "VideoList/$prompt"
    }
    object Video : Screen("Video/{videoId}") {
        fun createRoute(videoId: String) = "Video/$videoId"
    }
}