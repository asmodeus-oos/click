package com.click.ui.alarm

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.click.R
import com.click.alarm.NextFire
import androidx.core.net.toUri
import com.click.data.db.AlarmEntity
import com.click.nav.clickPressable
import com.click.ui.rememberAppLocale
import com.click.ui.components.ButtonInButton
import com.click.ui.components.ButtonKind
import com.click.ui.components.ClickButton
import com.click.ui.components.ClickDialog
import com.click.ui.components.ClickField
import com.click.ui.components.ClickSegmented
import com.click.ui.components.ClickSlider
import com.click.ui.components.ClickToggle
import com.click.ui.components.DayCircles
import com.click.ui.components.TactileCard
import com.click.ui.components.TactileCardVariant
import com.click.ui.components.WheelPicker
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickText
import java.util.Calendar
import java.util.Locale

private val VIBRATION_LABELS = listOf("Off", "Short", "Standard", "Long")
private val VIBRATION_VALUES = listOf("off", "short", "standard", "long")
private val CHALLENGE_LABELS = listOf("None", "Easy", "Normal", "Hard")
private val CHALLENGE_VALUES = listOf("none", "math_easy", "math_normal", "math_hard")
private val THEME_LABELS = listOf("Auto", "Amber", "Indigo", "Crimson")
private val THEME_VALUES = listOf("auto", "amber", "indigo", "crimson")
private val MAX_SNOOZE_LABELS = listOf("∞", "1", "3", "5")
private val MAX_SNOOZE_VALUES = listOf(-1, 1, 3, 5)

/**
 * Deep alarm control page: time wheels, repeat, label, sound, ramp,
 * vibration, snooze rules, dismiss challenge, per-alarm theme. Back with a
 * dirty draft asks once (§16 forgiveness); Save is the only writer.
 */
@Composable
fun AlarmEditPage(
    alarm: AlarmEntity,
    isNew: Boolean,
    use24h: Boolean,
    onClose: () -> Unit,
    onSave: (AlarmEntity) -> Unit,
    onDelete: (AlarmEntity) -> Unit,
) {
    val context = LocalContext.current
    var hour by remember(alarm) { mutableIntStateOf(alarm.hour) }
    var minute by remember(alarm) { mutableIntStateOf(alarm.minute) }
    var amPm by remember(alarm) { mutableStateOf(if (alarm.hour < 12) 0 else 1) }
    var days by remember(alarm) {
        mutableStateOf(
            (Calendar.SUNDAY..Calendar.SATURDAY)
                .filter { NextFire.isBitOn(alarm.daysBitmask, it) }
                .toSet(),
        )
    }
    var label by remember(alarm) { mutableStateOf(alarm.label) }
    var ringtone by remember(alarm) { mutableStateOf(alarm.ringtoneUri) }
    var rampSec by remember(alarm) { mutableIntStateOf(alarm.volumeRampSec) }
    var vibration by remember(alarm) { mutableStateOf(alarm.vibration) }
    var snoozeMin by remember(alarm) { mutableIntStateOf(alarm.snoozeMinutes.coerceAtLeast(0)) }
    var maxSnoozes by remember(alarm) { mutableIntStateOf(alarm.maxSnoozes) }
    var challenge by remember(alarm) { mutableStateOf(alarm.challenge) }
    var theme by remember(alarm) { mutableStateOf(alarm.themeVariant) }
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmDiscard by remember { mutableStateOf(false) }

    fun draft(): AlarmEntity {
        var bits = 0
        days.forEach { bits = bits or NextFire.bitFor(it) }
        return alarm.copy(
            hour = hour, minute = minute, daysBitmask = bits,
            label = label.trim(), ringtoneUri = ringtone,
            volumeRampSec = rampSec, vibration = vibration,
            snoozeMinutes = snoozeMin, maxSnoozes = maxSnoozes,
            challenge = challenge, themeVariant = theme,
        )
    }
    fun isDirty(): Boolean = draft() != alarm.copy()

    BackHandler(onBack = { if (isDirty()) confirmDiscard = true else onClose() })

    val ringtoneLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = result.data?.getParcelableExtra(
                RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java,
            )
            // Null URI = explicit "Silent" choice; keep it (alarm still
            // vibrates/flashes per its own settings).
            ringtone = uri?.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        EditHeader(
            title = stringResource(if (isNew) R.string.alarm_new else R.string.alarm_edit),
            onClose = { if (isDirty()) confirmDiscard = true else onClose() },
        )
        Spacer(modifier = Modifier.height(Click.Space.l))
        TactileCard(
            modifier = Modifier.fillMaxWidth(),
            variant = TactileCardVariant.Standard,
            cornerRadius = 28.dp,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    if (use24h) {
                        WheelPicker(
                            value = hour, range = 0..23, onChange = { hour = it },
                            label = stringResource(R.string.alarm_hours),
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        WheelPicker(
                            value = hour12(hour), range = 1..12,
                            onChange = { hour = (it % 12) + amPm * 12 },
                            label = stringResource(R.string.alarm_hours),
                            modifier = Modifier.weight(1f),
                            format = { "$it" },
                        )
                    }
                    WheelPicker(
                        value = minute, range = 0..59, onChange = { minute = it },
                        label = stringResource(R.string.alarm_minutes),
                        modifier = Modifier.weight(1f),
                    )
                }
                if (!use24h) {
                    Spacer(modifier = Modifier.height(Click.Space.s))
                    AmPmHolder(amPm = amPm, onChange = {
                        amPm = it
                        hour = (hour % 12) + it * 12
                    })
                }
            }
        }
        Spacer(modifier = Modifier.height(Click.Space.l))
        SectionLabel(stringResource(R.string.alarm_repeat))
        DayCircles(
            selected = days,
            onToggle = { day -> days = if (day in days) days - day else days + day },
        )
        Spacer(modifier = Modifier.height(Click.Space.l))
        ClickField(
            value = label,
            onValueChange = { if (it.length <= 60) label = it },
            label = stringResource(R.string.alarm_label),
        )
        Spacer(modifier = Modifier.height(Click.Space.l))
        SectionLabel(stringResource(R.string.alarm_sound))
        SoundRow(
            ringtoneUri = ringtone,
            onPick = {
                val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                    putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                    ringtone?.let { putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, it.toUri()) }
                }
                ringtoneLauncher.launch(intent)
            },
        )
        Spacer(modifier = Modifier.height(Click.Space.l))
        SectionLabel(stringResource(R.string.alarm_volume_ramp))
        ClickSlider(
            value = (rampSec / 120f).coerceIn(0f, 1f),
            onValueChange = { rampSec = (it * 120f).toInt() },
            onCommit = {},
            label = stringResource(R.string.alarm_volume_ramp),
            valueText = if (rampSec <= 0) stringResource(R.string.alarm_none) else "${rampSec}s",
        )
        Spacer(modifier = Modifier.height(Click.Space.l))
        ClickToggle(
            checked = vibration != "off",
            onCheckedChange = { vibration = if (it) "standard" else "off" },
            label = stringResource(R.string.alarm_vibrate),
        )
        if (vibration != "off") {
            Spacer(modifier = Modifier.height(Click.Space.s))
            ClickSegmented(
                options = VIBRATION_LABELS.filterIndexed { i, _ -> VIBRATION_VALUES[i] != "off" },
                selected = VIBRATION_VALUES.indexOf(vibration).coerceAtLeast(1) - 1,
                onSelect = { vibration = VIBRATION_VALUES[it + 1] },
            )
        }
        Spacer(modifier = Modifier.height(Click.Space.l))
        SectionLabel(stringResource(R.string.alarm_snooze))
        ClickSlider(
            value = (snoozeMin / 30f).coerceIn(0f, 1f),
            onValueChange = { snoozeMin = (it * 30f).toInt() },
            onCommit = {},
            label = stringResource(R.string.alarm_snooze),
            valueText = if (snoozeMin <= 0) {
                stringResource(R.string.alarm_snooze_off)
            } else {
                "$snoozeMin min"
            },
        )
        if (snoozeMin > 0) {
            Spacer(modifier = Modifier.height(Click.Space.s))
            ClickSegmented(
                options = MAX_SNOOZE_LABELS,
                selected = MAX_SNOOZE_VALUES.indexOf(maxSnoozes).coerceAtLeast(0),
                onSelect = { maxSnoozes = MAX_SNOOZE_VALUES[it] },
            )
        }
        Spacer(modifier = Modifier.height(Click.Space.l))
        SectionLabel("WAKEUP DISMISS CHALLENGE")
        ClickSegmented(
            options = listOf("None", "Easy", "Normal", "Hard"),
            selected = CHALLENGE_VALUES.indexOf(challenge).coerceAtLeast(0),
            onSelect = { challenge = CHALLENGE_VALUES[it] },
        )
        Spacer(modifier = Modifier.height(Click.Space.l))
        SectionLabel(stringResource(R.string.alarm_theme))
        ThemeSwatches(selected = theme, onSelect = { theme = it })
        Spacer(modifier = Modifier.height(Click.Space.xl))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Click.Space.s),
        ) {
            if (!isNew) {
                Box(modifier = Modifier.weight(1f)) {
                    ClickButton(
                        text = stringResource(R.string.alarm_delete),
                        onClick = { confirmDelete = true },
                        kind = ButtonKind.Danger,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Box(modifier = Modifier.weight(1f)) {
                ButtonInButton(
                    text = stringResource(R.string.action_save),
                    onClick = { onSave(draft()) },
                    innerGlyph = {
                        ClickText(
                            text = "✓",
                            type = Click.Typography.label,
                            color = ClickColors.onAccent
                        )
                    },
                    innerDiscColor = ClickColors.accent,
                    outerContainerColor = ClickColors.surface.copy(alpha = 0.90f),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Spacer(modifier = Modifier.height(Click.Space.screen))
    }

    if (confirmDelete) {
        ClickDialog(
            visible = true,
            onDismiss = { confirmDelete = false },
            title = stringResource(R.string.alarm_delete_title),
            body = stringResource(R.string.alarm_delete_body),
            confirmLabel = stringResource(R.string.alarm_delete),
            onConfirm = {
                confirmDelete = false
                onDelete(alarm)
            },
            danger = true,
        )
    }
    if (confirmDiscard) {
        ClickDialog(
            visible = true,
            onDismiss = { confirmDiscard = false },
            title = stringResource(R.string.alarm_discard_title),
            body = stringResource(R.string.alarm_discard_body),
            confirmLabel = stringResource(R.string.alarm_discard),
            onConfirm = {
                confirmDiscard = false
                onClose()
            },
        )
    }
}

/** Monday-fixed bit helpers live on NextFire (single source of truth). */

private fun hour12(hour24: Int): Int {
    val h = hour24 % 12
    return if (h == 0) 12 else h
}

@Composable
private fun AmPmHolder(amPm: Int, onChange: (Int) -> Unit) {
    val locale = rememberAppLocale()
    val fmt = remember(locale) {
        java.text.SimpleDateFormat("a", locale)
    }
    val symbols = remember {
        val am = fmt.format(Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 9) }.time)
        val pm = fmt.format(Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 21) }.time)
        am to pm
    }
    ClickSegmented(
        options = listOf(symbols.first, symbols.second),
        selected = amPm,
        onSelect = onChange,
    )
}

@Composable
private fun EditHeader(title: String, onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicText(
            text = title.uppercase(),
            style = TextStyle(
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
        )
        com.click.ui.components.ClickDiscButton(
            size = 36.dp,
            backgroundColor = Color(0xDD161922),
            rimColor = Color.White.copy(alpha = 0.22f),
            onClick = onClose,
            clickLabel = stringResource(R.string.action_close)
        ) {
            BasicText(
                text = "×",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Normal
                )
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    val locale = rememberAppLocale()
    ClickText(
        text = text.uppercase(locale),
        type = Click.Typography.micro,
        color = ClickColors.textMuted,
    )
    Spacer(modifier = Modifier.height(Click.Space.xs))
}

@Composable
private fun SoundRow(ringtoneUri: String?, onPick: () -> Unit) {
    val context = LocalContext.current
    val silentText = stringResource(R.string.alarm_silent)
    val customText = stringResource(R.string.alarm_custom_sound)
    val title = remember(ringtoneUri, silentText, customText) {
        when {
            ringtoneUri == null -> silentText
            else -> runCatching {
                val r = android.media.RingtoneManager.getRingtone(
                    context, ringtoneUri.toUri(),
                )
                r?.getTitle(context)
            }.getOrNull() ?: customText
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickPressable(
                clickLabel = stringResource(R.string.alarm_sound),
                onClick = onPick,
            )
            .padding(vertical = Click.Space.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ClickText(
            text = stringResource(R.string.alarm_sound),
            type = Click.Typography.body,
            modifier = Modifier.weight(1f),
        )
        ClickText(text = title, type = Click.Typography.label, color = ClickColors.textMuted)
    }
}

@Composable
private fun ThemeSwatches(selected: String, onSelect: (String) -> Unit) {
    val dots = listOf(
        "auto" to null,
        "amber" to androidx.compose.ui.graphics.Color(0xFFF5A524),
        "indigo" to androidx.compose.ui.graphics.Color(0xFF7C8CFF),
        "crimson" to androidx.compose.ui.graphics.Color(0xFFFF6B62),
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Click.Space.l),
    ) {
        dots.forEach { (value, color) ->
            val on = selected == value
            val label = when (value) {
                "auto" -> "A"
                "amber" -> "Am"
                "indigo" -> "In"
                else -> "Cr"
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        if (color != null) color
                        else ClickColors.text.copy(alpha = 0.10f),
                        CircleShape,
                    )
                    .then(
                        if (on) {
                            Modifier.border(2.dp, ClickColors.accent, CircleShape)
                        } else {
                            Modifier
                        },
                    )
                    .clickPressable(clickLabel = label, onClick = { onSelect(value) }),
                contentAlignment = Alignment.Center,
            ) {
                ClickText(
                    text = label,
                    type = Click.Typography.label,
                    color = if (value == "auto") ClickColors.textMuted else ClickColors.onAccent,
                )
            }
        }
    }
}
