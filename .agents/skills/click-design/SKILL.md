---
name: click-design
description: Physical-digital tactile & liquid glass design system synthesized from Pinterest UI references. Enforces chrono-scrubbers, LED dot-matrix typography, button-in-button nested CTAs, continuous squircles, specular rim lighting, and foundation Compose patterns for rebuilding the Click app from scratch.
---

# Click Tactile & Liquid Glass Design System

## 1. Overview & Core Directive
This skill defines the complete visual, material, and interaction architecture for rebuilding the **Click** Android application (Clock, World Clock, Alarm, Timer, Stopwatch) from scratch.

Synthesized from 77 curated Pinterest design references (located in `ui-design/`), this system merges **physical instrumentation** (Braun, Dieter Rams, horological instruments) with **ethereal liquid glass** and **modern tactile digital surfaces**. It replaces default Android Material design with custom physical-digital Jetpack Compose primitives.

---

## 2. Absolute Negative Constraints (Banned Patterns)
When rebuilding or extending the Click application, the AI must strictly adhere to these negative constraints:
- **NO Default Material 3 Components**: Never use `Button`, `ElevatedButton`, `Card`, `Slider`, `NavigationBar`, or `Scaffold` defaults from `androidx.compose.material3`. Every component must be built from Compose Foundation primitives (`Box`, `Canvas`, `Row`, `Column`, `BasicText`, custom `Modifier` chains).
- **NO Generic Fonts**: Never fall back to Android default `Roboto` or generic unstyled text. All text must use `SF Pro Rounded`, `Switzer`, `Geist Mono`, or the custom canvas `DotMatrixDigit` renderer.
- **NO Harsh Drop Shadows**: Never use high-opacity, short-spread shadows (e.g. `shadow(8.dp)` with black). Shadows must be ultra-diffuse ambient penumbras (`blur >= 24dp`, `alpha <= 0.08` for light mode, `alpha <= 0.20` for dark mode).
- **NO Flat, Dead Borders**: Borders must never be solid opaque flat lines. Glass surfaces must utilize directional specular rim gradients (e.g. `Brush.verticalGradient(listOf(White.copy(0.22f), Transparent))`).
- **NO Emojis in UI**: Never use emojis for indicators, icons, or navigation. Use geometric vectors, tactile canvas glyphs, or custom Lucide/Apple-style icons.
- **NO Abrupt Transitions**: Every interaction, tab switch, needle scrub, or button press must use physics-based spring animations (`stiffness = 380f, dampingRatio = 0.70f`).

---

## 3. The 5 Core Design Archetypes (Extracted from Pinterest)

### Archetype 1: Tactile Chrono-Scrubber & Physical Instruments
*Reference: `ui-design/pinterest_798263102753244004.png`, `ui-design/pinterest_798263102752063628.jpg`*
- **Continuous Tick Ruler**: Horizontal timeline with alternating 12dp minor ticks and 22dp major ticks.
- **Instrument Needles**: Bright vermilion indicator needles (`#FF5500`) with rounded caps and circular indicator pins.
- **Active Range Tint**: Semi-transparent wash (`rgba(255, 85, 0, 0.18)`) spanning between active markers.
- **Circular Instrument Dial**: Deep black circular controller with an arc of glowing LED dot markers around the perimeter.

### Archetype 2: Ethereal Liquid Glass & Dark Tactility
*Reference: `ui-design/pinterest_798263102753151804.png`, `ui-design/pinterest_798263102753244060.jpg`*
- **Canvas**: Pure OLED black (`#000000`).
- **Glass Material**: Dark frosted obsidian (`rgba(20, 24, 30, 0.68)`) with `blur(28.dp)`.
- **Specular Rim Lighting**: Directional top-rim light gradient simulating a bevel catching ambient overhead light.
- **Continuous Squircles**: Generous R32dp to R40dp corner radii with smooth curvature.

### Archetype 3: Warm Tactile Neu-Minimalism & Frosted Discs
*Reference: `ui-design/pinterest_798263102753291630.jpg`, `ui-design/pinterest_798263102753151812.png`*
- **Canvas**: Warm champagne ivory (`#FAF6F2`) smoothly bleeding into pale peach blush (`#F5ECE5`).
- **Circular Glass Discs**: Floating 44dp–56dp circular action discs with top-left specular inner bevels.
- **Recessed vs. Elevated Elements**: Debossed segment wells (sunken with subtle inner shadow) paired with elevated pill capsules.

### Archetype 4: Button-in-Button Nested CTA Architecture
*Reference: `ui-design/pinterest_798263102753152072.png`, `ui-design/pinterest_798263102753151893.png`*
- **Nested Anatomy**:
  - Outer Capsule: Wide pill container (`height: 56dp`, `shape: CircleShape` / `RoundedCornerShape(9999.dp)`).
  - Inner Disc: Flush circular disc button (`44dp x 44dp`, 4dp-6dp inner margin) containing an action glyph (`->`, `+`, `X`).
- **Spring Scaling**: On tap, the entire pill scales down to `0.96f` with independent micro-haptic feedback.

### Archetype 5: LED Dot-Matrix & High-Contrast Metric Typography
*Reference: `ui-design/pinterest_798263102753243965.png`, `ui-design/pinterest_798263102753151640.jpg`*
- **LED Dot-Matrix Numerals**: 5x7 circular dot grid representation for countdowns, timers, and split-second displays.
- **Hybrid Dotted Track**: Progress bars that transition from solid illuminated pill bars into discrete dotted tick marks.
- **Atmospheric Chromatic Bloom**: Soft chromatic blur (amber, vermilion, violet, cyan) diffused behind the primary metrics.

---

## 4. Design Tokens

### Color Tokens
```kotlin
object ClickColors {
    // OLED Dark Theme (Default)
    val OledBackground = Color(0xFF000000)
    val SurfaceSunken = Color(0xFF060709)
    val GlassSurface = Color(0x9E14181E)       // 62% Obsidian
    val GlassSurfaceElevated = Color(0xCC1A1F29)
    val SpecularRimLight = Color(0x38FFFFFF)   // 22% Specular White
    
    // Warm Neu-Minimalist Theme (Alternate)
    val WarmCanvas = Color(0xFFFAF6F2)
    val WarmSurfaceRecessed = Color(0xFFF0E8DF)
    val WarmGlassSurface = Color(0xB8FFFFFF)
    val WarmGlassRimLight = Color(0xE6FFFFFF)
    
    // Instrument Accents
    val VermilionNeedle = Color(0xFFFF5500)
    val VermilionGlow = Color(0x59FF5500)
    val RangeFill = Color(0x2EFF5500)
    val InstrumentAmber = Color(0xFFFF9900)
    val NeonLime = Color(0xFFCCFF00)
    val ElectricCyan = Color(0xFF00E5FF)
    
    // Content / Text
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFF8E95A2)
    val TextMuted = Color(0xFF4E5462)
}
```

### Radii Scale
- `SquircleHero`: `40.dp` (Major cards, hero display containers)
- `SquircleCard`: `32.dp` (Standard bento tiles, alarm cards)
- `SquircleCompact`: `20.dp` (Sub-cards, floating chips)
- `Pill`: `9999.dp` (All buttons, search bars, toolbar docks)
- `Disc`: `CircleShape` (1:1 circular action buttons, floating glyph discs)

### Motion Tokens
```kotlin
object ClickMotion {
    val BouncySpring = spring<Float>(stiffness = 380f, dampingRatio = 0.70f)
    val CrispSpring = spring<Float>(stiffness = 450f, dampingRatio = 0.85f)
    const val PressScale = 0.96f
}
```

---

## 5. Screen-by-Screen Rebuild Blueprint for Click

### 1. Clock & World Clock Screen
- **Hero Display**: Massive geometric sans time (`76sp`, tight tracking) with glowing second tick indicator.
- **Chrono-Scrubber Ruler**: Horizontal 24-hour ruler at the bottom of the card (`pinterest_...4004`) allowing user to scrub time across international cities with an active vermilion needle indicator (`#FF5500`).
- **City Cards**: Frosted squircle cards (R32dp) with time offset badges and animated sun/moon glyph discs.

### 2. Alarm Screen
- **Sunrise/Sunset Scrubber**: Recessed debossed pill well paired with solid black capsule toggle for quick scheduling.
- **Alarm List Cards**: Liquid glass squircle cards featuring:
  - Big alarm time display.
  - Active days chip row.
  - Button-in-Button toggle ("Active" capsule with sliding tactile circular disc switch).

### 3. Timer Screen
- **Concentric Instrument Dial**: Large circular canvas dial (`pinterest_...206328`) with glowing LED dot markers around the circumference.
- **Countdown Hero**: Dual-mode time display: switchable between Crisp Grotesk and LED Dot-Matrix (`pinterest_...3965`).
- **Button-in-Button Primary Action**: Wide pill button "Start Timer" enclosing a flush circular play disc (`w-11 h-11`).
- **Preset Quick-Select**: Horizontal row of floating circular frosted glass discs (+1m, +5m, +15m).

### 4. Stopwatch Screen
- **LED Dot-Matrix Split Display**: 5x7 dot-matrix renderer for minutes, seconds, and hundredths.
- **Equalizer Lap Meter**: Vertical tick meter showing lap pace delta (green for faster lap, vermilion for slower lap).
- **Paired Action Dock**: Left circular disc (Lap / Reset) paired with right pill Button-in-Button (Start / Pause).

### 5. Floating Glass Dock Navigation
- Floating at the bottom with `20.dp` margin and `24.dp` bottom offset.
- Main pill dock housing 4 tabs (`Clock`, `Alarm`, `Timer`, `Stopwatch`) with a sliding recessed active well.
- Flanked by a circular floating disc button for immediate context action (e.g. Add Alarm, Add City).

---

## 6. How to Implement Using Project References
When rebuilding Click code in `app/src/main/java/com/app/click/`:
1. Import and utilize primitives from `C:\Users\vlad\.gemini\config\skills\click-design\references\compose-primitives.kt` (or mirrored in `.agents/skills/click-design/references/compose-primitives.kt`).
2. Verify token alignment against `references/design-tokens.json`.
3. Check visual consistency against the pinned screenshots cataloged in `references/pinterest-catalog.md`.
