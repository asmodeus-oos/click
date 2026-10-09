package com.click

import android.app.Application
import android.os.StrictMode
import com.click.ui.theme.FxPrefs
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ClickApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Multi-level hardware & cryptographic anti-tamper integrity guard (Phase 1)
        com.click.security.AppSecurityGuard.verifyPhase(this, 1)

        // Seed feedback kill-switches and theme mode before any UI exists
        com.click.ui.theme.ThemePrefs.getThemeMode(this)
        FxPrefs.syncAll(this)
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder()
                    .detectDiskReads()
                    .detectDiskWrites()
                    .detectNetwork()
                    .penaltyLog()
                    .build(),
            )
            StrictMode.setVmPolicy(
                StrictMode.VmPolicy.Builder()
                    .detectLeakedSqlLiteObjects()
                    .detectLeakedClosableObjects()
                    .penaltyLog()
                    .build(),
            )
        }
    }
}
