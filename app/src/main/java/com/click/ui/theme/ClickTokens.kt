package com.click.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Click design tokens. Zero Material dependency. Every value traces to the
 * Pinterest design skill (click-design/SKILL.md) and design-tokens.json.
 *
 * Skill map:
 * - Dark palette    → §3 Archetype 2 (Ethereal Liquid Glass & Dark Tactility)
 * - Light palette   → §3 Archetype 3 (Warm Tactile Neu-Minimalism)
 * - Accents         → §3 Archetype 1 (Tactile Chrono-Scrubber), §4 Color Tokens
 * - Radii           → §4 Radii Scale
 * - Spacing         → design-tokens.json spacing
 * - Motion          → §4 Motion Tokens (ClickMotion)
 * - Typography      → §4 design-tokens.json typography.scales
 * - Shadow          → §2 "NO Harsh Drop Shadows", design-tokens.json elevation_and_blur
 * - Touch           → Assumption (skill silent): 48dp min target, industry standard
 */
object Click {

    // ── Dark palette ──────────────────────────────────────────────
    // Source: Archetype 2 + design-tokens.json oled_dark
    object Dark {
        val background    = Color(0xFF000000)  // OLED black
        val surfaceSunken = Color(0xFF060709)  // oled_dark.surface_sunken
        val surfaceCard   = Color(0xFF0F1115)  // oled_dark.surface_card
        val surfaceElevated = Color(0xFF171A20) // oled_dark.surface_elevated
        val text          = Color(0xFFFFFFFF)  // oled_dark.text_primary (21:1 on bg)
        val textSecondary = Color(0xFF8E95A2)  // oled_dark.text_secondary
        val textTertiary  = Color(0xFF4E5462)  // oled_dark.text_tertiary
        val hairline      = Color(0x2DFFFFFF)  // glass_border_top 18%
        val hairlineSide  = Color(0x0FFFFFFF)  // glass_border_side 6%
        val scrim         = Color(0xCC000000)  // 80% black
    }

    // ── Light palette (DEFAULT) ───────────────────────────────────
    // Source: Archetype 3 Warm Tactile Neu-Minimalism + design-tokens.json warm_minimal
    object Light {
        val background      = Color(0xFFFAF6F2)  // warm_minimal.canvas (warm champagne)
        val backgroundBlush = Color(0xFFF5ECE5)  // warm_minimal.canvas_secondary (pale peach)
        val surfaceCard     = Color(0xFFFFFFFF)  // warm_minimal.surface_card
        val surfaceRecessed = Color(0xFFF0E8DF)  // warm_minimal.surface_recessed
        val surfaceElevated = Color(0xFFFFFFFF)  // warm_minimal.surface_elevated
        val text            = Color(0xFF121212)  // warm_minimal.text_primary
        val textSecondary   = Color(0xFF7D756D)  // warm_minimal.text_secondary
        val textTertiary    = Color(0xFFADA398)  // warm_minimal.text_tertiary
        val hairline        = Color(0x0D000000)  // glass_border_side 5%
        val hairlineTop     = Color(0xE6FFFFFF)  // glass_border_top 90%
        val scrim           = Color(0x99FAF6F2)  // 60% canvas
    }

    // ── Instrument accents ────────────────────────────────────────
    // Source: Archetype 1 + §4 Color Tokens + design-tokens.json instrument_accents
    object Accent {
        val vermilion     = Color(0xFFFF5500)  // Needle indicator
        val vermilionGlow = Color(0x59FF5500)  // 35% glow
        val rangeFill     = Color(0x2EFF5500)  // 18% range wash
        val amber         = Color(0xFFFF9900)  // Instrument amber
        val neonLime      = Color(0xFFCCFF00)  // LED dots, progress
        val electricCyan  = Color(0xFF00E5FF)  // Chromatic accent
        val purple        = Color(0xFF8A3FFC)  // Chromatic purple (design-tokens.json)
    }

    // ── Radii ─────────────────────────────────────────────────────
    // Source: §4 Radii Scale
    object Radius {
        val hero: Dp     = 40.dp   // SquircleHero: major cards, hero containers
        val card: Dp     = 32.dp   // SquircleCard: standard bento tiles, alarm cards
        val compact: Dp  = 20.dp   // SquircleCompact: sub-cards, floating chips
        val sub: Dp      = 16.dp   // design-tokens.json squircle_sub
        val pill: Dp     = 9999.dp // All buttons, search bars, toolbar docks
        // Disc: use CircleShape directly

        // Backward-compatible aliases for existing screens
        val s: Dp = 6.dp
        val m: Dp = 10.dp
        val l: Dp = 14.dp
        val xl: Dp = 20.dp
        val xxl: Dp = 28.dp
    }

    // ── Spacing ───────────────────────────────────────────────────
    // Source: design-tokens.json spacing
    object Space {
        val xs: Dp       = 6.dp    // element_gap_xs
        val sm: Dp       = 10.dp   // element_gap_sm
        val md: Dp       = 16.dp   // element_gap_md
        val lg: Dp       = 24.dp   // element_gap_lg / card_padding_inner
        val screenPad: Dp = 20.dp  // screen_padding_h
        val cardInner: Dp = 24.dp  // card_padding_inner

        // Backward-compatible aliases for existing screens
        val xxs: Dp = 2.dp
        val s: Dp = 8.dp
        val m: Dp = 12.dp
        val l: Dp = 16.dp
        val xl: Dp = 20.dp
        val xxl: Dp = 24.dp
        val xxxl: Dp = 32.dp
        val section: Dp = 48.dp
        val screen: Dp = 64.dp
    }

    // ── Elevation & Shadow ────────────────────────────────────────
    // Source: §2 "NO Harsh Drop Shadows" + design-tokens.json elevation_and_blur
    // All shadows ultra-diffuse: blur >= 24dp, alpha <= 0.08 (light) / <= 0.20 (dark)
    object Shadow {
        // light: 0 24px 48px rgba(0,0,0,0.08)
        val ambientAlphaLight: Float = 0.08f
        val ambientBlurLight: Dp = 48.dp
        // dark: 0 20px 40px rgba(0,0,0,0.16)
        val ambientAlphaDark: Float = 0.16f
        val ambientBlurDark: Dp = 40.dp
        // floating dock: 0 20px 40px rgba(0,0,0,0.16)
        val dockAlpha: Float = 0.16f
        val dockBlur: Dp = 40.dp
        // pressed inset: visual only (drawBehind inner shadow)
        val pressedInsetAlpha: Float = 0.10f
    }

    // ── Specular rim (NOT glass/blur) ────────────────────────────
    // Source: Archetype 2 specular top-rim light gradient
    // This is a 1px gradient overlay, NOT a blur/frosted effect
    object SpecularRim {
        val darkStrength: Float  = 0.22f // White alpha for dark surfaces
        val lightStrength: Float = 0.90f // White alpha for light surfaces
        val heightFraction: Float = 0.35f // Gradient covers top 35% of surface
    }

    // ── Motion ────────────────────────────────────────────────────
    // Source: §4 Motion Tokens + §2 "NO Abrupt Transitions"
    data class Spring(val stiffness: Float, val dampingRatio: Float) {
        val damping: Float get() = (dampingRatio * 2 * kotlin.math.sqrt(stiffness.toDouble())).toFloat()
    }

    object Motion {
        val bouncy = Spring(stiffness = 380f, dampingRatio = 0.70f)  // ClickMotion.BouncySpring
        val crisp  = Spring(stiffness = 450f, dampingRatio = 0.85f)  // ClickMotion.CrispSpring
        const val PRESS_SCALE = 0.96f                                 // ClickMotion.PressScale
        const val HAPTIC_TICK_INTERVAL_MS = 16                        // design-tokens.json
        const val CROSSFADE_REDUCED_MS = 200                          // Assumption: reduced-motion fallback

        private fun calcK(t: Double): Float = ((2 * kotlin.math.PI / t).let { it * it }).toFloat()

        // Backward-compatible spring aliases
        val uiDefault = Spring(stiffness = calcK(0.40), dampingRatio = 1.0f)
        val move = uiDefault
        val rotate = Spring(stiffness = calcK(0.40), dampingRatio = 0.8f)
        val sheet = Spring(stiffness = calcK(0.30), dampingRatio = 0.8f)
        val flick = Spring(stiffness = calcK(0.35), dampingRatio = 0.8f)
        val press = Spring(stiffness = calcK(0.15), dampingRatio = 1.0f)

        const val DECEL_NORMAL = 0.998f
        const val DECEL_SNAPPY = 0.99f
        const val RUBBERBAND = 0.55f

        fun project(initialVelocityPxSec: Float, decelerationRate: Float = DECEL_NORMAL): Float =
            (initialVelocityPxSec / 1000f) * decelerationRate / (1f - decelerationRate)

        fun rubberband(overshoot: Float, dimension: Float, c: Float = RUBBERBAND): Float =
            (overshoot * dimension * c) / (dimension + c * kotlin.math.abs(overshoot))
    }

    // ── Typography ────────────────────────────────────────────────
    // Source: design-tokens.json typography.scales
    // Fonts: Switzer / Geist (primary), Geist Mono (instrument), LED Dot Matrix (canvas)
    data class Type(
        val size: TextUnit,
        val trackingEm: Float,  // em units, resolved to sp at use site
        val weight: Int,
        val uppercase: Boolean = false,
        val leading: Float = 1.2f,
    )

    object Typography {
        val heroClock       = Type(76.sp, -0.04f, 700)      // hero_clock
        val instrumentTimer = Type(60.sp, -0.03f, 600)      // instrument_timer
        val sectionTitle    = Type(22.sp, -0.02f, 600)      // section_title
        val cardHeader      = Type(17.sp, -0.01f, 600)      // card_header
        val body            = Type(15.sp,  0.00f, 400)      // body_regular
        val captionUpper    = Type(11.sp, +0.08f, 600, uppercase = true) // caption_uppercase
        val rulerTimestamp  = Type(11.sp, +0.06f, 700, uppercase = true) // ruler_timestamp
        const val TNUM_FEATURE = "tnum"

        // Backward-compatible aliases for existing screens
        val timeDisplay = heroClock
        val display     = Type(45.sp, -0.015f, 600)
        val headline    = Type(32.sp, -0.010f, 600)
        val title       = sectionTitle
        val label       = Type(14.sp, +0.010f, 500)
        val micro       = Type(12.sp, +0.040f, 600)
    }

    // ── Icon ──────────────────────────────────────────────────────
    // Source: Assumption (skill silent on icon grid size)
    object Icon {
        val grid: Dp   = 24.dp
        val stroke: Dp = 1.5.dp  // Solar Linear is thinner than default
    }

    // ── Touch ─────────────────────────────────────────────────────
    // Source: Assumption (skill silent on touch targets)
    object Touch {
        val minTarget: Dp     = 48.dp
        val hitPadding: Dp    = 10.dp
        val dragThreshold: Dp = 10.dp
        val focusRing: Dp     = 2.dp
    }

    // ── Feedback ──────────────────────────────────────────────────
    enum class Feedback { SNAP, COMMIT, SUCCESS, ERROR, TICK }

    // ── Component dimensions ─────────────────────────────────────
    // Source: Archetype 4 Button-in-Button, §5 Floating Glass Dock
    object Component {
        val buttonHeight: Dp = 56.dp       // Outer pill height (Archetype 4)
        val innerDiscSize: Dp = 44.dp      // Inner disc (Archetype 4: 44x44)
        val innerDiscMargin: Dp = 6.dp     // 4-6dp inner margin
        val dockHeight: Dp = 64.dp         // §5 dock height
        val dockMarginH: Dp = 20.dp        // §5 dock 20dp margin
        val dockMarginBottom: Dp = 24.dp   // §5 dock 24dp bottom offset
        val fabSize: Dp = 56.dp            // Floating action disc
        val discButtonSize: Dp = 44.dp     // Circular action disc (Archetype 3: 44-56dp)
        val glassDiscSize: Dp = 44.dp      // Alias for discButtonSize
    }

    // ════════════════════════════════════════════════════════════════
    // BACKWARD-COMPATIBLE ALIASES — existing screens reference these.
    // Remove after each screen is rewritten to the new names.
    // ════════════════════════════════════════════════════════════════

    /** Old glass levels (§12). Kept for GlassStyle.kt compilation. */
    data class GlassLevel(val blurDp: Dp, val saturate: Float, val scrimAlpha: Float, val shadowDp: Dp)

    object Glass {
        val thin    = GlassLevel(blurDp = 12.dp, saturate = 1.6f, scrimAlpha = 0.55f, shadowDp = 4.dp)
        val regular = GlassLevel(blurDp = 24.dp, saturate = 1.8f, scrimAlpha = 0.68f, shadowDp = 12.dp)
        val thick   = GlassLevel(blurDp = 36.dp, saturate = 2.0f, scrimAlpha = 0.80f, shadowDp = 20.dp)
    }
}

