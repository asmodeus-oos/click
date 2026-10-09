package com.click.alarm

import android.app.NotificationManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.click.R
import com.click.data.alarm.AlarmRepository
import com.click.data.db.AlarmEntity
import com.click.icon.ClickIcon
import com.click.icon.SolarIcons
import com.click.ui.components.ButtonInButton
import com.click.ui.components.ClickField
import com.click.ui.components.TactileCard
import com.click.ui.components.TactileCardVariant
import com.click.ui.rememberAppLocale
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickFx
import com.click.ui.theme.ClickText
import com.click.ui.theme.ClickTheme
import com.click.ui.theme.SwitzerFamily
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject
import kotlin.random.Random

/**
 * Pinterest-style Atmospheric Alarm Ringing & Dismissal Surface.
 *
 * Mapped to Pinterest Design System:
 * - §3 Archetype 2: Dark tactile canvas with atmospheric chromatic aura.
 * - §3 Archetype 4: Button-in-Button nested Dismiss CTA.
 * - §3 Archetype 1: Horological time display with tabular digits and pulsing LED dot.
 * - Gross-motor safe touch targets at 3 AM.
 */
@AndroidEntryPoint
class FiringActivity : ComponentActivity() {

    @Inject lateinit var repo: AlarmRepository
    @Inject lateinit var scheduler: AlarmScheduler

    private var alarmId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showOverLockscreen()
        alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
        val snoozeCount = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_COUNT, 0)
        if (alarmId < 0L) {
            finish()
            return
        }
        enableEdgeToEdge()
        setContent {
            ClickTheme(dark = true) {
                FiringScreen(
                    repo = repo,
                    scheduler = scheduler,
                    alarmId = alarmId,
                    snoozeCount = snoozeCount,
                    onDone = { finish() },
                )
            }
        }
    }

    fun stopAudio() {
        startService(
            Intent(this, AlarmService::class.java).apply { action = AlarmService.ACTION_STOP },
        )
        getSystemService(NotificationManager::class.java).cancel(alarmId.toInt())
    }

    private fun showOverLockscreen() {
        setShowWhenLocked(true)
        setTurnScreenOn(true)
    }
}

private fun accentForVariant(variant: String, fallback: Color): Color = when (variant) {
    "amber" -> Color(0xFFF5A524)
    "indigo" -> Color(0xFF7C8CFF)
    "coral" -> Color(0xFFFF6B62)
    else -> fallback
}

@Composable
private fun FiringScreen(
    repo: AlarmRepository,
    scheduler: AlarmScheduler,
    alarmId: Long,
    snoozeCount: Int,
    onDone: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? FiringActivity
    val haptics = LocalHapticFeedback.current
    var alarm by remember { mutableStateOf<AlarmEntity?>(null) }
    LaunchedEffect(alarmId) {
        alarm = runCatching { repo.get(alarmId) }.getOrNull()
    }
    val a = alarm ?: return
    val locale = rememberAppLocale()
    val accent = accentForVariant(a.themeVariant, ClickColors.accent)
    val canSnooze = a.snoozeMinutes > 0 &&
        (a.maxSnoozes < 0 || snoozeCount < a.maxSnoozes)
    val mission = a.challenge.lowercase(Locale.ROOT)
    val needsMission = mission != "none" && mission.isNotBlank()
    var missionPassed by remember { mutableStateOf(!needsMission) }

    // Pulsing aura animation
    val pulseScale = remember { Animatable(1.0f) }
    LaunchedEffect(Unit) {
        pulseScale.animateTo(
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600),
                repeatMode = RepeatMode.Reverse,
            ),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060709)),
        contentAlignment = Alignment.Center,
    ) {
        // Atmospheric Chromatic Bloom behind the clock
        Box(
            modifier = Modifier
                .size(320.dp)
                .scale(pulseScale.value)
                .background(
                    Brush.radialGradient(
                        listOf(
                            accent.copy(alpha = 0.28f),
                            accent.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                    ),
                    CircleShape,
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // Glowing Alarm Status Tag
            val tagShape = RoundedCornerShape(Click.Radius.pill)
            Row(
                modifier = Modifier
                    .clip(tagShape)
                    .background(accent.copy(alpha = 0.15f))
                    .border(1.dp, accent.copy(alpha = 0.40f), tagShape)
                .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
                BasicText(
                    text = "ALARM RINGING",
                    style = TextStyle(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = SwitzerFamily,
                        letterSpacing = 1.sp,
                        color = accent,
                    ),
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Big Horological Time (Tabular Figures)
            val timeString = String.format(locale, "%02d:%02d", a.hour, a.minute)
            BasicText(
                text = timeString,
                style = TextStyle(
                    fontSize = 68.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = SwitzerFamily,
                    color = Color.White,
                    letterSpacing = (-2).sp,
                    fontFeatureSettings = Click.Typography.TNUM_FEATURE,
                    textAlign = TextAlign.Center,
                ),
            )

            // Alarm Label or Routine
            if (a.label.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                BasicText(
                    text = a.label,
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = SwitzerFamily,
                        color = Click.Dark.textSecondary,
                        textAlign = TextAlign.Center,
                    ),
                )
            }

            // Snooze rules subtitle
            if (a.maxSnoozes >= 0) {
                val left = (a.maxSnoozes - snoozeCount).coerceAtLeast(0)
                Spacer(modifier = Modifier.height(6.dp))
                ClickText(
                    text = pluralStringResource(R.plurals.alarm_snooze_times, left, left),
                    type = Click.Typography.captionUpper,
                    color = Click.Dark.textTertiary,
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Wakeup Challenge Mission (Easy, Normal, or Very Hard)
            if (!missionPassed) {
                FiringMission(
                    difficulty = mission,
                    accent = accent,
                    onSolved = {
                        missionPassed = true
                        ClickFx.perform(haptics, Click.Feedback.SUCCESS)
                        activity?.lifecycleScope?.launch {
                            scheduler.schedule(a.id)
                            activity.stopAudio()
                            onDone()
                        }
                    },
                )
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Action Dock: Snooze Pill + Button-in-Button Dismiss CTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Snooze Pill
                if (canSnooze) {
                    val snoozeShape = RoundedCornerShape(Click.Radius.pill)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clip(snoozeShape)
                            .background(Click.Dark.surfaceElevated)
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
                                ),
                                shape = snoozeShape,
                            )
                            .clickable {
                                ClickFx.perform(haptics, Click.Feedback.SNAP)
                                activity?.lifecycleScope?.launch {
                                    scheduler.snooze(a.id, a.snoozeMinutes, snoozeCount + 1)
                                    activity.stopAudio()
                                    onDone()
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ClickIcon(
                                imageVector = SolarIcons.Snooze,
                                contentDescription = null,
                                size = 20.dp,
                                tint = Color.White,
                            )
                            BasicText(
                                text = "SNOOZE (${a.snoozeMinutes}M)",
                                style = TextStyle(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = SwitzerFamily,
                                    color = Color.White,
                                ),
                            )
                        }
                    }
                }

                // Button-in-Button Dismiss Primary CTA (One-tap dismiss when challenge is none)
                Box(modifier = Modifier.weight(if (canSnooze) 1.2f else 1f)) {
                    ButtonInButton(
                        text = if (missionPassed) stringResource(R.string.alarm_dismiss) else "SOLVE PUZZLE",
                        onClick = {
                            if (missionPassed) {
                                ClickFx.perform(haptics, Click.Feedback.SUCCESS)
                                activity?.lifecycleScope?.launch {
                                    scheduler.schedule(a.id)
                                    activity.stopAudio()
                                    onDone()
                                }
                            } else {
                                ClickFx.perform(haptics, Click.Feedback.ERROR)
                            }
                        },
                        innerGlyph = {
                            ClickIcon(
                                imageVector = SolarIcons.Check,
                                contentDescription = null,
                                size = 20.dp,
                                tint = Color.White,
                            )
                        },
                        innerDiscColor = accent,
                        outerContainerColor = if (missionPassed) accent.copy(alpha = 0.25f) else Click.Dark.surfaceSunken,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun FiringMission(
    difficulty: String,
    accent: Color,
    onSolved: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val level = when {
        "hard" in difficulty -> 2
        "normal" in difficulty || "medium" in difficulty -> 1
        else -> 0
    }
    var problem by remember { mutableStateOf(newMissionProblem(level)) }
    var answer by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    TactileCard(
        variant = TactileCardVariant.Standard,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            // Difficulty Badge Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
                BasicText(
                    text = problem.title,
                    style = TextStyle(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = SwitzerFamily,
                        letterSpacing = 1.sp,
                        color = accent,
                    ),
                )
            }

            // Math Formula Readout
            BasicText(
                text = problem.text,
                style = TextStyle(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = SwitzerFamily,
                    color = Color.White,
                    letterSpacing = (-0.5).sp,
                    fontFeatureSettings = Click.Typography.TNUM_FEATURE,
                    textAlign = TextAlign.Center,
                ),
            )

            // Input Answer Display Well
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(Click.Radius.sub))
                    .background(Click.Dark.surfaceSunken)
                    .border(
                        width = 1.dp,
                        color = if (error != null) Click.Accent.vermilion else accent.copy(alpha = 0.40f),
                        shape = RoundedCornerShape(Click.Radius.sub),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = if (answer.isEmpty()) "Tap keypad to answer" else answer,
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = SwitzerFamily,
                        color = if (answer.isEmpty()) Click.Dark.textTertiary else Color.White,
                        letterSpacing = 1.sp,
                        fontFeatureSettings = Click.Typography.TNUM_FEATURE,
                    ),
                )
            }

            if (error != null) {
                BasicText(
                    text = error!!,
                    style = TextStyle(
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = SwitzerFamily,
                        color = Click.Accent.vermilion,
                    ),
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Gross-Motor Tactile On-Screen Keypad (0-9, Clear, Backspace)
            Column(
                modifier = Modifier.fillMaxWidth(0.85f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                val keypadRows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "⌫"),
                )

                keypadRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        row.forEach { key ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(Click.Radius.sub))
                                    .background(Click.Dark.surfaceElevated)
                                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(Click.Radius.sub))
                                    .clickable {
                                        ClickFx.perform(haptics, Click.Feedback.SNAP)
                                        when (key) {
                                            "C" -> {
                                                answer = ""
                                                error = null
                                            }
                                            "⌫" -> {
                                                if (answer.isNotEmpty()) answer = answer.dropLast(1)
                                                error = null
                                            }
                                            else -> {
                                                if (answer.length < 6) {
                                                    answer += key
                                                    error = null
                                                }
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                BasicText(
                                    text = key,
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFamily = SwitzerFamily,
                                        color = if (key == "C" || key == "⌫") Click.Dark.textSecondary else Color.White,
                                    ),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Submit Verification Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(Click.Radius.pill))
                        .background(accent)
                        .clickable {
                            val parsed = answer.toIntOrNull()
                            if (parsed == problem.value) {
                                onSolved()
                            } else {
                                ClickFx.perform(haptics, Click.Feedback.ERROR)
                                error = "Incorrect (${answer.ifEmpty { "empty" }}) · Try new puzzle"
                                problem = newMissionProblem(level)
                                answer = ""
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = "VERIFY & DISMISS",
                        style = TextStyle(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = SwitzerFamily,
                            color = Color.White,
                            letterSpacing = 0.5.sp,
                        ),
                    )
                }
            }
        }
    }
}

private data class MissionProblem(
    val title: String,
    val text: String,
    val value: Int,
)

private fun newMissionProblem(level: Int): MissionProblem {
    val r = Random.Default
    return when (level) {
        0 -> {
            // Easy: Friendly single-step addition or subtraction
            val isAdd = r.nextBoolean()
            if (isAdd) {
                val a = r.nextInt(6, 25)
                val b = r.nextInt(5, 20)
                MissionProblem("EASY WAKE-UP PUZZLE", "$a + $b = ?", a + b)
            } else {
                val a = r.nextInt(16, 40)
                val b = r.nextInt(5, a - 2)
                MissionProblem("EASY WAKE-UP PUZZLE", "$a − $b = ?", a - b)
            }
        }
        1 -> {
            // Normal (A bit harder): Two-step arithmetic combining multiplication with addition or subtraction
            val isAdd = r.nextBoolean()
            if (isAdd) {
                val a = r.nextInt(6, 12)
                val b = r.nextInt(6, 12)
                val c = r.nextInt(12, 35)
                MissionProblem("NORMAL MENTAL PUZZLE", "$a × $b + $c = ?", a * b + c)
            } else {
                val a = r.nextInt(7, 13)
                val b = r.nextInt(6, 12)
                val c = r.nextInt(10, (a * b) - 5)
                MissionProblem("NORMAL MENTAL PUZZLE", "$a × $b − $c = ?", a * b - c)
            }
        }
        else -> {
            // Hard (Very hard puzzle to dismiss): Multi-step, large numbers, intense order of operations
            val type = r.nextInt(3)
            when (type) {
                0 -> {
                    // Double-digit multiplication plus/minus offset
                    val a = r.nextInt(13, 23)
                    val b = r.nextInt(11, 18)
                    val c = r.nextInt(25, 85)
                    val isAdd = r.nextBoolean()
                    if (isAdd) {
                        MissionProblem("VERY HARD PUZZLE", "$a × $b + $c = ?", a * b + c)
                    } else {
                        MissionProblem("VERY HARD PUZZLE", "$a × $b − $c = ?", a * b - c)
                    }
                }
                1 -> {
                    // (a × b) + (c × d)
                    val a = r.nextInt(7, 14)
                    val b = r.nextInt(7, 13)
                    val c = r.nextInt(6, 12)
                    val d = r.nextInt(5, 11)
                    MissionProblem("VERY HARD PUZZLE", "($a × $b) + ($c × $d) = ?", (a * b) + (c * d))
                }
                else -> {
                    // 3-step calculation: (a + b) × c - d
                    val a = r.nextInt(12, 28)
                    val b = r.nextInt(11, 25)
                    val c = r.nextInt(4, 9)
                    val d = r.nextInt(15, 60)
                    MissionProblem("VERY HARD PUZZLE", "($a + $b) × $c − $d = ?", (a + b) * c - d)
                }
            }
        }
    }
}
