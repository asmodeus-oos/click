package com.click

import com.click.ui.components.TactileCardVariant
import com.click.ui.theme.Click
import com.click.ui.theme.clickPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import androidx.compose.ui.unit.dp

/**
 * Unit tests verifying Phase 2 Core Primitives constraints and token alignments
 * per the Pinterest design skill (.agents/skills/click-design/SKILL.md).
 */
class PrimitivesTest {

    @Test
    fun radiiTokens_matchPinterestSkill() {
        // §4 Radii Scale: SquircleHero = 40.dp, SquircleCard = 32.dp, SquircleCompact = 20.dp, Pill = 9999.dp
        assertEquals(40.dp, Click.Radius.hero)
        assertEquals(32.dp, Click.Radius.card)
        assertEquals(20.dp, Click.Radius.compact)
        assertEquals(9999.dp, Click.Radius.pill)
    }

    @Test
    fun cardVariantRadii_mapCorrectly() {
        val heroRadius = when (TactileCardVariant.Hero) {
            TactileCardVariant.Hero -> Click.Radius.hero
            TactileCardVariant.Standard -> Click.Radius.card
            TactileCardVariant.Recessed -> Click.Radius.compact
        }
        val standardRadius = when (TactileCardVariant.Standard) {
            TactileCardVariant.Hero -> Click.Radius.hero
            TactileCardVariant.Standard -> Click.Radius.card
            TactileCardVariant.Recessed -> Click.Radius.compact
        }
        val recessedRadius = when (TactileCardVariant.Recessed) {
            TactileCardVariant.Hero -> Click.Radius.hero
            TactileCardVariant.Standard -> Click.Radius.card
            TactileCardVariant.Recessed -> Click.Radius.compact
        }

        assertEquals(40.dp, heroRadius)
        assertEquals(32.dp, standardRadius)
        assertEquals(20.dp, recessedRadius)
    }

    @Test
    fun buttonInButton_dimensionsMatchArchetype4() {
        // Archetype 4: Outer capsule 56dp height, inner disc 44dp x 44dp, 6dp margin
        assertEquals(56.dp, Click.Component.buttonHeight)
        assertEquals(44.dp, Click.Component.innerDiscSize)
        assertEquals(6.dp, Click.Component.innerDiscMargin)
        assertEquals(0.96f, Click.Motion.PRESS_SCALE, 0.001f)
    }

    @Test
    fun springSpecs_matchSkillArchetypes() {
        // §4 Motion Tokens: BouncySpring (380f, 0.70f), CrispSpring (450f, 0.85f)
        assertEquals(380f, Click.Motion.bouncy.stiffness, 0.1f)
        assertEquals(0.70f, Click.Motion.bouncy.dampingRatio, 0.01f)

        assertEquals(450f, Click.Motion.crisp.stiffness, 0.1f)
        assertEquals(0.85f, Click.Motion.crisp.dampingRatio, 0.01f)
    }

    @Test
    fun palettes_haveDistinctLightAndDarkSurfaces() {
        val light = clickPalette(dark = false)
        val dark = clickPalette(dark = true)

        assertEquals(false, light.isDark)
        assertEquals(true, dark.isDark)

        // Light mode is warm champagne
        assertEquals(Click.Light.background, light.background)
        assertEquals(Click.Light.surfaceCard, light.surfaceCard)
        assertEquals(Click.Light.surfaceRecessed, light.surfaceRecessed)

        // Dark mode is OLED black
        assertEquals(Click.Dark.background, dark.background)
        assertEquals(Click.Dark.surfaceCard, dark.surfaceCard)
        assertEquals(Click.Dark.surfaceSunken, dark.surfaceRecessed)

        // Vermilion accent on both themes
        assertEquals(Click.Accent.vermilion, light.accent)
        assertEquals(Click.Accent.vermilion, dark.accent)
    }
}
