package com.hossain.scenex.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SceneBg = Color(0xFF070A0F)
val SceneSurface = Color(0xFF0F141E)
val SceneCard = Color(0xFF151C2A)
val SceneAccent = Color(0xFF00E5FF)
val SceneAccentGreen = Color(0xFF00E676)
val SceneAccentWarn = Color(0xFFFFAB00)
val SceneAccentHot = Color(0xFFFF5252)
val SceneTextPrimary = Color(0xFFF5F8FC)
val SceneTextMuted = Color(0xFF8F9DB2)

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
