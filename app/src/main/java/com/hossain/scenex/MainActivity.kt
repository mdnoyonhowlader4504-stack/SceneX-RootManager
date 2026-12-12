package com.hossain.scenex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hossain.scenex.root.RootShell
import com.hossain.scenex.ui.*
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { SceneXTheme { SceneXApp() } }
    }
}

private fun readNode(path: String): String = runCatching {
    val f = File(path)
    if (f.exists() && f.canRead()) f.readText().trim() else "N/A"
}.getOrDefault("N/A")

private fun khzToMhz(raw: String): String = ((raw.trim().toLongOrNull() ?: 0L).takeIf { it > 0L }?.div(1000L))?.toString() ?: "--"
private fun deciCToC(raw: String): String = raw.trim().toIntOrNull()?.let { String.format("%.1f", it / 10.0) } ?: "--"
private fun uaToMa(raw: String): String = raw.trim().toLongOrNull()?.div(1000L)?.toString() ?: "--"
private fun uvToV(raw: String): String = raw.trim().toLongOrNull()?.let { String.format("%.2f", it / 1_000_000.0) } ?: "--"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SceneXApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var hasRoot by remember { mutableStateOf(false) }
    var metrics by remember { mutableStateOf(LiveMetrics()) }

    LaunchedEffect(Unit) {
        hasRoot = withContext(Dispatchers.IO) { runCatching { RootShell.isRootAvailable() }.getOrDefault(false) }
        while (true) {
            metrics = withContext(Dispatchers.IO) {
                val c0 = readNode("/sys/devices/system/cpu/cpufreq/policy0/scaling_cur_freq")
                val c4 = readNode("/sys/devices/system/cpu/cpufreq/policy4/scaling_cur_freq")
                val c7 = readNode("/sys/devices/system/cpu/cpufreq/policy7/scaling_cur_freq")
                val temp = readNode("/sys/class/power_supply/battery/temp")
                val curr = readNode("/sys/class/power_supply/battery/current_now")
                val volt = readNode("/sys/class/power_supply/battery/voltage_now")
                LiveMetrics(
                    rootGranted = hasRoot,
                    cpu0Mhz = khzToMhz(c0),
                    cpu4Mhz = khzToMhz(c4),
                    cpu7Mhz = khzToMhz(c7),
                    battTempC = deciCToC(temp),
                    currentMa = uaToMa(curr),
                    voltageV = uvToV(volt),
                    rawDump = "policy0_cur : $c0\npolicy4_cur : $c4\npolicy7_cur : $c7\nbatt_temp   : $temp\ncurrent_now : $curr\nvoltage_now : $volt"
                )
            }
            delay(400L)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
        containerColor = SceneBg,
        topBar = {
            SecondaryScrollableTabRow(selectedTabIndex = selectedTab, containerColor = SceneSurface, contentColor = SceneAccent, edgePadding = 12.dp) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Monitor", fontWeight = FontWeight.SemiBold) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Profiles", fontWeight = FontWeight.SemiBold) })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("About", fontWeight = FontWeight.SemiBold) })
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 14.dp, vertical = 12.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> DashboardScreen(metrics = metrics)
                1 -> ModeSelectScreen(hasRoot = hasRoot)
                2 -> Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, SceneAccent.copy(alpha = 0.25f)),
                    colors = CardDefaults.cardColors(containerColor = SceneCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("SceneX-RootManager", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = SceneAccent)
                        Text("Developer: MD Hossain Howlader\nMade in Bangladesh\nReal-time sysfs & root control interface", style = MaterialTheme.typography.bodyMedium, color = SceneTextPrimary)
                    }
                }
            }
        }
    }
}
