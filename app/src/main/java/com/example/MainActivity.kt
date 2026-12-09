package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.configureAppCheck
import com.example.data.ThemePreferenceStore
import com.example.ui.StudyompRoot
import com.example.ui.theme.StudyompTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val themeStore = remember { ThemePreferenceStore(applicationContext) }
            val isDarkMode by themeStore.isDarkMode.collectAsStateWithLifecycle(initialValue = true)
            val scope = rememberCoroutineScope()

            StudyompTheme(darkTheme = isDarkMode) {
                StudyompRoot(
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = { enabled ->
                        scope.launch { themeStore.setDarkMode(enabled) }
                    }
                )
            }
        }
    }
}
