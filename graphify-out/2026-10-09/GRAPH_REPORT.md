# Graph Report - Click  (2026-10-09)

## Corpus Check
- 141 files · ~955,194 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 32 file(s) not represented in the graph (top: .xml 15, .ttf 8, (none) 3)

## Summary
- 1602 nodes · 4926 edges · 92 communities (38 shown, 54 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 64 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `6f604cb3`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- FiringActivity.kt
- LiquidIndicator.kt
- SettingsRepository
- ClickTheme.kt
- SettingsViewModel
- GlassDemoActivity.kt
- ZoneEntity
- TactileSleepChronoDial.kt
- ClickToneEngine
- AlarmDetailScreen.kt
- AlarmEntity
- BedtimeRepository
- ClickIcon
- SettingsComponents.kt
- BedtimeViewModel
- AlarmDetailContent
- AlarmService.kt
- DataBackupManager.kt
- TimerScreen.kt
- AlarmScheduler
- ThemePrefs
- RingtoneHelper.kt
- StopwatchViewModel.kt
- Offset
- NavPager.kt
- SettingsScreen.kt
- Click Tactile & Liquid Glass Design System
- AlarmDao
- TimerEntity
- Pinterest Reference Visual Catalog & Design Analysis
- 🌟 What's New in v1.0.0
- SwipeDismissRow.kt
- Click
- ClickTab
- TimerScheduler
- ButtonKind
- TimerViewModel
- ClockScreen.kt
- TimerNotifier
- launch
- Tooling Configuration & Node Dependencies
- AlarmReceiver.kt
- NextFireTest.kt
- ClickDatabase
- Physical Instrumentation & Tactile Demo
- .nextFireMillis
- Test
- .parse
- validateThemeMode
- Click ⏱️ — Precision Horology & Tactile Chronometry
- Solar Icons Generation Scripts
- TimerReceiver.kt
- RescheduleReceiver.kt
- ClickDestination
- .remaining
- Tactile Glass Card & Bento Surfaces
- PermissionsCenterScreen.kt
- .isBundledUri
- PrimitivesTest.kt
- TabGlyphs.kt
- AlarmScreen
- .assertTrue
- MainActivity.kt
- NavMathTest
- LiquidGlass.kt
- NotificationManager
- .perform
- DotMatrix.kt
- ReorderableColumn.kt
- ClickText.kt
- ZoneFormat
- NextFire
- AppSecurityGuard
- WheelPicker.kt
- GlassStyleTest.kt
- ClickTextTest.kt
- ClickNavHost
- TimerRing.kt
- TimerLinearProgress.kt
- NavBar

## God Nodes (most connected - your core abstractions)
1. `ClickText()` - 80 edges
2. `Click` - 70 edges
3. `TimerEntity` - 47 edges
4. `ClickIcon()` - 47 edges
5. `AlarmEntity` - 46 edges
6. `SettingsRepository` - 37 edges
7. `BedtimeViewModel` - 37 edges
8. `TactileCard()` - 35 edges
9. `rememberAppLocale()` - 31 edges
10. `AlarmDetailContent()` - 30 edges

## Surprising Connections (you probably didn't know these)
- `1. ⏱️ Tactile Chrono-Dial & Bedtime System` --references--> `ClickToneEngine`  [INFERRED]
  scripts/RELEASE_NOTES_v1.0.0.md → app/src/main/java/com/click/alarm/ClickToneEngine.kt
- `Architecture (verified against Compose 1.12.1 artifacts)` --references--> `GlassAtmosphere`  [INFERRED]
  app/src/main/java/com/click/glass/README.md → app/src/main/java/com/click/glass/GlassBackdrop.kt
- `Architecture (verified against Compose 1.12.1 artifacts)` --references--> `GlassAtmosphereField()`  [INFERRED]
  app/src/main/java/com/click/glass/README.md → app/src/main/java/com/click/glass/LiquidGlass.kt
- `Architecture (verified against Compose 1.12.1 artifacts)` --references--> `GlassDemoActivity`  [INFERRED]
  app/src/main/java/com/click/glass/README.md → app/src/debug/java/com/click/debug/GlassDemoActivity.kt
- `GlassDemo()` --calls--> `GlassAtmosphereField()`  [INFERRED]
  app/src/main/java/com/click/glass/GlassDemo.kt → app/src/main/java/com/click/glass/LiquidGlass.kt

## Import Cycles
- None detected.

## Communities (92 total, 54 thin omitted)

### Community 1 - "LiquidIndicator.kt"
Cohesion: 0.24
Nodes (5): LiquidIndicator(), maxOf(), minOf(), drawNeedle(), TactileChronoScrubber()

### Community 3 - "ClickTheme.kt"
Cohesion: 0.23
Nodes (7): ClickPalette, ClickTheme(), dpSpec(), readMonetAccent(), rememberHighContrast(), rememberReducedMotion(), tracking()

### Community 5 - "GlassDemoActivity.kt"
Cohesion: 0.20
Nodes (5): GlassDemoActivity, Architecture (verified against Compose 1.12.1 artifacts), com.click.glass — Liquid Glass engine (written in-house, Phase 2), Cost model (per frame, steady state), Honest limits + upgrade paths

### Community 6 - "ZoneEntity"
Cohesion: 0.12
Nodes (3): ClockRepository, ZoneDao, ZoneEntity

### Community 7 - "TactileSleepChronoDial.kt"
Cohesion: 0.09
Nodes (11): BedtimeMath, BedtimeScreen(), TactileSlider(), drawHandle(), HandleIcon, MOON, SUN, PrecomputedTick (+3 more)

### Community 9 - "AlarmDetailScreen.kt"
Cohesion: 0.10
Nodes (16): AlarmEditPage(), AmPmHolder(), EditHeader(), hour12(), SectionLabel(), SoundRow(), ThemeSwatches(), ClickButton() (+8 more)

### Community 10 - "AlarmEntity"
Cohesion: 0.17
Nodes (3): AlarmRepository, AlarmEntity, AlarmViewModel

### Community 12 - "ClickIcon"
Cohesion: 0.12
Nodes (14): ClickIcon(), NavHeadlinePage(), CityPicker(), ClockFaceMode, ANALOG, DIGITAL, ClockFaceToggle(), ClockScreen() (+6 more)

### Community 13 - "SettingsComponents.kt"
Cohesion: 0.08
Nodes (16): ClickApp, ClickSlider(), TactileSwitch(), SettingDivider(), SettingNavigationRow(), SettingRow(), SettingSectionHeader(), SettingSliderRow() (+8 more)

### Community 16 - "AlarmDetailContent"
Cohesion: 0.26
Nodes (6): AlarmDetailContent(), AlarmDetailScreen(), DayBitmaskHelper, previewVibrationPattern(), SectionHeader(), ThemeVariantSelector()

### Community 18 - "DataBackupManager.kt"
Cohesion: 0.17
Nodes (5): BackupAlarmDto, BackupPayload, BackupPayloadDto, BackupSettings, DataBackupManager

### Community 19 - "TimerScreen.kt"
Cohesion: 0.13
Nodes (9): ClickHeader(), ButtonInButton(), TactileFab(), TactileFabVariant, Accent, Surface, HeroTimerCard(), TimerBentoRow() (+1 more)

### Community 20 - "AlarmScheduler"
Cohesion: 0.10
Nodes (7): AlarmScheduler, accentForVariant(), FiringActivity, FiringMission(), FiringScreen(), MissionProblem, newMissionProblem()

### Community 22 - "RingtoneHelper.kt"
Cohesion: 0.14
Nodes (3): RingtoneHelper, RingtonePreviewPlayer, Runnable

### Community 23 - "StopwatchViewModel.kt"
Cohesion: 0.06
Nodes (10): LapEntity, StopwatchDao, StopwatchStateEntity, StopwatchRepository, SplitTime, StopwatchMath, StopwatchScreen(), StopwatchViewModel (+2 more)

### Community 24 - "Offset"
Cohesion: 0.26
Nodes (8): GlassAtmosphere, GlassBackdrop, GlassBlob, glassSource(), rememberGlassBackdrop(), GlassCard(), GlassDemo(), previewAtmosphere()

### Community 25 - "NavPager.kt"
Cohesion: 0.23
Nodes (6): dockSwipe(), ImmediateDragState, NavPagerState, navSwipe(), PageVelocity, rememberNavPagerState()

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

### Community 32 - "SwipeDismissRow.kt"
Cohesion: 0.16
Nodes (5): ImmediateRowDrag, rememberImmediateRowDrag(), SwipeDismissRow(), Trail, TrashGlyph()

### Community 33 - "Click"
Cohesion: 0.07
Nodes (30): makeRimShader(), RimUniforms, GlassLevel, REGULAR, THICK, THIN, GlassStyle, Accent (+22 more)

### Community 34 - "ClickTab"
Cohesion: 0.33
Nodes (5): ClickTab, ALARM, CLOCK, STOPWATCH, TIMER

### Community 36 - "ButtonKind"
Cohesion: 0.40
Nodes (5): ButtonKind, Danger, Ghost, Primary, Secondary

### Community 42 - "Tooling Configuration & Node Dependencies"
Cohesion: 0.15
Nodes (12): author, description, devDependencies, @solar-icons/cli, keywords, license, main, name (+4 more)

### Community 46 - "Physical Instrumentation & Tactile Demo"
Cohesion: 0.35
Nodes (7): ButtonInButton(), DotMatrixDigit(), drawVermilionNeedle(), FloatingGlassDock(), get5x7Pattern(), liquidGlass(), TactileChronoScrubberRuler()

### Community 49 - ".parse"
Cohesion: 0.14
Nodes (7): BackupSerializer, Error, ParseResult, Result, SingleAlarmExportDto, Success, BackupAndRestoreTest

### Community 50 - "validateThemeMode"
Cohesion: 0.25
Nodes (4): clampSnooze(), validateThemeMode(), SettingsPageTest, SettingsRepositoryTest

### Community 52 - "Click ⏱️ — Precision Horology & Tactile Chronometry"
Cohesion: 0.10
Nodes (19): 1. Clock & World Chronometry, 1. Clone the Repository, 2. High-Performance Alarm System, 2. Run the Unit Test Suite, 3. Bedtime Mode & Tactile Sleep Chrono-Dial, 3. Build All Release Formats (APK, Bundle, APKS, APKM), 4. Install to Device via ADB, 4. Minimalist OLED Nightstand Clock Surface (+11 more)

### Community 53 - "Solar Icons Generation Scripts"
Cohesion: 0.22
Nodes (7): baseDir, circleToPath(), fs, iconMap, parseSvg(), path, targetFile

### Community 56 - "ClickDestination"
Cohesion: 0.38
Nodes (8): AlarmDetail, Bedtime, ClickDestination, MainShell, Nightstand, PermissionsCenter, PrimitivesDemo, Settings

### Community 57 - ".remaining"
Cohesion: 0.18
Nodes (3): TimerMath, TimerMathTest, TimerPageTest

### Community 59 - "PermissionsCenterScreen.kt"
Cohesion: 0.19
Nodes (10): TactileCard(), TactileCardVariant, Hero, Recessed, Standard, PermanentGrantRow(), PermissionItemCard(), PermissionsCenterScreen() (+2 more)

### Community 63 - "AlarmScreen"
Cohesion: 0.19
Nodes (4): AlarmCheckers, AlarmScreen(), formatAlarmTime(), formatRepeatDays()

### Community 75 - "DotMatrix.kt"
Cohesion: 0.28
Nodes (5): BrightnessChip(), NightstandClockScreen(), NightstandTimeSnapshot, DotMatrixDigit(), DotMatrixTimeDisplay()

### Community 79 - "ZoneFormat"
Cohesion: 0.17
Nodes (3): ZoneFormat, ClockPageTest, ZoneFormatTest

### Community 85 - "ClickNavHost"
Cohesion: 0.32
Nodes (3): ClickNavHost(), MainShellScreen(), ContextFab()

## Knowledge Gaps
- **26 isolated node(s):** `THIN`, `REGULAR`, `THICK`, `ALARM`, `CLOCK` (+21 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 255 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **54 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AlarmEntity` connect `AlarmEntity` to `FiringActivity.kt`, `AlarmDetailScreen.kt`, `launch`, `ClickDatabase`, `assertequals`, `BedtimeViewModel`, `AlarmDetailContent`, `.parse`, `DataBackupManager.kt`, `.isBundledUri`, `AlarmDao`?**
  _High betweenness centrality (0.115) - this node is a cross-community bridge._
- **What connects `THIN`, `REGULAR`, `THICK` to the rest of the system?**
  _26 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `FiringActivity.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.1349019607843137 - nodes in this community are weakly interconnected._
- **Why does `Click` connect `Click` to `FiringActivity.kt`, `LiquidIndicator.kt`, `TactileSleepChronoDial.kt`, `AlarmDetailScreen.kt`, `ClickIcon`, `SettingsComponents.kt`, `assertequals`, `TimerScreen.kt`, `NavPager.kt`, `SettingsScreen.kt`, `SwipeDismissRow.kt`, `ClockScreen.kt`, `ClickIcon.kt`, `PermissionsCenterScreen.kt`, `PrimitivesTest.kt`, `TabGlyphs.kt`, `.perform`, `ReorderableColumn.kt`, `WheelPicker.kt`, `ClickTextTest.kt`, `TimerRing.kt`, `TimerLinearProgress.kt`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._
- **Should `SettingsRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.1225296442687747 - nodes in this community are weakly interconnected._
- **Why does `ClickText()` connect `AlarmDetailScreen.kt` to `FiringActivity.kt`, `LiquidIndicator.kt`, `Click`, `TactileSleepChronoDial.kt`, `ClockScreen.kt`, `DotMatrix.kt`, `ClickIcon`, `SettingsComponents.kt`, `ClickText.kt`, `AlarmDetailContent`, `TimerScreen.kt`, `ClickTextTest.kt`, `AlarmScheduler`, `StopwatchViewModel.kt`, `Offset`, `SettingsScreen.kt`, `PermissionsCenterScreen.kt`, `AlarmScreen`?**
  _High betweenness centrality (0.075) - this node is a cross-community bridge._
- **Should `SettingsViewModel` be split into smaller, more focused modules?**
  _Cohesion score 0.12380952380952381 - nodes in this community are weakly interconnected._