# Click v1.0.0 — Precision Horology & Tactile Chronometry

> *"Conceived and hand-engineered with bespoke tactile physics, deterministic chronometry, zero analytics or telemetry, and uncompromised Jetpack Compose Foundation primitives."*  
> — **Dr. Mohamed Elsayed** ([@asmodeus-oos](https://github.com/asmodeus-oos)), *Lead Software Architect & Master Craftsman*

---

We are thrilled to present **Click v1.0.0**, an agency-grade Android horological instrument engineered from the ground up without Material 3 dependencies. Click merges the tactile luxury of physical instruments with modern Android capabilities, delivering deterministic alarm execution down to the exact millisecond, 120 FPS fluid physics, and a privacy-first zero-telemetry architecture.

---

## 🌟 What's New in v1.0.0

### 1. ⏱️ Tactile Chrono-Dial & Bedtime System
- **Dual-Thumb 24-Hour Circular Dial**: High-precision circular instrument with dedicated nocturnal Moon Pin (Bedtime) and solar Sun Pin (Wake-up).
- **Illuminated Sleep Arc**: Radial sweep gradient dynamically illuminating the active sleep window with real-time target deficit/surplus indicators.
- **Gradual Sunrise Illumination**: Soft, circadian-aligned screen brightness ramp ahead of wake time.
- **Gentle Acoustic Chimes**: Harmonic waking chime generator built on `ClickToneEngine` with exponential volume ramp (0s–120s).
- **System Do Not Disturb (DND) Integration**: Direct synchronization with Android `NotificationManager.INTERRUPTION_FILTER_PRIORITY` or `ALARMS_ONLY`.
- **Wind-Down Reminders**: Circadian notifications encouraging optimal sleep architecture.

### 2. 🌙 Minimalist OLED Nightstand Surface
- **Absolute #000000 Canvas**: Designed specifically for OLED displays with zero light bleed.
- **Sub-10% Luminescence**: LED DotMatrix typography operating at gentle nighttime illumination.
- **Organic Breathing Halo**: 4-second circadian breathing glow synchronized with the active accent color.
- **Hardware Screen Wake-Lock**: Keeps time visible on bedside wireless charging docks with tap-to-dismiss.
- **Circadian Dimming Presets**: Single-tap toggles between `STEALTH 4%`, `SUB-10% 8%`, `MOONLIGHT 15%`, and `DESK 35%`.

### 3. 💎 Craftsman Dedication & Dynamic Caliber Versioning
- **Bespoke Craftsman Section**: Debossed squircle card with top-rim specular lighting, sweep-gradient craftsman monogram (`ME`), and interactive link to `@asmodeus-oos`.
- **Dynamic Caliber Version Row**: Dynamically binds directly to build metadata (`v1.0.0` · `Build 100`) via `BuildConfig`.
- **Engineering Badges**: Highlighting *Tactile Physics*, *100% Foundation*, and *Zero Telemetry*.

### 4. 🚀 Zero-Allocation 120 FPS Performance Architecture
- **64-Bit LED Bitmasks**: Dot-matrix digits powered by static `LongArray(128)` bitmasks — **0 heap allocations** per frame.
- **Precomputed Trigonometry Engine**: Circular dials utilize static unit-vector tables, eliminating **192 trig calculations** per drag tick.
- **SkPath Recycling**: Persistent native paths in custom navigation and cards eliminate continuous Garbage Collection churn.
- **Reusable Calendar Snapshotting**: Replaces repeated instance allocations during background nightstand modes, preventing ~28,800 objects from polluting the memory heap overnight.

### 5. 🎨 Bespoke Tactile & Visual Styling
- **Zero Material 3**: Every button, card, switch, slider, and picker is custom-crafted on Jetpack Compose Foundation.
- **No Frosted Glass / No Blur**: Crisp, tactile squircle containers with directional top-rim specular highlights.
- **Color Accent Engine**: Instrument Vermilion, Amber, Neon Lime, Electric Cyan, Chromatic Purple, or dynamic system Monet with fine hex adjustments.

---

## 📦 Release Artifacts (arm64-v8a Optimized)

All binaries are compiled, signed, and ready for deployment:

| File Name | Format | Size | Description |
| :--- | :--- | :--- | :--- |
| **`app-release.apk`** | Universal APK | ~4.14 MB | Standalone signed universal APK for direct install on Android 13+ devices. |
| **`app-release.aab`** | Android App Bundle | ~5.66 MB | Optimized production App Bundle for Google Play Store distribution. |
| **`app-release.apks`** | Split APK Archive | ~4.69 MB | Split APK package generated directly via BundleTool. |
| **`app-release.apkm`** | Multi-Split Package | ~2.74 MB | Compressed APK Mirror / multi-split format for third-party installers. |

---

## 🔒 Cryptographic Hashes (SHA-256)

```text
app-release.apk:
E59DA8A2E2E55E6E25097410FDFC9528F7C9198C1689153F8B97A08F7F1E5431

app-release.aab:
C589CEC8FE3452A28958DF7D1F3B250D5B577795FF61121C6C34817BE24CA19C

app-release.apks:
EFF207BE64875851477577480657F926049DF8C63A8AEAA84B32B64F1959D547

app-release.apkm:
18BF2268B0EE1DFDD36C509D8575F1CF7D9684CBF04A6BA6CF973097DF41B76D
```

---

## 📲 Direct Device Installation

To install directly to a connected Android device:
```bash
adb install -r app-release.apk
```

---

**Crafted with obsession by Dr. Mohamed Elsayed ([@asmodeus-oos](https://github.com/asmodeus-oos)).**
