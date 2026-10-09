package com.click.glass

import android.graphics.RuntimeShader

/**
 * AGSL rim/specular shader. Procedural only (SDF + top light) — it never
 * samples the background, so no GPU readback exists anywhere in the engine.
 * Frost comes from the blurred layer pass in LiquidGlass; refraction is a
 * sharp-layer ring overlay there. Keep this shader small: it runs over every
 * glass pixel, every frame the surface recomposes.
 */
private const val RIM_SHADER = """
    uniform float2 size;
    uniform float radius;
    uniform float rimStrength;
    uniform float4 rimColor;
    uniform float glowStrength;
    uniform float4 glowColor;

    float sdRoundBox(vec2 p, vec2 b, float r) {
        vec2 q = abs(p) - b + r;
        return length(max(q, vec2(0.0))) + min(max(q.x, q.y), 0.0) - r;
    }

    half4 main(vec2 fragCoord) {
        vec2 c = size * 0.5;
        float d = sdRoundBox(fragCoord - c, size * 0.5, radius);
        float edge = 1.0 - smoothstep(0.0, 3.0, abs(d));
        float inside = 1.0 - smoothstep(-2.0, 0.0, d);
        float topLight = clamp(0.5 - (fragCoord.y / size.y - 0.5), 0.0, 1.0);
        half4 col = half4(0.0, 0.0, 0.0, 0.0);
        col.rgb += rimColor.rgb * edge * rimStrength * (0.35 + 0.65 * topLight);
        col.rgb += glowColor.rgb * inside * edge * glowStrength;
        col.a = clamp(edge * rimStrength * rimColor.a + inside * edge * glowStrength * glowColor.a, 0.0, 1.0);
        return col;
    }
"""

data class RimUniforms(
    val widthPx: Float,
    val heightPx: Float,
    val radiusPx: Float,
    val rimStrength: Float,
    val rimR: Float,
    val rimG: Float,
    val rimB: Float,
    val rimA: Float,
    val glowStrength: Float,
    val glowR: Float,
    val glowG: Float,
    val glowB: Float,
    val glowA: Float,
)

/** Pure uniform packing (unit-tested via GlassStyleTest helpers). */
fun rimUniforms(
    widthPx: Float,
    heightPx: Float,
    radiusPx: Float,
    style: GlassStyle,
): RimUniforms = RimUniforms(
    widthPx = widthPx, heightPx = heightPx, radiusPx = radiusPx,
    rimStrength = style.rimStrength,
    rimR = style.rimColor.red, rimG = style.rimColor.green,
    rimB = style.rimColor.blue, rimA = style.tintAlpha.coerceAtMost(1f),
    glowStrength = style.glowStrength,
    glowR = style.glowColor.red, glowG = style.glowColor.green,
    glowB = style.glowColor.blue, glowA = style.tintAlpha.coerceAtMost(1f),
)

fun makeRimShader(u: RimUniforms): RuntimeShader =
    RuntimeShader(RIM_SHADER).apply {
        setFloatUniform("size", u.widthPx, u.heightPx)
        setFloatUniform("radius", u.radiusPx)
        setFloatUniform("rimStrength", u.rimStrength)
        setFloatUniform("rimColor", u.rimR, u.rimG, u.rimB, u.rimA)
        setFloatUniform("glowStrength", u.glowStrength)
        setFloatUniform("glowColor", u.glowR, u.glowG, u.glowB, u.glowA)
    }
