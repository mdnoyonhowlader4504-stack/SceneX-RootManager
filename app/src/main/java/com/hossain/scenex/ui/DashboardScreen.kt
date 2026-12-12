package com.hossain.scenex.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DashboardScreen(liveTelemetry: String) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Live System Stream",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = liveTelemetry,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
