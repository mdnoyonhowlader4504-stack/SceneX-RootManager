package com.hossain.scenex

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hossain.scenex.root.SystemProbe
import com.hossain.scenex.root.TelemetrySnapshot
import com.hossain.scenex.ui.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private val notifPermLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent { SceneXTheme { SceneXApp() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SceneXApp() {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var globalMode by remember { mutableStateOf("Basic") }
    var notifBarEnabled by remember { mutableStateOf(false) }
    var metrics by remember { mutableStateOf(TelemetrySnapshot()) }

    LaunchedEffect(globalMode) {
        while (true) {
            val snap: TelemetrySnapshot = withContext(Dispatchers.IO) {
                SystemProbe.readSnapshot(context, globalMode)
            }
            metrics = snap
            delay(500L)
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
                1 -> AppRulesScreen(
                    hasRoot = metrics.rootGranted,
                    globalMode = globalMode,
                    onGlobalModeChange = { nextMode -> globalMode = nextMode },
                    notifBarEnabled = notifBarEnabled,
                    onNotifBarToggle = { enabled -> notifBarEnabled = enabled }
                )
                2 -> Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, SceneAccent.copy(alpha = 0.25f)),
                    colors = CardDefaults.cardColors(containerColor = SceneCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("SceneX-RootManager", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = SceneAccent)
                        Text(
                            text = "Developer: MD Hossain Howlader\nMade in Bangladesh\nPer-app profiles, auto sysfs probe & live notification bar",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SceneTextPrimary
                        )
                    }
                }
            }
        }
    }
}
