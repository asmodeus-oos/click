package com.click.icon

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors

/**
 * Custom icon composable for Solar Linear icons.
 * - Tints with the provided color (defaults to palette text)
 * - Mirrors horizontally in RTL layouts when autoMirror is true
 * - Default size from Click.Icon.grid (24dp)
 * - No Material, no ripple
 *
 * Pinterest skill: Solar icon set, Linear type, one stroke weight.
 */
@Composable
fun ClickIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = ClickColors.text,
    size: Dp = Click.Icon.grid,
    autoMirror: Boolean = false,
) {
    val layoutDirection = LocalLayoutDirection.current
    val shouldMirror = autoMirror && layoutDirection == LayoutDirection.Rtl
    val painter = rememberVectorPainter(imageVector)

    Box(
        modifier = modifier
            .size(size)
            .then(
                if (shouldMirror) Modifier.scale(scaleX = -1f, scaleY = 1f)
                else Modifier
            )
            .paint(
                painter = painter,
                colorFilter = ColorFilter.tint(tint),
                contentScale = ContentScale.Fit,
            )
            .then(
                if (contentDescription != null) {
                    Modifier.semantics {
                        this.contentDescription = contentDescription
                        this.role = Role.Image
                    }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center,
    ) { /* icon drawn via paint modifier */ }
}
