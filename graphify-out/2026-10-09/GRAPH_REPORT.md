# Graph Report - Click  (2026-10-09)

## Corpus Check
- 139 files · ~953,053 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 33 file(s) not represented in the graph (top: .xml 17, .ttf 8, (none) 2)

## Summary
- 1562 nodes · 4873 edges · 87 communities (38 shown, 49 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 69 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- SettingsScreen.kt
- LiquidIndicator.kt
- SettingsRepository
- ClickTheme.kt
- launch
- FxPrefs
- ZoneEntity
- TactileSleepChronoDial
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
- TimerScreen
- AlarmScheduler
- ThemePrefs
- RingtoneHelper.kt
- StopwatchViewModel.kt
- NextFire
- NavPager.kt
- Dp
- Click Tactile & Liquid Glass Design System
- AlarmDao
- TimerDao
- Pinterest Reference Visual Catalog & Design Analysis
- NotificationManager
- Immediate Row Drag & Gesture Handling
- GlassDemo
- ClickTab
- TimerScheduler
- ClickDiscButton
- TimerViewModel
- ClickNavHost.kt
- TimerNotifier
- ClockViewModel.kt
- Tooling Configuration & Node Dependencies
- AlarmReceiver.kt
- Test
- ClickFx.kt
- Physical Instrumentation & Tactile Demo
- .nextFireMillis
- Test
- .parse
- validateThemeMode
- ClickIcon
- GlassStyle
- Solar Icons Generation Scripts
- Timer Expiry Broadcast Receiver
- TimerActionReceiver.kt
- ClickDestination
- TimerMathTest
- Tactile Glass Card & Bento Surfaces
- TimerEntity
- .isBundledUri
- GlassStyleTest.kt
- .perform
- DataBackupManager
- AlarmCheckers.kt
- GlassBackdrop.kt
- AnalogFace.kt
- LiquidGlass.kt
- MainActivity.kt
- RescheduleReceiver.kt
- TactileCard
- DotMatrix.kt
- ClickField
- ReorderableColumn
- Feedback
- com.click.glass — Liquid Glass engine (written in-house, Phase 2)
- ButtonKind
- NightstandClockScreen
- RimUniforms
- Runnable

## God Nodes (most connected - your core abstractions)
1. `ClickText()` - 81 edges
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
- `Skill map (apple-design → Compose)` --references--> `ClickText()`  [INFERRED]
  README.md → app/src/main/java/com/click/ui/theme/ClickText.kt
- `Skill map (apple-design → Compose)` --references--> `Motion`  [INFERRED]
  README.md → app/src/main/java/com/click/ui/theme/ClickTokens.kt
- `Skill map (apple-design → Compose)` --references--> `Typography`  [INFERRED]
  README.md → app/src/main/java/com/click/ui/theme/ClickTokens.kt
- `Skill map (apple-design → Compose)` --references--> `Glass`  [INFERRED]
  README.md → app/src/main/java/com/click/ui/theme/ClickTokens.kt
- `Architecture (verified against Compose 1.12.1 artifacts)` --references--> `GlassAtmosphere`  [INFERRED]
  app/src/main/java/com/click/glass/README.md → app/src/main/java/com/click/glass/GlassBackdrop.kt

## Import Cycles
- None detected.

## Communities (87 total, 49 thin omitted)

### Community 0 - "SettingsScreen.kt"
Cohesion: 0.05
Nodes (21): SolarIcons, clickPressable(), PrecomputedTick, TactileCardVariant, Hero, Recessed, Standard, TactileFab() (+13 more)

### Community 1 - "LiquidIndicator.kt"
Cohesion: 0.22
Nodes (5): LiquidIndicator(), maxOf(), minOf(), drawNeedle(), TactileChronoScrubber()

### Community 3 - "ClickTheme.kt"
Cohesion: 0.06
Nodes (10): ClickTextTest, FiringActivity, resolveAppFontFamily(), ClickPalette, ClickTheme(), dpSpec(), readMonetAccent(), rememberHighContrast() (+2 more)

### Community 6 - "ZoneEntity"
Cohesion: 0.07
Nodes (5): ClockRepository, ClickDatabase, ZoneDao, ZoneEntity, DataModule

### Community 7 - "TactileSleepChronoDial"
Cohesion: 0.09
Nodes (8): BedtimeMath, drawHandle(), HandleIcon, MOON, SUN, TactileSleepChronoDial(), formatHourMinute(), BedtimeMathTest

### Community 9 - "ClickText"
Cohesion: 0.12
Nodes (13): NavHeadlinePage(), AlarmEditPage(), AmPmHolder(), EditHeader(), hour12(), SectionLabel(), SoundRow(), ThemeSwatches() (+5 more)

### Community 10 - "AlarmEntity"
Cohesion: 0.12
Nodes (3): AlarmRepository, AlarmEntity, AlarmViewModel

### Community 12 - "rememberAppLocale"
Cohesion: 0.15
Nodes (11): CityPicker(), ClockFaceMode, ANALOG, DIGITAL, ClockFaceToggle(), ClockScreen(), HomeHeroCard(), ZoneCard() (+3 more)

### Community 13 - "SettingsComponents.kt"
Cohesion: 0.19
Nodes (12): TactileSwitch(), SettingDivider(), SettingNavigationRow(), SettingRow(), SettingSectionHeader(), SettingSliderRow(), SettingToggleRow(), AboutSpecRow() (+4 more)

### Community 16 - "AlarmDetailContent"
Cohesion: 0.15
Nodes (7): AlarmDetailContent(), AlarmDetailScreen(), previewVibrationPattern(), SectionHeader(), ThemeVariantSelector(), ClickSlider(), WheelPicker()

### Community 18 - "DataBackupManager.kt"
Cohesion: 0.15
Nodes (4): BackupAlarmDto, BackupPayload, BackupPayloadDto, BackupSettings

### Community 19 - "TimerScreen"
Cohesion: 0.16
Nodes (7): TimerMath, formatDuration(), TimerRing(), HeroTimerCard(), TimerBentoRow(), TimerScreen(), TimerPageTest

### Community 23 - "StopwatchViewModel.kt"
Cohesion: 0.06
Nodes (10): LapEntity, StopwatchDao, StopwatchStateEntity, StopwatchRepository, SplitTime, StopwatchMath, StopwatchScreen(), StopwatchViewModel (+2 more)

### Community 25 - "NavPager.kt"
Cohesion: 0.06
Nodes (12): dockSwipe(), ImmediateDragState, NavMath, NavPagerState, navSwipe(), PageVelocity, rememberNavPagerState(), ClockPageTest (+4 more)

### Community 26 - "Dp"
Cohesion: 0.09
Nodes (18): Component, Glass, GlassLevel, Icon, Motion, Radius, Shadow, Space (+10 more)

### Community 27 - "Click Tactile & Liquid Glass Design System"
Cohesion: 0.10
Nodes (20): 1. Clock & World Clock Screen, 1. Overview & Core Directive, 2. Absolute Negative Constraints (Banned Patterns), 2. Alarm Screen, 3. The 5 Core Design Archetypes (Extracted from Pinterest), 3. Timer Screen, 4. Design Tokens, 4. Stopwatch Screen (+12 more)

### Community 30 - "Pinterest Reference Visual Catalog & Design Analysis"
Cohesion: 0.15
Nodes (12): 1. Tactile Chrono-Scrubber & Physical Instruments, 2. Ethereal Liquid Glass & Dark Tactility, 3. Warm Tactile Neu-Minimalism & Frosted Discs, 4. Chromatic Grain & Button-in-Button Architecture, 5. LED Dot-Matrix & High-Contrast Metric Typography, Direct Application to Click App Screens, Pinterest Reference Visual Catalog & Design Analysis, Primary References: (+4 more)

### Community 32 - "Immediate Row Drag & Gesture Handling"
Cohesion: 0.17
Nodes (5): ImmediateRowDrag, rememberImmediateRowDrag(), SwipeDismissRow(), Trail, TrashGlyph()

### Community 33 - "GlassDemo"
Cohesion: 0.23
Nodes (4): GlassDemoActivity, GlassCard(), GlassDemo(), Architecture (verified against Compose 1.12.1 artifacts)

### Community 34 - "ClickTab"
Cohesion: 0.12
Nodes (8): ClickHeader(), ClickTab, ALARM, CLOCK, STOPWATCH, TIMER, ContextFab(), TabGlyph()

### Community 36 - "ClickDiscButton"
Cohesion: 0.27
Nodes (4): ClickButton(), ClickDiscButton(), PrimitivesDemoScreen(), SectionHeader()

### Community 39 - "ClickNavHost.kt"
Cohesion: 0.16
Nodes (5): ClickNavHost(), MainShellScreen(), AlarmScreen(), formatAlarmTime(), formatRepeatDays()

### Community 42 - "Tooling Configuration & Node Dependencies"
Cohesion: 0.15
Nodes (12): author, description, devDependencies, @solar-icons/cli, keywords, license, main, name (+4 more)

### Community 46 - "Physical Instrumentation & Tactile Demo"
Cohesion: 0.35
Nodes (7): ButtonInButton(), DotMatrixDigit(), drawVermilionNeedle(), FloatingGlassDock(), get5x7Pattern(), liquidGlass(), TactileChronoScrubberRuler()

### Community 49 - ".parse"
Cohesion: 0.23
Nodes (3): BackupSerializer, SingleAlarmExportDto, BackupAndRestoreTest

### Community 50 - "validateThemeMode"
Cohesion: 0.23
Nodes (4): clampSnooze(), validateThemeMode(), SettingsPageTest, SettingsRepositoryTest

### Community 51 - "ClickIcon"
Cohesion: 0.13
Nodes (3): ClickIcon(), NavBar(), TactileUndoBanner()

### Community 52 - "GlassStyle"
Cohesion: 0.31
Nodes (5): GlassLevel, REGULAR, THICK, THIN, GlassStyle

### Community 53 - "Solar Icons Generation Scripts"
Cohesion: 0.22
Nodes (7): baseDir, circleToPath(), fs, iconMap, parseSvg(), path, targetFile

### Community 56 - "ClickDestination"
Cohesion: 0.38
Nodes (8): AlarmDetail, Bedtime, ClickDestination, MainShell, Nightstand, PermissionsCenter, PrimitivesDemo, Settings

### Community 62 - ".perform"
Cohesion: 0.16
Nodes (8): accentForVariant(), FiringMission(), FiringScreen(), MissionProblem, newMissionProblem(), BedtimeScreen(), TactileSlider(), ButtonInButton()

### Community 63 - "DataBackupManager"
Cohesion: 0.29
Nodes (5): DataBackupManager, Error, ParseResult, Result, Success

### Community 65 - "GlassBackdrop.kt"
Cohesion: 0.30
Nodes (6): GlassAtmosphere, GlassBackdrop, GlassBlob, glassSource(), rememberGlassBackdrop(), previewAtmosphere()

### Community 75 - "TactileCard"
Cohesion: 0.25
Nodes (6): TactileCard(), PermanentGrantRow(), PermissionItemCard(), PermissionsCenterScreen(), SectionTitle(), StatusBadge()

### Community 79 - "Feedback"
Cohesion: 0.33
Nodes (6): Feedback, COMMIT, ERROR, SNAP, SUCCESS, TICK

### Community 81 - "com.click.glass — Liquid Glass engine (written in-house, Phase 2)"
Cohesion: 0.50
Nodes (3): com.click.glass — Liquid Glass engine (written in-house, Phase 2), Cost model (per frame, steady state), Honest limits + upgrade paths

### Community 82 - "ButtonKind"
Cohesion: 0.40
Nodes (5): ButtonKind, Danger, Ghost, Primary, Secondary

### Community 83 - "NightstandClockScreen"
Cohesion: 0.50
Nodes (3): BrightnessChip(), NightstandClockScreen(), NightstandTimeSnapshot

## Knowledge Gaps
- **26 isolated node(s):** `THIN`, `REGULAR`, `THICK`, `ALARM`, `CLOCK` (+21 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 227 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **49 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AlarmEntity` connect `AlarmEntity` to `SettingsScreen.kt`, `ZoneEntity`, `ClickText`, `assertequals`, `BedtimeViewModel`, `AlarmDetailContent`, `.parse`, `DataBackupManager.kt`, `.isBundledUri`, `AlarmDao`, `DataBackupManager`?**
  _High betweenness centrality (0.096) - this node is a cross-community bridge._
- **What connects `THIN`, `REGULAR`, `THICK` to the rest of the system?**
  _26 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `SettingsScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.054680083539016516 - nodes in this community are weakly interconnected._
- **Why does `ClickText()` connect `ClickText` to `SettingsScreen.kt`, `GlassDemo`, `ClickTab`, `ClickTheme.kt`, `ClickDiscButton`, `LiquidIndicator.kt`, `ClickNavHost.kt`, `TactileSleepChronoDial`, `TactileCard`, `rememberAppLocale`, `ClickField`, `SettingsComponents.kt`, `AlarmDetailContent`, `NightstandClockScreen`, `TimerScreen`, `StopwatchViewModel.kt`, `Dp`, `.perform`?**
  _High betweenness centrality (0.077) - this node is a cross-community bridge._
- **Should `ClickTheme.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06280193236714976 - nodes in this community are weakly interconnected._
- **Why does `Click` connect `SettingsScreen.kt` to `LiquidIndicator.kt`, `ClickTheme.kt`, `ClickText`, `TactileCard`, `SettingsComponents.kt`, `ClickFx.kt`, `Feedback`, `assertequals`, `ClickIcon`, `GlassStyle`, `NavPager.kt`, `Dp`, `GlassStyleTest.kt`, `.perform`?**
  _High betweenness centrality (0.074) - this node is a cross-community bridge._
- **Should `launch` be split into smaller, more focused modules?**
  _Cohesion score 0.11688311688311688 - nodes in this community are weakly interconnected._