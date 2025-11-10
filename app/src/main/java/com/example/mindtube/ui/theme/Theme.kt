package com.example.mindtube.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// Define the Dark Palette
private val DarkColorScheme = darkColorScheme(
    primary = DarkSurface,
    secondary = MindTubeRed,
    onSecondary = White,
    background = DarkBackground,
    onBackground = WhiteText,
    surface = DarkSurface,
    onSurface = WhiteText,
    surfaceVariant = DarkSurface, // Used for cards and bottom sheets
    outline = DarkDivider
)

// Define the Light Palette
private val LightColorScheme = lightColorScheme(
    primary = DarkSurface,
    secondary = MindTubeRed,
    onSecondary = White,
    background = LightGrayBackground,       // Keeping main background pure white like YouTube
    onBackground = BlackText,
    surface = White,          // Surface often matches background in light mode
    onSurface = BlackText,
    surfaceVariant = LightGraySurface, // Used for search bars or grayed areas
    outline = LightGraySurface
)

@Composable
fun MindTubeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
//    val colorScheme = when {
//        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
//            val context = LocalContext.current
//            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
//        }
//
//        darkTheme -> DarkColorScheme
//        else -> LightColorScheme
//    }

    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}