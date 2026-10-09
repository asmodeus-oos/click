package com.click.ui.clock

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.graphics.graphicsLayer
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.foundation.clickable
import com.click.R
import com.click.data.db.ZoneEntity
import com.click.icon.ClickIcon
import com.click.icon.SolarIcons
import com.click.nav.clickPressable
import com.click.ui.components.ButtonInButton
import com.click.ui.components.ClickDiscButton
import com.click.ui.components.ReorderableColumn
import com.click.ui.components.TactileCard
import com.click.ui.components.TactileCardVariant
import com.click.ui.components.TactileChronoScrubber
import com.click.ui.components.TactileUndoBanner
import com.click.ui.rememberAppLocale
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickFx
import com.click.ui.theme.ClickText
import com.click.ui.theme.LocalAppFontFamily
import com.click.ui.theme.LocalReducedMotion
import com.click.ui.theme.SwitzerFamily
import com.click.ui.theme.floatSpec
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.TimeZone

enum class ClockFaceMode {
    DIGITAL,
    ANALOG,
}

/**
 * Clock & World Time Screen (Pinterest Reference ...798263102753244004 & ...206328).
 *
 * Directives:
 * - 100% theme-aware (Light mode champagne canvas default, OLED black in dark)
 * - Hero Display: Massive 76sp geometric sans time with glowing second tick indicator
 * - Live Analog and Digital faces toggle/display
 * - Tactile 24h Chrono-Scrubber Ruler with draggable vermilion indicator needle
 * - Pinned World City Cards with relative time offsets and celestial day/night glyphs
 * - Reorderable list and swipe-to-delete with undo
 * - Searchable city picker over java.time ZoneId dataset
 */
@Composable
fun ClockScreen(
    viewModel: ClockViewModel = hiltViewModel(),
    showCityPickerOverride: Boolean = false,
    onCityPickerStateChanged: (Boolean) -> Unit = {},
) {
    val locale = rememberAppLocale()
    val zones by viewModel.zones.collectAsState()
    val nowMillis by viewModel.nowMillis.collectAsState()
    val use24h by viewModel.use24h.collectAsState()
    val deleted by viewModel.deleted.collectAsState()

    var internalPicking by remember { mutableStateOf(false) }
    val isPicking = showCityPickerOverride || internalPicking

    fun setPicking(picking: Boolean) {
        internalPicking = picking
        onCityPickerStateChanged(picking)
    }

    if (isPicking) {
        BackHandler(onBack = { setPicking(false) })
        CityPicker(
            pinnedIds = zones.map { it.zoneId }.toSet(),
            nowMillis = nowMillis,
            onPick = {
                viewModel.addZone(it)
                setPicking(false)
            },
            onClose = { setPicking(false) },
        )
        return
    }

    val homeId = remember {
        try {
            TimeZone.getDefault().toZoneId().id
        } catch (_: Exception) {
            "UTC"
        }
    }

    var scrubOffsetMinutes by remember { mutableIntStateOf(0) }
    var faceMode by remember { mutableStateOf(ClockFaceMode.DIGITAL) }

    val baseInstant = Instant.ofEpochMilli(nowMillis)
    val effectiveInstant = baseInstant.plusSeconds(scrubOffsetMinutes * 60L)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ClickColors.background),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = Click.Space.screenPad),
            contentPadding = PaddingValues(top = 76.dp, bottom = 140.dp),
        ) {

            // 1. Home Time Hero Instrument Card
            item(key = "home_hero") {
                HomeHeroCard(
                    homeId = homeId,
                    instant = effectiveInstant,
                    use24h = use24h,
                    faceMode = faceMode,
                    onFaceModeChanged = { faceMode = it },
                )
            }

            item(key = "scrubber_spacer") {
                Spacer(modifier = Modifier.height(14.dp))
            }

            // 2. Tactile Chrono-Scrubber Ruler (Pinterest Archetype 1)
            item(key = "chrono_scrubber") {
                TactileChronoScrubber(
                    currentOffsetMinutes = scrubOffsetMinutes,
                    onOffsetChanged = { scrubOffsetMinutes = it },
                    activeNeedleColor = ClickColors.accent,
                )
            }

            item(key = "section_spacer") {
                Spacer(modifier = Modifier.height(20.dp))
            }

            // 3. Section Header: Pinned World Cities
            item(key = "section_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ClickText(
                            text = "PINNED WORLD CITIES",
                            type = Click.Typography.captionUpper,
                            color = ClickColors.accent,
                            isHeading = true,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        // City count badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9999.dp))
                                .background(if (ClickColors.isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.05f))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            BasicText(
                                text = "${zones.size} PINNED",
                                style = TextStyle(
                                    color = ClickColors.textSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = SwitzerFamily,
                                    letterSpacing = 0.5.sp,
                                ),
                            )
                        }

                        // Inline Add City Disc Button
                        ClickDiscButton(
                            size = 32.dp,
                            backgroundColor = ClickColors.surfaceElevated,
                            rimColor = if (ClickColors.isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.85f),
                            onClick = { setPicking(true) },
                            clickLabel = stringResource(R.string.clock_add_city),
                        ) {
                            ClickIcon(
                                imageVector = SolarIcons.Add,
                                contentDescription = null,
                                size = 16.dp,
                                tint = ClickColors.text,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

        // 4. World Cities List or Empty State
        if (zones.isEmpty()) {
            item(key = "empty_state") {
                TactileCard(
                    variant = TactileCardVariant.Standard,
                    cornerRadius = Click.Radius.card,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ClickColors.surfaceRecessed),
                            contentAlignment = Alignment.Center,
                        ) {
                            ClickIcon(
                                imageVector = SolarIcons.Location,
                                contentDescription = null,
                                size = 22.dp,
                                tint = ClickColors.accent,
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            ClickText(
                                text = "No secondary locations pinned",
                                type = Click.Typography.cardHeader,
                                align = TextAlign.Center,
                            )
                            ClickText(
                                text = "Track world time zones and compare offsets side by side.",
                                type = Click.Typography.body.copy(size = 13.sp),
                                color = ClickColors.textSecondary,
                                align = TextAlign.Center,
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        ButtonInButton(
                            text = "Add City",
                            onClick = { setPicking(true) },
                            innerGlyph = {
                                ClickIcon(
                                    imageVector = SolarIcons.Add,
                                    contentDescription = null,
                                    size = 18.dp,
                                    tint = Color.White,
                                )
                            },
                            innerDiscColor = ClickColors.accent,
                            outerContainerColor = ClickColors.surfaceRecessed,
                            modifier = Modifier.fillMaxWidth(0.85f),
                        )
                    }
                }
            }
        } else {
            items(
                items = zones,
                key = { it.id },
            ) { zone ->
                val index = zones.indexOfFirst { it.id == zone.id }
                ZoneCard(
                    zone = zone,
                    instant = effectiveInstant,
                    onDelete = { viewModel.deleteWithUndo(zone) },
                    onMoveUp = if (index > 0) {
                        { viewModel.moveZone(index, index - 1) }
                    } else null,
                    onMoveDown = if (index in 0 until zones.size - 1) {
                        { viewModel.moveZone(index, index + 1) }
                    } else null,
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // Bottom space so content scrolls past floating dock and FAB
        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(112.dp))
        }
    }

    // Floating Undo Notification Banner (Pinterest floating pill dock)
    TactileUndoBanner(
        visible = deleted != null,
        message = stringResource(R.string.clock_deleted),
        subtitle = deleted?.let { it.label.ifBlank { ZoneFormat.prettyName(it.zoneId) } } ?: "Location removed",
        icon = SolarIcons.Trash,
        onUndo = { viewModel.undoDelete() },
        onDismiss = { viewModel.clearUndo() },
        modifier = Modifier.align(Alignment.BottomCenter),
        autoDismissSeconds = 3,
    )
    }
}

/**
 * Hero Time Card: Massive 76sp Digital Display or Full Analog Dial.
 */
@Composable
private fun HomeHeroCard(
    homeId: String,
    instant: Instant,
    use24h: Boolean,
    faceMode: ClockFaceMode,
    onFaceModeChanged: (ClockFaceMode) -> Unit,
) {
    val locale = rememberAppLocale()
    val zone = runCatching { ZoneId.of(homeId) }.getOrNull() ?: ZoneId.of("UTC")
    val zoned = instant.atZone(zone)
    val isDark = ClickColors.isDark

    val timeMain = if (use24h) {
        zoned.format(DateTimeFormatter.ofPattern("HH:mm"))
    } else {
        zoned.format(DateTimeFormatter.ofPattern("hh:mm", locale))
    }
    val secondsStr = zoned.format(DateTimeFormatter.ofPattern(":ss"))
    val amPmStr = if (use24h) "" else zoned.format(DateTimeFormatter.ofPattern("a", locale)).uppercase(locale)

    val cityName = ZoneFormat.prettyName(homeId)
    val dateStr = zoned.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", locale))
    val isDay = ZoneFormat.isDaytime(zoned.hour)
    val gmtLabel = ZoneFormat.gmtLabel(zoned.offset.totalSeconds)

    // TalkBack accessibility announcement
    val accessibilityDescription = buildString {
        append("Local Time in $cityName: $timeMain $secondsStr")
        if (amPmStr.isNotEmpty()) append(" $amPmStr")
        append(", $dateStr, $gmtLabel, ")
        append(if (isDay) "Daylight" else "Night")
    }

    TactileCard(
        variant = TactileCardVariant.Hero,
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = accessibilityDescription
            },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ── Tier 1: City Location on Left & Exquisite Digital/Analog Mode Toggle on Right ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Location: Illuminated Accent Jewel Dot + Uppercase City Name
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f, fill = false),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(ClickColors.accent.copy(alpha = 0.22f)),
                        )
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(ClickColors.accent),
                        )
                    }
                    BasicText(
                        text = cityName.uppercase(locale),
                        style = TextStyle(
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = LocalAppFontFamily.current,
                            letterSpacing = 0.5.sp,
                            color = ClickColors.text,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // ClockFaceToggle (Exquisite Tactile Sliding Pill Switcher)
                ClockFaceToggle(
                    faceMode = faceMode,
                    onFaceModeChanged = onFaceModeChanged,
                )
            }

            // ── Tier 2: Status & Complications Bar (Day/Night Celestial Badge, GMT Offset, Date) ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Celestial Day/Night Tactile Chip (Accent illuminated)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Click.Radius.pill))
                        .background(if (isDay) ClickColors.accent.copy(alpha = 0.14f) else ClickColors.surfaceRecessed)
                        .border(
                            width = 1.dp,
                            color = if (isDay) ClickColors.accent.copy(alpha = 0.35f) else ClickColors.hairline,
                            shape = RoundedCornerShape(Click.Radius.pill),
                        )
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        ClickIcon(
                            imageVector = if (isDay) SolarIcons.Sun else SolarIcons.Moon,
                            contentDescription = null,
                            size = 12.dp,
                            tint = if (isDay) ClickColors.accent else ClickColors.textSecondary,
                        )
                        BasicText(
                            text = if (isDay) "DAYLIGHT" else "NIGHT",
                            style = TextStyle(
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = LocalAppFontFamily.current,
                                letterSpacing = 0.8.sp,
                                color = if (isDay) ClickColors.accent else ClickColors.textSecondary,
                            ),
                        )
                    }
                }

                // GMT Offset Tactile Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Click.Radius.pill))
                        .background(ClickColors.surfaceRecessed)
                        .border(1.dp, ClickColors.hairline, RoundedCornerShape(Click.Radius.pill))
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                ) {
                    BasicText(
                        text = gmtLabel,
                        style = TextStyle(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = LocalAppFontFamily.current,
                            letterSpacing = 0.5.sp,
                            color = ClickColors.textSecondary,
                        ),
                    )
                }

                // Subtle vertical divider
                Box(
                    modifier = Modifier
                        .size(width = 1.dp, height = 12.dp)
                        .background(ClickColors.hairline),
                )

                // Full Formatted Date
                BasicText(
                    text = dateStr,
                    style = TextStyle(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = LocalAppFontFamily.current,
                        letterSpacing = (-0.2).sp,
                        color = ClickColors.textSecondary,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }

            // ── Tier 3: Animated Horological Display (Digital or Analog) ──
            AnimatedContent(
                targetState = faceMode,
                transitionSpec = {
                    fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(120))
                },
                label = "clock_face_content",
            ) { mode ->
                when (mode) {
                    ClockFaceMode.DIGITAL -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            // Main Horological Readout
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                BasicText(
                                    text = timeMain,
                                    style = TextStyle(
                                        color = ClickColors.text,
                                        fontSize = 56.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = LocalAppFontFamily.current,
                                        letterSpacing = (-2).sp,
                                        fontFeatureSettings = Click.Typography.TNUM_FEATURE,
                                    ),
                                )
                                Row(
                                    modifier = Modifier.padding(bottom = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    BasicText(
                                        text = secondsStr,
                                        style = TextStyle(
                                            color = ClickColors.accent, // Dynamic accent!
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = LocalAppFontFamily.current,
                                            fontFeatureSettings = Click.Typography.TNUM_FEATURE,
                                        ),
                                    )
                                    if (amPmStr.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(Click.Radius.pill))
                                                .background(ClickColors.surfaceRecessed)
                                                .border(1.dp, ClickColors.hairline, RoundedCornerShape(Click.Radius.pill))
                                                .padding(horizontal = 7.dp, vertical = 2.dp),
                                        ) {
                                            BasicText(
                                                text = amPmStr,
                                                style = TextStyle(
                                                    color = ClickColors.textSecondary,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = LocalAppFontFamily.current,
                                                    letterSpacing = 0.5.sp,
                                                ),
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            // ── Daylight Cycle Complication Instrument ──
                            val totalSecondsInDay = 86400f
                            val currentSecondOfDay = zoned.hour * 3600f + zoned.minute * 60f + zoned.second
                            val dayFraction = (currentSecondOfDay / totalSecondsInDay).coerceIn(0f, 1f)

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                // Solar Cycle Track
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(Click.Radius.pill))
                                        .background(ClickColors.surfaceRecessed),
                                ) {
                                    // Progress fill with accent gradient
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(dayFraction)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(Click.Radius.pill))
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(
                                                        ClickColors.accent.copy(alpha = 0.35f),
                                                        ClickColors.accent,
                                                    ),
                                                ),
                                            ),
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    BasicText(
                                        text = "00:00",
                                        style = TextStyle(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = LocalAppFontFamily.current,
                                            color = ClickColors.textTertiary,
                                        ),
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(4.dp)
                                                .clip(CircleShape)
                                                .background(ClickColors.accent),
                                        )
                                        BasicText(
                                            text = "SOLAR NOON 12:00",
                                            style = TextStyle(
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = LocalAppFontFamily.current,
                                                color = ClickColors.accent,
                                                letterSpacing = 0.5.sp,
                                            ),
                                        )
                                    }
                                    BasicText(
                                        text = "24:00",
                                        style = TextStyle(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = LocalAppFontFamily.current,
                                            color = ClickColors.textTertiary,
                                        ),
                                    )
                                }
                            }
                        }
                    }

                    ClockFaceMode.ANALOG -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            AnalogFace(
                                time = zoned,
                                size = 176.dp,
                                showSeconds = true,
                            )

                            // Digital Readout Dock
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(Click.Radius.pill))
                                    .background(ClickColors.surfaceRecessed)
                                    .border(1.dp, ClickColors.hairline, RoundedCornerShape(Click.Radius.pill))
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    BasicText(
                                        text = timeMain,
                                        style = TextStyle(
                                            color = ClickColors.text,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = LocalAppFontFamily.current,
                                            fontFeatureSettings = Click.Typography.TNUM_FEATURE,
                                        ),
                                    )
                                    BasicText(
                                        text = secondsStr,
                                        style = TextStyle(
                                            color = ClickColors.accent, // Dynamic accent!
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = LocalAppFontFamily.current,
                                            fontFeatureSettings = Click.Typography.TNUM_FEATURE,
                                        ),
                                    )
                                    if (amPmStr.isNotEmpty()) {
                                        BasicText(
                                            text = amPmStr,
                                            style = TextStyle(
                                                color = ClickColors.textSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                fontFamily = LocalAppFontFamily.current,
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Exquisite Tactile Clock Face Mode Toggle (Pinterest Neu-Minimalism).
 *
 * Directives:
 * - Debossed tactile well with sliding elevated active pill indicator
 * - 100% RenderThread / physics spring animation (Click.Motion.crisp)
 * - Micro horological typography (10sp tabular) + illuminated LED dot / Solar dial glyph
 * - Tactile SNAP haptic feedback on toggle
 * - Proportional: 32dp height, 136dp width (neither huge nor crowded)
 * - Dynamic accent-colored LED dot and glyph indicator
 */
@Composable
fun ClockFaceToggle(
    faceMode: ClockFaceMode,
    onFaceModeChanged: (ClockFaceMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val reduced = LocalReducedMotion.current
    val isDark = ClickColors.isDark
    val pillShape = RoundedCornerShape(Click.Radius.pill)

    val selectedIndex = if (faceMode == ClockFaceMode.DIGITAL) 0 else 1

    BoxWithConstraints(
        modifier = modifier
            .width(136.dp)
            .height(32.dp)
            .clip(pillShape)
            .background(ClickColors.surfaceRecessed)
            .border(1.dp, ClickColors.hairline, pillShape)
            .padding(2.5.dp),
    ) {
        val totalWidthPx = constraints.maxWidth.toFloat()
        val segWidthPx = totalWidthPx / 2f
        val segWidthDp = maxWidth / 2f

        val targetX = selectedIndex * segWidthPx
        val animX by animateFloatAsState(
            targetValue = targetX,
            animationSpec = if (reduced) tween(Click.Motion.CROSSFADE_REDUCED_MS) else Click.Motion.crisp.floatSpec(),
            label = "face_toggle_x",
        )

        // Elevated Active Pill
        val rimGradient = Brush.verticalGradient(
            colors = listOf(
                if (isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.90f),
                Color.Transparent,
            ),
        )

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(segWidthDp)
                .graphicsLayer { translationX = animX }
                .clip(pillShape)
                .background(ClickColors.surfaceCard)
                .border(1.dp, rimGradient, pillShape),
        )

        // Interactive Options Row
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // DIGITAL option
            val isDigital = faceMode == ClockFaceMode.DIGITAL
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(pillShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.RadioButton,
                        onClick = {
                            if (!isDigital) {
                                ClickFx.perform(haptics, Click.Feedback.SNAP)
                                onFaceModeChanged(ClockFaceMode.DIGITAL)
                            }
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (isDigital) ClickColors.accent else ClickColors.textTertiary.copy(alpha = 0.35f)),
                    )
                    BasicText(
                        text = "DIGITAL",
                        style = TextStyle(
                            fontFamily = LocalAppFontFamily.current,
                            fontSize = 10.sp,
                            fontWeight = if (isDigital) FontWeight.Bold else FontWeight.Medium,
                            letterSpacing = (-0.2).sp,
                            color = if (isDigital) ClickColors.text else ClickColors.textTertiary,
                        ),
                    )
                }
            }

            // ANALOG option
            val isAnalog = faceMode == ClockFaceMode.ANALOG
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(pillShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.RadioButton,
                        onClick = {
                            if (!isAnalog) {
                                ClickFx.perform(haptics, Click.Feedback.SNAP)
                                onFaceModeChanged(ClockFaceMode.ANALOG)
                            }
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    ClickIcon(
                        imageVector = SolarIcons.Clock,
                        contentDescription = null,
                        size = 12.dp,
                        tint = if (isAnalog) ClickColors.accent else ClickColors.textTertiary,
                    )
                    BasicText(
                        text = "ANALOG",
                        style = TextStyle(
                            fontFamily = LocalAppFontFamily.current,
                            fontSize = 10.sp,
                            fontWeight = if (isAnalog) FontWeight.Bold else FontWeight.Medium,
                            letterSpacing = (-0.2).sp,
                            color = if (isAnalog) ClickColors.text else ClickColors.textTertiary,
                        ),
                    )
                }
            }
        }
    }
}

/**
 * World City Bento Card.
 */
@Composable
private fun ZoneCard(
    zone: ZoneEntity,
    instant: Instant,
    onDelete: () -> Unit,
    onMoveUp: (() -> Unit)?,
    onMoveDown: (() -> Unit)?,
) {
    val locale = rememberAppLocale()
    val zid = runCatching { ZoneId.of(zone.zoneId) }.getOrNull()
    val localTime = zid?.let {
        instant.atZone(it).toLocalTime().let { t ->
            String.format(locale, "%02d:%02d", t.hour, t.minute)
        }
    } ?: "--:--"

    val homeOffset = runCatching {
        TimeZone.getDefault().getOffset(instant.toEpochMilli()) / 1000
    }.getOrDefault(0)
    val zoneOffset = zid?.rules?.getOffset(instant)?.totalSeconds ?: homeOffset
    val title = zone.label.ifBlank { ZoneFormat.prettyName(zone.zoneId) }
    val isDay = zid?.let {
        ZoneFormat.isDaytime(instant.atZone(it).hour)
    } ?: true

    val offsetText = ZoneFormat.offsetLabel(
        zoneOffset,
        homeOffset,
        stringResource(R.string.clock_same_time),
    )

    val cardShape = RoundedCornerShape(Click.Radius.card) // 32.dp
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
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .semantics {
                customActions = buildList {
                    onMoveUp?.let { add(CustomAccessibilityAction("Move up") { it(); true }) }
                    onMoveDown?.let { add(CustomAccessibilityAction("Move down") { it(); true }) }
                }
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Left: Celestial Day/Night indicator + City Name + Offset Badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isDay) ClickColors.accent else ClickColors.textTertiary.copy(alpha = 0.40f)),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                ClickText(
                    text = title,
                    type = Click.Typography.cardHeader,
                    maxLines = 1,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ClickText(
                        text = offsetText,
                        type = Click.Typography.captionUpper.copy(size = 11.sp),
                        color = ClickColors.textSecondary,
                    )
                    ClickText(
                        text = "· ${if (isDay) "Day" else "Night"}",
                        type = Click.Typography.captionUpper.copy(size = 11.sp),
                        color = if (isDay) ClickColors.accent else ClickColors.textTertiary,
                    )
                }
            }
        }

        // Right: Digital Local Time + Tactile Trash Disc
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BasicText(
                text = localTime,
                style = TextStyle(
                    color = ClickColors.text,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = SwitzerFamily,
                    letterSpacing = (-0.5).sp,
                    fontFeatureSettings = Click.Typography.TNUM_FEATURE,
                ),
            )
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(ClickColors.surfaceRecessed)
                    .clickable {
                        ClickFx.perform(haptics, Click.Feedback.SNAP)
                        onDelete()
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
        }
    }
}
