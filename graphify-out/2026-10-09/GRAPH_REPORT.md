# Graph Report - Click  (2026-10-09)

## Corpus Check
- 140 files · ~954,594 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 32 file(s) not represented in the graph (top: .xml 15, .ttf 8, (none) 3)

## Summary
- 1586 nodes · 4893 edges · 80 communities (38 shown, 42 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 64 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `163bdc97`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- SettingsScreen.kt
- LiquidIndicator.kt
- SettingsRepository
- ClickTheme.kt
- launch
- GlassDemo
- ZoneEntity
- AlarmScreen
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
- TactileFab
- AlarmScheduler
- ThemePrefs
- RingtoneHelper.kt
- ClickDatabase
- GlassBackdrop.kt
- NavPager.kt
- Feedback
- Click Tactile & Liquid Glass Design System
- AlarmDao
- TimerEntity
- Pinterest Reference Visual Catalog & Design Analysis
- 🌟 What's New in v1.0.0
- Immediate Row Drag & Gesture Handling
- GlassStyle
- ClickTab
- TimerScheduler
- ButtonInButton
- TimerViewModel
- AnalogFace.kt
- ClickNavHost.kt
- TimerNotifier
- TimerViewModel.kt
- Tooling Configuration & Node Dependencies
- AlarmReceiver.kt
- Test
- StopwatchScreen
- Physical Instrumentation & Tactile Demo
- NextFire
- Test
- .parse
- validateThemeMode
- ClickIcon
- Click ⏱️ — Precision Horology & Tactile Chronometry
- Solar Icons Generation Scripts
- TimerReceiver.kt
- RescheduleReceiver.kt
- ClickDestination
- .remaining
- Tactile Glass Card & Bento Surfaces
- TimerActionReceiver.kt
- AlarmEngineTest
- GlassStyleTest.kt
- Test
- DataBackupManager
- .assertTrue
- MainActivity.kt
- NavMathTest
- LiquidGlass.kt
- Motion
- RimUniforms
- com.click.glass — Liquid Glass engine (written in-house, Phase 2)
- ClickField
- ClockPageTest
- WheelPicker
- .getToneByUri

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
- `GlassDemo()` --calls--> `rememberGlassBackdrop()`  [INFERRED]
  app/src/main/java/com/click/glass/GlassDemo.kt → app/src/main/java/com/click/glass/GlassBackdrop.kt

## Import Cycles
- None detected.

## Communities (80 total, 42 thin omitted)

### Community 0 - "SettingsScreen.kt"
Cohesion: 0.05
Nodes (30): SolarIcons, clickPressable(), PrecomputedTick, TactileCard(), TactileCardVariant, Hero, Recessed, Standard (+22 more)

### Community 1 - "LiquidIndicator.kt"
Cohesion: 0.22
Nodes (5): LiquidIndicator(), maxOf(), minOf(), drawNeedle(), TactileChronoScrubber()

### Community 3 - "ClickTheme.kt"
Cohesion: 0.08
Nodes (9): ClickTextTest, resolveAppFontFamily(), ClickPalette, ClickTheme(), dpSpec(), readMonetAccent(), rememberHighContrast(), rememberReducedMotion() (+1 more)

### Community 5 - "GlassDemo"
Cohesion: 0.23
Nodes (4): GlassDemoActivity, GlassCard(), GlassDemo(), Architecture (verified against Compose 1.12.1 artifacts)

### Community 6 - "ZoneEntity"
Cohesion: 0.09
Nodes (4): ClockRepository, ZoneDao, ZoneEntity, ClockViewModel

### Community 7 - "AlarmScreen"
Cohesion: 0.05
Nodes (14): AlarmCheckers, BedtimeMath, AlarmScreen(), formatAlarmTime(), formatRepeatDays(), BedtimeScreen(), TactileSlider(), drawHandle() (+6 more)

### Community 9 - "ClickText"
Cohesion: 0.11
Nodes (17): AlarmEditPage(), AmPmHolder(), EditHeader(), hour12(), SectionLabel(), SoundRow(), ThemeSwatches(), ClickDialog() (+9 more)

### Community 10 - "AlarmEntity"
Cohesion: 0.15
Nodes (3): AlarmRepository, AlarmEntity, AlarmViewModel

### Community 12 - "rememberAppLocale"
Cohesion: 0.15
Nodes (11): CityPicker(), ClockFaceMode, ANALOG, DIGITAL, ClockFaceToggle(), ClockScreen(), HomeHeroCard(), ZoneCard() (+3 more)

### Community 13 - "SettingsComponents.kt"
Cohesion: 0.10
Nodes (15): ClickApp, TactileSwitch(), SettingDivider(), SettingNavigationRow(), SettingRow(), SettingSectionHeader(), SettingSliderRow(), SettingToggleRow() (+7 more)

### Community 15 - "BedtimeViewModel"
Cohesion: 0.06
Nodes (7): BedtimeDndManager, BedtimeViewModel, BrightnessChip(), NightstandClockScreen(), NightstandTimeSnapshot, DotMatrixDigit(), DotMatrixTimeDisplay()

### Community 16 - "AlarmDetailContent"
Cohesion: 0.19
Nodes (7): AlarmDetailContent(), AlarmDetailScreen(), DayBitmaskHelper, previewVibrationPattern(), SectionHeader(), ThemeVariantSelector(), DayCircles()

### Community 18 - "DataBackupManager.kt"
Cohesion: 0.15
Nodes (4): BackupAlarmDto, BackupPayload, BackupPayloadDto, BackupSettings

### Community 19 - "TactileFab"
Cohesion: 0.22
Nodes (6): formatDuration(), TactileFab(), TimerRing(), HeroTimerCard(), TimerBentoRow(), TimerScreen()

### Community 22 - "RingtoneHelper.kt"
Cohesion: 0.14
Nodes (3): RingtoneHelper, RingtonePreviewPlayer, Runnable

### Community 23 - "ClickDatabase"
Cohesion: 0.07
Nodes (6): ClickDatabase, LapEntity, StopwatchDao, StopwatchStateEntity, StopwatchRepository, DataModule

### Community 24 - "GlassBackdrop.kt"
Cohesion: 0.30
Nodes (6): GlassAtmosphere, GlassBackdrop, GlassBlob, glassSource(), rememberGlassBackdrop(), previewAtmosphere()

### Community 25 - "NavPager.kt"
Cohesion: 0.06
Nodes (16): accentForVariant(), FiringActivity, FiringMission(), FiringScreen(), MissionProblem, newMissionProblem(), NavBar(), dockSwipe() (+8 more)

### Community 26 - "Feedback"
Cohesion: 0.33
Nodes (6): Feedback, COMMIT, ERROR, SNAP, SUCCESS, TICK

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

### Community 32 - "Immediate Row Drag & Gesture Handling"
Cohesion: 0.17
Nodes (5): ImmediateRowDrag, rememberImmediateRowDrag(), SwipeDismissRow(), Trail, TrashGlyph()

### Community 33 - "GlassStyle"
Cohesion: 0.31
Nodes (5): GlassLevel, REGULAR, THICK, THIN, GlassStyle

### Community 34 - "ClickTab"
Cohesion: 0.11
Nodes (9): ClickHeader(), ClickTab, ALARM, CLOCK, STOPWATCH, TIMER, ContextFab(), NavHeadlinePage() (+1 more)

### Community 36 - "ButtonInButton"
Cohesion: 0.12
Nodes (10): ButtonInButton(), ButtonKind, Danger, Ghost, Primary, Secondary, ClickButton(), ClickDiscButton() (+2 more)

### Community 42 - "Tooling Configuration & Node Dependencies"
Cohesion: 0.15
Nodes (12): author, description, devDependencies, @solar-icons/cli, keywords, license, main, name (+4 more)

### Community 45 - "StopwatchScreen"
Cohesion: 0.18
Nodes (4): SplitTime, StopwatchMath, StopwatchScreen(), StopwatchMathTest

### Community 46 - "Physical Instrumentation & Tactile Demo"
Cohesion: 0.35
Nodes (7): ButtonInButton(), DotMatrixDigit(), drawVermilionNeedle(), FloatingGlassDock(), get5x7Pattern(), liquidGlass(), TactileChronoScrubberRuler()

### Community 49 - ".parse"
Cohesion: 0.23
Nodes (3): BackupSerializer, SingleAlarmExportDto, BackupAndRestoreTest

### Community 50 - "validateThemeMode"
Cohesion: 0.23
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
Cohesion: 0.20
Nodes (3): TimerMath, TimerMathTest, TimerPageTest

### Community 63 - "DataBackupManager"
Cohesion: 0.29
Nodes (5): DataBackupManager, Error, ParseResult, Result, Success

### Community 75 - "com.click.glass — Liquid Glass engine (written in-house, Phase 2)"
Cohesion: 0.50
Nodes (3): com.click.glass — Liquid Glass engine (written in-house, Phase 2), Cost model (per frame, steady state), Honest limits + upgrade paths

## Knowledge Gaps
- **26 isolated node(s):** `THIN`, `REGULAR`, `THICK`, `ALARM`, `CLOCK` (+21 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 249 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **42 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AlarmEntity` connect `AlarmEntity` to `SettingsScreen.kt`, `ClickText`, `assertequals`, `BedtimeViewModel`, `AlarmDetailContent`, `.parse`, `DataBackupManager.kt`, `AlarmEngineTest`, `ClickDatabase`, `AlarmDao`, `DataBackupManager`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **What connects `THIN`, `REGULAR`, `THICK` to the rest of the system?**
  _26 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `SettingsScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05005734331781691 - nodes in this community are weakly interconnected._
- **Why does `Click` connect `SettingsScreen.kt` to `GlassStyle`, `LiquidIndicator.kt`, `ClickTheme.kt`, `ClickText`, `Motion`, `SettingsComponents.kt`, `assertequals`, `ClickIcon`, `NavPager.kt`, `Feedback`, `GlassStyleTest.kt`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Should `SettingsRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.1225296442687747 - nodes in this community are weakly interconnected._
- **Why does `ClickText()` connect `ClickText` to `SettingsScreen.kt`, `LiquidIndicator.kt`, `ClickTab`, `ClickTheme.kt`, `ButtonInButton`, `GlassDemo`, `AlarmScreen`, `rememberAppLocale`, `ClickField`, `SettingsComponents.kt`, `BedtimeViewModel`, `AlarmDetailContent`, `StopwatchScreen`, `TactileFab`, `NavPager.kt`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Should `ClickTheme.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07965860597439545 - nodes in this community are weakly interconnected._