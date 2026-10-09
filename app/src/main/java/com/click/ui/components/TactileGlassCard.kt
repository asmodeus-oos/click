package com.click.ui.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Backward-compatible bridge to [TactileCard].
 * Per core constraint: 100% solid tactile surfaces, NO glass/blur/translucency.
 */
@Composable
fun TactileGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 32.dp,
    backgroundColor: Color = Color.Unspecified,
    rimColor: Color = Color.Unspecified,
    content: @Composable BoxScope.() -> Unit,
) {
    TactileCard(
        modifier = modifier,
        variant = TactileCardVariant.Standard,
        cornerRadius = cornerRadius,
        backgroundColor = backgroundColor,
        contentPadding = 20.dp,
        content = content,
    )
}
