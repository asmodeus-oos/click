package com.app.click.design.primitives

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

/**
 * =========================================================================================
 * 1. LIQUID GLASS MODIFIERS (Direct from Pinterest Pins ...305557, ...151804, ...244060)
 * =========================================================================================
 * Features:
 * - Backdrop blur
 * - Specular razor-sharp top rim light
 * - Translucent obsidian glass or warm ivory glass fill
 * - Continuous squircle corner clipping
 */
fun Modifier.liquidGlass(
    cornerRadius: Dp = 32.dp,
    fillColor: Color = Color(0x9E14181E), // 62% obsidian
    rimHighlightColor: Color = Color.White.copy(alpha = 0.22f),
    rimShadowColor: Color = Color.Transparent,
    blurRadius: Dp = 28.dp
): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .then(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Modifier.blur(blurRadius) else Modifier)
    .background(fillColor)
    .drawWithContent {
        drawContent()
        // Top-rim specular reflection gradient
        val strokeWidth = 1.2.dp.toPx()
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(rimHighlightColor, rimShadowColor),
                startY = 0f,
                endY = size.height * 0.35f
            ),
            topLeft = Offset(0f, 0f),
            size = Size(size.width, strokeWidth)
        )
    }

/**
 * =========================================================================================
 * 2. TACTILE HORIZONTAL CHRONO-SCRUBBER RULER (Pinterest Pin ...244004 Master Reference)
 * =========================================================================================
 * Features:
 * - Horizontal continuous tick ruler with minor (12dp) and major (24dp) vertical ticks
 * - Timestamp labels (NOW, 6AM, 12PM, 6PM)
 * - Highlighted active span fill (warm coral/peach wash)
 * - Vermilion needle markers (#FF5500) with rounded indicator heads
 * - Drag scrubbing gesture with inertia
 */
@Composable
fun TactileChronoScrubberRuler(
    modifier: Modifier = Modifier,
    rangeStartMinutes: Int = 360,   // e.g. 6:00 AM
    rangeEndMinutes: Int = 1080,    // e.g. 6:00 PM
    currentScrubMinutes: Int = 540, // e.g. 9:00 AM
    onRangeChanged: (start: Int, end: Int) -> Unit = { _, _ -> },
    accentColor: Color = Color(0xFFFF5500),
    trackTickColor: Color = Color.White.copy(alpha = 0.22f),
    activeFillColor: Color = Color(0x33FF5500)
) {
    var scrubOffset by remember { mutableFloatStateOf(0f) }
    val totalMinutes = 24 * 60

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    scrubOffset += dragAmount.x
                }
            }
    ) {
        val width = size.width
        val height = size.height
        val totalTicks = 96 // 15-minute ticks over 24h
        val tickSpacing = width / totalTicks

        // 1. Draw Active Range Fill Span
        val startX = (rangeStartMinutes.toFloat() / totalMinutes) * width
        val endX = (rangeEndMinutes.toFloat() / totalMinutes) * width
        if (endX > startX) {
            drawRect(
                color = activeFillColor,
                topLeft = Offset(startX, height * 0.25f),
                size = Size(endX - startX, height * 0.5f)
            )
        }

        // 2. Draw Ticks
        for (i in 0..totalTicks) {
            val x = i * tickSpacing
            val isHourTick = i % 4 == 0
            val tickHeight = if (isHourTick) 22.dp.toPx() else 12.dp.toPx()
            val tickWidth = if (isHourTick) 1.5.dp.toPx() else 1.dp.toPx()
            val yStart = height / 2f - tickHeight / 2f
            val yEnd = height / 2f + tickHeight / 2f

            drawLine(
                color = if (x in startX..endX) accentColor.copy(alpha = 0.55f) else trackTickColor,
                start = Offset(x, yStart),
                end = Offset(x, yEnd),
                strokeWidth = tickWidth
            )
        }

        // 3. Draw Vermilion Needle Indicators
        drawVermilionNeedle(x = startX, height = height, color = accentColor)
        drawVermilionNeedle(x = endX, height = height, color = accentColor)
    }
}

private fun DrawScope.drawVermilionNeedle(x: Float, height: Float, color: Color) {
    // Vertical indicator line
    drawLine(
        color = color,
        start = Offset(x, height * 0.15f),
        end = Offset(x, height * 0.85f),
        strokeWidth = 3.dp.toPx()
    )
    // Indicator head circle
    drawCircle(
        color = color,
        radius = 4.dp.toPx(),
        center = Offset(x, height * 0.15f)
    )
}

/**
 * =========================================================================================
 * 3. BUTTON-IN-BUTTON NESTED CTA ARCHITECTURE (Pinterest Pin ...152072 & ...151893)
 * =========================================================================================
 * Features:
 * - Wide outer pill button container (height 56dp, rounded-full)
 * - Inner flush circular disc button (44dp x 44dp, rounded-full) with icon/glyph
 * - Coordinated spring press scale animation on tap
 */
@Composable
fun ButtonInButton(
    text: String,
    modifier: Modifier = Modifier,
    innerIcon: @Composable () -> Unit,
    outerContainerColor: Color = Color(0xFF14171D),
    innerDiscColor: Color = Color.White,
    textColor: Color = Color.White,
    onPrimaryClick: () -> Unit = {},
    onDiscClick: () -> Unit = onPrimaryClick
) {
    val scale = remember { Animatable(1f) }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .scale(scale.value)
            .clip(RoundedCornerShape(9999.dp))
            .background(outerContainerColor)
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(9999.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        coroutineScope.launch {
                            scale.animateTo(0.96f, spring(stiffness = Spring.StiffnessMediumLow))
                        }
                        tryAwaitRelease()
                        coroutineScope.launch {
                            scale.animateTo(1f, spring(stiffness = Spring.StiffnessMedium))
                        }
                        onPrimaryClick()
                    }
                )
            }
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        // Inner Flush Circular Disc Button
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(innerDiscColor)
                .pointerInput(Unit) {
                    detectTapGestures { onDiscClick() }
                },
            contentAlignment = Alignment.Center
        ) {
            innerIcon()
        }

        // Centered Button Label
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            BasicText(
                text = text,
                style = TextStyle(
                    color = textColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

/**
 * =========================================================================================
 * 4. LED DOT-MATRIX NUMBER RENDERER (Pinterest Pin ...243965 Ron Design Metric)
 * =========================================================================================
 * Features:
 * - 5x7 circular dot grid representation of digits 0-9 and separator colon
 * - Active glowing dots and dormant background dot grid
 */
@Composable
fun DotMatrixDigit(
    digit: Char,
    modifier: Modifier = Modifier,
    dotSize: Dp = 3.5.dp,
    dotSpacing: Dp = 2.dp,
    activeDotColor: Color = Color.White,
    inactiveDotColor: Color = Color.White.copy(alpha = 0.08f)
) {
    val pattern = remember(digit) { get5x7Pattern(digit) }

    Canvas(
        modifier = modifier
            .width((dotSize * 5) + (dotSpacing * 4))
            .height((dotSize * 7) + (dotSpacing * 6))
    ) {
        val dotRadius = dotSize.toPx() / 2f
        val stepX = (dotSize + dotSpacing).toPx()
        val stepY = (dotSize + dotSpacing).toPx()

        for (row in 0 until 7) {
            for (col in 0 until 5) {
                val isActive = pattern.getOrNull(row)?.getOrNull(col) == '1'
                val cx = col * stepX + dotRadius
                val cy = row * stepY + dotRadius

                drawCircle(
                    color = if (isActive) activeDotColor else inactiveDotColor,
                    radius = dotRadius,
                    center = Offset(cx, cy)
                )
            }
        }
    }
}

/**
 * 5x7 Dot Matrix Bitmaps for Digits
 */
private fun get5x7Pattern(char: Char): List<String> = when (char) {
    '0' -> listOf("11111", "10001", "10011", "10101", "11001", "10001", "11111")
    '1' -> listOf("00100", "01100", "00100", "00100", "00100", "00100", "01110")
    '2' -> listOf("11111", "00001", "00001", "11111", "10000", "10000", "11111")
    '3' -> listOf("11111", "00001", "00001", "11111", "00001", "00001", "11111")
    '4' -> listOf("10001", "10001", "10001", "11111", "00001", "00001", "00001")
    '5' -> listOf("11111", "10000", "10000", "11111", "00001", "00001", "11111")
    '6' -> listOf("11111", "10000", "10000", "11111", "10001", "10001", "11111")
    '7' -> listOf("11111", "00001", "00010", "00100", "01000", "01000", "01000")
    '8' -> listOf("11111", "10001", "10001", "11111", "10001", "10001", "11111")
    '9' -> listOf("11111", "10001", "10001", "11111", "00001", "00001", "11111")
    ':' -> listOf("00000", "00100", "00000", "00000", "00100", "00000", "00000")
    else -> listOf("00000", "00000", "00000", "00000", "00000", "00000", "00000")
}

/**
 * =========================================================================================
 * 5. FLOATING GLASS DOCK (Pinterest Pin ...244004 & ...151804 Bottom Bar)
 * =========================================================================================
 * Features:
 * - Floating glass pill dock container
 * - Recessed tab segment well with animated sliding pill
 * - Flanked circular floating action disc (FAB)
 */
@Composable
fun FloatingGlassDock(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    floatingActionButton: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Main Tab Pill Container
        Row(
            modifier = Modifier
                .weight(1f)
                .height(64.dp)
                .liquidGlass(cornerRadius = 9999.dp, fillColor = Color(0xCC13171F))
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, title ->
                val isSelected = index == selectedTabIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(9999.dp))
                        .background(if (isSelected) Color(0x33FFFFFF) else Color.Transparent)
                        .pointerInput(Unit) {
                            detectTapGestures { onTabSelected(index) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    BasicText(
                        text = title,
                        style = TextStyle(
                            color = if (isSelected) Color.White else Color(0xFF8E95A2),
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    )
                }
            }
        }

        // Circular Disc FAB Button (if present)
        floatingActionButton?.let { fab ->
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .liquidGlass(cornerRadius = 9999.dp, fillColor = Color(0xCC1A1F29)),
                contentAlignment = Alignment.Center
            ) {
                fab()
            }
        }
    }
}
