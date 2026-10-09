package com.click.glass

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.click.ui.theme.Click

/**
 * GlassStyle: every number a glass surface needs. Resolved from Click.Glass
 * levels + palette + device state — never hardcoded at call sites.
 *
 * skill §12: weight encodes hierarchy (thin chips < regular panels < thick
 * hero/nav). Light theme gets thinner frost + higher saturation (aura must
 * read through white).
 */
data class GlassStyle(
    val blurDp: Dp,
    val saturate: Float,
    /** Base tint over the frost (mostly-transparent white/black). */
    val tint: Color,
    val tintAlpha: Float,
    val rimStrength: Float,
    val rimColor: Color,
    val glowStrength: Float,
    val glowColor: Color,
    val shadowDp: Dp,
    /** Reduce-transparency / low-end fallback: solid surface, no sampling. */
    val fallbackScrim: Color,
    val fallbackAlpha: Float,
)

/** Surface weight (§12): thin chips < regular panels < thick hero/nav. */
enum class GlassLevel { THIN, REGULAR, THICK }

/** Level ordering is asserted in GlassStyleTest (thin < regular < thick). */
fun glassStyle(
    level: GlassLevel,
    palette: com.click.ui.theme.ClickPalette,
    reduceTransparency: Boolean,
): GlassStyle {
    val base = when (level) {
        GlassLevel.THIN -> Click.Glass.thin
        GlassLevel.REGULAR -> Click.Glass.regular
        GlassLevel.THICK -> Click.Glass.thick
    }
    return if (reduceTransparency) {
        // Solid path: alpha near-opaque, blur irrelevant (never sampled).
        GlassStyle(
            blurDp = 0.dp, saturate = 1f,
            tint = palette.surface, tintAlpha = 0.94f,
            rimStrength = 0f, rimColor = Color.Transparent,
            glowStrength = 0f, glowColor = Color.Transparent,
            shadowDp = base.shadowDp,
            fallbackScrim = palette.surface, fallbackAlpha = 0.94f,
        )
    } else if (palette.dark) {
        GlassStyle(
            blurDp = base.blurDp, saturate = base.saturate,
            tint = Color.White, tintAlpha = 0.08f,
            rimStrength = 0.9f, rimColor = Color.White,
            glowStrength = 0.35f, glowColor = palette.accent,
            shadowDp = base.shadowDp,
            fallbackScrim = palette.surface, fallbackAlpha = 0.88f,
        )
    } else {
        GlassStyle(
            // Light: thinner frost, stronger saturation so pastel aura reads.
            blurDp = base.blurDp * 0.7f, saturate = base.saturate + 0.3f,
            tint = Color.White, tintAlpha = 0.30f,
            rimStrength = 0.7f, rimColor = Color.White,
            glowStrength = 0.25f, glowColor = palette.accent,
            shadowDp = base.shadowDp,
            fallbackScrim = palette.surface, fallbackAlpha = 0.94f,
        )
    }
}
