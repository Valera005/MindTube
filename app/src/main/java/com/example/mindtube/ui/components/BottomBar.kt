package com.example.mindtube.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.mindtube.R
import com.example.mindtube.navigation.Screen

@Composable
fun BottomBar(
    navController : NavController,
    modifier : Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        NavigationBarItem(
            selected = currentRoute == Screen.Home.route,
            onClick = { navController.navigate(Screen.Home.route) },
            icon = { Icon(Icons.Default.Home, contentDescription = stringResource(R.string.home_screen)) },
            label = { Text(stringResource(R.string.home)) },
        )

        NavigationBarItem(
            selected = currentRoute == Screen.Saved.route,
            onClick = { navController.navigate(Screen.Saved.route) },
            icon = { Icon(Icons.Default.Star, contentDescription = stringResource(R.string.saved_videos)) },
            label = { Text(stringResource(R.string.saved)) },
        )

        NavigationBarItem(
            selected = currentRoute == Screen.Profile.route,
            onClick = { navController.navigate(Screen.Profile.route) },
            icon = { Icon(Icons.Default.Person, contentDescription = stringResource(R.string.profile)) },
            label = { Text(stringResource(R.string.profile)) },
        )
    }
}