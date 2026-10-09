package com.click.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * Resolved palette. Components never hardcode Dark/Light.
 * Pinterest skill: Archetype 2 (dark) / Archetype 3 (light).
 */
@Stable
data class ClickPalette(
    val background: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val surfaceRecessed: Color,
    val text: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,           // Vermilion #FF5500 (both themes) or custom/monet
    val accentGlow: Color,
    val hairline: Color,
    val scrim: Color,
    val isDark: Boolean,
) {
    // ── Backward-compatible aliases ──
    val surface: Color get() = surfaceCard
    val chrome: Color get() = surfaceElevated
    val textMuted: Color get() = textSecondary
    val onAccent: Color get() = Color.White
    val secondary: Color get() = accent
    val success: Color get() = if (isDark) Color.White else Color(0xFF15803D)
    val warning: Color get() = accent
    val danger: Color get() = if (isDark) Color(0xFFFF3B30) else Color(0xFFC62828)
    val dark: Boolean get() = isDark
}

fun clickPalette(
    dark: Boolean,
    monetAccent: Color? = null,
    customAccent: Color? = null,
): ClickPalette {
    val accent = monetAccent ?: customAccent ?: Click.Accent.vermilion
    val glow = accent.copy(alpha = 0.35f)
    return if (dark) {
        ClickPalette(
            background = Click.Dark.background,
            surfaceCard = Click.Dark.surfaceCard,
            surfaceElevated = Click.Dark.surfaceElevated,
            surfaceRecessed = Click.Dark.surfaceSunken,
            text = Click.Dark.text,
            textSecondary = Click.Dark.textSecondary,
            textTertiary = Click.Dark.textTertiary,
            accent = accent,
            accentGlow = glow,
            hairline = Click.Dark.hairline,
            scrim = Click.Dark.scrim,
            isDark = true,
        )
    } else {
        ClickPalette(
            background = Click.Light.background,
            surfaceCard = Click.Light.surfaceCard,
            surfaceElevated = Click.Light.surfaceElevated,
            surfaceRecessed = Click.Light.surfaceRecessed,
            text = Click.Light.text,
            textSecondary = Click.Light.textSecondary,
            textTertiary = Click.Light.textTertiary,
            accent = accent,
            accentGlow = glow,
            hairline = Click.Light.hairline,
            scrim = Click.Light.scrim,
            isDark = false,
        )
    }
}

// Default is LIGHT (user requirement: light mode is the default)
val LocalPalette = staticCompositionLocalOf { clickPalette(dark = false) }

val LocalReducedMotion = staticCompositionLocalOf { false }
val LocalReducedTransparency = staticCompositionLocalOf { false }
val LocalHighContrast = staticCompositionLocalOf { false }

val ClickColors: ClickPalette
    @Composable get() = LocalPalette.current

/** Token spring → Compose spec (interruptible + velocity-aware). */
fun Click.Spring.floatSpec(): FiniteAnimationSpec<Float> =
    spring(dampingRatio = dampingRatio, stiffness = stiffness)

fun Click.Spring.dpSpec(): FiniteAnimationSpec<Dp> =
    spring(dampingRatio = dampingRatio, stiffness = stiffness)

/** em tracking resolved to sp for the owning size. */
fun Click.Type.tracking(): TextUnit = (size.value * trackingEm).sp

@Composable
fun rememberReducedMotion(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember {
        runCatching {
            Settings.Global.getFloat(
                resolver,
                Settings.Global.ANIMATOR_DURATION_SCALE, 1f,
            ) == 0f
        }.getOrDefault(false)
    }
}

@Composable
fun rememberHighContrast(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember {
        runCatching {
            Settings.Secure.getInt(resolver, "high_text_contrast_enabled", 0) == 1
        }.getOrDefault(false)
    }
}

/**
 * Read Monet system accent color (API 31+, always available on minSdk 33).
 * Returns null if the user has not enabled Monet in app settings.
 */
fun readMonetAccent(context: Context): Color? {
    return try {
        val colorInt = context.getColor(android.R.color.system_accent1_500)
        Color(colorInt)
    } catch (_: Exception) {
        null
    }
}

@Composable
fun ClickTheme(
    dark: Boolean = false,  // LIGHT IS THE DEFAULT
    monetEnabled: Boolean = false,
    customAccentHex: String = ThemePrefs.DEFAULT_ACCENT_HEX,
    fontMode: String = ThemePrefs.DEFAULT_FONT_MODE,
    reducedTransparency: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val monetAccent = if (monetEnabled) remember(context) { readMonetAccent(context) } else null
    val customAccent = remember(customAccentHex) { ThemePrefs.parseColorOrNull(customAccentHex) }
    val target = remember(dark, monetAccent, customAccent) { clickPalette(dark, monetAccent, customAccent) }
    val reducedMotion = rememberReducedMotion()
    val resolvedFontFamily = remember(fontMode) { resolveAppFontFamily(context, fontMode) }

    CompositionLocalProvider(
        LocalPalette provides target,
        LocalAppFontFamily provides resolvedFontFamily,
        LocalReducedMotion provides reducedMotion,
        LocalReducedTransparency provides reducedTransparency,
        LocalHighContrast provides rememberHighContrast(),
        content = content,
    )
}
