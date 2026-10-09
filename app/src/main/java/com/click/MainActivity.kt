package com.click

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.click.data.settings.SettingsRepository
import com.click.nav.ClickNavHost
import com.click.ui.theme.ClickTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Single activity. Single-window Compose architecture.
 * Nav shell and deep destinations host through ClickNavHost.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var settings: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Multi-level hardware & cryptographic anti-tamper integrity guard (Phase 2)
        com.click.security.AppSecurityGuard.verifyPhase(this, 2)

        val isDarkInitial = settings.currentThemeMode == "dark"
        window.setBackgroundDrawableResource(
            if (isDarkInitial) R.color.click_window_background else android.R.color.white
        )
        enableEdgeToEdge()
        setContent {
            // Multi-level hardware & cryptographic anti-tamper integrity guard (Phase 3)
            com.click.security.AppSecurityGuard.verifyPhase(this, 3)

            val themeMode by settings.themeMode.collectAsStateWithLifecycle(initialValue = settings.currentThemeMode)
            val monetEnabled by settings.monetEnabled.collectAsStateWithLifecycle(initialValue = settings.currentMonetEnabled)
            val accentHex by settings.accentColorHex.collectAsStateWithLifecycle(initialValue = settings.currentAccentColorHex)
            val fontMode by settings.fontMode.collectAsStateWithLifecycle(initialValue = settings.currentFontMode)
            val isDark = themeMode == "dark"
            val scope = rememberCoroutineScope()

            ClickTheme(
                dark = isDark,
                monetEnabled = monetEnabled,
                customAccentHex = accentHex,
                fontMode = fontMode,
            ) {
                ClickNavHost(
                    onToggleTheme = {
                        scope.launch {
                            settings.toggleThemeMode()
                        }
                    },
                )
            }
        }
    }
}
