package com.sonic.fast.ai.ui.vscreen

import android.os.Bundle
import com.sonic.fast.ai.SafeComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.sonic.fast.ai.data.preferences.AuthPreferences
import com.sonic.fast.ai.data.vscreen.VScreen
import com.sonic.fast.ai.theme.GeminiTheme
import com.sonic.fast.ai.theme.isSystemInDarkThemeRobust

/**
 * The virtual screen's live preview in a window of its own (docs/vscreen/04-preview-ui.md): opened from Settings →
 * Android Automation, the notification's Watch and the Watch link on android tool cards.
 */
class VScreenActivity : SafeComponentActivity() {

    private val authPreferences: AuthPreferences by lazy { AuthPreferences(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        VScreen.init(this)
        enableEdgeToEdge()
        setContent {
            val initialThemeMode = remember { authPreferences.getThemeModeSync() }
            val themeMode by authPreferences.themeMode.collectAsState(initial = initialThemeMode)
            val isSystemDark = isSystemInDarkThemeRobust()
            val dark = when (themeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> isSystemDark
            }
            GeminiTheme(darkTheme = dark) {
                VScreenScreen(onClose = { finish() }, onLeave = { moveTaskToBack(true) })
            }
        }
    }
}
