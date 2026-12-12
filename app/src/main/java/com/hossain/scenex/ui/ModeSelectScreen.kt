package com.hossain.scenex.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ModeSelectScreen(
    lang: AppLang,
    rootAvailable: Boolean,
    onSelectMode: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "SceneX", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = Strings.selectModeTitle(lang), style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { onSelectMode(true) },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(
                text = if (rootAvailable) Strings.rootModeTitle(lang)
                else "${Strings.rootModeTitle(lang)} (Check SU)"
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = { onSelectMode(false) },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(text = Strings.basicModeTitle(lang))
        }
    }
}
