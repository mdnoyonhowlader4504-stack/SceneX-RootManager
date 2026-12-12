package com.hossain.scenex.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hossain.scenex.root.HardwareController

@Composable
fun DashboardScreen(
    lang: AppLang,
    onChangeLang: (AppLang) -> Unit,
    isRootMode: Boolean
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var statusText by remember { mutableStateOf("Ready") }
    var cpuInfo by remember { mutableStateOf("") }
    var gpuInfo by remember { mutableStateOf("") }
    var batInfo by remember { mutableStateOf("") }
    var thermalInfo by remember { mutableStateOf("") }
    var chargeDisabled by remember { mutableStateOf(false) }

    fun refreshAll() {
        if (isRootMode) {
            cpuInfo = HardwareController.getCpuSummary()
            gpuInfo = HardwareController.getGpuSummary()
            batInfo = HardwareController.getBatteryAndChargerSummary()
            thermalInfo = HardwareController.getThermalSummary()
        } else {
            statusText = "Basic Mode (Root required for live /sys)"
        }
    }

    LaunchedEffect(Unit) { refreshAll() }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0; refreshAll() }) {
                Text(Strings.tabOverview(lang), modifier = Modifier.padding(14.dp))
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text(Strings.tabControl(lang), modifier = Modifier.padding(14.dp))
            }
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) {
                Text(Strings.tabAbout(lang), modifier = Modifier.padding(14.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    Button(onClick = { refreshAll() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Refresh")
                    }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("CPU", style = MaterialTheme.typography.titleMedium)
                            Text(cpuInfo.ifEmpty { statusText })
                        }
                    }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("GPU", style = MaterialTheme.typography.titleMedium)
                            Text(gpuInfo.ifEmpty { statusText })
                        }
                    }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Battery & Charger", style = MaterialTheme.typography.titleMedium)
                            Text(batInfo.ifEmpty { statusText })
                        }
                    }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Thermal", style = MaterialTheme.typography.titleMedium)
                            Text(thermalInfo.ifEmpty { statusText })
                        }
                    }
                }

                1 -> {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Charging Control", style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    val ok = HardwareController.setChargingDisabled(true)
                                    chargeDisabled = ok
                                    statusText = if (ok) "Charging Disabled (1)" else "Failed"
                                }) { Text("Disable Charge") }
                                Button(onClick = {
                                    val ok = HardwareController.setChargingDisabled(false)
                                    chargeDisabled = !ok
                                    statusText = if (ok) "Charging Enabled (0)" else "Failed"
                                }) { Text("Enable Charge") }
                            }
                            Text("State: $statusText")
                        }
                    }

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("CPU Max Freq (Policy0 / Policy6)", style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    HardwareController.setCpuMaxFreq("policy0", "1400000")
                                    HardwareController.setCpuMaxFreq("policy6", "1500000")
                                    statusText = "Applied Battery Cap"
                                }) { Text("Power Save") }
                                Button(onClick = {
                                    HardwareController.setCpuMaxFreq("policy0", "2000000")
                                    HardwareController.setCpuMaxFreq("policy6", "2200000")
                                    statusText = "Applied Default Max"
                                }) { Text("Default Max") }
                            }
                        }
                    }
                }

                2 -> {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(Strings.languageLabel(lang), style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AppLang.entries.forEach { item ->
                                    if (item == lang) {
                                        Button(onClick = { onChangeLang(item) }) { Text(item.label) }
                                    } else {
                                        OutlinedButton(onClick = { onChangeLang(item) }) { Text(item.label) }
                                    }
                                }
                            }
                        }
                    }

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("About SceneX", style = MaterialTheme.typography.titleMedium)
                            Text("Developer: MD Hossain Howlader")
                            Text("Made in Bangladesh")
                            Text("Manufactured by MD Hossain Howlader")
                            Text("Target Device: Infinix X6855 / Root Sysfs")
                        }
                    }
                }
            }
        }
    }
}
