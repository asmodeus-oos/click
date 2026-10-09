package com.click.ui.alarm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.click.R
import com.click.alarm.AlarmCheckers
import com.click.alarm.NextFire
import com.click.data.db.AlarmEntity
import com.click.icon.ClickIcon
import com.click.icon.SolarIcons
import com.click.nav.clickPressable
import com.click.ui.components.ClickButton
import com.click.ui.components.TactileCard
import com.click.ui.components.TactileUndoBanner
import com.click.ui.components.TactileCardVariant
import com.click.ui.components.TactileSwitch
import com.click.ui.rememberAppLocale
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickFx
import com.click.ui.theme.ClickText
import com.click.ui.theme.SwitzerFamily
import java.time.ZoneId
import java.util.Calendar
import java.util.TimeZone

/**
 * Tactile Alarm Tab Screen (Phase 5).
 *
 * Mapped to Pinterest Design Skill:
 * - §3 Archetype 3: Warm Tactile Neu-Minimalism (Light Mode Default, Champagne Ivory #FAF6F2)
 * - §3 Archetype 1: Tactile Chrono Indicators & Vermilion Accents (#FF5500)
 * - §4 Radii & Specular Rim: 1.2px directional specular top-rim lighting
 * - Navigation: Integrated with MainShell pager, floating dock, and Context FAB
 */
@Composable
fun AlarmScreen(
    onOpenAlarmDetail: (Long) -> Unit = {},
    onOpenBedtime: () -> Unit = {},
    viewModel: AlarmViewModel? = null,
    bedtimeViewModel: com.click.ui.bedtime.BedtimeViewModel? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = context as? androidx.activity.ComponentActivity
    val vm: AlarmViewModel = viewModel ?: if (activity != null) hiltViewModel(activity) else hiltViewModel()
    val alarms by vm.alarms.collectAsState()
    val deleted by vm.deleted.collectAsState()
    val use24h by vm.use24h.collectAsState()
    val locale = rememberAppLocale()

    var filterActiveOnly by remember { mutableStateOf(false) }
    var exactAlarmsOk by remember { mutableStateOf(true) }
    var notificationsOk by remember { mutableStateOf(true) }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                exactAlarmsOk = AlarmCheckers.canScheduleExact(context)
                notificationsOk = AlarmCheckers.notificationsGranted(context)
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    val displayAlarms = remember(alarms, filterActiveOnly) {
        if (filterActiveOnly) alarms.filter { it.enabled } else alarms
    }

    // Earliest upcoming alarm among all enabled alarms
    val nextUpcomingAlarmInfo = remember(alarms) {
        val now = System.currentTimeMillis()
        val zone = TimeZone.getDefault().toZoneId()
        alarms.filter { it.enabled }
            .mapNotNull { alarm ->
                val fireAt = NextFire.nextFireMillis(alarm.hour, alarm.minute, alarm.daysBitmask, now, zone)
                if (fireAt > now) (fireAt to alarm) else null
            }
            .minByOrNull { it.first }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ClickColors.background),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = Click.Space.screenPad),
            contentPadding = PaddingValues(top = 76.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Filter Capsules
            item(key = "header_filters") {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Recessed Filter Pill Switcher (§3 Archetype 4)
                    val filterShape = RoundedCornerShape(Click.Radius.pill)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(filterShape)
                            .background(ClickColors.surfaceRecessed, filterShape)
                            .border(1.dp, ClickColors.hairline, filterShape)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        // All Alarms Tab
                        val allSelected = !filterActiveOnly
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(filterShape)
                                .background(
                                    if (allSelected) ClickColors.surfaceCard else Color.Transparent,
                                    filterShape,
                                )
                                .then(
                                    if (allSelected) Modifier.border(1.dp, ClickColors.hairline, filterShape)
                                    else Modifier
                                )
                                .clickPressable(
                                    clickLabel = "All Alarms",
                                    onClick = { filterActiveOnly = false },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            ClickText(
                                text = "ALL ALARMS (${alarms.size})",
                                type = Click.Typography.captionUpper,
                                color = if (allSelected) ClickColors.text else ClickColors.textSecondary,
                            )
                        }

                        // Active Only Tab
                        val activeSelected = filterActiveOnly
                        val activeCount = alarms.count { it.enabled }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(filterShape)
                                .background(
                                    if (activeSelected) ClickColors.surfaceCard else Color.Transparent,
                                    filterShape,
                                )
                                .then(
                                    if (activeSelected) Modifier.border(1.dp, ClickColors.hairline, filterShape)
                                    else Modifier
                                )
                                .clickPressable(
                                    clickLabel = "Active Alarms",
                                    onClick = { filterActiveOnly = true },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            ClickText(
                                text = "ACTIVE ONLY ($activeCount)",
                                type = Click.Typography.captionUpper,
                                color = if (activeSelected) ClickColors.text else ClickColors.textSecondary,
                            )
                        }
                    }
                }
            }

            // 2. Next Fire Countdown Banner Card (Refined Pinterest Instrument Banner)
            item(key = "next_fire_hero") {
                val bannerShape = RoundedCornerShape(Click.Radius.compact) // 20.dp
                val isDark = ClickColors.isDark
                val bannerBg = if (isDark) Click.Dark.surfaceCard else Click.Light.surfaceCard
                val rimColor = if (isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.85f)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(bannerShape)
                        .background(bannerBg)
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(listOf(rimColor, Color.Transparent)),
                            shape = bannerShape,
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ClickColors.accent.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        ClickIcon(
                            imageVector = SolarIcons.Alarm,
                            contentDescription = null,
                            size = 18.dp,
                            tint = ClickColors.accent,
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        ClickText(
                            text = "NEXT ALARM",
                            type = Click.Typography.captionUpper.copy(size = 10.sp),
                            color = ClickColors.textSecondary,
                        )
                        if (nextUpcomingAlarmInfo != null) {
                            val (fireAt, alarm) = nextUpcomingAlarmInfo
                            val deltaMillis = fireAt - System.currentTimeMillis()
                            val hours = (deltaMillis / (1000 * 60 * 60)).coerceAtLeast(0)
                            val minutes = ((deltaMillis / (1000 * 60)) % 60).coerceAtLeast(0)
                            val timeDesc = if (hours > 0) "in ${hours}h ${minutes}m" else "in ${minutes}m"
                            val labelSuffix = if (alarm.label.isNotBlank()) " · ${alarm.label}" else ""
                            BasicText(
                                text = "$timeDesc$labelSuffix",
                                style = TextStyle(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = SwitzerFamily,
                                    color = ClickColors.text,
                                ),
                                maxLines = 1,
                            )
                        } else {
                            ClickText(
                                text = "No active alarms scheduled",
                                type = Click.Typography.body.copy(size = 13.sp),
                                color = ClickColors.textSecondary,
                            )
                        }
                    }
                }
            }

            // Bedtime & Sleep Schedule Card (Archetype 2 & 4)
            item(key = "bedtime_schedule_card") {
                val bedVm: com.click.ui.bedtime.BedtimeViewModel = bedtimeViewModel ?: if (activity != null) hiltViewModel(activity) else hiltViewModel()
                val bedEnabled by bedVm.enabled.collectAsState()
                val bedHour by bedVm.bedtimeHour.collectAsState()
                val bedMin by bedVm.bedtimeMinute.collectAsState()
                val wakeH by bedVm.wakeHour.collectAsState()
                val wakeM by bedVm.wakeMinute.collectAsState()
                val duration = com.click.bedtime.BedtimeMath.sleepDurationMinutes(bedHour, bedMin, wakeH, wakeM)
                val durationStr = com.click.bedtime.BedtimeMath.formatSleepDurationShort(duration)

                val cardShape = RoundedCornerShape(Click.Radius.card)
                val isDark = ClickColors.isDark
                val cardBg = if (isDark) Click.Dark.surfaceCard else Click.Light.surfaceCard
                val rimColor = if (isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.85f)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(cardBg)
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(listOf(rimColor, Color.Transparent)),
                            shape = cardShape,
                        )
                        .clickable { onOpenBedtime() }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(ClickColors.accent.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        ClickIcon(
                            imageVector = SolarIcons.Moon,
                            contentDescription = "Bedtime",
                            size = 20.dp,
                            tint = ClickColors.accent,
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ClickText(
                                text = "BEDTIME SCHEDULE",
                                type = Click.Typography.captionUpper.copy(size = 10.sp),
                                color = ClickColors.textSecondary,
                            )
                            if (bedEnabled) {
                                Spacer(Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0xFF10B981).copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    ClickText(
                                        text = "ACTIVE",
                                        type = Click.Typography.captionUpper.copy(size = 9.sp),
                                        color = Color(0xFF10B981),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        val bedStr = com.click.ui.formatHourMinute(bedHour, bedMin, use24h)
                        val wakeStr = com.click.ui.formatHourMinute(wakeH, wakeM, use24h)
                        BasicText(
                            text = if (bedEnabled) "$bedStr → $wakeStr ($durationStr sleep)" else "Configure sleep target & schedule",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = SwitzerFamily,
                                color = ClickColors.text,
                            ),
                            maxLines = 1,
                        )
                    }

                    com.click.ui.components.TactileSwitch(
                        checked = bedEnabled,
                        onCheckedChange = { bedVm.toggleEnabled(it) },
                        activeColor = ClickColors.accent,
                    )
                }
            }

            // 3. Permission Warnings Banner (if exact or notification grants missing)
            if (!exactAlarmsOk || !notificationsOk) {
                item(key = "permission_warning") {
                    TactileCard(
                        variant = TactileCardVariant.Recessed,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ClickIcon(
                                    imageVector = SolarIcons.Bell,
                                    contentDescription = null,
                                    size = 18.dp,
                                    tint = ClickColors.accent,
                                )
                                ClickText(
                                    text = if (!exactAlarmsOk) "Exact Alarms Disabled" else "Notifications Required",
                                    type = Click.Typography.cardHeader,
                                    color = ClickColors.text,
                                )
                            }
                            ClickText(
                                text = if (!exactAlarmsOk) {
                                    "Android may delay alarms without exact alarm capability. Enable in system settings."
                                } else {
                                    "Notifications are needed to fire fullscreen alerts and status bar countdowns."
                                },
                                type = Click.Typography.body,
                                color = ClickColors.textSecondary,
                            )
                            ClickButton(
                                text = "Open Settings",
                                onClick = {
                                    if (!exactAlarmsOk) {
                                        context.startActivity(AlarmCheckers.exactAlarmSettingsIntent(context))
                                    } else {
                                        context.startActivity(AlarmCheckers.notificationSettingsIntent(context))
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            // 4. Empty State
            if (displayAlarms.isEmpty()) {
                item(key = "empty_state") {
                    TactileCard(
                        variant = TactileCardVariant.Standard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(ClickColors.surfaceRecessed),
                                contentAlignment = Alignment.Center,
                            ) {
                                ClickIcon(
                                    imageVector = SolarIcons.Alarm,
                                    contentDescription = null,
                                    size = 28.dp,
                                    tint = ClickColors.textSecondary,
                                )
                            }
                            ClickText(
                                text = stringResource(R.string.alarm_no_alarms),
                                type = Click.Typography.cardHeader,
                            )
                            ClickText(
                                text = stringResource(R.string.alarm_no_alarms_body),
                                type = Click.Typography.body,
                                color = ClickColors.textSecondary,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            ClickButton(
                                text = "Create Alarm",
                                onClick = { onOpenAlarmDetail(-1L) },
                            )
                        }
                    }
                }
            }

            // 5. Alarm Bento Cards List (Pure Pinterest Tactile Aesthetic)
            items(displayAlarms, key = { it.id }) { alarm ->
                val cardShape = RoundedCornerShape(Click.Radius.card)
                val isDark = ClickColors.isDark
                val cardBg = if (isDark) Click.Dark.surfaceCard else Click.Light.surfaceCard
                val rimColor = if (isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.85f)
                val haptics = LocalHapticFeedback.current

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(cardBg)
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(rimColor, Color.Transparent),
                            ),
                            shape = cardShape,
                        )
                        .clickable {
                            ClickFx.perform(haptics, Click.Feedback.SNAP)
                            onOpenAlarmDetail(alarm.id)
                        }
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        // Time Display (38sp bold grotesk, tabular digits)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            val (timeText, amPmText) = formatAlarmTime(alarm.hour, alarm.minute, use24h)
                            BasicText(
                                text = timeText,
                                style = TextStyle(
                                    fontSize = 38.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = SwitzerFamily,
                                    letterSpacing = (-1).sp,
                                    fontFeatureSettings = Click.Typography.TNUM_FEATURE,
                                    color = if (alarm.enabled) ClickColors.text else ClickColors.textTertiary,
                                ),
                            )
                            if (amPmText.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (alarm.enabled) ClickColors.surfaceRecessed
                                            else ClickColors.surfaceRecessed.copy(alpha = 0.5f)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    BasicText(
                                        text = amPmText,
                                        style = TextStyle(
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = SwitzerFamily,
                                            color = if (alarm.enabled) ClickColors.textSecondary else ClickColors.textTertiary,
                                        ),
                                    )
                                }
                            }
                        }

                        // Repeat & Label Subtitle
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            val repeatText = formatRepeatDays(alarm.daysBitmask)
                            ClickText(
                                text = repeatText,
                                type = Click.Typography.captionUpper,
                                color = if (alarm.enabled) ClickColors.accent else ClickColors.textTertiary,
                            )
                            if (alarm.label.isNotBlank()) {
                                ClickText(
                                    text = "· ${alarm.label}",
                                    type = Click.Typography.body.copy(size = 13.sp),
                                    color = ClickColors.textSecondary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    // Right Actions: Tactile Trash + Switch
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(ClickColors.surfaceRecessed)
                                .clickable {
                                    ClickFx.perform(haptics, Click.Feedback.SNAP)
                                    vm.deleteWithUndo(alarm)
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            ClickIcon(
                                imageVector = SolarIcons.Trash,
                                contentDescription = stringResource(R.string.action_delete),
                                size = 16.dp,
                                tint = ClickColors.textSecondary,
                            )
                        }

                        TactileSwitch(
                            checked = alarm.enabled,
                            onCheckedChange = { checked ->
                                vm.toggle(alarm, checked)
                            },
                        )
                    }
                }
            }
        }

        // 6. Undo Notification Banner
        TactileUndoBanner(
            visible = deleted != null,
            message = stringResource(R.string.alarm_deleted),
            subtitle = deleted?.label?.ifBlank { null } ?: "Alarm removed",
            icon = SolarIcons.Trash,
            onUndo = { vm.undoDelete() },
            onDismiss = { vm.clearUndo() },
            modifier = Modifier.align(Alignment.BottomCenter),
            autoDismissSeconds = 3,
        )
    }
}

private fun formatAlarmTime(hour: Int, minute: Int, use24h: Boolean): Pair<String, String> {
    return if (use24h) {
        String.format(java.util.Locale.getDefault(), "%02d:%02d", hour, minute) to ""
    } else {
        val h = when (val mod = hour % 12) {
            0 -> 12
            else -> mod
        }
        val amPm = if (hour < 12) "AM" else "PM"
        String.format(java.util.Locale.getDefault(), "%d:%02d", h, minute) to amPm
    }
}

private fun formatRepeatDays(daysBitmask: Int): String {
    if (daysBitmask == 0) return "Once"
    if (daysBitmask and 0x7F == 0x7F) return "Daily"
    // Mon-Fri = 0x1F (bits 0..4)
    if (daysBitmask and 0x7F == 0x1F) return "Weekdays"
    // Sat-Sun = 0x60 (bits 5..6)
    if (daysBitmask and 0x7F == 0x60) return "Weekends"

    val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val selected = mutableListOf<String>()
    for (i in 0..6) {
        if (daysBitmask and (1 shl i) != 0) {
            selected.add(dayNames[i])
        }
    }
    return selected.joinToString(", ")
}
