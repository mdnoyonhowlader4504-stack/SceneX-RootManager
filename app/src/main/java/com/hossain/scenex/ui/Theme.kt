package com.hossain.scenex.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SceneBg = Color(0xFF0A0D12)
val SceneSurface = Color(0xFF121722)
val SceneCard = Color(0xFF171E2C)
val SceneAccent = Color(0xFF00E5FF)
val SceneAccentGreen = Color(0xFF00E676)
val SceneAccentWarn = Color(0xFFFFAB00)
val SceneTextPrimary = Color(0xFFF3F6FA)
val SceneTextMuted = Color(0xFF9AA6B8)

private val SceneDarkScheme = darkColorScheme(
    primary = SceneAccent,
    secondary = SceneAccentGreen,
    tertiary = SceneAccentWarn,
    background = SceneBg,
    surface = SceneSurface,
    surfaceVariant = SceneCard,
    onBackground = SceneTextPrimary,
    onSurface = SceneTextPrimary,
    onSurfaceVariant = SceneTextMuted
)

@Composable
fun SceneXTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SceneDarkScheme, content = content)
}
