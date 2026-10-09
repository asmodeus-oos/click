package com.click.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.click.BuildConfig
import com.click.R
import com.click.icon.ClickIcon
import com.click.icon.SolarIcons
import com.click.nav.clickPressable
import com.click.ui.components.ClickDialog
import com.click.ui.components.ClickDiscButton
import com.click.ui.components.ClickSegmented
import com.click.ui.components.TactileCard
import com.click.ui.components.TactileCardVariant
import com.click.ui.components.TactileSwitch
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickFx
import com.click.ui.theme.ClickText
import com.click.ui.theme.FxPrefs
import com.click.ui.theme.GeistMonoFamily
import com.click.ui.theme.LocalAppFontFamily
import com.click.ui.theme.SwitzerFamily
import com.click.ui.theme.ThemePrefs
import com.click.ui.theme.readMonetAccent

/**
 * Compact Tactile Settings (Pinterest Neu-Minimalism):
 * - Sticky navigation header with instant back button and animated Sun/Moon toggle
 * - Consolidated compact bento tiles (Appearance, Accent Color, Typography, Audio, Alarms, System)
 * - Accent Color customization (Presets, Rainbow Hue Spectrum Slider, Custom HEX input)
 * - Typography engine (App Font Geist, Android System Font, Custom TTF/OTF from device storage)
 * - Centered, balanced About & Licenses card with authentic badge pills
 * - Zero Material, zero blur/frosted glass, 100% solid tactile horology
 */
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onOpenPermissions: () -> Unit = {},
    onOpenPrimitivesDemo: () -> Unit = {},
    onOpenBedtime: () -> Unit = {},
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle(initialValue = viewModel.themeMode.value)
    val monetEnabled by viewModel.monetEnabled.collectAsStateWithLifecycle()
    val accentColorHex by viewModel.accentColorHex.collectAsStateWithLifecycle()
    val fontMode by viewModel.fontMode.collectAsStateWithLifecycle()
    val customFontName by viewModel.customFontName.collectAsStateWithLifecycle()

    val use24h by viewModel.use24h.collectAsStateWithLifecycle()
    val showMs by viewModel.showMs.collectAsStateWithLifecycle()
    val singleTimer by viewModel.singleTimer.collectAsStateWithLifecycle()
    val defaultSnooze by viewModel.defaultSnooze.collectAsStateWithLifecycle()

    var sounds by remember { mutableStateOf(FxPrefs.soundsEnabled(context)) }
    var hapticsEnabled by remember { mutableStateOf(FxPrefs.hapticsEnabled(context)) }
    val isDark = themeMode == "dark"
    val monetSystemColor = remember(context) { readMonetAccent(context) }

    val backupStatus by viewModel.backupStatus.collectAsStateWithLifecycle()
    var showImportDialog by remember { mutableStateOf(false) }

    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null) {
                val displayName = queryFileName(context, uri) ?: "custom_font.ttf"
                viewModel.importCustomFont(uri, displayName)
            }
        },
    )

    LaunchedEffect(backupStatus) {
        backupStatus?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearBackupStatus()
        }
    }

    // Color presets
    val colorPresets = remember {
        listOf(
            "#FF5500" to "Vermilion",
            "#FF9900" to "Amber",
            "#CCFF00" to "Neon Lime",
            "#00E5FF" to "Cyan",
            "#8A3FFC" to "Royal Violet",
            "#FF2D55" to "Precision Rose",
            "#00E676" to "Emerald",
            "#8E95A2" to "Slate",
        )
    }

    var previewAccentHex by remember(accentColorHex) { mutableStateOf(accentColorHex) }
    LaunchedEffect(accentColorHex) {
        previewAccentHex = accentColorHex
    }

    val currentAccentColor = remember(previewAccentHex) {
        ThemePrefs.parseColorOrNull(previewAccentHex) ?: Click.Accent.vermilion
    }
    val currentHue = remember(currentAccentColor) {
        colorToHue(currentAccentColor)
    }

    var hexInputText by remember(previewAccentHex) {
        mutableStateOf(previewAccentHex.removePrefix("#").uppercase())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ClickColors.background)
            .statusBarsPadding(),
    ) {
        // ── Sticky Top Header (Back Button & Title) ─────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Click.Space.screenPad, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ClickDiscButton(
                size = 40.dp,
                onClick = onNavigateBack,
                clickLabel = "Back",
            ) {
                ClickIcon(
                    imageVector = SolarIcons.ChevronLeft,
                    contentDescription = "Back",
                    size = 20.dp,
                    tint = ClickColors.text,
                    autoMirror = true,
                )
            }

            ClickText(
                text = stringResource(R.string.set_settings),
                type = Click.Typography.sectionTitle,
                isHeading = true,
            )
        }

        // ── Scrollable Compact Content ─────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Click.Space.screenPad),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // ── Appearance & Display ───────────────────────────────────
            SettingSectionHeader(
                title = stringResource(R.string.set_appearance),
                icon = SolarIcons.Sun,
            )
            TactileCard(
                modifier = Modifier.fillMaxWidth(),
                variant = TactileCardVariant.Standard,
                contentPadding = 16.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Segmented Theme Switcher
                    ClickSegmented(
                        options = listOf(
                            stringResource(R.string.set_theme_light),
                            stringResource(R.string.set_theme_dark),
                        ),
                        selected = if (isDark) 1 else 0,
                        onSelect = { index ->
                            viewModel.setTheme(if (index == 1) "dark" else "light")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                    )

                    SettingDivider()

                    // 24-Hour International Time
                    SettingToggleRow(
                        title = stringResource(R.string.set_24h),
                        subtitle = "International 24-hour time format",
                        icon = SolarIcons.Clock,
                        checked = use24h,
                        onCheckedChange = { viewModel.setUse24h(it) },
                    )

                    SettingDivider()

                    // Hundredths Precision
                    SettingToggleRow(
                        title = stringResource(R.string.set_milliseconds),
                        subtitle = "Render .01s on stopwatch and lap splits",
                        icon = SolarIcons.Stopwatch,
                        checked = showMs,
                        onCheckedChange = { viewModel.setShowMs(it) },
                    )
                }
            }

            // ── Accent Color & Horological Tint ────────────────────────
            SettingSectionHeader(
                title = "ACCENT COLOR & TINT",
                icon = SolarIcons.Edit,
            )
            TactileCard(
                modifier = Modifier.fillMaxWidth(),
                variant = TactileCardVariant.Standard,
                contentPadding = 16.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Horological Presets Swatches
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ClickText(
                            text = "HOROLOGICAL PRESETS",
                            type = Click.Typography.captionUpper.copy(size = 11.sp),
                            color = ClickColors.textSecondary,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            colorPresets.forEach { (presetHex, presetName) ->
                                val isSelected = accentColorHex.equals(presetHex, ignoreCase = true)
                                val presetColor = ThemePrefs.parseColorOrNull(presetHex) ?: Click.Accent.vermilion

                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) ClickColors.surfaceElevated else ClickColors.surfaceRecessed
                                        )
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) presetColor else ClickColors.hairline,
                                            shape = CircleShape,
                                        )
                                        .clickPressable(
                                            clickLabel = presetName,
                                            onClick = {
                                                ClickFx.perform(haptics, Click.Feedback.SNAP)
                                                previewAccentHex = presetHex
                                                viewModel.setAccentColorHex(presetHex)
                                            },
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(if (isSelected) 18.dp else 22.dp)
                                            .clip(CircleShape)
                                            .background(presetColor),
                                    )
                                }
                            }
                        }
                    }

                    SettingDivider()

                    // Continuous Hue Rainbow Color Picker Bar (Buttery smooth 120fps)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ClickText(
                                text = "SPECTRUM COLOR PICKER",
                                type = Click.Typography.captionUpper.copy(size = 11.sp),
                                color = ClickColors.textSecondary,
                            )
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(currentAccentColor)
                                    .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                            )
                        }

                        HueColorSlider(
                            currentHue = currentHue,
                            onHuePreview = { newHue ->
                                val newHex = hueToHex(newHue)
                                previewAccentHex = newHex
                            },
                            onHueCommit = { newHue ->
                                val newHex = hueToHex(newHue)
                                previewAccentHex = newHex
                                viewModel.setAccentColorHex(newHex)
                            },
                        )
                    }

                    SettingDivider()

                    // Custom HEX Code Input
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ClickText(
                            text = "CUSTOM HEX CODE",
                            type = Click.Typography.captionUpper.copy(size = 11.sp),
                            color = ClickColors.textSecondary,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // # Prefix badge + input box
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(Click.Radius.sub))
                                    .background(ClickColors.surfaceRecessed)
                                    .border(1.dp, ClickColors.hairline, RoundedCornerShape(Click.Radius.sub))
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                ClickText(
                                    text = "#",
                                    type = Click.Typography.cardHeader,
                                    color = ClickColors.textSecondary,
                                )

                                BasicTextField(
                                    value = hexInputText,
                                    onValueChange = { input ->
                                        val clean = input.filter { it.isLetterOrDigit() }.take(6).uppercase()
                                        hexInputText = clean
                                    },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = ClickColors.text,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.sp,
                                    ),
                                    cursorBrush = SolidColor(ClickColors.accent),
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Characters,
                                        imeAction = ImeAction.Done,
                                    ),
                                )

                                val previewParsed = ThemePrefs.parseColorOrNull(hexInputText)
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(previewParsed ?: Color.Transparent)
                                        .border(
                                            1.dp,
                                            if (previewParsed != null) Color.White.copy(alpha = 0.3f) else Color.Transparent,
                                            CircleShape,
                                        ),
                                )
                            }

                            // Apply button
                            val isValidHex = hexInputText.length == 6 && ThemePrefs.parseColorOrNull(hexInputText) != null
                            Box(
                                modifier = Modifier
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(Click.Radius.pill))
                                    .background(
                                        if (isValidHex) ClickColors.accent else ClickColors.surfaceRecessed
                                    )
                                    .then(
                                        if (isValidHex) Modifier
                                        else Modifier.border(1.dp, ClickColors.hairline, RoundedCornerShape(Click.Radius.pill))
                                    )
                                    .clickPressable(
                                        clickLabel = "Apply hex",
                                        onClick = {
                                            if (isValidHex) {
                                                ClickFx.perform(haptics, Click.Feedback.COMMIT)
                                                viewModel.setAccentColorHex("#$hexInputText")
                                                Toast.makeText(context, "Accent applied: #$hexInputText", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                    )
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                ClickText(
                                    text = "APPLY",
                                    type = Click.Typography.captionUpper,
                                    color = if (isValidHex) ClickColors.onAccent else ClickColors.textTertiary,
                                )
                            }
                        }
                    }

                    SettingDivider()

                    // Monet System Accent Override
                    SettingRow(
                        title = "Dynamic Monet Accent",
                        subtitle = if (monetSystemColor != null) {
                            "Android wallpaper-derived palette (API 31+)"
                        } else {
                            "Unavailable on this Android build"
                        },
                        icon = SolarIcons.Settings,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (monetSystemColor != null) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(monetSystemColor)
                                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                                )
                            }

                            TactileSwitch(
                                checked = monetEnabled,
                                onCheckedChange = { viewModel.setMonetEnabled(it) },
                                enabled = monetSystemColor != null,
                            )
                        }
                    }
                }
            }

            // ── Typography & Font Engine ───────────────────────────────
            SettingSectionHeader(
                title = "TYPOGRAPHY & FONTS",
                icon = SolarIcons.Edit,
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Option 1: App Font Card (Switzer & Geist)
                val isAppSelected = fontMode == "app"
                TactileCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickPressable(
                            clickLabel = "Select App Font",
                            onClick = {
                                ClickFx.perform(haptics, Click.Feedback.SNAP)
                                viewModel.setFontMode("app")
                            },
                        ),
                    variant = TactileCardVariant.Standard,
                    contentPadding = 14.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            // Radio indicator
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(if (isAppSelected) ClickColors.accent else ClickColors.surfaceRecessed)
                                    .border(
                                        width = if (isAppSelected) 0.dp else 1.5.dp,
                                        color = if (isAppSelected) Color.Transparent else ClickColors.hairline,
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isAppSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(ClickColors.onAccent),
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ClickText(
                                    text = "GEIST & SWITZER",
                                    type = Click.Typography.cardHeader,
                                    color = ClickColors.text,
                                )
                                ClickText(
                                    text = "Swiss neo-grotesque horology with tabular numbers",
                                    type = Click.Typography.body.copy(size = 12.sp),
                                    color = ClickColors.textSecondary,
                                )
                            }
                        }

                        // Sample badge in App font
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(Click.Radius.pill))
                                .background(if (isAppSelected) ClickColors.accent.copy(alpha = 0.15f) else ClickColors.surfaceRecessed)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            ClickText(
                                text = "12:00",
                                type = Click.Typography.captionUpper.copy(
                                    size = 12.sp,
                                    weight = if (isAppSelected) 700 else 500,
                                ),
                                color = if (isAppSelected) ClickColors.accent else ClickColors.textSecondary,
                                tabular = true,
                            )
                        }
                    }
                }

                // Option 2: System Font Card
                val isSystemSelected = fontMode == "system"
                TactileCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickPressable(
                            clickLabel = "Select System Font",
                            onClick = {
                                ClickFx.perform(haptics, Click.Feedback.SNAP)
                                viewModel.setFontMode("system")
                            },
                        ),
                    variant = TactileCardVariant.Standard,
                    contentPadding = 14.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            // Radio indicator
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(if (isSystemSelected) ClickColors.accent else ClickColors.surfaceRecessed)
                                    .border(
                                        width = if (isSystemSelected) 0.dp else 1.5.dp,
                                        color = if (isSystemSelected) Color.Transparent else ClickColors.hairline,
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isSystemSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(ClickColors.onAccent),
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ClickText(
                                    text = "SYSTEM DEFAULT",
                                    type = Click.Typography.cardHeader,
                                    color = ClickColors.text,
                                )
                                ClickText(
                                    text = "Android device default sans-serif font family",
                                    type = Click.Typography.body.copy(size = 12.sp),
                                    color = ClickColors.textSecondary,
                                )
                            }
                        }

                        // Sample badge in System font
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(Click.Radius.pill))
                                .background(if (isSystemSelected) ClickColors.accent.copy(alpha = 0.15f) else ClickColors.surfaceRecessed)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            BasicText(
                                text = "12:00",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSystemSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSystemSelected) ClickColors.accent else ClickColors.textSecondary,
                                ),
                            )
                        }
                    }
                }

                // Option 3: Custom TTF/OTF File Card
                val isCustomSelected = fontMode == "custom"
                TactileCard(
                    modifier = Modifier.fillMaxWidth(),
                    variant = TactileCardVariant.Standard,
                    contentPadding = 14.dp,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickPressable(
                                    clickLabel = "Select Custom Font",
                                    onClick = {
                                        ClickFx.perform(haptics, Click.Feedback.SNAP)
                                        viewModel.setFontMode("custom")
                                    },
                                ),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                // Radio indicator
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(if (isCustomSelected) ClickColors.accent else ClickColors.surfaceRecessed)
                                        .border(
                                            width = if (isCustomSelected) 0.dp else 1.5.dp,
                                            color = if (isCustomSelected) Color.Transparent else ClickColors.hairline,
                                            shape = CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (isCustomSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(ClickColors.onAccent),
                                        )
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    ClickText(
                                        text = "CUSTOM TYPEFACE",
                                        type = Click.Typography.cardHeader,
                                        color = ClickColors.text,
                                    )
                                    ClickText(
                                        text = customFontName?.let { "Active: $it" } ?: "Supports TrueType (.ttf) and OpenType (.otf)",
                                        type = Click.Typography.body.copy(size = 12.sp),
                                        color = if (customFontName != null) ClickColors.accent else ClickColors.textSecondary,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        SettingDivider()

                        // File action button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ClickText(
                                text = if (customFontName != null) "Imported font in use" else "Select font from phone storage",
                                type = Click.Typography.body.copy(size = 11.5.sp),
                                color = ClickColors.textTertiary,
                            )

                            Box(
                                modifier = Modifier
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(Click.Radius.pill))
                                    .background(ClickColors.surfaceRecessed)
                                    .border(1.dp, ClickColors.hairline, RoundedCornerShape(Click.Radius.pill))
                                    .clickPressable(
                                        clickLabel = "Select TTF file",
                                        onClick = {
                                            ClickFx.perform(haptics, Click.Feedback.COMMIT)
                                            fontPickerLauncher.launch(arrayOf("*/*"))
                                        },
                                    )
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    ClickIcon(
                                        imageVector = SolarIcons.Add,
                                        contentDescription = null,
                                        size = 14.dp,
                                        tint = ClickColors.accent,
                                    )
                                    ClickText(
                                        text = if (customFontName != null) "REPLACE .TTF" else "IMPORT .TTF",
                                        type = Click.Typography.captionUpper.copy(size = 10.sp),
                                        color = ClickColors.text,
                                    )
                                }
                            }
                        }
                    }
                }

                // Live Horological Specimen Verification Card
                TactileCard(
                    variant = TactileCardVariant.Recessed,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = 14.dp,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ClickText(
                            text = "HOROLOGICAL SPECIMEN",
                            type = Click.Typography.captionUpper.copy(size = 10.sp),
                            color = ClickColors.textTertiary,
                        )

                        ClickText(
                            text = "12:34:56",
                            type = Click.Typography.heroClock.copy(size = 38.sp),
                            color = ClickColors.accent,
                            tabular = true,
                        )

                        BasicText(
                            text = "0 1 2 3 4 5 6 7 8 9",
                            style = TextStyle(
                                fontFamily = LocalAppFontFamily.current,
                                fontSize = 13.sp,
                                letterSpacing = 2.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ClickColors.textSecondary,
                                fontFeatureSettings = Click.Typography.TNUM_FEATURE,
                            ),
                        )

                        val activeFontLabel = when (fontMode) {
                            "system" -> "DEVICE SYSTEM SANS-SERIF"
                            "custom" -> (customFontName?.uppercase() ?: "CUSTOM TTF")
                            else -> "GEIST / SWITZER PRECISION SWISS"
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(Click.Radius.pill))
                                .background(ClickColors.surfaceCard)
                                .border(1.dp, ClickColors.hairline, RoundedCornerShape(Click.Radius.pill))
                                .padding(horizontal = 10.dp, vertical = 3.dp),
                        ) {
                            ClickText(
                                text = "ACTIVE: $activeFontLabel",
                                type = Click.Typography.captionUpper.copy(size = 9.sp),
                                color = ClickColors.textSecondary,
                            )
                        }
                    }
                }
            }

            // ── Audio & Tactile Feedback ───────────────────────────────
            SettingSectionHeader(
                title = "AUDIO & HAPTICS",
                icon = SolarIcons.Volume,
            )
            TactileCard(
                modifier = Modifier.fillMaxWidth(),
                variant = TactileCardVariant.Standard,
                contentPadding = 16.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SettingToggleRow(
                        title = stringResource(R.string.set_ui_sounds),
                        subtitle = "Acoustic ticks on buttons & wheel scrolling",
                        icon = SolarIcons.Volume,
                        checked = sounds,
                        onCheckedChange = {
                            sounds = it
                            FxPrefs.setSounds(context, it)
                        },
                    )

                    SettingDivider()

                    SettingToggleRow(
                        title = stringResource(R.string.set_haptics),
                        subtitle = "Physical detent feedback on dials and toggles",
                        icon = SolarIcons.Vibration,
                        checked = hapticsEnabled,
                        onCheckedChange = {
                            hapticsEnabled = it
                            FxPrefs.setHaptics(context, it)
                        },
                    )
                }
            }

            // ── Timing & Alarms ────────────────────────────────────────
            SettingSectionHeader(
                title = "TIMING & ALARMS",
                icon = SolarIcons.Alarm,
            )
            TactileCard(
                modifier = Modifier.fillMaxWidth(),
                variant = TactileCardVariant.Standard,
                contentPadding = 16.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SettingToggleRow(
                        title = stringResource(R.string.set_single_timer),
                        subtitle = "Limit active timers to one at a time",
                        icon = SolarIcons.Hourglass,
                        checked = singleTimer,
                        onCheckedChange = { viewModel.setSingleTimer(it) },
                    )

                    SettingDivider()

                    // Default Snooze Pills
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(ClickColors.surfaceRecessed),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    ClickIcon(
                                        imageVector = SolarIcons.Snooze,
                                        contentDescription = null,
                                        size = 18.dp,
                                        tint = ClickColors.textSecondary,
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    ClickText(
                                        text = stringResource(R.string.set_default_snooze),
                                        type = Click.Typography.cardHeader,
                                        color = ClickColors.text,
                                    )
                                    ClickText(
                                        text = "Initial interval for alarm snooze",
                                        type = Click.Typography.body.copy(size = 13.sp),
                                        color = ClickColors.textTertiary,
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(Click.Radius.pill))
                                    .background(ClickColors.accent.copy(alpha = 0.14f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                ClickText(
                                    text = "$defaultSnooze MIN",
                                    type = Click.Typography.captionUpper,
                                    color = ClickColors.accent,
                                    tabular = true,
                                )
                            }
                        }

                        // Snooze Interval Selection Pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(5, 10, 15, 20, 30).forEach { mins ->
                                val isSelected = defaultSnooze == mins
                                val shape = RoundedCornerShape(Click.Radius.pill)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp)
                                        .clip(shape)
                                        .background(
                                            if (isSelected) ClickColors.accent else ClickColors.surfaceRecessed,
                                            shape,
                                        )
                                        .then(
                                            if (isSelected) Modifier
                                            else Modifier.border(1.dp, ClickColors.hairline, shape)
                                        )
                                        .clickPressable(
                                            clickLabel = "$mins min snooze",
                                            onClick = { viewModel.setDefaultSnooze(mins) },
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    ClickText(
                                        text = "${mins}m",
                                        type = Click.Typography.captionUpper,
                                        color = if (isSelected) ClickColors.onAccent else ClickColors.textSecondary,
                                        tabular = true,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── System & Diagnostics ───────────────────────────────────
            SettingSectionHeader(
                title = stringResource(R.string.set_system),
                icon = SolarIcons.Shield,
            )
            TactileCard(
                modifier = Modifier.fillMaxWidth(),
                variant = TactileCardVariant.Standard,
                contentPadding = 16.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SettingNavigationRow(
                        title = stringResource(R.string.set_permissions),
                        subtitle = "Live status, justifications, and deep links",
                        icon = SolarIcons.Shield,
                        badge = "INSPECT",
                        onClick = onOpenPermissions,
                    )

                    SettingDivider()

                    SettingNavigationRow(
                        title = stringResource(R.string.set_notifications),
                        subtitle = "Configure system heads-up and DND bypass",
                        icon = SolarIcons.Bell,
                        onClick = {
                            context.startActivity(
                                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                },
                            )
                        },
                    )

                    SettingDivider()

                    SettingNavigationRow(
                        title = "Bedtime & Sleep Mode",
                        subtitle = "Sleep schedule, 24h chrono-dial, DND, and Sunrise alarm",
                        icon = SolarIcons.Moon,
                        badge = "SLEEP",
                        onClick = onOpenBedtime,
                    )

                    SettingDivider()

                    SettingNavigationRow(
                        title = stringResource(R.string.set_exact_alarms),
                        subtitle = "Ensure Android never defers or batches alarms",
                        icon = SolarIcons.Alarm,
                        onClick = {
                            context.startActivity(
                                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = "package:${context.packageName}".toUri()
                                },
                            )
                        },
                    )

                    SettingDivider()

                    SettingNavigationRow(
                        title = "Primitives Playground",
                        subtitle = "Interactive tactile buttons and token demo",
                        icon = SolarIcons.Settings,
                        badge = "LAB",
                        onClick = onOpenPrimitivesDemo,
                    )

                    SettingDivider()

                    SettingNavigationRow(
                        title = "Export Backup",
                        subtitle = "Share versioned JSON backup of alarms and settings",
                        icon = SolarIcons.Share,
                        badge = "JSON",
                        onClick = { viewModel.exportAndShareBackup(context) },
                    )

                    SettingDivider()

                    SettingNavigationRow(
                        title = "Import Backup",
                        subtitle = "Restore alarms and settings from JSON payload",
                        icon = SolarIcons.Add,
                        badge = "RESTORE",
                        onClick = { showImportDialog = true },
                    )
                }
            }

            // ── Detailed Horological Caseback / About Section ──────────────
            SettingSectionHeader(
                title = stringResource(R.string.set_about),
                icon = SolarIcons.Clock,
            )
            TactileCard(
                modifier = Modifier.fillMaxWidth(),
                variant = TactileCardVariant.Standard,
                contentPadding = 18.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // 1. Horological Brand & Chronometry Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(ClickColors.surfaceRecessed)
                                    .border(
                                        width = 1.dp,
                                        brush = Brush.verticalGradient(
                                            listOf(
                                                if (ClickColors.isDark) Color.White.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.85f),
                                                Color.Transparent,
                                            ),
                                        ),
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_click_clock),
                                    contentDescription = "Click Brand Emblem",
                                    colorFilter = ColorFilter.tint(ClickColors.accent),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ClickText(
                                    text = "CLICK",
                                    type = Click.Typography.cardHeader,
                                    color = ClickColors.text,
                                    isHeading = true,
                                )
                                ClickText(
                                    text = "Precision Horology & Chronometry Suite",
                                    type = Click.Typography.captionUpper.copy(size = 10.sp),
                                    color = ClickColors.textSecondary,
                                )
                            }
                        }

                        // Version Capsule
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(Click.Radius.pill))
                                .background(ClickColors.surfaceRecessed)
                                .border(1.dp, ClickColors.hairline, RoundedCornerShape(Click.Radius.pill))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            ClickText(
                                text = "v${BuildConfig.VERSION_NAME}",
                                type = Click.Typography.captionUpper.copy(size = 11.sp),
                                color = ClickColors.accent,
                                tabular = true,
                            )
                        }
                    }

                    // 2. Lead Architect & Master Craftsman Spotlight (Redesigned from scratch)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Click.Radius.card))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        ClickColors.surfaceRecessed,
                                        ClickColors.surfaceRecessed.copy(alpha = 0.65f),
                                    ),
                                ),
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    listOf(
                                        ClickColors.accent.copy(alpha = 0.35f),
                                        Color.Transparent,
                                    ),
                                ),
                                shape = RoundedCornerShape(Click.Radius.card),
                            )
                            .padding(18.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            // Header Row: Monogram Seal + Title + Clickable Handle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                // Horological Craftsman Seal
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(ClickColors.surface)
                                        .border(
                                            width = 1.5.dp,
                                            brush = Brush.sweepGradient(
                                                listOf(
                                                    ClickColors.accent,
                                                    ClickColors.accentGlow,
                                                    ClickColors.accent,
                                                ),
                                            ),
                                            shape = CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    ClickText(
                                        text = "ME",
                                        type = Click.Typography.headline.copy(size = 18.sp),
                                        color = ClickColors.accent,
                                        fontFamily = SwitzerFamily,
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(ClickColors.accent),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        ClickText(
                                            text = "LEAD ARCHITECT & CRAFTSMAN",
                                            type = Click.Typography.captionUpper.copy(size = 9.5.sp),
                                            color = ClickColors.accent,
                                        )
                                    }
                                    ClickText(
                                        text = "Dr. Mohamed Elsayed",
                                        type = Click.Typography.sectionTitle.copy(size = 17.sp),
                                        color = ClickColors.text,
                                        isHeading = true,
                                    )
                                }

                                // Interactive GitHub Profile Pill
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(Click.Radius.pill))
                                        .background(ClickColors.surface)
                                        .border(1.dp, ClickColors.hairline, RoundedCornerShape(Click.Radius.pill))
                                        .clickable {
                                            ClickFx.perform(haptics, Click.Feedback.SNAP)
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/asmodeus-oos"))
                                            context.startActivity(intent)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    ClickText(
                                        text = "@asmodeus-oos",
                                        type = Click.Typography.captionUpper.copy(size = 10.sp),
                                        fontFamily = GeistMonoFamily,
                                        color = ClickColors.textSecondary,
                                    )
                                }
                            }

                            // Horological Philosophy Statement
                            ClickText(
                                text = "Conceived and hand-engineered with bespoke tactile physics, deterministic chronometry, zero analytics or telemetry, and uncompromised Jetpack Compose Foundation primitives.",
                                type = Click.Typography.body.copy(size = 12.5.sp),
                                color = ClickColors.textSecondary,
                            )

                            // Horological Engineering Badges
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                val badges = listOf("Tactile Physics", "100% Foundation", "Zero Telemetry")
                                badges.forEach { badge ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(Click.Radius.pill))
                                            .background(ClickColors.surface)
                                            .border(1.dp, ClickColors.hairline, RoundedCornerShape(Click.Radius.pill))
                                            .padding(horizontal = 9.dp, vertical = 4.dp),
                                    ) {
                                        ClickText(
                                            text = badge,
                                            type = Click.Typography.captionUpper.copy(size = 9.sp),
                                            color = ClickColors.textMuted,
                                        )
                                    }
                                }
                            }

                            // Interactive GitHub Repository Action Card
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(Click.Radius.compact))
                                    .background(ClickColors.surface)
                                    .border(1.dp, ClickColors.hairline, RoundedCornerShape(Click.Radius.compact))
                                    .clickable {
                                        ClickFx.perform(haptics, Click.Feedback.SNAP)
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/asmodeus-oos/click"))
                                        context.startActivity(intent)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    ClickText(
                                        text = "OPEN SOURCE REPOSITORY",
                                        type = Click.Typography.captionUpper.copy(size = 9.sp),
                                        color = ClickColors.textTertiary,
                                    )
                                    ClickText(
                                        text = "github.com/asmodeus-oos/click",
                                        type = Click.Typography.body.copy(size = 13.sp),
                                        fontFamily = GeistMonoFamily,
                                        color = ClickColors.accent,
                                    )
                                }
                                ClickIcon(
                                    imageVector = SolarIcons.ChevronRight,
                                    contentDescription = "Open repository",
                                    size = 16.dp,
                                    tint = ClickColors.textMuted,
                                )
                            }
                        }
                    }

                    // 3. Caliber Technical Specifications Grid (Detailed & Breathable)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ClickText(
                            text = "CALIBER SPECIFICATIONS",
                            type = Click.Typography.captionUpper.copy(size = 10.sp),
                            color = ClickColors.textTertiary,
                        )

                        AboutSpecRow(
                            label = "Caliber Version",
                            value = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                        )
                        AboutSpecRow(
                            label = "UI Architecture",
                            value = "100% Foundation (Zero Material)",
                        )
                        AboutSpecRow(
                            label = "Persistence",
                            value = "Offline SQLite & FastPrefs DataStore",
                        )
                        AboutSpecRow(
                            label = "Chronometry",
                            value = "RenderThread 120Hz Spring Physics",
                        )
                        AboutSpecRow(
                            label = "Telemetry & Privacy",
                            value = "Zero Trackers · No Internet Access",
                        )
                    }

                    SettingDivider()

                    // 4. Open Source & License Credits (Generously Spaced, No Crowding)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ClickText(
                                text = "Solar Icons: CC BY 4.0",
                                type = Click.Typography.captionUpper.copy(size = 10.sp),
                                color = ClickColors.textSecondary,
                            )
                            ClickText(
                                text = "Typography: SIL OFL 1.1",
                                type = Click.Typography.captionUpper.copy(size = 10.sp),
                                color = ClickColors.textSecondary,
                            )
                        }
                        ClickText(
                            text = "Independent Horological Craftsmanship",
                            type = Click.Typography.captionUpper.copy(size = 9.sp),
                            color = ClickColors.textTertiary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(Click.Space.screenPad * 3))
        }
    }

    if (showImportDialog) {
        ClickDialog(
            visible = true,
            onDismiss = { showImportDialog = false },
            title = "Import Backup",
            body = "Click will read the JSON backup payload from your clipboard and restore all validated alarms and preferences.",
            confirmLabel = "Restore",
            dismissLabel = "Cancel",
            onConfirm = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                val text = clipboard?.primaryClip?.getItemAt(0)?.text?.toString()
                if (!text.isNullOrBlank()) {
                    viewModel.importBackup(text)
                } else {
                    Toast.makeText(context, "Clipboard is empty. Copy a valid Click backup first.", Toast.LENGTH_SHORT).show()
                }
                showImportDialog = false
            },
        )
    }
}

/**
 * Continuous Hue rainbow gradient slider with buttery-smooth 120fps local tracking.
 * Thumb translation is computed on RenderThread via graphicsLayer with zero DataStore
 * thrashing during touch gestures. Writes to DataStore only upon finger release or tap.
 */
@Composable
private fun HueColorSlider(
    currentHue: Float,
    onHuePreview: (Float) -> Unit,
    onHueCommit: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    var widthPx by remember { mutableFloatStateOf(1f) }
    var isDragging by remember { mutableStateOf(false) }
    var localHue by remember { mutableFloatStateOf(currentHue) }

    LaunchedEffect(currentHue) {
        if (!isDragging) {
            localHue = currentHue
        }
    }

    val rainbowBrush = remember {
        Brush.horizontalGradient(
            listOf(
                Color.Red,
                Color.Yellow,
                Color.Green,
                Color.Cyan,
                Color.Blue,
                Color.Magenta,
                Color.Red,
            )
        )
    }

    val density = LocalDensity.current
    val thumbSizeDp = 28.dp
    val thumbSizePx = with(density) { thumbSizeDp.toPx() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .clip(RoundedCornerShape(Click.Radius.pill))
            .background(rainbowBrush)
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(Click.Radius.pill))
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val usableWidth = (widthPx - thumbSizePx).coerceAtLeast(1f)
                    val rawX = (offset.x - thumbSizePx / 2f).coerceIn(0f, usableWidth)
                    val fraction = (rawX / usableWidth).coerceIn(0f, 1f)
                    val hue = fraction * 360f
                    localHue = hue
                    ClickFx.perform(haptics, Click.Feedback.SNAP)
                    onHuePreview(hue)
                    onHueCommit(hue)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        val usableWidth = (widthPx - thumbSizePx).coerceAtLeast(1f)
                        val rawX = (offset.x - thumbSizePx / 2f).coerceIn(0f, usableWidth)
                        val fraction = (rawX / usableWidth).coerceIn(0f, 1f)
                        val hue = fraction * 360f
                        localHue = hue
                        onHuePreview(hue)
                    },
                    onDragEnd = {
                        isDragging = false
                        ClickFx.perform(haptics, Click.Feedback.SNAP)
                        onHueCommit(localHue)
                    },
                    onDragCancel = {
                        isDragging = false
                        onHueCommit(localHue)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val usableWidth = (widthPx - thumbSizePx).coerceAtLeast(1f)
                        val rawX = (change.position.x - thumbSizePx / 2f).coerceIn(0f, usableWidth)
                        val fraction = (rawX / usableWidth).coerceIn(0f, 1f)
                        val hue = fraction * 360f
                        localHue = hue
                        onHuePreview(hue)
                    },
                )
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        val usableWidth = (widthPx - thumbSizePx).coerceAtLeast(1f)
        val thumbOffsetFraction = (localHue / 360f).coerceIn(0f, 1f)

        Box(
            modifier = Modifier
                .graphicsLayer {
                    translationX = thumbOffsetFraction * usableWidth
                }
                .size(thumbSizeDp)
                .padding(2.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(2.dp, Color.Black.copy(alpha = 0.35f), CircleShape),
        )
    }
}

private fun colorToHue(color: Color): Float {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(color.toArgb(), hsv)
    return hsv[0]
}

private fun hueToHex(hue: Float): String {
    val rgb = android.graphics.Color.HSVToColor(floatArrayOf(hue.coerceIn(0f, 360f), 1f, 1f))
    return String.format("#%06X", 0xFFFFFF and rgb)
}

private fun queryFileName(context: Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex != -1 && cursor.moveToFirst()) {
                cursor.getString(nameIndex)
            } else null
        }
    }.getOrNull() ?: uri.lastPathSegment
}

@Composable
private fun AboutSpecRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(ClickColors.surfaceRecessed.copy(alpha = 0.5f))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ClickText(
            text = label,
            type = Click.Typography.body.copy(size = 11.sp),
            color = ClickColors.textSecondary,
        )
        Spacer(modifier = Modifier.width(8.dp))
        ClickText(
            text = value,
            type = Click.Typography.captionUpper.copy(size = 10.sp),
            fontFamily = GeistMonoFamily,
            color = ClickColors.text,
            align = TextAlign.End,
        )
    }
}

