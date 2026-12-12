package com.hossain.scenex.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class LiveMetrics(
    val rootGranted: Boolean = false,
    val cpu0Mhz: String = "--",
    val cpu4Mhz: String = "--",
    val cpu7Mhz: String = "--",
    val battTempC: String = "--",
    val currentMa: String = "--",
    val voltageV: String = "--",
    val rawDump: String = "Starting live telemetry..."
)

@Composable
fun DashboardScreen(metrics: LiveMetrics) {
    val brush = Brush.horizontalGradient(listOf(Color(0xFF102A38), Color(0xFF171E2C), Color(0xFF11241E)))
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, SceneAccent.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = SceneCard)
    ) {
        Column(modifier = Modifier.background(brush).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("SCENEX LIVE TELEMETRY", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SceneTextPrimary)
                    Text("Continuous kernel & power stream", style = MaterialTheme.typography.bodySmall, color = SceneTextMuted)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(if (metrics.rootGranted) SceneAccentGreen else SceneAccentWarn))
                    Text(if (metrics.rootGranted) "ROOT ACTIVE" else "NO ROOT", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (metrics.rootGranted) SceneAccentGreen else SceneAccentWarn)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("LITTLE / MID", "${metrics.cpu0Mhz} / ${metrics.cpu4Mhz}", "MHz", SceneAccent, Modifier.weight(1f))
                MetricTile("PRIME CORE", metrics.cpu7Mhz, "MHz", SceneAccentGreen, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("BATTERY TEMP", metrics.battTempC, "°C", SceneAccentWarn, Modifier.weight(1f))
                MetricTile("CURRENT / VOLT", "${metrics.currentMa} mA", "${metrics.voltageV} V", SceneAccent, Modifier.weight(1f))
            }
        }
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        colors = CardDefaults.cardColors(containerColor = SceneSurface)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("RAW SYSFS STREAM", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = SceneAccent)
            Text(metrics.rawDump, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, color = SceneTextPrimary)
        }
    }
}

@Composable
private fun MetricTile(label: String, value: String, unit: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(14.dp), color = SceneBg.copy(alpha = 0.78f), border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = SceneTextMuted)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = accent)
            Text(unit, style = MaterialTheme.typography.labelSmall, color = SceneTextMuted)
        }
    }
}
