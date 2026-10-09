# com.click.glass — Liquid Glass engine (written in-house, Phase 2)

## Architecture (verified against Compose 1.12.1 artifacts)

Compose exposes **no public API** to capture arbitrary composed content into
an offscreen buffer (`GraphicsLayer` instantiation is internal-only; checked
with `javap` against the resolved AARs). So this engine samples nothing:

- `GlassBackdrop.kt` — shared `GlassAtmosphere` blob field + live origin
  anchor. Pair with `GlassAtmosphereField` (same object paints backdrop and
  feeds glass, so alignment is exact by construction).
- `LiquidGlass.kt` — `Modifier.liquidGlass`: draws the same blob field
  enlarged/softened (the frost read), a tint wash, a lensing-hint edge band,
  and the procedural AGSL rim/glow. Sibling of the source, never child/nested.
- `GlassStyle.kt` — level specs from tokens; reduce-transparency solid path.
- `GlassShader.kt` — AGSL rim/specular (no background sampling, no readback).
- `GlassDemo.kt` — device screen (debug: `GlassDemoActivity`).

## Cost model (per frame, steady state)

Atmosphere field 1x + per glass surface: softened-blob rects + tint + ring
band + one AGSL overlay + children. Paints/shaders/brushes live in
`drawWithCache` (rebuilt on size/style/`invalidateKey` only). Overdraw is
bounded to glass bounds. Scroll frames build a handful of transient Brush
objects; steady state allocates nothing.

`invalidateKey` is a freshness anchor (movement auto-tracks via live
origins). Reduce-transparency (or zero-strength style): solid scrim, no
atmosphere sampling at all.

## Honest limits + upgrade paths

- Over photo/list content the frost is tint-dominant, not refractive (no
  pixel sampling exists to refract). For sheets (separate windows), adopt
  platform window blur-behind later.
- A true sampling pass (View-capture with hidden-glass guard, throttled)
  remains possible behind a flag if device testing demands it.
