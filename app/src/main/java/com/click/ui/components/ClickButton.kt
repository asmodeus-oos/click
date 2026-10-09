package com.click.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.click.nav.clickPressable
import com.click.ui.theme.Click
import com.click.ui.theme.ClickText
import com.click.ui.theme.LocalPalette

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp

enum class ButtonKind { Primary, Secondary, Ghost, Danger }

/**
 * Pill buttons. Primary hits 10.29:1 / 5.02:1 on the accent both themes;
 * press physics live in clickPressable — this file owns color and shape.
 */
@Composable
fun ClickButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.Primary,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
    clickLabel: String? = null,
) {
    val palette = LocalPalette.current
    val pillShape = RoundedCornerShape(Click.Radius.pill)
    val (bg, fg) = when (kind) {
        ButtonKind.Primary -> palette.accent to palette.onAccent
        ButtonKind.Secondary -> palette.surfaceElevated to palette.text
        ButtonKind.Ghost -> Color.Transparent to palette.accent
        ButtonKind.Danger -> palette.danger to palette.onAccent
    }

    val rimHighlight = when (kind) {
        ButtonKind.Primary -> Color.White.copy(alpha = 0.28f)
        ButtonKind.Secondary -> if (palette.isDark) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.85f)
        ButtonKind.Ghost -> Color.Transparent
        ButtonKind.Danger -> Color.White.copy(alpha = 0.28f)
    }

    Box(
        modifier = modifier
            .height(Click.Component.buttonHeight) // 56.dp
            .clip(pillShape)
            .background(bg)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(rimHighlight, Color.Transparent)
                ),
                shape = pillShape
            )
            .clickPressable(
                enabled = enabled,
                clickLabel = clickLabel ?: text,
                onClick = onClick,
            )
            .padding(horizontal = Click.Space.xl),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Click.Space.s),
        ) {
            if (icon != null) icon()
            ClickText(
                text = text,
                type = Click.Typography.label,
                color = fg,
                align = TextAlign.Center,
            )
        }
    }
}

/**
 * Circular Tactile Disc Button (Pinterest Pins ...291630 & ...151804).
 * Floating circular disc with subtle specular rim and tactile feedback.
 */
@Composable
fun ClickDiscButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = Click.Component.discButtonSize, // 44.dp
    backgroundColor: Color = Color.Unspecified,
    rimColor: Color = Color.Unspecified,
    enabled: Boolean = true,
    clickLabel: String = "Action",
    content: @Composable () -> Unit,
) {
    val palette = LocalPalette.current
    val resolvedBg = if (backgroundColor != Color.Unspecified) backgroundColor else palette.surfaceElevated
    val resolvedRim = if (rimColor != Color.Unspecified) rimColor else if (palette.isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.85f)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(resolvedBg)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(resolvedRim, Color.Transparent)
                ),
                shape = CircleShape
            )
            .clickPressable(
                enabled = enabled,
                clickLabel = clickLabel,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}


