package com.click.ui.theme

import android.content.Context
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.click.R
import java.io.File

/**
 * Click font families.
 * Supports:
 * - App Font: Geist / Switzer (bundled, OFL)
 * - System Font: Android default sans-serif
 * - Custom Font: User-loaded .ttf / .otf from storage
 */
val GeistFamily = FontFamily(
    Font(R.font.geist_regular, FontWeight.Normal),
    Font(R.font.geist_medium, FontWeight.Medium),
    Font(R.font.geist_semibold, FontWeight.SemiBold),
    Font(R.font.geist_bold, FontWeight.Bold),
)

val GeistMonoFamily = FontFamily(
    Font(R.font.geist_mono_regular, FontWeight.Normal),
    Font(R.font.geist_mono_medium, FontWeight.Medium),
    Font(R.font.geist_mono_semibold, FontWeight.SemiBold),
    Font(R.font.geist_mono_bold, FontWeight.Bold),
)

// Primary default font pointer
val SwitzerFamily = GeistFamily

/**
 * Active application-wide typography composition local.
 * Resolves to App Font, System Font, or Custom TTF based on Settings.
 */
val LocalAppFontFamily = staticCompositionLocalOf<FontFamily> { GeistFamily }

/**
 * Resolves the active font family based on user preference ("app", "system", "custom").
 */
fun resolveAppFontFamily(context: Context, fontMode: String): FontFamily {
    return when (fontMode) {
        "system" -> FontFamily.Default
        "custom" -> {
            try {
                val customFile = File(context.filesDir, "fonts/custom_font.ttf")
                if (customFile.exists() && customFile.length() > 0) {
                    val tf = android.graphics.Typeface.createFromFile(customFile)
                    FontFamily(tf)
                } else {
                    GeistFamily
                }
            } catch (_: Exception) {
                GeistFamily
            }
        }
        else -> GeistFamily
    }
}

/**
 * Click's own text component (foundation BasicText — no Material anywhere).
 * Applies Pinterest skill token tracking, custom fonts, optional uppercase,
 * tabular numerals for time, and heading semantic.
 */
@Composable
fun ClickText(
    text: String,
    type: Click.Type,
    modifier: Modifier = Modifier,
    color: androidx.compose.ui.graphics.Color = ClickColors.text,
    fontFamily: FontFamily = LocalAppFontFamily.current,
    align: TextAlign = TextAlign.Start,
    maxLines: Int = Int.MAX_VALUE,
    isHeading: Boolean = false,
    testTag: String? = null,
    tabular: Boolean = false,
) {
    val displayText = if (type.uppercase) text.uppercase() else text
    BasicText(
        text = displayText,
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .then(if (isHeading) Modifier.semantics { heading() } else Modifier),
        style = TextStyle(
            fontSize = type.size,
            letterSpacing = type.tracking(),
            fontWeight = FontWeight(type.weight),
            fontFamily = fontFamily,
            color = color,
            textAlign = align,
            fontFeatureSettings = if (tabular) Click.Typography.TNUM_FEATURE else "",
        ),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}
