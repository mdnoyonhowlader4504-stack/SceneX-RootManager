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
import com.hossain.scenex.root.ScenePrefs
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
    prefs: ScenePrefs,
    globalMode: String,
    onGlobalModeChange: (String) -> Unit,
    notifBarEnabled: Boolean,
    onNotifBarToggle: (Boolean) -> Unit,
    onOverridesChanged: (Int) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var statusMsg by remember { mutableStateOf("Auto-applies when target app enters foreground.") }
    val appOverrides = remember {
        mutableStateMapOf<String, String>().apply { putAll(prefs.getAllOverrides()) }
    }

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
        filtered.sortedBy { entry -> entry.label.lowercase() }.take(50)
    }

    val modes = listOf("Powersave", "Basic", "Performance")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, SceneAccent.copy(alpha = 0.35f)),
        colors = CardDefaults.cardColors(containerColor = SceneCard)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "SCENE PROFILE MANAGER",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = SceneTextPrimary
            )
            Text(
                text = if (hasRoot) "Auto foreground rule engine active (saved locally)." else "Root not granted: preview only.",
                style = MaterialTheme.typography.bodySmall,
                color = if (hasRoot) SceneAccentGreen else SceneAccentWarn
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = SceneSurface,
                border = BorderStroke(1.dp, SceneAccent.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Persistent Live Status Bar",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SceneTextPrimary
                        )
                        Text(
                            text = "450ms refresh • Temp, Bat %, FPS, CPU & App",
                            style = MaterialTheme.typography.bodySmall,
                            color = SceneTextMuted
                        )
                    }
                    Switch(
                        checked = notifBarEnabled,
                        onCheckedChange = { checked ->
                            onNotifBarToggle(checked)
                            prefs.setNotifEnabled(checked)
                            if (checked) {
                                SceneMonitorService.start(context, globalMode)
                                statusMsg = "Live Status Bar ON"
                            } else {
                                SceneMonitorService.stop(context)
                                statusMsg = "Live Status Bar OFF"
                            }
                        }
                    )
                }
            }

            Text("Default Global Mode (All Other Apps)", style = MaterialTheme.typography.labelLarge, color = SceneAccent)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (m in modes) {
                    val active = globalMode == m
                    FilterChip(
                        selected = active,
                        onClick = {
                            onGlobalModeChange(m)
                            prefs.setGlobalMode(m)
                            scope.launch(Dispatchers.IO) {
                                val res = SystemProbe.applyGovernor(m, force = true)
                                statusMsg = "Default -> $m ($res)"
                            }
                            if (notifBarEnabled) SceneMonitorService.start(context, m)
                        },
                        label = { Text(m) }
                    )
                }
            }

            Text(statusMsg, style = MaterialTheme.typography.bodySmall, color = SceneTextPrimary)
            HorizontalDivider(color = SceneTextMuted.copy(alpha = 0.2f))
            Text(
                text = "Per-App Custom Rules (" + appOverrides.size + " saved)",
                style = MaterialTheme.typography.labelLarge,
                color = SceneAccentGreen
            )

            for (app in installedApps) {
                val customMode = appOverrides[app.pkg]
                val effectiveMode = customMode ?: globalMode
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = SceneSurface,
                    border = BorderStroke(
                        1.dp,
                        if (customMode != null) SceneAccent.copy(alpha = 0.45f) else SceneTextMuted.copy(alpha = 0.14f)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = SceneTextPrimary
                            )
                            if (customMode != null) {
                                Text(
                                    text = "CUSTOM • $customMode",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SceneAccentGreen
                                )
                            } else {
                                Text(
                                    text = "DEFAULT • $globalMode",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SceneTextMuted
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (m in modes) {
                                val isSel = effectiveMode == m
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSel) SceneAccent.copy(alpha = 0.2f) else SceneBg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSel) SceneAccent else SceneTextMuted.copy(alpha = 0.25f)
                                    ),
                                    onClick = {
                                        appOverrides[app.pkg] = m
                                        prefs.setAppMode(app.pkg, m)
                                        onOverridesChanged(appOverrides.size)
                                        statusMsg = app.label + " saved as " + m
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
                            if (customMode != null) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = SceneBg,
                                    border = BorderStroke(1.dp, SceneAccentWarn.copy(alpha = 0.5f)),
                                    onClick = {
                                        appOverrides.remove(app.pkg)
                                        prefs.setAppMode(app.pkg, null)
                                        onOverridesChanged(appOverrides.size)
                                        statusMsg = app.label + " reset to Default"
                                    }
                                ) {
                                    Text(
                                        text = "Reset",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SceneAccentWarn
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
