package com.click.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.click.icon.ClickIcon
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickFx
import com.click.ui.theme.LocalAppFontFamily
import com.click.ui.theme.LocalPalette
import com.click.ui.theme.LocalReducedMotion
import com.click.ui.theme.SwitzerFamily
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Pinterest-inspired Floating Tactile Dock Navigation.
 *
 * Performance Architecture:
 * - Reads progress via lambda [progress: () -> Float] directly inside [graphicsLayer].
 * - ZERO composable recompositions during horizontal drag/scroll.
 * - Hardware-accelerated RenderThread indicator translation.
 * - Dual-layer crossfade for tab icons and text: 0 latency, 120fps fluid tinting.
 * - Solid tactile neu-minimalist surface per Pinterest skill (zero glass/blur/frosted).
 */
@Composable
fun NavBar(
    progress: () -> Float,
    onTabSelected: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current

    val tabs = ClickTab.entries
    val isDark = ClickColors.isDark

    val dockShape = CircleShape

    // Solid surface colors per Pinterest skill
    val dockBgColor = if (isDark) Click.Dark.surfaceCard else Click.Light.surfaceCard
    val dockRimColor = if (isDark) {
        Color.White.copy(alpha = Click.SpecularRim.darkStrength)
    } else {
        Color.White.copy(alpha = Click.SpecularRim.lightStrength)
    }

    val shadowColor = if (isDark) {
        Color.Black.copy(alpha = Click.Shadow.dockAlpha)
    } else {
        Color.Black.copy(alpha = Click.Shadow.ambientAlphaLight)
    }

    // Outer alignment container with screen and insets padding
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                horizontal = Click.Component.dockMarginH,
                vertical = Click.Component.dockMarginBottom,
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Dock capsule shell
        Box(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .height(Click.Component.dockHeight) // 64.dp
                .drawWithCache {
                    val paint = Paint().apply {
                        asFrameworkPaint().apply {
                            color = shadowColor.toArgb()
                            setShadowLayer(
                                24.dp.toPx(),
                                0f,
                                8.dp.toPx(),
                                shadowColor.toArgb(),
                            )
                        }
                    }
                    val rPx = size.height / 2f
                    onDrawBehind {
                        drawIntoCanvas { canvas ->
                            canvas.drawRoundRect(
                                0f, 0f, size.width, size.height,
                                rPx, rPx, paint,
                            )
                        }
                    }
                }
                .clip(dockShape)
                .background(dockBgColor)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(dockRimColor, Color.Transparent),
                        startY = 0f,
                        endY = with(density) { Click.Component.dockHeight.toPx() },
                    ),
                    shape = dockShape,
                ),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            ) {
                val totalWidthPx = constraints.maxWidth.toFloat()
                val tabCount = tabs.size
                val tabWidthPx = totalWidthPx / tabCount
                val tabWidthDp = maxWidth / tabCount
                val indicatorHeightDp = maxHeight

                val indicatorShape = CircleShape
                val indicatorBg = if (isDark) {
                    Click.Dark.surfaceElevated // #171A20
                } else {
                    Click.Light.surfaceRecessed // #F0E8DF debossed tactile well
                }
                val indicatorRim = if (isDark) {
                    Color.White.copy(alpha = 0.16f)
                } else {
                    Color.White.copy(alpha = 0.85f)
                }

                // The physical sliding well / capsule: 100% RenderThread animation via graphicsLayer
                Box(
                    modifier = Modifier
                        .width(tabWidthDp)
                        .height(indicatorHeightDp)
                        .graphicsLayer {
                            val p = progress()
                            val visualP = if (isRtl) (tabCount - 1 - p) else p
                            translationX = visualP * tabWidthPx
                        }
                        .clip(indicatorShape)
                        .background(indicatorBg)
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(indicatorRim, Color.Transparent),
                                startY = 0f,
                                endY = with(density) { indicatorHeightDp.toPx() },
                            ),
                            shape = indicatorShape,
                        ),
                )

                // Interactive row of tabs
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val activeColor = if (isDark) Color.White else Click.Light.text
                        val inactiveColor = if (isDark) Click.Dark.textSecondary else Click.Light.textSecondary

                        val interactionSource = remember { MutableInteractionSource() }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(indicatorShape)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    role = Role.Tab,
                                    onClick = {
                                        ClickFx.perform(haptics, Click.Feedback.SNAP)
                                        onTabSelected(index)
                                    },
                                )
                                .padding(horizontal = 1.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            // Inactive layer (Base)
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                ClickIcon(
                                    imageVector = tab.icon,
                                    contentDescription = null,
                                    size = 20.dp,
                                    tint = inactiveColor,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                BasicText(
                                    text = tab.label,
                                    style = TextStyle(
                                        color = inactiveColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        fontFamily = LocalAppFontFamily.current,
                                        letterSpacing = (-0.35).sp,
                                        textAlign = TextAlign.Center,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Clip,
                                    softWrap = false,
                                )
                            }

                            // Active layer (Overlaid with RenderThread alpha crossfade)
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        val p = progress()
                                        val dist = abs(p - index)
                                        alpha = (1f - dist * 1.5f).coerceIn(0f, 1f)
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                ClickIcon(
                                    imageVector = tab.icon,
                                    contentDescription = null,
                                    size = 20.dp,
                                    tint = activeColor,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                BasicText(
                                    text = tab.label,
                                    style = TextStyle(
                                        color = activeColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = LocalAppFontFamily.current,
                                        letterSpacing = (-0.35).sp,
                                        textAlign = TextAlign.Center,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Clip,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Backwards-compatible overload for static Float progress callers. */
@Composable
fun NavBar(
    progress: Float,
    onTabSelected: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    NavBar(
        progress = { progress },
        onTabSelected = onTabSelected,
        modifier = modifier,
    )
}

/** Backwards-compatible overload for NavPagerState callers. */
@Composable
fun NavBar(
    pager: NavPagerState,
    onTabSelected: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val reduced = LocalReducedMotion.current
    val scope = rememberCoroutineScope()
    NavBar(
        progress = { pager.progress },
        onTabSelected = { index ->
            scope.launch {
                pager.animateToPage(
                    page = index,
                    haptics = haptics,
                    reducedMotion = reduced,
                    onSettled = onTabSelected,
                )
            }
        },
        modifier = modifier,
    )
}
