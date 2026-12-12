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
fun DashboardScreen(metrics: TelemetrySnapshot, savedOverridesCount: Int) {
    val brush = Brush.horizontalGradient(
        listOf(Color(0xFF0C2233), Color(0xFF151C2A), Color(0xFF0E261F))
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, SceneAccent.copy(alpha = 0.4f)),
        colors = CardDefaults.cardColors(containerColor = SceneCard)
    ) {
        Column(
            modifier = Modifier.background(brush).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SCENEX PRO ENGINE",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = SceneTextPrimary
                    )
                    Text(
                        text = "Mode: ${metrics.activeGovernor} • App: ${metrics.foregroundPkg.substringAfterLast('.')}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SceneAccent
                    )
                }
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = SceneBg.copy(alpha = 0.85f),
                    border = BorderStroke(
                        1.dp,
                        if (metrics.rootGranted) SceneAccentGreen else SceneAccentWarn
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (metrics.rootGranted) SceneAccentGreen else SceneAccentWarn)
                        )
                        Text(
                            text = if (metrics.rootGranted) "ROOT" else "USER",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (metrics.rootGranted) SceneAccentGreen else SceneAccentWarn
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Tile("CPU FREQ", "${metrics.littleMhz} / ${metrics.bigMhz}", "Little / Big MHz", SceneAccent, Modifier.weight(1f))
                Tile("DISPLAY / FPS", metrics.fpsText, "Live Output", SceneAccentGreen, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Tile("THERMAL", "${metrics.maxTempC} °C", "Peak Sensor", SceneAccentHot, Modifier.weight(1f))
                Tile("BATTERY", metrics.batteryPct, "${metrics.currentMa} mA", SceneAccentWarn, Modifier.weight(1f))
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = SceneBg.copy(alpha = 0.75f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Saved Per-App Rules", style = MaterialTheme.typography.bodySmall, color = SceneTextMuted)
                    Text("$savedOverridesCount apps", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = SceneAccentGreen)
                }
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
            Text("KERNEL & SENSOR STREAM", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = SceneAccent)
            Text(metrics.rawLog, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, color = SceneTextPrimary)
        }
    }
}

@Composable
private fun Tile(label: String, value: String, sub: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SceneBg.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = SceneTextMuted)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = accent)
            Text(sub, style = MaterialTheme.typography.labelSmall, color = SceneTextMuted)
        }
    }
}
