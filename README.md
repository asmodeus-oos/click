# Click ⏱️ — Precision Horology & Tactile Chronometry

<div align="center">

[![Version](https://img.shields.io/badge/Release-v1.0.5-FF5500.svg?style=for-the-badge)](https://github.com/asmodeus-oos/click/releases/tag/1.0.5)
[![Android](https://img.shields.io/badge/Android-13%20to%2016-green.svg?style=for-the-badge&logo=android)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF.svg?style=for-the-badge&logo=kotlin)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Compose-Foundation%20(Zero%20M3)-4285F4.svg?style=for-the-badge&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Privacy](https://img.shields.io/badge/Telemetry-Zero%20(100%25%20Offline)-10B981.svg?style=for-the-badge)](https://github.com/asmodeus-oos/click)
[![Architecture](https://img.shields.io/badge/Architecture-ARM64--v8a-FF9900.svg?style=for-the-badge)](https://github.com/asmodeus-oos/click)

<br/>

<img src="screen_dark.png" width="340" alt="Click Precision Clock Interface" />

<br/>

**A tactile, physical-digital Android horology suite engineered from raw Jetpack Compose Foundation primitives.**  
*Dieter Rams / Braun industrial instrument aesthetic · Obsessive zero-allocation performance · 100% offline privacy.*

</div>

---

## 🏛️ Horological Philosophy & Design Language

**Click** is not an ordinary alarm clock; it is a digital horological instrument conceived and hand-engineered with the meticulous precision of master watchmaking.

- **Zero Material 3 (100% Foundation Primitives)**: No generic Material Design buttons, cards, or sliders. Every single interaction surface is crafted from raw Compose Foundation (`Canvas`, `Layout`, `pointerInput`, `BasicText`, and custom vector shaders).
- **Physical-Digital Tactility**: Inspired by classic Dieter Rams / Braun instruments, featuring continuous squircles, debossed recessed tracks, 1dp specular rim gradient highlights, nested button-in-button CTAs, and haptic snap detents.
- **Dynamic Chromatic Accents**: Instant real-time theme adaptation supporting Classic Horological Vermilion, Sunset Amber, Emerald Green, Electric Cyan, Indigo Night, Rose Quartz, Android 12+ Monet dynamic palettes, and arbitrary custom HEX tones.
- **100% Deterministic & Private**: Zero internet permissions declared. Zero analytics. Zero telemetry SDKs. Zero background trackers. All alarms, sleep metrics, and settings reside strictly on-device in encrypted Room SQLite and Proto DataStore.

---

## ⚡ Core Feature Suite

### 1. Clock & World Chronometry
- **Precision Analog Caliber**: Analog clock face with 60 perimeter detent dots and continuous 120Hz sweep seconds hand, powered by precomputed static trigonometry unit vectors.
- **LED Dot-Matrix Chronograph Readout**: Authentic 5x7 circular LED matrix display with faint hardware inactive-pixel luminescence.
- **24-Hour Tactile Chrono-Scrubber**: Horizontal instrument ruler for time offset preview with alternating 11dp/22dp detent teeth and haptic ticks.
- **Global Timezone Converter**: Offline timezone intelligence for tracking global horological offsets.

### 2. High-Performance Alarm System
- **Deterministic Chronometry**: Android `AlarmManager.setAlarmClock()` integration ensuring ring accuracy down to the exact millisecond, bypassing Doze mode restrictions.
- **Exponential Volume Ramp**: Gentle acoustic waking from whisper-quiet to full volume across customizable ramp durations (0s to 120s).
- **Custom Tone & Soundscape Engine**: Bundled gentle waking chimes and tactile bells with audio focus handling and loop stabilization.
- **Tactile Dismissal & Snooze**: Responsive gestures with haptic feedback curves and swipe-to-dismiss physics.

### 3. Bedtime & Zen Focus Sanctuary (Zenith Architecture)
- **Tactile 24-Hour Circular Dial**: Dual-thumb circular instrument with dedicated nocturnal Moon Pin (Bedtime) and solar Sun Pin (Wake-up) featuring 15-minute mechanical bezel detents (`SNAP` on quarters, `TICK` on 5-min intervals).
- **Ultradian 90-Minute Sleep Architecture**: Clinical sleep cycle calculation engine displaying exact cycles (e.g. `5.0 cycles`, `7h 30m`) with color-coded optimal sleep architecture indicators and 6.0h / 7.5h / 9.0h quick targets.
- **Active Sleep Arc**: Radial illuminated sweep gradient reflecting active sleep duration with real-time target deficit/surplus indicators.
- **Zen Focus Sanctuary (OnePlus/OPPO Synthesis)**: Bedtime mode seamlessly swallows deep focus capabilities into a unified circadian recovery sanctuary.
- **Schelling Irreversible Commitment Lock**: Emulates OnePlus Zen Mode strictness with standard Android safety: exits require a 3-second continuous tactile hold with progressive haptic steps, eliminating impulsive distraction loops.
- **Closed-Eye Haptic Breathing Metronome**: Eyes-closed wind-down metronome delivering a crisp `SNAP` at inhale crests and a gentle `TICK` at exhale troughs during the 4s / 4s resonant cycle.
- **Synesthetic Atmospheric Halos**: Real-time soundscape-reactive chromatic resonance mapping—Electric Cyan (*Ocean Waves*), Deep Violet (*108Hz Delta Drone*), Emerald (*Forest Rain*), Vermilion (*60 BPM Lever Horology*), and White (*Silent Void*).
- **Acoustic Lifecycle Management**: 2.5s exponential ramp-in for all soundscapes, 3.0s smooth fade-out, resonant `zen_bell` completion chime, and Android AudioFocus lifecycle arbitration.
- **Dual Chrono-Display & Wall Clock Peek**: Tap the LED DotMatrix digits in Zen mode to fluidly flip between active countdown remaining and real-time 24h wall clock.
- **The Circadian Bridge (Auto-Transition)**: Seamless auto-transition pipeline that quietly drops from active Zen Focus directly into the bedside OLED Nightstand Clock 4.5 seconds after session conclusion.
- **Mindful Focus Analytics**: Tracks cumulative minutes spent in sanctuary with post-session reflection cards.
- **System Do Not Disturb (DND) Integration**: Direct integration with system interruption policy filters (`Priority Only` or `Alarms Only`).

### 4. Minimalist OLED Nightstand Clock Surface
- **Absolute #000000 Black OLED Canvas**: Zero ambient light bleed for bedside dock usage.
- **Low-Luminescence Ambient Breath**: Organic 4-second breathing glow halo matching the user's active chromatic theme.
- **Hardware Screen Wake-Lock**: Keeps screen on while charging at night with one-tap quick dismissal.
- **Circadian Dimming Modes**: Instant single-tap brightness controls (`STEALTH 4%`, `SUB-10% (8%)`, `MOONLIGHT 15%`, `DESK 35%`).

### 5. Precision Timer & Stopwatch
- **Perimeter LED Countdown Ring**: Concentric timer ring surrounded by a 60-dot illuminated LED perimeter with real-time sweep progress.
- **0ms Instant Response**: Zero-latency optimistic state pipeline guaranteeing instantaneous reaction on Start, Pause, Resume, and Stop.
- **Dual Detent Wheel Pickers**: Tactile drum wheel pickers for selecting hours, minutes, and seconds.
- **100th-Second Precision Chronograph**: High-resolution stopwatch with lap analytics highlighting fastest and slowest splits with haptic cadence.

### 6. Multi-Level Anti-Modification & Integrity Shield
- **Cryptographic Signature Pinning**: RSA-2048 SHA-256 certificate validation against authentic keystore digests.
- **Root & Superuser Detection**: Real-time scanning for `su` binaries, Magisk, KernelSU, APatch, and test-keys build tags.
- **Hooking Framework Interception**: Active class, stack trace, and memory map protection against Xposed, LSPosed, EdXposed, SandHook, Pine, Substrate, and Frida.
- **Hard Numerical Cascade Corruption**: Tampering attempts trigger numerical seed corruption and immediate uncatchable process termination (`Runtime.getRuntime().halt(-1)`).

---

## 🚀 Zero-Allocation Performance Architecture

Click has undergone deep frame-by-frame optimization to guarantee a consistent **120 FPS** on high-refresh Android devices while minimizing CPU and battery consumption:

```
┌────────────────────────────────────────────────────────────────────────┐
│                        CLICK PERFORMANCE ENGINE                        │
├────────────────────────────────┬───────────────────────────────────────┤
│ 64-Bit LED Dot-Matrix Bitmasks │ Static primitive LongArray(128) masks │
│                                │ • 0 heap allocations per digit/frame │
├────────────────────────────────┼───────────────────────────────────────┤
│ Precomputed Trigonometry Array │ Precomputed static sin/cos unit tables│
│                                │ • 192 trig calls removed per drag tick│
├────────────────────────────────┼───────────────────────────────────────┤
│ SkPath Recycling Engine        │ Persistent Path() with rewind()       │
│                                │ • 0 native SkPath allocations in nav  │
├────────────────────────────────┼───────────────────────────────────────┤
│ Lightweight Time Snapshotting  │ Single reusable Calendar instance     │
│                                │ • Eliminates ~28,800 objects/night    │
├────────────────────────────────┼───────────────────────────────────────┤
│ Format DateFormatSymbols       │ Direct AM/PM string symbol indexing   │
│                                │ • Replaces heavy SimpleDateFormat     │
├────────────────────────────────┼───────────────────────────────────────┤
│ Zero-Heap 120Hz DotMatrix Draw │ Precomputed static Offset tables      │
│                                │ • 0 per-frame Offset object allocations│
└────────────────────────────────┴───────────────────────────────────────┘
```

---

## 🛠️ Tech Stack & Caliber Specifications

| Subsystem | Implementation Details |
| :--- | :--- |
| **Language** | Kotlin 2.2.10 (Embedded AGP compiler plugin) |
| **UI Framework** | Jetpack Compose BOM 2026.09 (Foundation-only, Zero M3) |
| **Target Architecture** | `arm64-v8a` optimized native execution |
| **Dependency Injection** | Dagger Hilt 2.60.1 |
| **Database & Cache** | Room SQLite 2.8.5 + Jetpack DataStore 1.2.1 |
| **Minimum / Target SDK** | Android 13 (API 33) / Android 15 (API 35, compiled with 37) |
| **Iconography** | Solar Icons (CC BY 4.0) |
| **Typography** | Switzer (Fontshare) & Geist Mono (SIL Open Font License 1.1) |

---

## 👨‍💻 Lead Architect & Master Craftsman

<div align="center">

### **Dr. Mohamed Elsayed**
**[@asmodeus-oos](https://github.com/asmodeus-oos)**

*Lead Software Architect · UI/UX Horology · Core Engine*

> *"Conceived and hand-engineered with bespoke tactile physics, deterministic chronometry, zero analytics or telemetry, and uncompromised Jetpack Compose Foundation primitives."*

</div>

---

## 📦 Building from Source & Release Packages

### Prerequisites
- **JDK 21** (Temurin recommended)
- **Android SDK** with Platform Tools (API 35/37)
- Windows PowerShell or Bash

### 1. Clone the Repository
```bash
git clone https://github.com/asmodeus-oos/click.git
cd click
```

### 2. Run the Unit Test Suite
```bash
./gradlew testDebugUnitTest
```

### 3. Build All Release Formats (APK, Bundle, APKS, APKM)
```bash
# Build signed release binaries
./gradlew assembleRelease bundleRelease makeApkFromBundleForRelease

# Package all release artifacts
powershell -ExecutionPolicy Bypass -File scripts\package_release_artifacts.ps1
```

The resulting packages will be located in `app/build/outputs/release_packages/`:
- `app-release.apk` — Standalone universal release APK
- `app-release.aab` — Google Play Android App Bundle
- `app-release.apks` — Split APK Archive
- `app-release.apkm` — APK Mirror / Multi-split package format

### 4. Install to Device via ADB
```bash
adb install -r app/build/outputs/release_packages/app-release.apk
```

---

## 📄 License & Credits

- **Application Core**: Handcrafted with pride by **Dr. Mohamed Elsayed** ([@asmodeus-oos](https://github.com/asmodeus-oos)).
- **Iconography**: [Solar Icons](https://solar-icons.com) by 480 Design (Licensed under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)).
- **Typography**: Switzer by Indian Type Foundry & Geist Mono by Vercel (Licensed under [SIL Open Font License 1.1](http://scripts.sil.org/OFL)).
