package com.hossain.scenex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.hossain.scenex.root.RootShell
import com.hossain.scenex.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SceneXTheme {
                var lang by remember { mutableStateOf(AppLang.EN) }
                var modeSelected by remember { mutableStateOf(false) }
                var isRootMode by remember { mutableStateOf(false) }
                val rootAvailable = remember { RootShell.isRootAvailable() }

                Surface(modifier = Modifier.fillMaxSize()) {
                    if (!modeSelected) {
                        ModeSelectScreen(
                            lang = lang,
                            rootAvailable = rootAvailable,
                            onSelectMode = { rootChosen ->
                                isRootMode = rootChosen
                                modeSelected = true
                            }
                        )
                    } else {
                        DashboardScreen(
                            lang = lang,
                            onChangeLang = { lang = it },
                            isRootMode = isRootMode
                        )
                    }
                }
            }
        }
    }
}
