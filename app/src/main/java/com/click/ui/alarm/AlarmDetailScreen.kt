package com.click.ui.alarm

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.click.R
import com.click.alarm.ClickToneEngine
import com.click.alarm.NextFire
import com.click.alarm.RingtoneHelper
import com.click.alarm.RingtonePreviewPlayer
import com.click.data.db.AlarmEntity
import com.click.icon.ClickIcon
import com.click.icon.SolarIcons
import com.click.ui.components.ClickButton
import com.click.ui.components.ClickDialog
import com.click.ui.components.ClickDiscButton
import com.click.ui.components.ClickField
import com.click.ui.components.ClickSegmented
import com.click.ui.components.ClickSlider
import com.click.ui.components.ClickToggle
import com.click.ui.components.DayCircles
import com.click.ui.components.TactileCard
import com.click.ui.components.TactileCardVariant
import com.click.ui.components.TactileFab
import com.click.ui.components.TactileFabVariant
import com.click.ui.components.WheelPicker
import com.click.ui.rememberAppLocale
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickFx
import com.click.ui.theme.ClickText
import com.click.ui.theme.SwitzerFamily
import java.util.Calendar
import kotlin.math.roundToInt

private val VIBRATION_LABELS = listOf("Short", "Standard", "Long")
private val VIBRATION_VALUES = listOf("short", "standard", "long")
private val CHALLENGE_LABELS = listOf("None", "Easy", "Normal", "Hard")
private val CHALLENGE_VALUES = listOf("none", "math_easy", "math_normal", "math_hard")
private val MAX_SNOOZE_LABELS = listOf("∞", "1", "3", "5")
private val MAX_SNOOZE_VALUES = listOf(-1, 1, 3, 5)

/**
 * Click Alarm daysBitmask is ISO-8601 Monday-fixed:
 * Bit 0 (0x01): Monday
 * Bit 1 (0x02): Tuesday
 * Bit 2 (0x04): Wednesday
 * Bit 3 (0x08): Thursday
 * Bit 4 (0x10): Friday
 * Bit 5 (0x20): Saturday
 * Bit 6 (0x40): Sunday
 */
internal object DayBitmaskHelper {
    fun calendarDayToIso(calendarDay: Int): Int = when (calendarDay) {
        Calendar.MONDAY -> 1
        Calendar.TUESDAY -> 2
        Calendar.WEDNESDAY -> 3
        Calendar.THURSDAY -> 4
        Calendar.FRIDAY -> 5
        Calendar.SATURDAY -> 6
        Calendar.SUNDAY -> 7
        else -> 1
    }

    fun isCalendarDaySelected(bitmask: Int, calendarDay: Int): Boolean {
        val iso = calendarDayToIso(calendarDay)
        return NextFire.isBitOn(bitmask, iso)
    }

    fun toggleCalendarDay(bitmask: Int, calendarDay: Int): Int {
        val iso = calendarDayToIso(calendarDay)
        val bit = NextFire.bitFor(iso)
        return if (bitmask and bit != 0) {
            bitmask and bit.inv()
        } else {
            bitmask or bit
        }
    }

    fun formatRepeatSummary(bitmask: Int): String {
        if (bitmask == 0) return "Rings once"
        if (bitmask and 0x7F == 0x7F) return "Every day"
        // Mon-Fri: bits 0..4 (0x1F)
        if (bitmask and 0x7F == 0x1F) return "Weekdays (Mon - Fri)"
        // Sat-Sun: bits 5..6 (0x60)
        if (bitmask and 0x7F == 0x60) return "Weekends (Sat, Sun)"

        val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val selected = mutableListOf<String>()
        for (i in 0..6) {
            if (bitmask and (1 shl i) != 0) {
                selected.add(dayNames[i])
            }
        }
        return selected.joinToString(", ")
    }
}

/**
 * Triggers a hardware vibration pattern preview.
 */
private fun previewVibrationPattern(context: Context, preset: String) {
    val pattern = when (preset) {
        "short" -> longArrayOf(0, 150)
        "long" -> longArrayOf(0, 700, 200, 700)
        else -> longArrayOf(0, 300, 150, 300) // standard
    }
    val vib = context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        ?: @Suppress("DEPRECATION") context.getSystemService(Vibrator::class.java)
    runCatching {
        vib?.vibrate(VibrationEffect.createWaveform(pattern, -1))
    }
}

/**
 * Deep Alarm Customization Screen.
 * Rebuilt from scratch per Pinterest physical-digital instrumentation standards.
 * Guarantees previous values load reliably from Room database before rendering.
 */
@Composable
fun AlarmDetailScreen(
    alarmId: Long,
    onNavigateBack: () -> Unit,
    viewModel: AlarmViewModel? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = context as? androidx.activity.ComponentActivity
    val vm: AlarmViewModel = viewModel ?: if (activity != null) hiltViewModel(activity) else hiltViewModel()

    val isNew = alarmId <= 0L
    val alarms by vm.alarms.collectAsState()
    val defaultSnooze by vm.defaultSnooze.collectAsState()

    val initialFromList = remember(alarmId) {
        if (!isNew) vm.alarms.value.find { it.id == alarmId } else null
    }

    var loadedAlarm by remember(alarmId) {
        mutableStateOf(
            if (isNew) {
                val now = Calendar.getInstance()
                AlarmEntity(
                    id = 0L,
                    hour = now.get(Calendar.HOUR_OF_DAY),
                    minute = 0,
                    daysBitmask = 0,
                    label = "",
                    enabled = true,
                    ringtoneUri = "click://tone/loud",
                    vibrate = true,
                    snoozeMinutes = defaultSnooze,
                    volumeRampSec = 0,
                    vibration = "standard",
                    maxSnoozes = -1,
                    challenge = "none",
                    themeVariant = "auto",
                )
            } else {
                initialFromList
            }
        )
    }

    val alarmFromList = remember(alarms, alarmId) {
        if (!isNew) alarms.find { it.id == alarmId } else null
    }

    LaunchedEffect(alarmId, alarmFromList) {
        if (!isNew && loadedAlarm == null) {
            val fromDb = alarmFromList ?: vm.getAlarm(alarmId)
            loadedAlarm = fromDb
        }
    }

    val activeAlarm = loadedAlarm
    if (activeAlarm == null) {
        // Clean blank canvas background while loading real database record
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(ClickColors.background),
        )
    } else {
        key(activeAlarm.id, isNew) {
            AlarmDetailContent(
                initialAlarm = activeAlarm,
                isNew = isNew,
                onNavigateBack = onNavigateBack,
                viewModel = vm,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun AlarmDetailContent(
    initialAlarm: AlarmEntity,
    isNew: Boolean,
    onNavigateBack: () -> Unit,
    viewModel: AlarmViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val use24h by viewModel.use24h.collectAsState()

    var hour by remember { mutableIntStateOf(initialAlarm.hour) }
    var minute by remember { mutableIntStateOf(initialAlarm.minute) }
    var amPm by remember { mutableIntStateOf(if (initialAlarm.hour < 12) 0 else 1) }
    var daysBitmask by remember { mutableIntStateOf(initialAlarm.daysBitmask) }
    var label by remember { mutableStateOf(initialAlarm.label) }
    var ringtoneUri by remember { mutableStateOf(initialAlarm.ringtoneUri) }
    var volumeRampSec by remember { mutableIntStateOf(initialAlarm.volumeRampSec) }
    var vibration by remember { mutableStateOf(initialAlarm.vibration) }
    var snoozeMin by remember { mutableIntStateOf(initialAlarm.snoozeMinutes.coerceAtLeast(0)) }
    var maxSnoozes by remember { mutableIntStateOf(initialAlarm.maxSnoozes) }
    var challenge by remember { mutableStateOf(initialAlarm.challenge) }
    var themeVariant by remember { mutableStateOf(initialAlarm.themeVariant) }

    var toneSourceIndex by remember {
        mutableIntStateOf(
            if (ClickToneEngine.isBundledUri(initialAlarm.ringtoneUri)) 0 else 1
        )
    }

    var confirmDelete by remember { mutableStateOf(false) }
    var confirmDiscard by remember { mutableStateOf(false) }

    val previewPlayer = remember { RingtonePreviewPlayer() }
    val isPreviewPlaying by previewPlayer.isPlaying.collectAsState()

    DisposableEffect(Unit) {
        onDispose {
            previewPlayer.stop()
        }
    }

    fun buildDraft(): AlarmEntity =
        initialAlarm.copy(
            hour = hour,
            minute = minute,
            daysBitmask = daysBitmask,
            label = label.trim(),
            ringtoneUri = ringtoneUri,
            volumeRampSec = volumeRampSec,
            vibration = vibration,
            vibrate = vibration != "off",
            snoozeMinutes = snoozeMin,
            maxSnoozes = maxSnoozes,
            challenge = challenge,
            themeVariant = themeVariant,
        )

    fun isDirty(): Boolean = buildDraft() != initialAlarm

    BackHandler {
        if (isDirty()) confirmDiscard = true else onNavigateBack()
    }

    // System Ringtone Picker Launcher
    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = result.data?.getParcelableExtra(
                RingtoneManager.EXTRA_RINGTONE_PICKED_URI,
                Uri::class.java,
            )
            ringtoneUri = uri?.toString() ?: "click://tone/zen_bell"
            previewPlayer.stop()
        }
    }

    // Storage Access Framework (SAF) Custom Audio Launcher
    val safAudioLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            RingtoneHelper.takePersistableUriPermission(context, uri)
            ringtoneUri = uri.toString()
            previewPlayer.stop()
        }
    }

    val selectedDaysSet = remember(daysBitmask) {
        (Calendar.SUNDAY..Calendar.SATURDAY)
            .filter { DayBitmaskHelper.isCalendarDaySelected(daysBitmask, it) }
            .toSet()
    }

    val dynamicSubtitle = remember(daysBitmask) {
        DayBitmaskHelper.formatRepeatSummary(daysBitmask)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ClickColors.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Click.Space.screenPad),
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // ── Top Navigation & Action Header ─────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                // Back button
                TactileFab(
                    onClick = {
                        if (isDirty()) confirmDiscard = true else onNavigateBack()
                    },
                    variant = TactileFabVariant.Surface,
                    size = 38.dp,
                    contentDescription = "Back",
                ) {
                    ClickIcon(
                        imageVector = SolarIcons.ChevronLeft,
                        contentDescription = null,
                        size = 18.dp,
                        tint = ClickColors.text,
                        autoMirror = true,
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    BasicText(
                        text = if (label.isNotBlank()) label else if (isNew) "NEW ALARM" else "EDIT ALARM",
                        style = TextStyle(
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = SwitzerFamily,
                            color = ClickColors.text,
                        ),
                        maxLines = 1,
                    )
                    ClickText(
                        text = dynamicSubtitle,
                        type = Click.Typography.captionUpper.copy(size = 10.sp),
                        color = ClickColors.textSecondary,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!isNew) {
                    ClickDiscButton(
                        size = 38.dp,
                        onClick = {
                            ClickFx.perform(haptics, Click.Feedback.SNAP)
                            viewModel.shareAlarm(context, buildDraft())
                        },
                        clickLabel = "Share Alarm",
                    ) {
                        ClickIcon(
                            imageVector = SolarIcons.Share,
                            contentDescription = "Share",
                            size = 16.dp,
                            tint = ClickColors.text,
                        )
                    }
                }

                // Save Action CTA (Pinterest tactile pill button)
                val saveShape = RoundedCornerShape(Click.Radius.pill)
                val saveInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .height(38.dp)
                        .clip(saveShape)
                        .background(ClickColors.accent)
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.35f), Color.Transparent)
                            ),
                            shape = saveShape,
                        )
                        .clickable(
                            interactionSource = saveInteraction,
                            indication = null,
                            onClick = {
                                ClickFx.perform(haptics, Click.Feedback.SNAP)
                                previewPlayer.stop()
                                viewModel.save(buildDraft(), isNew)
                                onNavigateBack()
                            },
                        )
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        ClickIcon(
                            imageVector = SolarIcons.Check,
                            contentDescription = null,
                            size = 16.dp,
                            tint = Color.White,
                        )
                        BasicText(
                            text = stringResource(R.string.action_save),
                            style = TextStyle(
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = SwitzerFamily,
                            ),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // ── 1. Time Selection Card with Horological Wheel Pickers ─────────
        TactileCard(
            variant = TactileCardVariant.Standard,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (use24h) {
                        WheelPicker(
                            value = hour,
                            range = 0..23,
                            onChange = { hour = it },
                            label = stringResource(R.string.alarm_hours),
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        val displayHour = when (val h = hour % 12) {
                            0 -> 12
                            else -> h
                        }
                        WheelPicker(
                            value = displayHour,
                            range = 1..12,
                            onChange = { selectedH ->
                                val base12 = selectedH % 12
                                hour = base12 + if (amPm == 1) 12 else 0
                            },
                            label = stringResource(R.string.alarm_hours),
                            modifier = Modifier.weight(1f),
                            format = { "$it" },
                        )
                    }

                    BasicText(
                        text = ":",
                        style = TextStyle(
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = SwitzerFamily,
                            color = ClickColors.accent,
                        ),
                    )

                    WheelPicker(
                        value = minute,
                        range = 0..59,
                        onChange = { minute = it },
                        label = stringResource(R.string.alarm_minutes),
                        modifier = Modifier.weight(1f),
                    )
                }

                if (!use24h) {
                    Spacer(modifier = Modifier.height(14.dp))
                    ClickSegmented(
                        options = listOf("AM", "PM"),
                        selected = amPm,
                        onSelect = { selectedAmPm ->
                            amPm = selectedAmPm
                            val base12 = hour % 12
                            hour = base12 + if (selectedAmPm == 1) 12 else 0
                        },
                        modifier = Modifier.fillMaxWidth(0.65f),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── 2. Repeat Schedule ──────────────────────────────────────────
        SectionHeader(title = "REPEAT SCHEDULE")
        DayCircles(
            selected = selectedDaysSet,
            onToggle = { dayCalendarConst ->
                daysBitmask = DayBitmaskHelper.toggleCalendarDay(daysBitmask, dayCalendarConst)
            },
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ── 3. Alarm Label Input ────────────────────────────────────────
        SectionHeader(title = "ALARM LABEL")
        ClickField(
            value = label,
            onValueChange = { if (it.length <= 48) label = it },
            placeholder = "e.g. Work, Morning Routine...",
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ── 4. Sound & Instrument Tone ──────────────────────────────────
        SectionHeader(title = "SOUND & INSTRUMENT TONE")
        TactileCard(
            variant = TactileCardVariant.Standard,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Top status bar: Tone Name & Live Preview Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        ClickText(
                            text = "SELECTED RINGTONE",
                            type = Click.Typography.captionUpper.copy(size = 10.sp),
                            color = ClickColors.textSecondary,
                        )
                        val toneTitle = RingtoneHelper.getDisplayName(context, ringtoneUri)
                        ClickText(
                            text = toneTitle,
                            type = Click.Typography.cardHeader,
                            color = ClickColors.text,
                        )
                    }

                    // Play / Stop Preview Button
                    ClickDiscButton(
                        size = 44.dp,
                        onClick = {
                            ClickFx.perform(haptics, Click.Feedback.SNAP)
                            if (isPreviewPlaying) {
                                previewPlayer.stop()
                            } else {
                                previewPlayer.play(context, ringtoneUri)
                            }
                        },
                        clickLabel = if (isPreviewPlaying) "Stop" else "Play",
                    ) {
                        ClickIcon(
                            imageVector = if (isPreviewPlaying) SolarIcons.Stop else SolarIcons.Play,
                            contentDescription = if (isPreviewPlaying) "Stop Tone Preview" else "Play Tone Preview",
                            size = 18.dp,
                            tint = if (isPreviewPlaying) ClickColors.accent else ClickColors.text,
                        )
                    }
                }

                // Preset Tones / Custom Audio Source Switcher
                ClickSegmented(
                    options = listOf("Preset Tones", "Custom / System"),
                    selected = toneSourceIndex,
                    onSelect = { index ->
                        ClickFx.perform(haptics, Click.Feedback.SNAP)
                        toneSourceIndex = index
                        previewPlayer.stop()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                // Presets list or System Picker actions
                if (toneSourceIndex == 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (bundledTone in ClickToneEngine.BUNDLED_TONES) {
                            val isSelected = ringtoneUri == bundledTone.uri
                            val shape = RoundedCornerShape(Click.Radius.sub)
                            val itemInteraction = remember { MutableInteractionSource() }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .background(
                                        if (isSelected) ClickColors.accent.copy(alpha = 0.12f)
                                        else ClickColors.surfaceRecessed
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) ClickColors.accent else ClickColors.hairline,
                                        shape = shape,
                                    )
                                    .clickable(
                                        interactionSource = itemInteraction,
                                        indication = null,
                                        onClick = {
                                            ClickFx.perform(haptics, Click.Feedback.SNAP)
                                            ringtoneUri = bundledTone.uri
                                            previewPlayer.play(context, bundledTone.uri)
                                        },
                                    )
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        ClickIcon(
                                            imageVector = SolarIcons.Volume,
                                            contentDescription = null,
                                            size = 18.dp,
                                            tint = if (isSelected) ClickColors.accent else ClickColors.textSecondary,
                                        )
                                        Column {
                                            ClickText(
                                                text = bundledTone.name,
                                                type = Click.Typography.body.copy(weight = if (isSelected) 600 else 400),
                                                color = if (isSelected) ClickColors.text else ClickColors.textSecondary,
                                            )
                                            ClickText(
                                                text = bundledTone.description,
                                                type = Click.Typography.captionUpper.copy(size = 9.sp),
                                                color = if (isSelected) ClickColors.accent else ClickColors.textTertiary,
                                            )
                                        }
                                    }

                                    if (isSelected) {
                                        ClickIcon(
                                            imageVector = SolarIcons.Check,
                                            contentDescription = null,
                                            size = 16.dp,
                                            tint = ClickColors.accent,
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ClickButton(
                            text = "System Tones",
                            onClick = {
                                val currentToneUri = ringtoneUri?.let { Uri.parse(it) }
                                val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, currentToneUri)
                                }
                                ringtonePickerLauncher.launch(intent)
                            },
                            modifier = Modifier.weight(1f),
                        )

                        ClickButton(
                            text = "Audio File (SAF)",
                            onClick = {
                                safAudioLauncher.launch(arrayOf("audio/*"))
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── 5. Volume Ramp-in Engine ─────────────────────────────────────
        SectionHeader(title = "VOLUME FADE-IN")
        TactileCard(
            variant = TactileCardVariant.Standard,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ClickSlider(
                    value = (volumeRampSec / 60f).coerceIn(0f, 1f),
                    onValueChange = { volumeRampSec = (it * 60f).roundToInt() },
                    onCommit = {},
                    label = "Fade-in Duration",
                    valueText = if (volumeRampSec == 0) "Immediate" else "${volumeRampSec}s",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── 6. Vibration Pattern ─────────────────────────────────────────
        SectionHeader(title = "TACTILE VIBRATION")
        TactileCard(
            variant = TactileCardVariant.Standard,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                val vibEnabled = vibration != "off"
                ClickToggle(
                    checked = vibEnabled,
                    onCheckedChange = { on ->
                        vibration = if (on) "standard" else "off"
                        if (on) previewVibrationPattern(context, "standard")
                    },
                    label = "Vibrate On Ring",
                )

                if (vibEnabled) {
                    val selectedIdx = VIBRATION_VALUES.indexOf(vibration).coerceAtLeast(0)
                    ClickSegmented(
                        options = VIBRATION_LABELS,
                        selected = selectedIdx,
                        onSelect = { idx ->
                            val chosen = VIBRATION_VALUES[idx]
                            vibration = chosen
                            previewVibrationPattern(context, chosen)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── 7. Snooze Rules ──────────────────────────────────────────────
        SectionHeader(title = "SNOOZE RULES")
        TactileCard(
            variant = TactileCardVariant.Standard,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                val snoozeEnabled = snoozeMin > 0
                ClickToggle(
                    checked = snoozeEnabled,
                    onCheckedChange = { on ->
                        snoozeMin = if (on) 10 else 0
                    },
                    label = "Allow Snooze",
                )

                if (snoozeEnabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ClickSlider(
                            value = ((snoozeMin - 1).coerceAtLeast(0) / 29f).coerceIn(0f, 1f),
                            onValueChange = { snoozeMin = (1 + it * 29f).roundToInt().coerceIn(1, 30) },
                            onCommit = {},
                            label = "Snooze Length",
                            valueText = "${snoozeMin}m",
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ClickText(
                            text = "Maximum Snoozes",
                            type = Click.Typography.body,
                            color = ClickColors.textSecondary,
                        )
                        val maxSnoozeIdx = MAX_SNOOZE_VALUES.indexOf(maxSnoozes).coerceAtLeast(0)
                        ClickSegmented(
                            options = MAX_SNOOZE_LABELS,
                            selected = maxSnoozeIdx,
                            onSelect = { maxSnoozes = MAX_SNOOZE_VALUES[it] },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── 8. Wakeup Dismiss Challenge ──────────────────────────────────
        SectionHeader(title = "WAKEUP DISMISS CHALLENGE")
        TactileCard(
            variant = TactileCardVariant.Standard,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val challengeIdx = CHALLENGE_VALUES.indexOf(challenge).coerceAtLeast(0)
                ClickSegmented(
                    options = listOf("None", "Easy", "Normal", "Hard"),
                    selected = challengeIdx,
                    onSelect = { challenge = CHALLENGE_VALUES[it] },
                    modifier = Modifier.fillMaxWidth(),
                )

                val (description, sample) = when (challenge) {
                    "math_easy" -> "Easy puzzle: Friendly single-step addition or subtraction." to "Sample: 14 + 19 = ?"
                    "math_normal" -> "Normal puzzle: A bit harder two-step arithmetic." to "Sample: 7 × 8 + 19 = ?"
                    "math_hard" -> "Very hard puzzle: Multi-step calculation to guarantee alertness." to "Sample: 17 × 14 − 45 = ?"
                    else -> "Instant dismiss: One tap on Dismiss button turns off alarm immediately." to "Single tap dismiss · No puzzle"
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Click.Radius.sub))
                        .background(ClickColors.surfaceRecessed)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    ClickText(
                        text = description,
                        type = Click.Typography.body.copy(size = 12.5.sp),
                        color = ClickColors.text,
                    )
                    ClickText(
                        text = sample,
                        type = Click.Typography.captionUpper.copy(size = 10.sp),
                        color = ClickColors.accent,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── 9. Per-Alarm Theme Variant ───────────────────────────────────
        SectionHeader(title = "PER-ALARM ACCENT THEME")
        ThemeVariantSelector(
            selected = themeVariant,
            onSelect = { themeVariant = it },
        )

        Spacer(modifier = Modifier.height(24.dp))

        // ── 10. Delete Button (for existing alarms) ──────────────────────
        if (!isNew) {
            ClickButton(
                text = "Delete Alarm",
                onClick = { confirmDelete = true },
                kind = com.click.ui.components.ButtonKind.Danger,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(36.dp))
        } else {
            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    // Delete Confirmation Dialog
    if (confirmDelete && !isNew) {
        ClickDialog(
            visible = true,
            onDismiss = { confirmDelete = false },
            title = stringResource(R.string.alarm_delete_title),
            body = stringResource(R.string.alarm_delete_body),
            confirmLabel = stringResource(R.string.alarm_delete),
            danger = true,
            onConfirm = {
                confirmDelete = false
                previewPlayer.stop()
                viewModel.deleteWithUndo(initialAlarm)
                onNavigateBack()
            },
        )
    }

    // Discard Unsaved Changes Dialog
    if (confirmDiscard) {
        ClickDialog(
            visible = true,
            onDismiss = { confirmDiscard = false },
            title = stringResource(R.string.alarm_discard_title),
            body = stringResource(R.string.alarm_discard_body),
            confirmLabel = stringResource(R.string.alarm_discard),
            onConfirm = {
                confirmDiscard = false
                previewPlayer.stop()
                onNavigateBack()
            },
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    val locale = rememberAppLocale()
    ClickText(
        text = title.uppercase(locale),
        type = Click.Typography.captionUpper,
        color = ClickColors.textSecondary,
    )
    Spacer(modifier = Modifier.height(6.dp))
}

@Composable
private fun ThemeVariantSelector(
    selected: String,
    onSelect: (String) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val variants = listOf(
        "auto" to ("Auto" to null),
        "amber" to ("Amber" to Color(0xFFF5A524)),
        "indigo" to ("Indigo" to Color(0xFF7C8CFF)),
        "crimson" to ("Coral" to Color(0xFFFF6B62)),
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        variants.forEach { (key, pair) ->
            val (name, color) = pair
            val isSelected = selected == key
            val shape = RoundedCornerShape(Click.Radius.pill)
            val interactionSource = remember { MutableInteractionSource() }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(shape)
                    .background(
                        if (isSelected) (color ?: ClickColors.text).copy(alpha = 0.16f)
                        else ClickColors.surfaceRecessed,
                        shape,
                    )
                    .border(
                        width = 1.dp,
                        color = if (isSelected) (color ?: ClickColors.accent) else ClickColors.hairline,
                        shape = shape,
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = {
                            ClickFx.perform(haptics, Click.Feedback.SNAP)
                            onSelect(key)
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (color != null) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(color),
                        )
                    }
                    BasicText(
                        text = name.uppercase(),
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) (color ?: ClickColors.accent) else ClickColors.textSecondary,
                            fontFamily = SwitzerFamily,
                        ),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}
