package com.click.debug

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.click.glass.GlassDemo
import com.click.ui.theme.ClickTheme

/** Debug-only device entry for the glass engine (see GlassDemo KDoc). */
class GlassDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClickTheme {
                GlassDemo()
            }
        }
    }
}
