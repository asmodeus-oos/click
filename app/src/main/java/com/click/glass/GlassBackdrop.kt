package com.click.glass

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot

/**
 * Shared atmosphere + alignment anchor for glass surfaces.
 *
 * Honest architecture note: Compose 1.12 exposes NO public API to capture
 * arbitrary composed content into an offscreen buffer (GraphicsLayer
 * instantiation is internal-only; verified against the artifacts). So this
 * engine does not sample pixels at all:
 * - The backdrop draws the [atmosphere] blob field.
 * - Each glass surface (sibling, never child/nested) draws the SAME field,
 *   translated by the live inter-origin offset, enlarged and softened —
 *   which reads as frost over atmospheric backgrounds.
 * - Rims, speculars and tint are real (AGSL + tokens).
 * Over photo/list content the frost is tint-dominant rather than refractive;
 * that is the documented limit until a sampling pass (View-capture or window
 * blur-behind for sheets) lands. Movement still auto-tracks via live origins.
 */
data class GlassBlob(
    val color: Color,
    /** Fractions of the backdrop size. */
    val fx: Float,
    val fy: Float,
    val radiusFraction: Float,
)

data class GlassAtmosphere(val blobs: List<GlassBlob>)

class GlassBackdrop internal constructor(
    internal val atmosphere: GlassAtmosphere,
) {
    internal var origin: Offset = Offset.Zero
}

@Composable
fun rememberGlassBackdrop(atmosphere: GlassAtmosphere): GlassBackdrop =
    remember(atmosphere) { GlassBackdrop(atmosphere) }

/** Anchor + origin tracker. Pair with [GlassAtmosphereField] for the paint. */
fun Modifier.glassSource(backdrop: GlassBackdrop): Modifier =
    this.onGloballyPositioned { backdrop.origin = it.positionInRoot() }
