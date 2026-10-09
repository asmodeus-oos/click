package com.click.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.click.icon.ClickIcon
import com.click.icon.SolarIcons
import com.click.nav.clickPressable
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickFx
import com.click.ui.theme.SwitzerFamily
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay

/**
 * Tactile Undo Popup Banner (Pinterest Neu-Minimalist Tactile Floating Pill).
 *
 * Directives:
 * - Floating squircle pill dock with ultra-diffuse ambient shadow
 * - Top specular rim highlight (1dp gradient)
 * - Leading icon in subtle recessed circular disc (e.g. SolarIcons.Trash)
 * - Clear primary title & subtitle
 * - Tactile "UNDO" pill button with press animation & haptics
 * - Tactile 34dp circular "✕" close button with SolarIcons.Close
 * - Auto-dismisses after 3 seconds (LaunchedEffect)
 * - Elevated bottom padding (176dp) and zIndex (25f) to ensure it is never obstructed by FAB or nav dock.
 */
@Composable
fun TactileUndoBanner(
    visible: Boolean,
    message: String,
    subtitle: String? = null,
    icon: ImageVector = SolarIcons.Trash,
    onUndo: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    autoDismissSeconds: Int = 3,
) {
    if (visible && autoDismissSeconds > 0) {
        LaunchedEffect(message, visible) {
            delay(autoDismissSeconds * 1000L)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
            .zIndex(25f)
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 176.dp, start = 16.dp, end = 16.dp),
    ) {
        val isDark = ClickColors.isDark
        val bannerShape = RoundedCornerShape(24.dp)
        val haptics = LocalHapticFeedback.current

        val bgColor = if (isDark) Click.Dark.surfaceElevated else Click.Light.surfaceCard
        val rimColor = if (isDark) Color.White.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.90f)
        val shadowColor = if (isDark) Color.Black.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.08f)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawWithCache {
                    val paint = Paint().apply {
                        asFrameworkPaint().apply {
                            color = shadowColor.toArgb()
                            setShadowLayer(
                                28.dp.toPx(),
                                0f,
                                10.dp.toPx(),
                                shadowColor.toArgb(),
                            )
                        }
                    }
                    val rPx = 24.dp.toPx()
                    onDrawBehind {
                        drawIntoCanvas { canvas ->
                            canvas.drawRoundRect(
                                0f, 0f, size.width, size.height,
                                rPx, rPx, paint,
                            )
                        }
                    }
                }
                .clip(bannerShape)
                .background(bgColor)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(rimColor, Color.Transparent),
                    ),
                    shape = bannerShape,
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Leading: Icon + Text
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(ClickColors.accent.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        ClickIcon(
                            imageVector = icon,
                            contentDescription = null,
                            size = 18.dp,
                            tint = ClickColors.accent,
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        BasicText(
                            text = message,
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = SwitzerFamily,
                                color = ClickColors.text,
                            ),
                        )
                        if (subtitle != null) {
                            BasicText(
                                text = subtitle,
                                style = TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Normal,
                                    fontFamily = SwitzerFamily,
                                    color = ClickColors.textSecondary,
                                ),
                            )
                        }
                    }
                }

                // Trailing: Undo Pill + Close Disc
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Undo Tactile Pill Button
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(9999.dp))
                            .background(ClickColors.accent)
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.35f), Color.Transparent),
                                ),
                                shape = RoundedCornerShape(9999.dp),
                            )
                            .clickPressable(
                                clickLabel = "Undo",
                                onClick = {
                                    ClickFx.perform(haptics, Click.Feedback.COMMIT)
                                    onUndo()
                                },
                            )
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText(
                            text = "UNDO",
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = SwitzerFamily,
                                letterSpacing = 0.5.sp,
                                color = Color.White,
                            ),
                        )
                    }

                    // Tactile Close Disc Button
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(ClickColors.surfaceRecessed)
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    listOf(
                                        if (isDark) Color.White.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.80f),
                                        Color.Transparent,
                                    ),
                                ),
                                shape = CircleShape,
                            )
                            .clickPressable(
                                clickLabel = "Close",
                                onClick = {
                                    ClickFx.perform(haptics, Click.Feedback.SNAP)
                                    onDismiss()
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        ClickIcon(
                            imageVector = SolarIcons.Close,
                            contentDescription = "Close",
                            size = 18.dp,
                            tint = ClickColors.textSecondary,
                        )
                    }
                }
            }
        }
    }
}
