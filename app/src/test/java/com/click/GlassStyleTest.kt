package com.click

import com.click.glass.GlassLevel
import com.click.glass.glassStyle
import com.click.glass.rimUniforms
import com.click.ui.theme.clickPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Glass token math that must hold without a device: level ordering,
 * fallback opacity, and uniform packing ranges.
 */
class GlassStyleTest {

    @Test
    fun levels_orderByBlur() {
        val dark = clickPalette(true)
        val thin = glassStyle(GlassLevel.THIN, dark, false)
        val regular = glassStyle(GlassLevel.REGULAR, dark, false)
        val thick = glassStyle(GlassLevel.THICK, dark, false)
        assertTrue(thin.blurDp < regular.blurDp)
        assertTrue(regular.blurDp < thick.blurDp)
        assertTrue(thin.saturate <= regular.saturate)
        assertTrue(regular.saturate <= thick.saturate)
    }

    @Test
    fun fallback_isNearSolid() {
        val dark = clickPalette(true)
        val fallback = glassStyle(GlassLevel.REGULAR, dark, true)
        assertEquals(0, fallback.blurDp.value.toInt())
        assertEquals(0f, fallback.rimStrength, 0.001f)
        assertTrue(fallback.fallbackAlpha >= 0.85f)
    }

    @Test
    fun lightTheme_usesThinnerFrostAndHigherSaturation() {
        val dark = glassStyle(GlassLevel.REGULAR, clickPalette(true), false)
        val light = glassStyle(GlassLevel.REGULAR, clickPalette(false), false)
        assertTrue(light.blurDp < dark.blurDp)
        assertTrue(light.saturate > dark.saturate)
    }

    @Test
    fun rimUniforms_packFiniteValues() {
        val style = glassStyle(GlassLevel.REGULAR, clickPalette(true), false)
        val u = rimUniforms(300f, 200f, 28f, style)
        listOf(
            u.widthPx, u.heightPx, u.radiusPx, u.rimStrength,
            u.rimR, u.rimG, u.rimB, u.rimA,
            u.glowStrength, u.glowR, u.glowG, u.glowB, u.glowA,
        ).forEach { assertTrue(it.isFinite()) }
        assertEquals(300f, u.widthPx, 0.001f)
        assertEquals(28f, u.radiusPx, 0.001f)
    }
}
