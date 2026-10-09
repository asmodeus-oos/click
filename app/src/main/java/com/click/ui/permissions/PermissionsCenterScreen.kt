package com.click.ui.permissions

import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import com.click.R
import com.click.icon.ClickIcon
import com.click.icon.SolarIcons
import com.click.nav.clickPressable
import com.click.ui.components.TactileCard
import com.click.ui.components.TactileCardVariant
import com.click.ui.components.TactileFab
import com.click.ui.components.TactileFabVariant
import com.click.ui.rememberAppLocale
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickText
import com.click.ui.theme.SwitzerFamily

/**
 * Permissions Center: full visibility and control over all capabilities the app needs.
 *
 * Each permission is justified, status is live-inspected from the Android OS,
 * and deep links open the exact platform settings page.
 */
@Composable
fun PermissionsCenterScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val locale = rememberAppLocale()

    val notificationManager = remember {
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    }
    val alarmManager = remember {
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    }
    val powerManager = remember {
        context.getSystemService(Context.POWER_SERVICE) as PowerManager
    }

    val notificationsGranted = remember {
        NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
    val exactAlarmsGranted = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else true
    }
    val batteryOptimizationsIgnored = remember {
        powerManager.isIgnoringBatteryOptimizations(context.packageName)
    }
    val dndAccessGranted = remember {
        notificationManager.isNotificationPolicyAccessGranted
    }
    val mediaAudioGranted = remember {
        com.click.alarm.AlarmCheckers.readMediaAudioGranted(context)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ClickColors.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Click.Space.screenPad),
    ) {
        // Header with Back button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            TactileFab(
                onClick = onNavigateBack,
                variant = TactileFabVariant.Surface,
                size = 40.dp,
                contentDescription = "Back",
            ) {
                ClickIcon(
                    imageVector = SolarIcons.ChevronLeft,
                    contentDescription = null,
                    size = 20.dp,
                    tint = ClickColors.text,
                    autoMirror = true,
                )
            }

            Column {
                ClickText(
                    text = stringResource(R.string.permissions_center_title),
                    type = Click.Typography.sectionTitle,
                    isHeading = true,
                )
                ClickText(
                    text = "System capabilities & horological guarantees",
                    type = Click.Typography.captionUpper,
                    color = ClickColors.textSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Subtitle banner card
        TactileCard(
            variant = TactileCardVariant.Recessed,
            modifier = Modifier.fillMaxWidth(),
        ) {
            ClickText(
                text = stringResource(R.string.permissions_center_subtitle),
                type = Click.Typography.body,
                color = ClickColors.textSecondary,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SECTION: Critical Firing Alerts
        SectionTitle(title = "CRITICAL ALERT CAPABILITIES")

        PermissionItemCard(
            title = "Exact Alarms (SCHEDULE_EXACT_ALARM)",
            justification = "Guarantees alarms wake the device down to the exact millisecond, bypassing Doze mode.",
            isGranted = exactAlarmsGranted,
            isRestrictedPolicy = false,
            onManage = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                    context.startActivity(intent)
                }
            },
        )

        Spacer(modifier = Modifier.height(10.dp))

        PermissionItemCard(
            title = "Notifications (POST_NOTIFICATIONS)",
            justification = "Required to display active countdowns, firing alarm alerts, and persistent timer heads-up.",
            isGranted = notificationsGranted,
            isRestrictedPolicy = false,
            onManage = {
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                }
                context.startActivity(intent)
            },
        )

        Spacer(modifier = Modifier.height(10.dp))

        PermissionItemCard(
            title = "Battery Unrestricted (IGNORE_BATTERY_OPTIMIZATIONS)",
            justification = "Prevents aggressive OEM battery management and Android Doze from delaying background ringers.",
            isGranted = batteryOptimizationsIgnored,
            isRestrictedPolicy = false,
            onManage = {
                val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                context.startActivity(intent)
            },
        )

        Spacer(modifier = Modifier.height(16.dp))

        // SECTION: Audio & Interruptions
        SectionTitle(title = "AUDIO & INTERRUPTION CONTROL")

        PermissionItemCard(
            title = "Do Not Disturb Override (ACCESS_NOTIFICATION_POLICY)",
            justification = "Allows emergency horological wake alarms to pierce through active Do Not Disturb quiet hours.",
            isGranted = dndAccessGranted,
            isRestrictedPolicy = false,
            onManage = {
                val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                context.startActivity(intent)
            },
        )

        Spacer(modifier = Modifier.height(10.dp))

        PermissionItemCard(
            title = "Audio Media Access (READ_MEDIA_AUDIO)",
            justification = "Allows browsing and selecting custom music tracks and audio files stored on device storage.",
            isGranted = mediaAudioGranted,
            isRestrictedPolicy = false,
            onManage = {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:${context.packageName}")
                }
                context.startActivity(intent)
            },
        )

        Spacer(modifier = Modifier.height(16.dp))

        // SECTION: Core Background Services
        SectionTitle(title = "AUTOMATIC BACKGROUND GUARANTEES")

        TactileCard(
            variant = TactileCardVariant.Standard,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PermanentGrantRow(
                    name = "Full-Screen Alert (USE_FULL_SCREEN_INTENT)",
                    detail = "Fires full-screen ringing UI immediately when screen is locked.",
                )
                PermanentGrantRow(
                    name = "Boot Reschedule (RECEIVE_BOOT_COMPLETED)",
                    detail = "Restores all pending alarms immediately after phone reboots.",
                )
                PermanentGrantRow(
                    name = "Vibration & Audio (VIBRATE, MODIFY_AUDIO_SETTINGS)",
                    detail = "Drives custom tactile motors and alarm volume ramp-up.",
                )
                PermanentGrantRow(
                    name = "CPU Wake Lock (WAKE_LOCK)",
                    detail = "Prevents device processor from sleeping during broadcast dispatch.",
                )
                PermanentGrantRow(
                    name = "Foreground Service (FOREGROUND_SERVICE_MEDIA_PLAYBACK)",
                    detail = "Maintains audio playback and ringer service active during Doze.",
                )
                PermanentGrantRow(
                    name = "Lockscreen Presentation (showWhenLocked & turnScreenOn)",
                    detail = "Modern API 27+ window flags replacing deprecated DISABLE_KEYGUARD.",
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SECTION: Google Play Policy Declarations
        SectionTitle(title = "GOOGLE PLAY POLICY DECLARATIONS")

        TactileCard(
            variant = TactileCardVariant.Recessed,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ClickText(
                    text = "Exact Alarms (USE_EXACT_ALARM vs SCHEDULE_EXACT_ALARM)",
                    type = Click.Typography.cardHeader,
                )
                ClickText(
                    text = "Google Play restricts USE_EXACT_ALARM exclusively to Clock and Timer apps whose core functionality depends on exact alarms. Click qualifies for USE_EXACT_ALARM declaration. SCHEDULE_EXACT_ALARM is also supported for user-controlled permission toggle on Android 13+.",
                    type = Click.Typography.body,
                    color = ClickColors.textSecondary,
                )

                Spacer(modifier = Modifier.height(4.dp))

                ClickText(
                    text = "Full-Screen Intent (USE_FULL_SCREEN_INTENT)",
                    type = Click.Typography.cardHeader,
                )
                ClickText(
                    text = "Starting with Android 14, Play Console requires declaration of core app category. Clock qualifies as an alarm app, allowing immediate full-screen ringer display over keyguard.",
                    type = Click.Typography.body,
                    color = ClickColors.textSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SECTION: Excluded Capabilities
        SectionTitle(title = "EXCLUDED & PROTECTED CAPABILITIES")

        TactileCard(
            variant = TactileCardVariant.Standard,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PermanentGrantRow(
                    name = "SYSTEM_ALERT_WINDOW (Not Requested)",
                    detail = "Excluded. Modern Full-Screen Intents are used instead of drawing over other apps.",
                )
                PermanentGrantRow(
                    name = "MANAGE_EXTERNAL_STORAGE (Not Requested)",
                    detail = "Excluded. Scoped Storage Access Framework (SAF) provides privacy-safe audio selection.",
                )
                PermanentGrantRow(
                    name = "WRITE_SETTINGS (Not Requested)",
                    detail = "Excluded. Local USAGE_ALARM stream attributes are used without altering global settings.",
                )
                PermanentGrantRow(
                    name = "LOCATION / GPS (Not Requested)",
                    detail = "Excluded. World clock relies on java.time ZoneId dataset and device timezone.",
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun SectionTitle(title: String) {
    ClickText(
        text = title,
        type = Click.Typography.captionUpper,
        color = ClickColors.accent,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun PermissionItemCard(
    title: String,
    justification: String,
    isGranted: Boolean,
    isRestrictedPolicy: Boolean,
    onManage: () -> Unit,
) {
    val isDark = ClickColors.isDark
    TactileCard(
        variant = TactileCardVariant.Standard,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ClickText(
                    text = title,
                    type = Click.Typography.cardHeader,
                    modifier = Modifier.weight(1f),
                )

                // Status Badge
                StatusBadge(isGranted = isGranted)
            }

            ClickText(
                text = justification,
                type = Click.Typography.body,
                color = ClickColors.textSecondary,
            )

            // Deep link action row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .clickPressable(
                        clickLabel = "Manage $title",
                        onClick = onManage,
                    )
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ClickText(
                    text = if (isGranted) "Review system settings" else "Grant permission in system settings",
                    type = Click.Typography.body,
                    color = if (isGranted) ClickColors.textSecondary else ClickColors.accent,
                )
                ClickText(
                    text = "›",
                    type = Click.Typography.cardHeader,
                    color = ClickColors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun StatusBadge(isGranted: Boolean) {
    val badgeBg = if (isGranted) {
        Click.Accent.neonLime.copy(alpha = 0.15f)
    } else {
        Click.Accent.vermilion.copy(alpha = 0.15f)
    }
    val badgeText = if (isGranted) Click.Accent.neonLime else Click.Accent.vermilion
    val label = if (isGranted) "GRANTED" else "REQUIRED"

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(badgeBg)
            .border(1.dp, badgeText.copy(alpha = 0.35f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 3.dp),
    ) {
        BasicText(
            text = label,
            style = TextStyle(
                fontFamily = SwitzerFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = badgeText,
                letterSpacing = 0.5.sp,
            ),
        )
    }
}

@Composable
private fun PermanentGrantRow(name: String, detail: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ClickText(
                text = name,
                type = Click.Typography.body,
                modifier = Modifier.weight(1f),
            )
            StatusBadge(isGranted = true)
        }
        ClickText(
            text = detail,
            type = Click.Typography.captionUpper.copy(size = 11.sp),
            color = ClickColors.textSecondary,
        )
    }
}
