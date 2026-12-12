package com.hossain.scenex.ui

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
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

data class AppEntry(
    val label: String,
    val pkg: String
)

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

    val installedApps: List<AppEntry> = remember(context) {
        val pm: PackageManager = context.packageManager
        val rawApps: List<ApplicationInfo> = if (Build.VERSION.SDK_INT >= 33) {
            pm.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.getInstalledApplications(0)
        }
        val filtered = ArrayList<AppEntry>()
        for (info in rawApps) {
            val hasLaunch = pm.getLaunchIntentForPackage(info.packageName) != null
            val isUserApp = (info.flags and ApplicationInfo.FLAG_SYSTEM) == 0
            val isGame = info.packageName.contains("game", ignoreCase = true)
            if (hasLaunch && (isUserApp || isGame)) {
                val name = pm.getApplicationLabel(info).toString()
                filtered.add(AppEntry(label = name, pkg = info.packageName))
            }
        }
        filtered.sortedBy { entry -> entry.label.lowercase() }.take(35)
    }

    val modes = listOf("Powersave", "Basic", "Performance")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, SceneAccent.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = SceneCard)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "GLOBAL & PER-APP PROFILES",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SceneTextPrimary
            )
            Text(
                text = if (hasRoot) "Root ready: switch global or per-app modes." else "Preview mode: grant root for live governor writes.",
                style = MaterialTheme.typography.bodySmall,
                color = if (hasRoot) SceneAccentGreen else SceneAccentWarn
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Live Notification Bar",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SceneTextPrimary
                    )
                    Text(
                        text = "Shows Temp, Battery %, FPS & CPU in bar",
                        style = MaterialTheme.typography.bodySmall,
                        color = SceneTextMuted
                    )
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
                for (m in modes) {
                    val active = globalMode == m
                    FilterChip(
                        selected = active,
                        onClick = {
                            onGlobalModeChange(m)
                            scope.launch(Dispatchers.IO) {
                                val res = SystemProbe.applyGovernor(m)
                                statusMsg = "All Apps -> $m ($res)"
                            }
                            if (notifBarEnabled) SceneMonitorService.start(context, m)
                        },
                        label = { Text(m) }
                    )
                }
            }

            Text(statusMsg, style = MaterialTheme.typography.bodySmall, color = SceneTextPrimary)
            HorizontalDivider(color = SceneTextMuted.copy(alpha = 0.2f))
            Text("Selected Apps Override (" + appOverrides.size + " set)", style = MaterialTheme.typography.labelLarge, color = SceneAccentGreen)

            for (app in installedApps) {
                val currentOverride = appOverrides[app.pkg] ?: globalMode
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = SceneSurface,
                    border = BorderStroke(1.dp, SceneTextMuted.copy(alpha = 0.16f))
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(app.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = SceneTextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (m in modes) {
                                val isSel = currentOverride == m
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSel) SceneAccent.copy(alpha = 0.2f) else SceneBg,
                                    border = BorderStroke(1.dp, if (isSel) SceneAccent else SceneTextMuted.copy(alpha = 0.25f)),
                                    onClick = {
                                        appOverrides[app.pkg] = m
                                        scope.launch(Dispatchers.IO) {
                                            val res = SystemProbe.applyGovernor(m)
                                            statusMsg = app.label + " -> " + m + " (" + res + ")"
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
