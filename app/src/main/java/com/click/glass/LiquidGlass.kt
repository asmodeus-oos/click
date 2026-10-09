package com.click.glass

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min

/**
 * Liquid glass surface. Sibling of its [glassSource], never a child/nested.
 *
 * Per-frame cost model: everything lives in drawWithCache (rebuilt on size,
 * style or [invalidateKey] change only). Steady state allocates nothing; a
 * scroll frame builds a handful of transient Brush objects. Overdraw is
 * bounded to glass bounds: softened atmosphere + tint + ring + AGSL overlay
 * + children.
 *
 * [invalidateKey]: pass anything that moves relative to the source (e.g. a
 * drift clock). It rebuilds the cached atmosphere brushes.
 */
@Composable
fun Modifier.liquidGlass(
    backdrop: GlassBackdrop,
    style: GlassStyle,
    cornerRadiusDp: Dp,
    invalidateKey: Any? = Unit,
): Modifier {
    val density = LocalDensity.current
    var glassOrigin by remember { mutableStateOf(Offset.Zero) }
    var epoch by remember { mutableIntStateOf(0) }
    LaunchedEffect(invalidateKey) { epoch++ }

    val shape = RoundedCornerShape(cornerRadiusDp)
    if (style.blurDp == 0.dp || style.rimStrength == 0f) {
        // Reduce-transparency / low-end path: solid surface, no atmosphere.
        return this
            .shadow(style.shadowDp, shape)
            .background(style.fallbackScrim.copy(alpha = style.fallbackAlpha))
            .clip(shape)
    }

    val radiusPx = with(density) { cornerRadiusDp.toPx() }
    return this
        .onGloballyPositioned { glassOrigin = it.positionInRoot() }
        .shadow(style.shadowDp, shape)
        .clip(shape)
        .drawWithCache {
            @Suppress("UNUSED_VARIABLE")
            val cacheEpoch = epoch // rebuild cached brushes on explicit invalidation
            val offset = glassOrigin - backdrop.origin
            val blobs = backdrop.atmosphere.blobs
            // Same field as the backdrop, enlarged + softened = frost read.
            // Positions are in backdrop space; translate into glass space.
            val frostBrushes = blobs.map { blob ->
                val cx = blob.fx * size.width - offset.x
                val cy = blob.fy * size.height - offset.y
                val r = blob.radiusFraction * min(size.width, size.height) * 2.2f
                Brush.radialGradient(
                    0f to blob.color.copy(alpha = 0.30f),
                    0.55f to blob.color.copy(alpha = 0.12f),
                    1f to Color.Transparent,
                    center = Offset(cx, cy),
                    radius = r,
                )
            }
            val rim = makeRimShader(
                rimUniforms(
                    size.width, size.height,
                    radiusPx.coerceAtMost(min(size.width, size.height) / 2f),
                    style,
                ),
            )
            val rimBrush = ShaderBrush(rim)
            val band = 7f * density.density
            onDrawBehind {
                // 1. Softened atmosphere (the frost read).
                frostBrushes.forEach { brush ->
                    drawRect(brush = brush)
                }
                // 2. Tint wash.
                drawRect(style.tint.copy(alpha = style.tintAlpha))
                // 3. Lensing hint: brighter thin band just inside the edge.
                val outer = Path().apply {
                    addRoundRect(RoundRect(Rect(Offset.Zero, size), CornerRadius(radiusPx)))
                }
                val innerR = (radiusPx - band).coerceAtLeast(0f)
                val inner = Path().apply {
                    addRoundRect(
                        RoundRect(
                            Rect(band, band, size.width - band, size.height - band),
                            CornerRadius(innerR),
                        ),
                    )
                }
                clipPath(Path.combine(PathOperation.Difference, outer, inner)) {
                    drawRect(Color.White.copy(alpha = 0.10f))
                }
                // 4. Procedural specular rim + inner glow (AGSL).
                drawRect(brush = rimBrush)
            }
        }
}

/**
 * Paints a [GlassAtmosphere] field full-bleed. Put this (with glassSource)
 * behind glass surfaces; pass the same atmosphere object to both.
 */
@Composable
fun GlassAtmosphereField(
    atmosphere: GlassAtmosphere,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        atmosphere.blobs.forEach { blob ->
            val cx = blob.fx * w
            val cy = blob.fy * h
            val r = blob.radiusFraction * min(w, h)
            drawCircle(
                brush = Brush.radialGradient(
                    0f to blob.color.copy(alpha = 0.55f),
                    1f to Color.Transparent,
                    center = Offset(cx, cy),
                    radius = r,
                ),
                radius = r,
                center = Offset(cx, cy),
            )
        }
    }
}

/** Preview atmosphere: deep indigo/teal with warm/cool/amber blobs. */
fun previewAtmosphere(): GlassAtmosphere = GlassAtmosphere(
    listOf(
        GlassBlob(Color(0xFFFF5A5A), 0.15f, 0.20f, 0.45f),
        GlassBlob(Color(0xFF4D7CFF), 0.70f, 0.30f, 0.50f),
        GlassBlob(Color(0xFFFFC44D), 0.40f, 0.75f, 0.42f),
    ),
)
