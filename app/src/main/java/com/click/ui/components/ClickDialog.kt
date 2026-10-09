package com.click.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.click.R
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickFx
import com.click.ui.theme.ClickText
import com.click.ui.theme.LocalPalette
import com.click.ui.theme.LocalReducedMotion
import com.click.ui.theme.SwitzerFamily

/**
 * Pinterest-style Tactile Decision Modal.
 *
 * Characteristics:
 * - Continuous squircle container (R28dp) with specular top-rim lighting.
 * - Ultra-diffuse penumbra ambient shadow.
 * - Smooth physics-based spring scale (0.92f -> 1.0f) and scrim fade.
 * - Paired tactile action pills: Ghost cancel + Accent/Danger commit.
 */
@Composable
fun ClickDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    title: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String? = null,
    danger: Boolean = false,
    origin: TransformOrigin = TransformOrigin(0.5f, 0.5f),
) {
    val palette = LocalPalette.current
    val reduced = LocalReducedMotion.current
    val haptics = LocalHapticFeedback.current
    var present by remember { mutableStateOf(visible) }
    val scale = remember { Animatable(0.92f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(visible) {
        if (visible) {
            present = true
            if (reduced) {
                scale.snapTo(1f)
                alpha.snapTo(1f)
            } else {
                scale.snapTo(0.94f)
                alpha.snapTo(0f)
                coroutineScope {
                    launch {
                        scale.animateTo(
                            1f,
                            androidx.compose.animation.core.spring(dampingRatio = 0.82f, stiffness = 600f),
                        )
                    }
                    launch {
                        alpha.animateTo(
                            1f,
                            androidx.compose.animation.core.spring(dampingRatio = 0.82f, stiffness = 600f),
                        )
                    }
                }
            }
        } else if (present) {
            if (!reduced) {
                coroutineScope {
                    launch {
                        alpha.animateTo(
                            0f,
                            androidx.compose.animation.core.spring(dampingRatio = 0.90f, stiffness = 750f),
                        )
                    }
                    launch {
                        scale.animateTo(
                            0.94f,
                            androidx.compose.animation.core.spring(dampingRatio = 0.90f, stiffness = 750f),
                        )
                    }
                }
            }
            present = false
        }
    }

    if (!present) return
    BackHandler(onBack = onDismiss)

    val isDark = palette.isDark
    val dialogBg = if (isDark) Click.Dark.surfaceElevated else Click.Light.surfaceCard
    val rimColor = if (isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.85f)
    val shadowColor = if (isDark) Color.Black.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.16f)
    val dialogShape = RoundedCornerShape(28.dp)
    val pillShape = RoundedCornerShape(Click.Radius.pill)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.scrim.copy(alpha = 0.50f * alpha.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .padding(Click.Space.screenPad)
                .widthIn(max = 340.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    this.alpha = alpha.value
                    transformOrigin = origin
                    shadowElevation = 24.dp.toPx()
                    shape = dialogShape
                    spotShadowColor = shadowColor
                    ambientShadowColor = shadowColor
                }
                .clip(dialogShape)
                .background(dialogBg)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(listOf(rimColor, Color.Transparent)),
                    shape = dialogShape,
                )
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ClickText(
                text = title,
                type = Click.Typography.cardHeader.copy(size = 18.sp),
                color = palette.text,
            )

            ClickText(
                text = body,
                type = Click.Typography.body,
                color = palette.textSecondary,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Cancel / Secondary Action
                val cancelText = dismissLabel ?: stringResource(R.string.alarm_cancel)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(pillShape)
                        .background(palette.surfaceRecessed)
                        .clickable {
                            ClickFx.perform(haptics, Click.Feedback.SNAP)
                            onDismiss()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = cancelText,
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = SwitzerFamily,
                            color = palette.text,
                            textAlign = TextAlign.Center,
                        ),
                    )
                }

                // Confirm / Primary Action
                val confirmColor = if (danger) palette.accent else palette.accent
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(pillShape)
                        .background(confirmColor)
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.35f), Color.Transparent),
                            ),
                            shape = pillShape,
                        )
                        .clickable {
                            ClickFx.perform(haptics, Click.Feedback.SNAP)
                            onConfirm()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = confirmLabel,
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = SwitzerFamily,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        ),
                    )
                }
            }
        }
    }
}
