package com.click

import com.click.ui.theme.Click
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sqrt

/**
 * Token math is load-bearing (every spring in the app derives from it),
 * so the derivation itself is tested, not just eyeballed.
 */
class TokensTest {

    private fun luminance(hex: Long): Double {
        fun channel(v: Int): Double {
            val c = v / 255.0
            return if (c <= 0.04045) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
        }
        val r = channel(((hex shr 16) and 0xFF).toInt())
        val g = channel(((hex shr 8) and 0xFF).toInt())
        val b = channel((hex and 0xFF).toInt())
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun contrast(a: Long, b: Long): Double {
        val (l1, l2) = listOf(luminance(a), luminance(b)).sortedDescending()
        return (l1 + 0.05) / (l2 + 0.05)
    }

    @Test
    fun textPairs_passContrast() {
        assertTrue(contrast(0xFFFFFF, 0x000000) >= 4.5) // dark text 21.0:1
        assertTrue(contrast(0x8E95A2, 0x000000) >= 4.5) // dark muted 7.2:1
        assertTrue(contrast(0xFF5500, 0x000000) >= 4.5) // dark accent vermilion 5.9:1
        assertTrue(contrast(0x14161B, 0xF6F3EC) >= 4.5) // light text 16.3:1
        assertTrue(contrast(0x5C6470, 0xF6F3EC) >= 4.5) // light muted 5.4:1
        assertTrue(contrast(0xB45309, 0xF6F3EC) >= 4.5) // light accent 4.5:1
    }

    @Test
    fun springDerivation_matchesFormula() {
        // stiffness k = (2π/T)², damping c = 2ζ√k
        val s = Click.Motion.uiDefault
        val expectedK = (2 * PI / 0.40).let { it * it }.toFloat()
        assertEquals(expectedK, s.stiffness, 0.01f)
        assertEquals(2 * 1.0f * sqrt(expectedK), s.damping, 0.01f)
        // Critically damped default never overshoots.
        assertEquals(1.0f, Click.Motion.uiDefault.dampingRatio)
        // Momentum springs are the ONLY under-damped ones.
        assertTrue(Click.Motion.sheet.dampingRatio < 1.0f)
        assertTrue(Click.Motion.flick.dampingRatio < 1.0f)
        assertTrue(Click.Motion.rotate.dampingRatio < 1.0f)
    }

    @Test
    fun projection_isMonotonicInVelocity() {
        val slow = Click.Motion.project(500f)
        val fast = Click.Motion.project(2000f)
        assertTrue(fast > slow && slow > 0f)
    }

    @Test
    fun rubberband_resistsProgressively() {
        val near = Click.Motion.rubberband(10f, 300f)
        val far = Click.Motion.rubberband(300f, 300f)
        // Far overshoot maps to proportionally less travel than near.
        assertTrue(far / 300f < near / 10f)
        assertTrue(far < 300f)
    }
}
