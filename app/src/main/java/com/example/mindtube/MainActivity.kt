package com.example.mindtube

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHost
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mindtube.navigation.Screen
import com.example.mindtube.ui.components.BottomBar
import com.example.mindtube.ui.screens.HomeScreen
import com.example.mindtube.ui.screens.ProfileScreen
import com.example.mindtube.ui.screens.SavedScreen
import com.example.mindtube.ui.screens.VideoListScreen
import com.example.mindtube.model.VideoItem
import com.example.mindtube.ui.screens.VideoScreen
import com.example.mindtube.ui.state.SearchState
import com.example.mindtube.ui.theme.MindTubeTheme
import com.example.mindtube.sensor.rememberLightSensorState
import com.example.mindtube.data.database.UserEntity
@ExperimentalMaterial3Api
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isLowLight = rememberLightSensorState()
            val shouldUseDarkMode = isLowLight || isSystemInDarkTheme()
            
            MindTubeTheme(darkTheme = shouldUseDarkMode) {
                MainScreen()
            }
        }
    }
}

@Composable
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@ExperimentalMaterial3Api
fun MainScreen() {
    val navController = rememberNavController()
    var currentUser by remember { mutableStateOf<UserEntity?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BottomBar(navController)
        },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "MindTube", color = MaterialTheme.colorScheme.secondary, fontSize = 36.sp,
                        style = MaterialTheme.typography.displayLarge.copy(
                            // 2. You use the fontWeight property
                            fontWeight = FontWeight.Bold
                        ),
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    // Uses your defined surface color (subtle gray)
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route
        )
        {
            composable(Screen.Home.route) { 
                HomeScreen(
                    initialSearchQuery = SearchState.lastSearchQuery,
                    onSearchAction = { prompt ->
                        SearchState.lastSearchQuery = prompt
                        navController.navigate(Screen.VideoList.createRoute(prompt))
                    }
                )
            }
            composable(Screen.Saved.route) {
                SavedScreen(
                    userId = currentUser?.id,
                    onVideoClick = { videoId ->
                        navController.navigate(Screen.Video.createRoute(videoId))
                    },
                    paddingValues = paddingValues
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    currentUser = currentUser,
                    onLoginSuccess = { user ->
                        currentUser = user
                    },
                    onLogout = {
                        currentUser = null
                    },
                    paddingValues = paddingValues,
                    onVideoClick = { videoId ->
                        navController.navigate(Screen.Video.createRoute(videoId))
                    }
                )
            }

            // Add the new destination for the Video List
            composable(
                route = Screen.VideoList.route,
                // Define the arguments it expects
                arguments = listOf(navArgument("prompt") { type = NavType.StringType })
            ) { backStackEntry ->
                // 1. Extract the prompt passed from Home
                val prompt = backStackEntry.arguments?.getString("prompt") ?: ""

                // 2. Render the VideoListScreen
                VideoListScreen(
                    prompt = prompt,
                    onVideoClick = { video ->
                        SearchState.selectedVideo = video
                        navController.navigate(Screen.Video.createRoute(video.videoId))
                    },
                    onSearchAction = { newPrompt ->
                        SearchState.lastSearchQuery = newPrompt
                        navController.navigate(Screen.VideoList.createRoute(newPrompt))
                    },
                    paddingValues = paddingValues,
                    userId = currentUser?.id
                )
            }

            composable(
                route = Screen.Video.route,
                arguments = listOf(navArgument("videoId") { type = NavType.StringType })
            ) { backStackEntry ->
                val videoId = backStackEntry.arguments?.getString("videoId") ?: ""
                val fallbackVideo = SearchState.selectedVideo
                VideoScreen(
                    videoId = videoId,
                    fallbackVideoItem = fallbackVideo,
                    modifier = Modifier.padding(paddingValues),
                    userId = currentUser?.id
                )
            }
        }

    }
}


@Preview(showBackground = true)
@Composable
@ExperimentalMaterial3Api
fun GreetingPreview() {
    MindTubeTheme {
        MainScreen()
    }
}