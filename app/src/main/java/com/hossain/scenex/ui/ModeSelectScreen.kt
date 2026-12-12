package com.hossain.scenex.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun ModeSelectScreen(hasRoot: Boolean) {
    var activeProfile by remember { mutableStateOf("Balanced") }
    var lastStatus by remember { mutableStateOf("Select a performance profile to apply.") }
    val scope = rememberCoroutineScope()
    val profiles = listOf(
        Triple("Powersave", "Lower clocks & thermal cap for longer battery life", "powersave"),
        Triple("Balanced", "Adaptive scheduling for daily smooth usage", "schedutil"),
        Triple("Performance", "Higher frequency floor for heavy workloads", "performance")
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, SceneAccent.copy(alpha = 0.3f)),
        colors = CardDefaults.cardColors(containerColor = SceneCard)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("PERFORMANCE PROFILES", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SceneTextPrimary)
            Text(if (hasRoot) "Root shell ready for sysfs control." else "Root not granted: preview mode active.", style = MaterialTheme.typography.bodySmall, color = if (hasRoot) SceneAccentGreen else SceneAccentWarn)
            profiles.forEach { (title, desc, gov) ->
                val selected = activeProfile == title
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) SceneAccent.copy(alpha = 0.14f) else SceneSurface,
                    border = BorderStroke(1.dp, if (selected) SceneAccent else SceneTextMuted.copy(alpha = 0.2f)),
                    onClick = {
                        activeProfile = title
                        if (!hasRoot) {
                            lastStatus = "Selected $title ($gov) — grant root to write sysfs."
                        } else {
                            scope.launch(Dispatchers.IO) {
                                val cmd = "for g in /sys/devices/system/cpu/cpufreq/policy*/scaling_governor; do [ -w \"\$g\" ] && echo $gov > \"\$g\"; done"
                                val code = runCatching {
                                    val p = Runtime.getRuntime().exec(arrayOf("su", "-c", cmd))
                                    p.waitFor()
                                }.getOrDefault(-1)
                                lastStatus = if (code == 0) "Applied $title ($gov)" else "Selected $title ($gov) — check sysfs permissions"
                            }
                        }
                    }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = if (selected) SceneAccent else SceneTextPrimary)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = SceneTextMuted)
                    }
                }
            }
            Text(lastStatus, style = MaterialTheme.typography.bodySmall, color = SceneTextPrimary)
        }
    }
}
