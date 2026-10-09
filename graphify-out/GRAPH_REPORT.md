# Graph Report - Click  (2026-10-09)

## Corpus Check
- 139 files · ~953,966 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 32 file(s) not represented in the graph (top: .xml 15, .ttf 8, (none) 3)

## Summary
- 1575 nodes · 4882 edges · 89 communities (35 shown, 54 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 63 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `2b8092e0`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AlarmDetailScreen.kt
- SwipeDismissRow.kt
- SettingsRepository
- ClickTheme.kt
- SettingsViewModel
- FxPrefs
- ZoneEntity
- AlarmScreen
- ClickToneEngine
- ClickText
- AlarmEntity
- BedtimeRepository
- ClockScreen.kt
- SettingsComponents.kt
- BedtimeViewModel
- AlarmDetailContent
- AlarmService.kt
- DataBackupManager.kt
- TactileFab
- AlarmScheduler
- ThemePrefs
- RingtoneHelper.kt
- StopwatchStateEntity
- NextFire
- NavPager.kt
- Click
- Click Tactile & Liquid Glass Design System
- AlarmDao
- TimerDao
- Pinterest Reference Visual Catalog & Design Analysis
- NavBar.kt
- Immediate Row Drag & Gesture Handling
- ClickSlider.kt
- ClickTab
- TimerScheduler
- ClickDiscButton
- TimerViewModel
- AnalogFace.kt
- ClickNavHost.kt
- TimerNotifier
- StopwatchViewModel.kt
- Tooling Configuration & Node Dependencies
- AlarmReceiver.kt
- ZoneMathTest.kt
- StopwatchScreen
- Physical Instrumentation & Tactile Demo
- .nextFireMillis
- Test
- .parse
- validateThemeMode
- ClickIcon
- Click ⏱️ — Precision Horology & Tactile Chronometry
- Solar Icons Generation Scripts
- launch
- RescheduleReceiver.kt
- ClickDestination
- TimerMath
- Tactile Glass Card & Bento Surfaces
- TimerEntity
- .isBundledUri
- PrimitivesTest.kt
- FiringScreen
- DataBackupManager
- .assertTrue
- StopwatchRepository
- NavMathTest
- LiquidGlass.kt
- Test
- .perform
- PermissionsCenterScreen
- SettingsScreen
- SettingsScreen.kt
- ZoneFormatTest.kt
- ClockPageTest
- ClickApp.kt
- Test
- WheelPicker
- Test
- ClickDialog
- Runnable
- ClickSlider
- TactileUndoBanner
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
- `Architecture (verified against Compose 1.12.1 artifacts)` --references--> `GlassAtmosphere`  [INFERRED]
  app/src/main/java/com/click/glass/README.md → app/src/main/java/com/click/glass/GlassBackdrop.kt
- `Architecture (verified against Compose 1.12.1 artifacts)` --references--> `GlassAtmosphereField()`  [INFERRED]
  app/src/main/java/com/click/glass/README.md → app/src/main/java/com/click/glass/LiquidGlass.kt
- `Architecture (verified against Compose 1.12.1 artifacts)` --references--> `GlassDemoActivity`  [INFERRED]
  app/src/main/java/com/click/glass/README.md → app/src/debug/java/com/click/debug/GlassDemoActivity.kt
- `MainShellScreen()` --calls--> `ClickHeader()`  [INFERRED]
  app/src/main/java/com/click/nav/ClickNavHost.kt → app/src/main/java/com/click/nav/ClickHeader.kt
- `MainShellScreen()` --calls--> `ContextFab()`  [INFERRED]
  app/src/main/java/com/click/nav/ClickNavHost.kt → app/src/main/java/com/click/nav/ContextFab.kt

## Import Cycles
- None detected.

## Communities (89 total, 54 thin omitted)

### Community 0 - "AlarmDetailScreen.kt"
Cohesion: 0.12
Nodes (4): SolarIcons, TactileFabVariant, Accent, Surface

### Community 1 - "SwipeDismissRow.kt"
Cohesion: 0.11
Nodes (4): clickPressable(), PrecomputedTick, floatSpec(), TimerLinearProgress()

### Community 3 - "ClickTheme.kt"
Cohesion: 0.05
Nodes (15): ClickTextTest, GlassDemoActivity, Architecture (verified against Compose 1.12.1 artifacts), com.click.glass — Liquid Glass engine (written in-house, Phase 2), Cost model (per frame, steady state), Honest limits + upgrade paths, MainActivity, resolveAppFontFamily() (+7 more)

### Community 6 - "ZoneEntity"
Cohesion: 0.05
Nodes (6): ClockRepository, ClickDatabase, ZoneDao, ZoneEntity, DataModule, ClockViewModel

### Community 7 - "AlarmScreen"
Cohesion: 0.06
Nodes (11): AlarmCheckers, BedtimeMath, AlarmScreen(), formatAlarmTime(), formatRepeatDays(), drawHandle(), HandleIcon, MOON (+3 more)

### Community 9 - "ClickText"
Cohesion: 0.18
Nodes (11): AlarmEditPage(), AmPmHolder(), EditHeader(), hour12(), SectionLabel(), SoundRow(), ThemeSwatches(), ClickSegmented() (+3 more)

### Community 10 - "AlarmEntity"
Cohesion: 0.15
Nodes (3): AlarmRepository, AlarmEntity, AlarmViewModel

### Community 12 - "ClockScreen.kt"
Cohesion: 0.10
Nodes (15): CityPicker(), ClockFaceMode, ANALOG, DIGITAL, ClockFaceToggle(), ClockScreen(), HomeHeroCard(), ZoneCard() (+7 more)

### Community 13 - "SettingsComponents.kt"
Cohesion: 0.53
Nodes (6): SettingDivider(), SettingNavigationRow(), SettingRow(), SettingSectionHeader(), SettingSliderRow(), SettingToggleRow()

### Community 15 - "BedtimeViewModel"
Cohesion: 0.05
Nodes (8): BedtimeDndManager, BedtimeViewModel, BrightnessChip(), NightstandClockScreen(), NightstandTimeSnapshot, DotMatrixDigit(), DotMatrixTimeDisplay(), formatHourMinute()

### Community 16 - "AlarmDetailContent"
Cohesion: 0.39
Nodes (5): AlarmDetailContent(), AlarmDetailScreen(), previewVibrationPattern(), SectionHeader(), ThemeVariantSelector()

### Community 18 - "DataBackupManager.kt"
Cohesion: 0.15
Nodes (4): BackupAlarmDto, BackupPayload, BackupPayloadDto, BackupSettings

### Community 19 - "TactileFab"
Cohesion: 0.21
Nodes (6): formatDuration(), TactileFab(), TimerRing(), HeroTimerCard(), TimerBentoRow(), TimerScreen()

### Community 23 - "StopwatchStateEntity"
Cohesion: 0.22
Nodes (3): LapEntity, StopwatchDao, StopwatchStateEntity

### Community 25 - "NavPager.kt"
Cohesion: 0.11
Nodes (8): dockSwipe(), ImmediateDragState, NavPagerState, navSwipe(), PageVelocity, rememberNavPagerState(), ReorderableColumn(), reorderHandle()

### Community 26 - "Click"
Cohesion: 0.07
Nodes (24): ClickSound, Accent, Click, Component, Dark, Feedback, COMMIT, ERROR (+16 more)

### Community 27 - "Click Tactile & Liquid Glass Design System"
Cohesion: 0.10
Nodes (20): 1. Clock & World Clock Screen, 1. Overview & Core Directive, 2. Absolute Negative Constraints (Banned Patterns), 2. Alarm Screen, 3. The 5 Core Design Archetypes (Extracted from Pinterest), 3. Timer Screen, 4. Design Tokens, 4. Stopwatch Screen (+12 more)

### Community 30 - "Pinterest Reference Visual Catalog & Design Analysis"
Cohesion: 0.15
Nodes (12): 1. Tactile Chrono-Scrubber & Physical Instruments, 2. Ethereal Liquid Glass & Dark Tactility, 3. Warm Tactile Neu-Minimalism & Frosted Discs, 4. Chromatic Grain & Button-in-Button Architecture, 5. LED Dot-Matrix & High-Contrast Metric Typography, Direct Application to Click App Screens, Pinterest Reference Visual Catalog & Design Analysis, Primary References: (+4 more)

### Community 32 - "Immediate Row Drag & Gesture Handling"
Cohesion: 0.17
Nodes (5): ImmediateRowDrag, rememberImmediateRowDrag(), SwipeDismissRow(), Trail, TrashGlyph()

### Community 34 - "ClickTab"
Cohesion: 0.11
Nodes (9): ClickHeader(), ClickTab, ALARM, CLOCK, STOPWATCH, TIMER, ContextFab(), NavHeadlinePage() (+1 more)

### Community 36 - "ClickDiscButton"
Cohesion: 0.13
Nodes (10): ButtonKind, Danger, Ghost, Primary, Secondary, ClickButton(), ClickDiscButton(), PrimitivesDemoScreen() (+2 more)

### Community 42 - "Tooling Configuration & Node Dependencies"
Cohesion: 0.15
Nodes (12): author, description, devDependencies, @solar-icons/cli, keywords, license, main, name (+4 more)

### Community 45 - "StopwatchScreen"
Cohesion: 0.19
Nodes (4): SplitTime, StopwatchMath, StopwatchScreen(), StopwatchPageTest

### Community 46 - "Physical Instrumentation & Tactile Demo"
Cohesion: 0.35
Nodes (7): ButtonInButton(), DotMatrixDigit(), drawVermilionNeedle(), FloatingGlassDock(), get5x7Pattern(), liquidGlass(), TactileChronoScrubberRuler()

### Community 49 - ".parse"
Cohesion: 0.23
Nodes (3): BackupSerializer, SingleAlarmExportDto, BackupAndRestoreTest

### Community 50 - "validateThemeMode"
Cohesion: 0.22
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

### Community 62 - "FiringScreen"
Cohesion: 0.17
Nodes (6): accentForVariant(), FiringActivity, FiringMission(), FiringScreen(), MissionProblem, newMissionProblem()

### Community 63 - "DataBackupManager"
Cohesion: 0.29
Nodes (5): DataBackupManager, Error, ParseResult, Result, Success

### Community 69 - "LiquidGlass.kt"
Cohesion: 0.06
Nodes (22): GlassAtmosphere, GlassBackdrop, GlassBlob, glassSource(), rememberGlassBackdrop(), GlassCard(), GlassDemo(), makeRimShader() (+14 more)

### Community 74 - ".perform"
Cohesion: 0.25
Nodes (3): BedtimeScreen(), TactileSlider(), TactileSwitch()

### Community 75 - "PermissionsCenterScreen"
Cohesion: 0.52
Nodes (5): PermanentGrantRow(), PermissionItemCard(), PermissionsCenterScreen(), SectionTitle(), StatusBadge()

### Community 76 - "SettingsScreen"
Cohesion: 0.22
Nodes (6): AboutSpecRow(), colorToHue(), HueColorSlider(), hueToHex(), queryFileName(), SettingsScreen()

## Knowledge Gaps
- **26 isolated node(s):** `THIN`, `REGULAR`, `THICK`, `ALARM`, `CLOCK` (+21 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 241 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **54 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AlarmEntity` connect `AlarmEntity` to `AlarmDetailScreen.kt`, `ZoneEntity`, `ClickText`, `assertequals`, `BedtimeViewModel`, `AlarmDetailContent`, `.parse`, `DataBackupManager.kt`, `.isBundledUri`, `AlarmDao`, `DataBackupManager`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **What connects `THIN`, `REGULAR`, `THICK` to the rest of the system?**
  _26 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AlarmDetailScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.11783720246841023 - nodes in this community are weakly interconnected._
- **Why does `ClickText()` connect `ClickText` to `AlarmDetailScreen.kt`, `SwipeDismissRow.kt`, `ClickTheme.kt`, `AlarmScreen`, `ClockScreen.kt`, `SettingsComponents.kt`, `BedtimeViewModel`, `AlarmDetailContent`, `TactileFab`, `Click`, `NavBar.kt`, `ClickSlider.kt`, `ClickTab`, `ClickDiscButton`, `StopwatchScreen`, `FiringScreen`, `LiquidGlass.kt`, `.perform`, `PermissionsCenterScreen`, `SettingsScreen`, `SettingsScreen.kt`, `ClickDialog`, `ClickSlider`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._
- **Should `SwipeDismissRow.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.11278195488721804 - nodes in this community are weakly interconnected._
- **Why does `Click` connect `Click` to `AlarmDetailScreen.kt`, `SwipeDismissRow.kt`, `ClickSlider.kt`, `ClickTheme.kt`, `.assertTrue`, `LiquidGlass.kt`, `ClickText`, `.perform`, `ClockScreen.kt`, `SettingsScreen.kt`, `SettingsComponents.kt`, `assertequals`, `ClickIcon`, `NavPager.kt`, `PrimitivesTest.kt`, `NavBar.kt`?**
  _High betweenness centrality (0.073) - this node is a cross-community bridge._
- **Should `SettingsRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.1380952380952381 - nodes in this community are weakly interconnected._