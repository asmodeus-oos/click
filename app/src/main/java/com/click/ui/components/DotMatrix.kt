package com.click.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.click.ui.theme.ClickColors

/**
 * LED Dot-Matrix Display (synthesized from Pinterest Pin ...243965 & ...151640).
 *
 * Each character is rendered on a 5x7 circular dot grid.
 * Inactive matrix dots remain faintly visible (alpha 0.07) to simulate physical LED/LCD panel hardware.
 */
@Composable
fun DotMatrixDigit(
    char: Char,
    modifier: Modifier = Modifier,
    dotSize: Dp = 3.5.dp,
    dotSpacing: Dp = 2.dp,
    activeColor: Color = ClickColors.text,
    inactiveColor: Color = ClickColors.text.copy(alpha = 0.08f),
) {
    val cols = if (char == ':' || char == '.') 2 else 5
    val mask = if (char.code in 0..127) DOT_MASKS[char.code] else 0L

    val density = androidx.compose.ui.platform.LocalDensity.current
    val (dotRadius, stepX, stepY) = androidx.compose.runtime.remember(dotSize, dotSpacing, density) {
        val r = with(density) { dotSize.toPx() / 2f }
        val s = with(density) { (dotSize + dotSpacing).toPx() }
        Triple(r, s, s)
    }

    val offsets = androidx.compose.runtime.remember(dotRadius, stepX, stepY, cols) {
        Array(7 * cols) { i ->
            val row = i / cols
            val col = i % cols
            Offset(col * stepX + dotRadius, row * stepY + dotRadius)
        }
    }

    Canvas(
        modifier = modifier
            .width((dotSize * cols) + (dotSpacing * (cols - 1)))
            .height((dotSize * 7) + (dotSpacing * 6)),
    ) {
        for (i in 0 until (7 * cols)) {
            val isActive = (mask and (1L shl i)) != 0L
            drawCircle(
                color = if (isActive) activeColor else inactiveColor,
                radius = dotRadius,
                center = offsets[i],
            )
        }
    }
}

/**
 * Multi-character dot-matrix readout for times, timers, and metrics.
 */
@Composable
fun DotMatrixTimeDisplay(
    text: String,
    modifier: Modifier = Modifier,
    dotSize: Dp = 4.dp,
    dotSpacing: Dp = 2.dp,
    digitSpacing: Dp = 6.dp,
    activeColor: Color = ClickColors.text,
    inactiveColor: Color = ClickColors.text.copy(alpha = 0.07f),
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(digitSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        text.forEach { char ->
            DotMatrixDigit(
                char = char,
                dotSize = dotSize,
                dotSpacing = dotSpacing,
                activeColor = activeColor,
                inactiveColor = inactiveColor,
            )
        }
    }
}

private fun patternToMask(pattern: Array<String>, cols: Int): Long {
    var mask = 0L
    for (r in 0 until 7) {
        val rowStr = pattern.getOrNull(r) ?: continue
        for (c in 0 until cols) {
            if (c < rowStr.length && rowStr[c] == '1') {
                mask = mask or (1L shl (r * cols + c))
            }
        }
    }
    return mask
}

private val DOT_MASKS: LongArray = LongArray(128).apply {
    this['0'.code] = patternToMask(arrayOf("01110", "10001", "10011", "10101", "11001", "10001", "01110"), 5)
    this['1'.code] = patternToMask(arrayOf("00100", "01100", "00100", "00100", "00100", "00100", "01110"), 5)
    this['2'.code] = patternToMask(arrayOf("01110", "10001", "00001", "00010", "00100", "01000", "11111"), 5)
    this['3'.code] = patternToMask(arrayOf("11110", "00001", "00001", "01110", "00001", "00001", "11110"), 5)
    this['4'.code] = patternToMask(arrayOf("00010", "00110", "01010", "10010", "11111", "00010", "00010"), 5)
    this['5'.code] = patternToMask(arrayOf("11111", "10000", "11110", "00001", "00001", "10001", "01110"), 5)
    this['6'.code] = patternToMask(arrayOf("00110", "01000", "10000", "11110", "10001", "10001", "01110"), 5)
    this['7'.code] = patternToMask(arrayOf("11111", "00001", "00010", "00100", "01000", "01000", "01000"), 5)
    this['8'.code] = patternToMask(arrayOf("01110", "10001", "10001", "01110", "10001", "10001", "01110"), 5)
    this['9'.code] = patternToMask(arrayOf("01110", "10001", "10001", "01111", "00001", "00010", "01100"), 5)
    this[':'.code] = patternToMask(arrayOf("00", "11", "11", "00", "11", "11", "00"), 2)
    this['.'.code] = patternToMask(arrayOf("00", "00", "00", "00", "00", "11", "11"), 2)
    this['+'.code] = patternToMask(arrayOf("00000", "00100", "00100", "11111", "00100", "00100", "00000"), 5)
    this['-'.code] = patternToMask(arrayOf("00000", "00000", "00000", "11111", "00000", "00000", "00000"), 5)
    this[' '.code] = 0L
}
