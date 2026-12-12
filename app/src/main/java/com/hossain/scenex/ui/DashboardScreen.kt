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
import com.hossain.scenex.root.TelemetrySnapshot

@Composable
fun DashboardScreen(metrics: TelemetrySnapshot) {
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
                    Text("Mode: ${metrics.activeGovernor}", style = MaterialTheme.typography.bodySmall, color = SceneAccent)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(if (metrics.rootGranted) SceneAccentGreen else SceneAccentWarn))
                    Text(if (metrics.rootGranted) "ROOT ACTIVE" else "NO ROOT", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (metrics.rootGranted) SceneAccentGreen else SceneAccentWarn)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Tile("CPU (LITTLE / BIG)", "${metrics.littleMhz} / ${metrics.bigMhz}", "MHz", SceneAccent, Modifier.weight(1f))
                Tile("FPS / DISPLAY", metrics.fpsText, "Live Rate", SceneAccentGreen, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Tile("THERMAL / TEMP", "${metrics.maxTempC} °C", "Peak Sensor", SceneAccentWarn, Modifier.weight(1f))
                Tile("BATTERY / CURR", metrics.batteryPct, "${metrics.currentMa} mA", SceneAccent, Modifier.weight(1f))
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
            Text("DETECTED SYSFS NODES", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = SceneAccent)
            Text(metrics.rawLog, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, color = SceneTextPrimary)
        }
    }
}

@Composable
private fun Tile(label: String, value: String, sub: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(14.dp), color = SceneBg.copy(alpha = 0.78f), border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = SceneTextMuted)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = accent)
            Text(sub, style = MaterialTheme.typography.labelSmall, color = SceneTextMuted)
        }
    }
}
