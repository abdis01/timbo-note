package com.timbo.note

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.timbo.note.domain.util.ThemeMode
import com.timbo.note.ui.navigation.AppNavGraph
import com.timbo.note.ui.theme.CaveatFamily
import com.timbo.note.ui.theme.InterFamily
import com.timbo.note.ui.theme.MyApplicationTheme
import com.timbo.note.ui.theme.PaperBackground
import com.timbo.note.ui.theme.PaperCanvas
import com.timbo.note.ui.theme.TimboFont

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val openTimboId = intent?.getStringExtra("openTimboId")

        if (intent?.getBooleanExtra("wakeAndUnlock", false) == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                setTurnScreenOn(true)
                setShowWhenLocked(true)
            } else {
                @Suppress("DEPRECATION")
                window.addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                )
            }
        }

        val timboApp = application as TimboApplication

        setContent {
            val themeMode by timboApp.settingsRepository.themeMode
                .collectAsState(initial = ThemeMode.SYSTEM)
            val fontChoice by timboApp.settingsRepository.defaultFont
                .collectAsState(initial = "Inter")

            androidx.compose.runtime.LaunchedEffect(fontChoice) {
                TimboFont.family = if (fontChoice == "Caveat") CaveatFamily else InterFamily
            }

            MyApplicationTheme(themeMode = themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = PaperBackground
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        PaperCanvas()
                        val navController = rememberNavController()

                        AppNavGraph(
                            navController = navController,
                            appController = timboApp,
                            openTimboId = openTimboId
                        )
                    }
                }
            }
        }
    }
}
