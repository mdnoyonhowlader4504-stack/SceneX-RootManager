package com.hossain.scenex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hossain.scenex.root.HardwareController
import com.hossain.scenex.root.RootShell
import com.hossain.scenex.ui.DashboardScreen
import com.hossain.scenex.ui.ModeSelectScreen
import com.hossain.scenex.ui.SceneXTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SceneXTheme {
                SceneXApp()
            }
        }
    }
}

@Composable
fun SceneXApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var hasRoot by remember { mutableStateOf(false) }
    var telemetry by remember { mutableStateOf("Initializing live stream...") }

    LaunchedEffect(Unit) {
        hasRoot = withContext(Dispatchers.IO) { RootShell.isRootAvailable() }
        while (true) {
            val snapshot = withContext(Dispatchers.IO) {
                val cpu0 = HardwareController.readSysfs("/sys/devices/system/cpu/cpufreq/policy0/scaling_cur_freq")
                val cpu6 = HardwareController.readSysfs("/sys/devices/system/cpu/cpufreq/policy6/scaling_cur_freq")
                val battTemp = HardwareController.readSysfs("/sys/class/power_supply/battery/temp")
                val currentNow = HardwareController.readSysfs("/sys/class/power_supply/battery/current_now")
                "Root: ${if (hasRoot) "Granted" else "Unavailable"}\npolicy0 cur: $cpu0\npolicy6 cur: $cpu6\nbattery temp: $battTemp\ncurrent_now: $currentNow"
            }
            telemetry = snapshot
            delay(500L)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Overview") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Control") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("About") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    DashboardScreen(liveTelemetry = telemetry)
                }
                1 -> {
                    ModeSelectScreen(hasRoot = hasRoot)
                }
                2 -> {
                    Text(
                        text = "SceneX-RootManager\nDeveloper: MD Hossain Howlader\nLive Telemetry Stream Active",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}
