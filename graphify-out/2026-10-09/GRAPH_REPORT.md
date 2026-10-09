# Graph Report - Click  (2026-10-09)

## Corpus Check
- 142 files · ~959,027 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 32 file(s) not represented in the graph (top: .xml 15, .ttf 8, (none) 3)

## Summary
- 1632 nodes · 4981 edges · 95 communities (38 shown, 57 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 68 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `1c8cc8c8`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- ClockScreen.kt
- AppSecurityGuard.kt
- SettingsRepository
- ClickTheme.kt
- launch
- TimerViewModel.kt
- ClickDatabase
- BedtimeScreen
- ClickToneEngine
- ClickText
- AlarmEntity
- BedtimeRepository
- rememberAppLocale
- SettingsComponents.kt
- BedtimeViewModel
- AlarmDetailContent
- AlarmService.kt
- DataBackupManager.kt
- ZoneEntity
- AlarmScheduler
- ThemePrefs
- RingtoneHelper.kt
- StopwatchScreen
- GlassStyle
- NavPager.kt
- .isBundledUri
- Click Tactile & Liquid Glass Design System
- AlarmDao
- TimerEntity
- Pinterest Reference Visual Catalog & Design Analysis
- 🌟 What's New in v1.0.0
- SwipeDismissRow
- LapEntity
- ClickTab
- TimerScheduler
- ClickDiscButton
- TimerViewModel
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
- validateThemeMode
- ClickIcon
- Click ⏱️ — Precision Horology & Tactile Chronometry
- Solar Icons Generation Scripts
- TimerReceiver.kt
- RescheduleReceiver.kt
- Motion
- ButtonInButton
- Tactile Glass Card & Bento Surfaces
- PermissionsCenterScreen
- AlarmEngineTest
- StopwatchStateEntity
- NextFire
- AlarmScreen
- .assertTrue
- MainActivity.kt
- NavMathTest
- LiquidIndicator.kt
- GlassBackdrop.kt
- GlassDemoActivity.kt
- LiquidGlass.kt
- ClockViewModel.kt
- NightstandClockScreen
- SettingsScreen
- ClockPageTest
- ClickDestination
- ClockRepository
- Test
- PrimitivesTest.kt
- TimerLinearProgress.kt
- Test
- ClickSlider
- WheelPicker
- TimerRing.kt
- Test
- RimUniforms
- AnalogFace
- ClickDialog
- TactileSwitch
- TactileUndoBanner

## God Nodes (most connected - your core abstractions)
1. `ClickText()` - 81 edges
2. `Click` - 68 edges
3. `TimerEntity` - 48 edges
4. `ClickIcon()` - 48 edges
5. `AlarmEntity` - 46 edges
6. `BedtimeViewModel` - 43 edges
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

## Communities (95 total, 57 thin omitted)

### Community 0 - "ClockScreen.kt"
Cohesion: 0.05
Nodes (30): SolarIcons, clickPressable(), PrecomputedTick, TactileCard(), TactileCardVariant, Hero, Recessed, Standard (+22 more)

### Community 1 - "AppSecurityGuard.kt"
Cohesion: 0.07
Nodes (11): ClickApp, AppSecurityGuard, FxPrefs, 1. 🎚️ 100% Unified Tactile Capsule Slider Engine, 2. 🛡️ Multi-Level Cryptographic & Numerical Integrity Guard, 3. 💎 Pinterest-Style Craftsman & Lead Architect Section, Click v1.0.1 — Hardened Precision Horology & Unified Tactile Sliders, 🔒 Cryptographic Hashes (SHA-256) (+3 more)

### Community 3 - "ClickTheme.kt"
Cohesion: 0.08
Nodes (9): ClickTextTest, resolveAppFontFamily(), ClickPalette, ClickTheme(), dpSpec(), readMonetAccent(), rememberHighContrast(), rememberReducedMotion() (+1 more)

### Community 7 - "BedtimeScreen"
Cohesion: 0.09
Nodes (9): BedtimeMath, BedtimeScreen(), TactileSlider(), drawHandle(), HandleIcon, MOON, SUN, TactileSleepChronoDial() (+1 more)

### Community 9 - "ClickText"
Cohesion: 0.18
Nodes (11): AlarmEditPage(), AmPmHolder(), EditHeader(), hour12(), SectionLabel(), SoundRow(), ThemeSwatches(), ClickSegmented() (+3 more)

### Community 10 - "AlarmEntity"
Cohesion: 0.15
Nodes (3): AlarmRepository, AlarmEntity, AlarmViewModel

### Community 12 - "rememberAppLocale"
Cohesion: 0.15
Nodes (11): CityPicker(), ClockFaceMode, ANALOG, DIGITAL, ClockFaceToggle(), ClockScreen(), HomeHeroCard(), ZoneCard() (+3 more)

### Community 13 - "SettingsComponents.kt"
Cohesion: 0.53
Nodes (6): SettingDivider(), SettingNavigationRow(), SettingRow(), SettingSectionHeader(), SettingSliderRow(), SettingToggleRow()

### Community 16 - "AlarmDetailContent"
Cohesion: 0.26
Nodes (6): AlarmDetailContent(), AlarmDetailScreen(), DayBitmaskHelper, previewVibrationPattern(), SectionHeader(), ThemeVariantSelector()

### Community 18 - "DataBackupManager.kt"
Cohesion: 0.16
Nodes (4): BackupAlarmDto, BackupPayload, BackupPayloadDto, BackupSettings

### Community 22 - "RingtoneHelper.kt"
Cohesion: 0.14
Nodes (3): RingtoneHelper, RingtonePreviewPlayer, Runnable

### Community 23 - "StopwatchScreen"
Cohesion: 0.11
Nodes (7): SplitTime, StopwatchMath, DotMatrixDigit(), DotMatrixTimeDisplay(), StopwatchScreen(), StopwatchMathTest, StopwatchPageTest

### Community 24 - "GlassStyle"
Cohesion: 0.31
Nodes (5): GlassLevel, REGULAR, THICK, THIN, GlassStyle

### Community 25 - "NavPager.kt"
Cohesion: 0.06
Nodes (16): accentForVariant(), FiringActivity, FiringMission(), FiringScreen(), MissionProblem, newMissionProblem(), NavBar(), dockSwipe() (+8 more)

### Community 27 - "Click Tactile & Liquid Glass Design System"
Cohesion: 0.10
Nodes (20): 1. Clock & World Clock Screen, 1. Overview & Core Directive, 2. Absolute Negative Constraints (Banned Patterns), 2. Alarm Screen, 3. The 5 Core Design Archetypes (Extracted from Pinterest), 3. Timer Screen, 4. Design Tokens, 4. Stopwatch Screen (+12 more)

### Community 29 - "TimerEntity"
Cohesion: 0.12
Nodes (3): TimerDao, TimerEntity, TimerRepository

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
Cohesion: 0.11
Nodes (9): ClickHeader(), ClickTab, ALARM, CLOCK, STOPWATCH, TIMER, ContextFab(), NavHeadlinePage() (+1 more)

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

### Community 50 - "validateThemeMode"
Cohesion: 0.23
Nodes (4): clampSnooze(), validateThemeMode(), SettingsPageTest, SettingsRepositoryTest

### Community 52 - "Click ⏱️ — Precision Horology & Tactile Chronometry"
Cohesion: 0.10
Nodes (20): 1. Clock & World Chronometry, 1. Clone the Repository, 2. High-Performance Alarm System, 2. Run the Unit Test Suite, 3. Bedtime & Zen Focus Sanctuary, 3. Build All Release Formats (APK, Bundle, APKS, APKM), 4. Install to Device via ADB, 4. Minimalist OLED Nightstand Clock Surface (+12 more)

### Community 53 - "Solar Icons Generation Scripts"
Cohesion: 0.22
Nodes (7): baseDir, circleToPath(), fs, iconMap, parseSvg(), path, targetFile

### Community 57 - "ButtonInButton"
Cohesion: 0.17
Nodes (7): TimerMath, formatDuration(), ButtonInButton(), HeroTimerCard(), TimerBentoRow(), TimerScreen(), TimerPageTest

### Community 59 - "PermissionsCenterScreen"
Cohesion: 0.52
Nodes (5): PermanentGrantRow(), PermissionItemCard(), PermissionsCenterScreen(), SectionTitle(), StatusBadge()

### Community 63 - "AlarmScreen"
Cohesion: 0.13
Nodes (4): AlarmCheckers, AlarmScreen(), formatAlarmTime(), formatRepeatDays()

### Community 69 - "LiquidIndicator.kt"
Cohesion: 0.18
Nodes (5): LiquidIndicator(), maxOf(), minOf(), drawNeedle(), TactileChronoScrubber()

### Community 73 - "GlassBackdrop.kt"
Cohesion: 0.25
Nodes (8): GlassAtmosphere, GlassBackdrop, GlassBlob, glassSource(), rememberGlassBackdrop(), GlassCard(), GlassDemo(), previewAtmosphere()

### Community 74 - "GlassDemoActivity.kt"
Cohesion: 0.20
Nodes (5): GlassDemoActivity, Architecture (verified against Compose 1.12.1 artifacts), com.click.glass — Liquid Glass engine (written in-house, Phase 2), Cost model (per frame, steady state), Honest limits + upgrade paths

### Community 77 - "NightstandClockScreen"
Cohesion: 0.22
Nodes (5): BrightnessChip(), NightstandClockScreen(), NightstandTimeSnapshot, SchellingAbortOverlay(), formatHourMinute()

### Community 78 - "SettingsScreen"
Cohesion: 0.22
Nodes (6): AboutSpecRow(), colorToHue(), HueColorSlider(), hueToHex(), queryFileName(), SettingsScreen()

### Community 80 - "ClickDestination"
Cohesion: 0.38
Nodes (8): AlarmDetail, Bedtime, ClickDestination, MainShell, Nightstand, PermissionsCenter, PrimitivesDemo, Settings

## Knowledge Gaps
- **26 isolated node(s):** `THIN`, `REGULAR`, `THICK`, `ALARM`, `CLOCK` (+21 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 270 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **57 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AlarmEntity` connect `AlarmEntity` to `ClockScreen.kt`, `ClickDatabase`, `DataBackupManager`, `ClickText`, `assertequals`, `BedtimeViewModel`, `AlarmDetailContent`, `.parse`, `DataBackupManager.kt`, `AlarmEngineTest`, `AlarmDao`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._
- **What connects `THIN`, `REGULAR`, `THICK` to the rest of the system?**
  _26 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `ClockScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05047104037003027 - nodes in this community are weakly interconnected._
- **Why does `Click` connect `ClockScreen.kt` to `.assertTrue`, `ClickTheme.kt`, `LiquidIndicator.kt`, `ClickText`, `SettingsComponents.kt`, `assertequals`, `Feedback`, `ClickIcon`, `PrimitivesTest.kt`, `GlassStyle`, `NavPager.kt`, `Motion`?**
  _High betweenness centrality (0.077) - this node is a cross-community bridge._
- **Should `AppSecurityGuard.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0707070707070707 - nodes in this community are weakly interconnected._
- **Why does `ZoneEntity` connect `ZoneEntity` to `ClockScreen.kt`, `ClickDatabase`, `rememberAppLocale`, `ClockViewModel.kt`, `ClockRepository`?**
  _High betweenness centrality (0.055) - this node is a cross-community bridge._
- **Should `ClickTheme.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07965860597439545 - nodes in this community are weakly interconnected._