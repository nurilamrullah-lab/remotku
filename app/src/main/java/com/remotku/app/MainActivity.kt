package com.remotku.app

import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.remotku.app.core.haptics.LocalHaptics
import com.remotku.app.core.haptics.rememberHaptics
import com.remotku.app.ui.main.MainScreen
import com.remotku.app.ui.theme.DarkPalette
import com.remotku.app.ui.theme.LightPalette
import com.remotku.app.ui.theme.RemotkuTheme
import com.remotku.app.ui.theme.isDark

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val container = (application as RemotkuApplication).container
        setContent {
            val themeMode by container.settings.themeMode.collectAsStateWithLifecycle()
            val dark = themeMode.isDark()
            LaunchedEffect(dark) { applySystemBars(dark) }
            RemotkuTheme(darkTheme = dark) {
                CompositionLocalProvider(LocalHaptics provides rememberHaptics()) {
                    MainScreen(container)
                }
            }
        }
    }

    /** Follows the in-app theme (not just the system one) for bar icons and the window background. */
    private fun applySystemBars(dark: Boolean) {
        val transparent = android.graphics.Color.TRANSPARENT
        val style = if (dark) SystemBarStyle.dark(transparent) else SystemBarStyle.light(transparent, transparent)
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        window.setBackgroundDrawable(ColorDrawable((if (dark) DarkPalette else LightPalette).background.toArgb()))
    }
}
