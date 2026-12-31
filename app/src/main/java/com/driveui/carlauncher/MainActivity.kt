package com.driveui.carlauncher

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
import androidx.compose.runtime.setValue
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.driveui.carlauncher.ui.DrivePlayHomeScreen
import com.driveui.carlauncher.ui.theme.DrivePlayTheme

class MainActivity : ComponentActivity() {

    private var homeTrigger by mutableIntStateOf(0)
    private var immersiveEnabled = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val app = application as DrivePlayApp

        setContent {
            val settings by app.launcherPrefs.settings.collectAsStateWithLifecycle()

            LaunchedEffect(settings.immersiveMode) {
                immersiveEnabled = settings.immersiveMode
                applySystemBarVisibility(settings.immersiveMode)
            }

            DrivePlayTheme {
                DrivePlayHomeScreen(
                    prefs = app.launcherPrefs,
                    appRepository = app.appRepository,
                    mediaRepository = app.mediaRepository,
                    systemStatusRepository = app.systemStatusRepository,
                    homeTrigger = homeTrigger
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        homeTrigger++
    }

    override fun onResume() {
        super.onResume()
        val app = application as DrivePlayApp
        app.mediaRepository.refreshSessionState()
        app.systemStatusRepository.refreshAll()
        applySystemBarVisibility(immersiveEnabled)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applySystemBarVisibility(immersiveEnabled)
        }
    }

    private fun applySystemBarVisibility(immersive: Boolean) {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        if (immersive) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}
