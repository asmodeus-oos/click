package com.click.nav

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.click.ui.alarm.AlarmDetailScreen
import com.click.ui.alarm.AlarmScreen
import com.click.ui.clock.ClockScreen
import com.click.ui.demo.PrimitivesDemoScreen
import com.click.ui.permissions.PermissionsCenterScreen
import com.click.ui.settings.SettingsScreen
import com.click.ui.stopwatch.StopwatchScreen
import com.click.ui.theme.ClickColors
import com.click.ui.timer.TimerScreen
import kotlin.math.roundToInt

/**
 * Click navigation host.
 *
 * Implements type-safe navigation via Navigation Compose:
 * - MainShell: The 4-tab foundation pager (Alarm, Clock, Timer, Stopwatch) with
 *   top header, sliding dock, and context-aware FAB.
 * - Settings: Application settings.
 * - PermissionsCenter: Dedicated permissions status and deep-links center.
 * - AlarmDetail: Deep customization page per alarm.
 * - PrimitivesDemo: Interactive Phase 2 primitives playground.
 *
 * Full Predictive Back support is active on all child routes.
 */
@Composable
fun ClickNavHost(
    onToggleTheme: () -> Unit = {},
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = ClickDestination.MainShell,
        modifier = modifier.fillMaxSize(),
        enterTransition = { slideInHorizontally { it / 4 } + fadeIn() },
        exitTransition = { slideOutHorizontally { -it / 4 } + fadeOut() },
        popEnterTransition = { slideInHorizontally { -it / 4 } + fadeIn() },
        popExitTransition = { slideOutHorizontally { it / 4 } + fadeOut() },
    ) {
        composable<ClickDestination.MainShell>(
            exitTransition = { fadeOut(androidx.compose.animation.core.tween(150)) },
            popEnterTransition = { fadeIn(androidx.compose.animation.core.tween(180)) },
        ) {
            MainShellScreen(
                onOpenSettings = { navController.navigate(ClickDestination.Settings) },
                onOpenAlarmDetail = { alarmId ->
                    navController.navigate(ClickDestination.AlarmDetail(alarmId = alarmId))
                },
                onOpenBedtime = { navController.navigate(ClickDestination.Bedtime) },
                onToggleTheme = onToggleTheme,
            )
        }

        composable<ClickDestination.Settings> {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onOpenPermissions = { navController.navigate(ClickDestination.PermissionsCenter) },
                onOpenPrimitivesDemo = { navController.navigate(ClickDestination.PrimitivesDemo) },
                onOpenBedtime = { navController.navigate(ClickDestination.Bedtime) },
            )
        }

        composable<ClickDestination.PermissionsCenter> {
            PermissionsCenterScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<ClickDestination.AlarmDetail>(
            enterTransition = {
                androidx.compose.animation.slideInVertically(
                    animationSpec = androidx.compose.animation.core.tween(220, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                ) { it / 4 } + fadeIn(androidx.compose.animation.core.tween(180))
            },
            exitTransition = {
                androidx.compose.animation.slideOutVertically(
                    animationSpec = androidx.compose.animation.core.tween(180, easing = androidx.compose.animation.core.FastOutLinearInEasing),
                ) { it / 4 } + fadeOut(androidx.compose.animation.core.tween(140))
            },
            popEnterTransition = { fadeIn(androidx.compose.animation.core.tween(180)) },
            popExitTransition = {
                androidx.compose.animation.slideOutVertically(
                    animationSpec = androidx.compose.animation.core.tween(180, easing = androidx.compose.animation.core.FastOutLinearInEasing),
                ) { it / 4 } + fadeOut(androidx.compose.animation.core.tween(140))
            },
        ) { backStackEntry ->
            val route = backStackEntry.toRoute<ClickDestination.AlarmDetail>()
            AlarmDetailScreen(
                alarmId = route.alarmId,
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<ClickDestination.PrimitivesDemo> {
            PrimitivesDemoScreen(
                isDark = ClickColors.isDark,
                onToggleTheme = onToggleTheme,
                onBack = { navController.popBackStack() },
            )
        }

        composable<ClickDestination.Bedtime> {
            com.click.ui.bedtime.BedtimeScreen(
                onNavigateBack = { navController.popBackStack() },
                onOpenNightstand = { navController.navigate(ClickDestination.Nightstand()) },
                onOpenZen = { duration, strict, soundscape, autoTransition ->
                    navController.navigate(
                        ClickDestination.Nightstand(
                            zenDurationMinutes = duration,
                            strictLock = strict,
                            soundscape = soundscape,
                            autoTransitionToSleep = autoTransition,
                        )
                    )
                },
            )
        }

        composable<ClickDestination.Nightstand> { backStackEntry ->
            val route = backStackEntry.toRoute<ClickDestination.Nightstand>()
            val bedtimeVm: com.click.ui.bedtime.BedtimeViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()
            val wakeH by bedtimeVm.wakeHour.collectAsState()
            val wakeM by bedtimeVm.wakeMinute.collectAsState()
            val use24h by bedtimeVm.use24h.collectAsState()
            val dndEnabled by bedtimeVm.dndEnabled.collectAsState()
            val dndFilterMode by bedtimeVm.dndFilterMode.collectAsState()
            val breatheEnabled by bedtimeVm.zenBreatheEnabled.collectAsState()

            com.click.ui.bedtime.NightstandClockScreen(
                wakeHour = wakeH,
                wakeMinute = wakeM,
                use24h = use24h,
                dndEnabled = dndEnabled || route.zenDurationMinutes > 0,
                dndFilterMode = dndFilterMode,
                zenDurationMinutes = route.zenDurationMinutes,
                strictLock = route.strictLock,
                soundscapeTrack = route.soundscape,
                breatheEnabled = breatheEnabled,
                autoTransitionToSleep = route.autoTransitionToSleep,
                onZenComplete = { duration ->
                    bedtimeVm.logCompletedZenSession(duration)
                },
                onExit = { navController.popBackStack() },
            )
        }
    }
}

/**
 * Main 4-tab horizontal pager shell:
 * - 1:1 finger tracking, projection landing, rubber-banding
 * - Smooth spring-driven indicator in the floating dock
 * - Context-aware Add FAB floating above dock
 * - Top header with title, sun/moon toggle, and settings FAB
 */
@Composable
fun MainShellScreen(
    onOpenSettings: () -> Unit,
    onOpenAlarmDetail: (Long) -> Unit,
    onOpenBedtime: () -> Unit = {},
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = ClickTab.entries
    val pagerState = androidx.compose.foundation.pager.rememberPagerState(
        initialPage = tabs.indexOf(ClickTab.CLOCK).coerceAtLeast(0),
        pageCount = { tabs.size },
    )
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()

    val activeTab by remember {
        androidx.compose.runtime.derivedStateOf { tabs[pagerState.currentPage] }
    }

    var showCityPicker by remember { mutableStateOf(false) }
    var timerFabTrigger by remember { androidx.compose.runtime.mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ClickColors.background),
    ) {
        // High-performance hardware-accelerated horizontal pager with fluid physics
        androidx.compose.foundation.pager.HorizontalPager(
            state = pagerState,
            key = { tabs[it].name },
            beyondViewportPageCount = 3, // Pre-warm and retain all 4 tabs in memory (zero creation lag during swipe)
            flingBehavior = androidx.compose.foundation.pager.PagerDefaults.flingBehavior(
                state = pagerState,
                snapAnimationSpec = androidx.compose.animation.core.spring(
                    dampingRatio = androidx.compose.animation.core.Spring.DampingRatioNoBouncy,
                    stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow,
                ),
            ),
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            when (tabs[page]) {
                ClickTab.ALARM -> AlarmScreen(
                    onOpenAlarmDetail = onOpenAlarmDetail,
                    onOpenBedtime = onOpenBedtime,
                )
                ClickTab.CLOCK -> ClockScreen(
                    showCityPickerOverride = showCityPicker,
                    onCityPickerStateChanged = { showCityPicker = it },
                )
                ClickTab.TIMER -> TimerScreen(
                    fabTrigger = timerFabTrigger,
                )
                ClickTab.STOPWATCH -> StopwatchScreen()
            }
        }

        if (!showCityPicker) {
            // Top Header: Tab title + Sun/Moon toggle + Settings FAB
            ClickHeader(
                currentTab = activeTab,
                isDark = ClickColors.isDark,
                onToggleTheme = onToggleTheme,
                onOpenSettings = onOpenSettings,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(10f),
            )

            // Context-aware Add/New FAB floating above bottom dock
            ContextFab(
                activeTab = activeTab,
                onAddAlarm = { onOpenAlarmDetail(-1L) },
                onAddCity = { showCityPicker = true },
                onAddTimer = { timerFabTrigger++ },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .zIndex(5f),
            )

            // Floating Bottom Pill Navigation Bar Dock: Lambda progress prevents recomposition loops
            NavBar(
                progress = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
                onTabSelected = { targetIndex ->
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(
                            page = targetIndex,
                            animationSpec = androidx.compose.animation.core.spring(
                                dampingRatio = androidx.compose.animation.core.Spring.DampingRatioNoBouncy,
                                stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow,
                            ),
                        )
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .zIndex(5f),
            )
        }
    }
}
