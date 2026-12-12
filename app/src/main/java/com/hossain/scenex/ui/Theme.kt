package com.hossain.scenex.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SceneDarkScheme = darkColorScheme(
    primary = Color(0xFF00BFA5),
    secondary = Color(0xFF2979FF),
    background = Color(0xFF0E1116),
    surface = Color(0xFF161B22),
    onPrimary = Color.Black,
    onBackground = Color(0xFFE6EDF3),
    onSurface = Color(0xFFE6EDF3)
)

@Composable
fun SceneXTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SceneDarkScheme,
        content = content
    )
}
