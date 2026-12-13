package com.dojoflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.dojoflow.app.ui.DojoViewModelFactory
import com.dojoflow.app.ui.navigation.DojoAppShell
import com.dojoflow.app.ui.theme.DojoFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as DojoFlowApplication
        val factory = DojoViewModelFactory(app.repository, app.photoStorage)

        setContent {
            var isDarkTheme by rememberSaveable { mutableStateOf(true) }
            DojoFlowTheme(darkTheme = isDarkTheme) {
                DojoAppShell(
                    factory = factory,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { isDarkTheme = !isDarkTheme }
                )
            }
        }
    }
}
