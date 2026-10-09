package com.click

import com.click.nav.NavMath
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.abs

/** Gesture math is load-bearing (every swipe lands through it) — pinned here. */
class NavMathTest {

    @Test
    fun slowDrag_landsNearestProjection() {
        // Gentle release past halfway: projection carries it home.
        assertEquals(2, NavMath.settleTarget(1.4f, 0.3f, 5))
        assertEquals(1, NavMath.settleTarget(1.4f, -0.3f, 5))
    }

    @Test
    fun fling_directionWins() {
        // A fling commits exactly one page past the nearest in its direction.
        assertEquals(2, NavMath.settleTarget(1.1f, 3.0f, 5))
        assertEquals(1, NavMath.settleTarget(1.9f, -3.0f, 5))
    }

    @Test
    fun targets_clampToRange() {
        assertEquals(0, NavMath.settleTarget(-2f, -9f, 5))
        assertEquals(4, NavMath.settleTarget(9f, 9f, 5))
        // 4-tab shell (Alarm=0, Clock=1, Timer=2, Stopwatch=3)
        assertEquals(0, NavMath.settleTarget(-1f, -5f, 4))
        assertEquals(3, NavMath.settleTarget(8f, 10f, 4))
        assertEquals(1, NavMath.settleTarget(0.8f, 0.4f, 4))
    }

    @Test
    fun rubberband_resistsAndNeverPassesThrough() {
        val last = 4f
        val left = NavMath.rubberbanded(-2f, last)
        val right = NavMath.rubberbanded(6f, last)
        assertTrue(left < 0f && left > -2f)
        assertTrue(right > last && right < 6f)
        assertEquals(2f, NavMath.rubberbanded(2f, last), 0.001f)
    }

    @Test
    fun projection_matchesAppleForm() {
        // (v/1000)·d/(1−d), d = 0.998
        val expected = (1200f / 1000f) * 0.998f / 0.002f
        assertEquals(expected, NavMath.projectedOffset(0f, 1200f) - 0f, 0.01f)
        assertTrue(abs(NavMath.projectedOffset(0f, 1200f)) > 100f)
    }

    private fun assertTrue(v: Boolean) = org.junit.Assert.assertTrue(v)
}
