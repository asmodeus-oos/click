package com.click.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors

/**
 * Tactile Card Archetypes from Pinterest Design Skill.
 * - STANDARD: Bento tile with R32dp squircle corners (Archetype 2 & 3).
 * - HERO: Dominant display container with R40dp squircle corners.
 * - RECESSED: Debossed sunken segment well (Archetype 1 & 3).
 *
 * 100% Solid tactile surfaces (NO glass/blur per constraints), with
 * directional specular top-rim lighting and diffuse penumbra borders.
 */
enum class TactileCardVariant {
    Standard,
    Hero,
    Recessed,
}

@Composable
fun TactileCard(
    modifier: Modifier = Modifier,
    variant: TactileCardVariant = TactileCardVariant.Standard,
    cornerRadius: Dp = when (variant) {
        TactileCardVariant.Hero -> Click.Radius.hero        // 40.dp
        TactileCardVariant.Standard -> Click.Radius.card    // 32.dp
        TactileCardVariant.Recessed -> Click.Radius.compact // 20.dp
    },
    backgroundColor: Color = Color.Unspecified,
    contentPadding: Dp = Click.Space.cardInner, // 24.dp
    content: @Composable BoxScope.() -> Unit
) {
    val resolvedBg = if (backgroundColor != Color.Unspecified) {
        backgroundColor
    } else {
        when (variant) {
            TactileCardVariant.Recessed -> ClickColors.surfaceRecessed
            TactileCardVariant.Hero -> ClickColors.surfaceElevated
            TactileCardVariant.Standard -> ClickColors.surfaceCard
        }
    }
    val shape = RoundedCornerShape(cornerRadius)
    val isDark = ClickColors.isDark

    val rimHighlightColor = if (isDark) {
        Color.White.copy(alpha = Click.SpecularRim.darkStrength)
    } else {
        Color.White.copy(alpha = Click.SpecularRim.lightStrength)
    }

    val sideBorderColor = if (isDark) {
        Color.White.copy(alpha = 0.06f)
    } else {
        Color.Black.copy(alpha = 0.05f)
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(resolvedBg)
            .then(
                if (variant == TactileCardVariant.Recessed) {
                    // Sunken well: subtle recessed hairline
                    Modifier.border(
                        width = 1.dp,
                        color = if (isDark) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.06f),
                        shape = shape
                    )
                } else {
                    // Elevated/Standard: directional specular top-rim light gradient
                    Modifier
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(rimHighlightColor, sideBorderColor),
                                startY = 0f,
                                endY = 120f
                            ),
                            shape = shape
                        )
                        .drawWithContent {
                            drawContent()
                            // Top-rim specular reflection highlight line
                            val strokeH = 1.2.dp.toPx()
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        rimHighlightColor,
                                        rimHighlightColor,
                                        Color.Transparent
                                    )
                                ),
                                topLeft = Offset(0f, 0f),
                                size = Size(size.width, strokeH)
                            )
                        }
                }
            )
            .padding(contentPadding),
        content = content
    )
}
