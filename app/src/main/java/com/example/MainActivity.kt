package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.service.AssistiveAccessibilityService
import com.example.ui.IosSettingsApp

class MainActivity : ComponentActivity() {
    private var openNewGestureTrigger by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent?.getBooleanExtra(AssistiveAccessibilityService.EXTRA_OPEN_NEW_GESTURE, false) == true) {
            openNewGestureTrigger++
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            var isDark by remember { mutableStateOf(true) }

            LaunchedEffect(isDark) {
                if (isDark) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    )
                }
            }

            IosSettingsApp(
                openNewGestureTrigger = openNewGestureTrigger,
                onDarkThemeChanged = { dark -> isDark = dark },
                onBrightnessChanged = { brightness ->
                    val lp = window.attributes
                    lp.screenBrightness = brightness.coerceIn(0.05f, 1.0f)
                    window.attributes = lp
                }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(AssistiveAccessibilityService.EXTRA_OPEN_NEW_GESTURE, false)) {
            openNewGestureTrigger++
        }
    }
}
