# Graph Report - Click  (2026-10-09)

## Corpus Check
- 142 files · ~960,066 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 32 file(s) not represented in the graph (top: .xml 15, .ttf 8, (none) 3)

## Summary
- 1638 nodes · 5002 edges · 77 communities (35 shown, 42 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 69 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `24355151`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- ClockScreen.kt
- FxPrefs
- TimerEntity
- ClickTheme.kt
- SettingsRepository
- StopwatchViewModel.kt
- ClickDatabase
- AlarmScreen
- ClickToneEngine
- AlarmEditPage
- AlarmEntity
- BedtimeRepository
- rememberAppLocale
- ClickText
- assertequals
- BedtimeViewModel
- AlarmDetailContent
- AlarmService.kt
- DataBackupManager.kt
- ZoneEntity
- AlarmScheduler
- RingtoneHelper.kt
- StopwatchScreen
- AppSecurityGuard
- NavPager.kt
- ClickText.kt
- Click Tactile & Liquid Glass Design System
- AlarmDao
- TimerDao
- Pinterest Reference Visual Catalog & Design Analysis
- 🌟 What's New in v1.0.0
- SwipeDismissRow
- LapEntity
- ClickTab
- TimerScheduler
- ClickDiscButton
- TimerViewModel.kt
- AnalogFace.kt
- ClickNavHost.kt
- TimerNotifier
- DataBackupManager
- Tooling Configuration & Node Dependencies
- AlarmReceiver.kt
- TimerActionReceiver.kt
- TimerMathTest
- Physical Instrumentation & Tactile Demo
- Feedback
- ClickField
- .parse
- Test
- ClickIcon
- Click ⏱️ — Precision Horology & Tactile Chronometry
- Solar Icons Generation Scripts
- TimerReceiver.kt
- launch
- Motion
- TimerScreen
- Tactile Glass Card & Bento Surfaces
- TactileCard
- .isBundledUri
- StopwatchStateEntity
- ClickTextTest.kt
- .assertTrue
- MainActivity.kt
- LiquidGlass.kt
- GlassDemoActivity.kt
- BedtimeScreen
- queryFileName
- ClockPageTest
- TimerRing.kt
- Test

## God Nodes (most connected - your core abstractions)
1. `ClickText()` - 81 edges
2. `Click` - 68 edges
3. `TimerEntity` - 48 edges
4. `ClickIcon()` - 48 edges
5. `AlarmEntity` - 46 edges
6. `BedtimeViewModel` - 44 edges
7. `SettingsRepository` - 37 edges
8. `TactileCard()` - 35 edges
9. `rememberAppLocale()` - 31 edges
10. `AlarmDetailContent()` - 30 edges

## Surprising Connections (you probably didn't know these)
- `1. ⏱️ Tactile Chrono-Dial & Bedtime System` --references--> `ClickToneEngine`  [INFERRED]
  scripts/RELEASE_NOTES_v1.0.0.md → app/src/main/java/com/click/alarm/ClickToneEngine.kt
- `1. 🎚️ 100% Unified Tactile Capsule Slider Engine` --references--> `ClickSlider()`  [INFERRED]
  scripts/RELEASE_NOTES_v1.0.1.md → app/src/main/java/com/click/ui/components/ClickSlider.kt
- `Architecture (verified against Compose 1.12.1 artifacts)` --references--> `GlassAtmosphere`  [INFERRED]
  app/src/main/java/com/click/glass/README.md → app/src/main/java/com/click/glass/GlassBackdrop.kt
- `Architecture (verified against Compose 1.12.1 artifacts)` --references--> `GlassAtmosphereField()`  [INFERRED]
  app/src/main/java/com/click/glass/README.md → app/src/main/java/com/click/glass/LiquidGlass.kt
- `Architecture (verified against Compose 1.12.1 artifacts)` --references--> `GlassDemoActivity`  [INFERRED]
  app/src/main/java/com/click/glass/README.md → app/src/debug/java/com/click/debug/GlassDemoActivity.kt

## Import Cycles
- None detected.

## Communities (77 total, 42 thin omitted)

### Community 0 - "ClockScreen.kt"
Cohesion: 0.05
Nodes (30): SolarIcons, clickPressable(), PrecomputedTick, ButtonInButton(), TactileCardVariant, Hero, Recessed, Standard (+22 more)

### Community 1 - "FxPrefs"
Cohesion: 0.13
Nodes (10): ClickApp, FxPrefs, 1. 🎚️ 100% Unified Tactile Capsule Slider Engine, 2. 🛡️ Multi-Level Cryptographic & Numerical Integrity Guard, 3. 💎 Pinterest-Style Craftsman & Lead Architect Section, Click v1.0.1 — Hardened Precision Horology & Unified Tactile Sliders, 🔒 Cryptographic Hashes (SHA-256), 📲 Direct Device Installation (+2 more)

### Community 3 - "ClickTheme.kt"
Cohesion: 0.23
Nodes (7): ClickPalette, ClickTheme(), dpSpec(), readMonetAccent(), rememberHighContrast(), rememberReducedMotion(), tracking()

### Community 4 - "SettingsRepository"
Cohesion: 0.05
Nodes (8): clampSnooze(), Keys, SettingsRepository, validateThemeMode(), SettingsViewModel, ThemePrefs, SettingsPageTest, SettingsRepositoryTest

### Community 7 - "AlarmScreen"
Cohesion: 0.06
Nodes (11): AlarmCheckers, BedtimeMath, AlarmScreen(), formatAlarmTime(), formatRepeatDays(), drawHandle(), HandleIcon, MOON (+3 more)

### Community 9 - "AlarmEditPage"
Cohesion: 0.19
Nodes (9): AlarmEditPage(), AmPmHolder(), EditHeader(), hour12(), SectionLabel(), SoundRow(), ThemeSwatches(), ClickDialog() (+1 more)

### Community 10 - "AlarmEntity"
Cohesion: 0.12
Nodes (3): AlarmRepository, AlarmEntity, AlarmViewModel

### Community 12 - "rememberAppLocale"
Cohesion: 0.12
Nodes (12): NavHeadlinePage(), CityPicker(), ClockFaceMode, ANALOG, DIGITAL, ClockFaceToggle(), ClockScreen(), HomeHeroCard() (+4 more)

### Community 13 - "ClickText"
Cohesion: 0.19
Nodes (13): TactileSwitch(), SettingDivider(), SettingNavigationRow(), SettingRow(), SettingSectionHeader(), SettingSliderRow(), SettingToggleRow(), AboutSpecRow() (+5 more)

### Community 14 - "assertequals"
Cohesion: 0.05
Nodes (14): NextFire, AlarmDetail, Bedtime, ClickDestination, MainShell, Nightstand, PermissionsCenter, PrimitivesDemo (+6 more)

### Community 15 - "BedtimeViewModel"
Cohesion: 0.05
Nodes (8): BedtimeDndManager, BedtimeViewModel, BrightnessChip(), NightstandClockScreen(), NightstandTimeSnapshot, SchellingAbortOverlay(), DotMatrixDigit(), DotMatrixTimeDisplay()

### Community 16 - "AlarmDetailContent"
Cohesion: 0.16
Nodes (7): AlarmDetailContent(), AlarmDetailScreen(), previewVibrationPattern(), SectionHeader(), ThemeVariantSelector(), ClickToggle(), WheelPicker()

### Community 18 - "DataBackupManager.kt"
Cohesion: 0.16
Nodes (4): BackupAlarmDto, BackupPayload, BackupPayloadDto, BackupSettings

### Community 19 - "ZoneEntity"
Cohesion: 0.08
Nodes (4): ClockRepository, ZoneDao, ZoneEntity, ClockViewModel

### Community 22 - "RingtoneHelper.kt"
Cohesion: 0.14
Nodes (3): RingtoneHelper, RingtonePreviewPlayer, Runnable

### Community 23 - "StopwatchScreen"
Cohesion: 0.20
Nodes (4): SplitTime, StopwatchMath, StopwatchScreen(), StopwatchPageTest

### Community 25 - "NavPager.kt"
Cohesion: 0.05
Nodes (18): accentForVariant(), FiringActivity, FiringMission(), FiringScreen(), MissionProblem, newMissionProblem(), NavBar(), dockSwipe() (+10 more)

### Community 27 - "Click Tactile & Liquid Glass Design System"
Cohesion: 0.10
Nodes (20): 1. Clock & World Clock Screen, 1. Overview & Core Directive, 2. Absolute Negative Constraints (Banned Patterns), 2. Alarm Screen, 3. The 5 Core Design Archetypes (Extracted from Pinterest), 3. Timer Screen, 4. Design Tokens, 4. Stopwatch Screen (+12 more)

### Community 30 - "Pinterest Reference Visual Catalog & Design Analysis"
Cohesion: 0.15
Nodes (12): 1. Tactile Chrono-Scrubber & Physical Instruments, 2. Ethereal Liquid Glass & Dark Tactility, 3. Warm Tactile Neu-Minimalism & Frosted Discs, 4. Chromatic Grain & Button-in-Button Architecture, 5. LED Dot-Matrix & High-Contrast Metric Typography, Direct Application to Click App Screens, Pinterest Reference Visual Catalog & Design Analysis, Primary References: (+4 more)

### Community 31 - "🌟 What's New in v1.0.0"
Cohesion: 0.18
Nodes (10): 1. ⏱️ Tactile Chrono-Dial & Bedtime System, 2. 🌙 Minimalist OLED Nightstand Surface, 3. 💎 Craftsman Dedication & Dynamic Caliber Versioning, 4. 🚀 Zero-Allocation 120 FPS Performance Architecture, 5. 🎨 Bespoke Tactile & Visual Styling, Click v1.0.0 — Precision Horology & Tactile Chronometry, 🔒 Cryptographic Hashes (SHA-256), 📲 Direct Device Installation (+2 more)

### Community 32 - "SwipeDismissRow"
Cohesion: 0.17
Nodes (5): ImmediateRowDrag, rememberImmediateRowDrag(), SwipeDismissRow(), Trail, TrashGlyph()

### Community 34 - "ClickTab"
Cohesion: 0.12
Nodes (8): ClickHeader(), ClickTab, ALARM, CLOCK, STOPWATCH, TIMER, ContextFab(), TabGlyph()

### Community 36 - "ClickDiscButton"
Cohesion: 0.16
Nodes (9): ButtonKind, Danger, Ghost, Primary, Secondary, ClickButton(), ClickDiscButton(), PrimitivesDemoScreen() (+1 more)

### Community 41 - "DataBackupManager"
Cohesion: 0.29
Nodes (5): DataBackupManager, Error, ParseResult, Result, Success

### Community 42 - "Tooling Configuration & Node Dependencies"
Cohesion: 0.15
Nodes (12): author, description, devDependencies, @solar-icons/cli, keywords, license, main, name (+4 more)

### Community 46 - "Physical Instrumentation & Tactile Demo"
Cohesion: 0.35
Nodes (7): ButtonInButton(), DotMatrixDigit(), drawVermilionNeedle(), FloatingGlassDock(), get5x7Pattern(), liquidGlass(), TactileChronoScrubberRuler()

### Community 47 - "Feedback"
Cohesion: 0.33
Nodes (6): Feedback, COMMIT, ERROR, SNAP, SUCCESS, TICK

### Community 49 - ".parse"
Cohesion: 0.23
Nodes (3): BackupSerializer, SingleAlarmExportDto, BackupAndRestoreTest

### Community 52 - "Click ⏱️ — Precision Horology & Tactile Chronometry"
Cohesion: 0.10
Nodes (20): 1. Clock & World Chronometry, 1. Clone the Repository, 2. High-Performance Alarm System, 2. Run the Unit Test Suite, 3. Bedtime & Zen Focus Sanctuary (Zenith Architecture), 3. Build All Release Formats (APK, Bundle, APKS, APKM), 4. Install to Device via ADB, 4. Minimalist OLED Nightstand Clock Surface (+12 more)

### Community 53 - "Solar Icons Generation Scripts"
Cohesion: 0.22
Nodes (7): baseDir, circleToPath(), fs, iconMap, parseSvg(), path, targetFile

### Community 57 - "TimerScreen"
Cohesion: 0.23
Nodes (6): TimerMath, formatDuration(), HeroTimerCard(), TimerBentoRow(), TimerScreen(), TimerPageTest

### Community 59 - "TactileCard"
Cohesion: 0.26
Nodes (6): TactileCard(), PermanentGrantRow(), PermissionItemCard(), PermissionsCenterScreen(), SectionTitle(), StatusBadge()

### Community 69 - "LiquidGlass.kt"
Cohesion: 0.05
Nodes (23): GlassAtmosphere, GlassBackdrop, GlassBlob, glassSource(), rememberGlassBackdrop(), GlassCard(), GlassDemo(), makeRimShader() (+15 more)

### Community 74 - "GlassDemoActivity.kt"
Cohesion: 0.20
Nodes (5): GlassDemoActivity, Architecture (verified against Compose 1.12.1 artifacts), com.click.glass — Liquid Glass engine (written in-house, Phase 2), Cost model (per frame, steady state), Honest limits + upgrade paths

### Community 77 - "BedtimeScreen"
Cohesion: 0.12
Nodes (5): BedtimeScreen(), TactileSlider(), ClickSlider(), DayCircles(), formatHourMinute()

## Knowledge Gaps
- **26 isolated node(s):** `THIN`, `REGULAR`, `THICK`, `ALARM`, `CLOCK` (+21 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 269 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **42 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AlarmEntity` connect `AlarmEntity` to `ClockScreen.kt`, `ClickDatabase`, `DataBackupManager`, `AlarmEditPage`, `assertequals`, `BedtimeViewModel`, `AlarmDetailContent`, `.parse`, `DataBackupManager.kt`, `.isBundledUri`, `AlarmDao`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._
- **What connects `THIN`, `REGULAR`, `THICK` to the rest of the system?**
  _26 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `ClockScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05051267103322931 - nodes in this community are weakly interconnected._
- **Why does `Click` connect `ClockScreen.kt` to `LiquidGlass.kt`, `ClickText`, `assertequals`, `Feedback`, `ClickIcon`, `Motion`, `NavPager.kt`, `ClickTextTest.kt`?**
  _High betweenness centrality (0.081) - this node is a cross-community bridge._
- **Should `FxPrefs` be split into smaller, more focused modules?**
  _Cohesion score 0.12615384615384614 - nodes in this community are weakly interconnected._
- **Why does `ClickText()` connect `ClickText` to `ClockScreen.kt`, `ClickTab`, `ClickDiscButton`, `LiquidGlass.kt`, `AlarmScreen`, `AlarmEditPage`, `rememberAppLocale`, `BedtimeScreen`, `BedtimeViewModel`, `AlarmDetailContent`, `ClickField`, `StopwatchScreen`, `NavPager.kt`, `ClickText.kt`, `TactileCard`, `ClickTextTest.kt`, `TimerScreen`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Should `SettingsRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.05109218807848945 - nodes in this community are weakly interconnected._