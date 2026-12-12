package com.hossain.scenex.ui

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hossain.scenex.root.SystemProbe
import com.hossain.scenex.service.SceneMonitorService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun AppRulesScreen(
    hasRoot: Boolean,
    globalMode: String,
    onGlobalModeChange: (String) -> Unit,
    notifBarEnabled: Boolean,
    onNotifBarToggle: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var statusMsg by remember { mutableStateOf("Choose global mode or assign per-app profile.") }
    val appOverrides = remember { mutableStateMapOf<String, String>() }

    val installedApps = remember {
        val pm = context.packageManager
        val flags = if (android.os.Build.VERSION.SDK_INT >= 33) {
            PackageManager.ApplicationInfoFlags.of(0L)
        } else {
            @Suppress("DEPRECATION") 0
        }
        val list = if (android.os.Build.VERSION.SDK_INT >= 33) {
            pm.getInstalledApplications(flags)
        } else {
            @Suppress("DEPRECATION") pm.getInstalledApplications(flags)
        }
        list.filter { pm.getLaunchIntentForPackage(it.packageName) != null }
            .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 || it.packageName.contains("game", true) }
            .map { pm.getApplicationLabel(it).toString() to it.packageName }
            .sortedBy { it.first.lowercase() }
            .take(35)
    }

    val modes = listOf("Powersave", "Basic", "Performance")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, SceneAccent.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = SceneCard)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("GLOBAL & PER-APP PROFILES", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SceneTextPrimary)
            Text(
                if (hasRoot) "Root ready: switch global or per-app modes." else "Preview mode: grant root for live governor writes.",
                style = MaterialTheme.typography.bodySmall,
                color = if (hasRoot) SceneAccentGreen else SceneAccentWarn
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Live Notification Bar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = SceneTextPrimary)
                    Text("Shows Temp, Battery %, FPS & CPU in bar", style = MaterialTheme.typography.bodySmall, color = SceneTextMuted)
                }
                Switch(
                    checked = notifBarEnabled,
                    onCheckedChange = { checked ->
                        onNotifBarToggle(checked)
                        if (checked) {
                            SceneMonitorService.start(context, globalMode)
                            statusMsg = "Notification bar ON"
                        } else {
                            SceneMonitorService.stop(context)
                            statusMsg = "Notification bar OFF"
                        }
                    }
                )
            }

            Text("All Apps Global Mode", style = MaterialTheme.typography.labelLarge, color = SceneAccent)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                modes.forEach { m ->
                    val active = globalMode == m
                    FilterChip(
                        selected = active,
                        onClick = {
                            onGlobalModeChange(m)
                            scope.launch(Dispatchers.IO) {
                                val res = SystemProbe.applyGovernor(m)
                                statusMsg = "All Apps → $m ($res)"
                            }
                            if (notifBarEnabled) SceneMonitorService.start(context, m)
                        },
                        label = { Text(m) }
                    )
                }
            }

            Text(statusMsg, style = MaterialTheme.typography.bodySmall, color = SceneTextPrimary)
            HorizontalDivider(color = SceneTextMuted.copy(alpha = 0.2f))
            Text("Selected Apps Override (${appOverrides.size} set)", style = MaterialTheme.typography.labelLarge, color = SceneAccentGreen)

            installedApps.forEach { (appName, pkg) ->
                val currentOverride = appOverrides[pkg] ?: globalMode
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = SceneSurface,
                    border = BorderStroke(1.dp, SceneTextMuted.copy(alpha = 0.16f))
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(appName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = SceneTextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            modes.forEach { m ->
                                val isSel = currentOverride == m
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSel) SceneAccent.copy(alpha = 0.2f) else SceneBg,
                                    border = BorderStroke(1.dp, if (isSel) SceneAccent else SceneTextMuted.copy(alpha = 0.25f)),
                                    onClick = {
                                        appOverrides[pkg] = m
                                        scope.launch(Dispatchers.IO) {
                                            val res = SystemProbe.applyGovernor(m)
                                            statusMsg = "$appName → $m ($res)"
                                        }
                                    }
                                ) {
                                    Text(
                                        text = m,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSel) SceneAccent else SceneTextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
