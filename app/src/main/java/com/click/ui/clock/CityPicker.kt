package com.click.ui.clock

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.click.R
import com.click.icon.ClickIcon
import com.click.icon.SolarIcons
import com.click.nav.clickPressable
import com.click.ui.components.ClickDiscButton
import com.click.ui.components.ClickField
import com.click.ui.components.TactileCard
import com.click.ui.components.TactileCardVariant
import com.click.ui.components.TactileFab
import com.click.ui.components.TactileFabVariant
import com.click.ui.rememberAppLocale
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickText
import com.click.ui.theme.SwitzerFamily
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

/**
 * Searchable World City & Timezone Picker.
 *
 * Directives:
 * - 100% theme-aware (Light mode champagne canvas default, OLED black in dark)
 * - java.time ZoneId dataset
 * - Fast query filtering with instant local time preview and GMT badge
 * - Zero Material, foundation primitives only
 */
@Composable
fun CityPicker(
    pinnedIds: Set<String>,
    nowMillis: Long,
    onPick: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    val locale = rememberAppLocale()
    val isDark = ClickColors.isDark

    val allIds = remember {
        ZoneId.getAvailableZoneIds()
            .filter { it.contains("/") && !it.startsWith("Etc/") }
            .sortedBy { ZoneFormat.prettyName(it) }
    }

    val results = remember(query, pinnedIds, locale) {
        val q = query.trim().lowercase(locale)
        allIds
            .filter { it !in pinnedIds }
            .filter {
                if (q.isEmpty()) true
                else {
                    val city = ZoneFormat.prettyName(it).lowercase(locale)
                    city.contains(q) || it.lowercase(locale).contains(q)
                }
            }
            .take(60)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ClickColors.background)
            .statusBarsPadding()
            .padding(horizontal = Click.Space.screenPad),
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ClickDiscButton(
                    size = 40.dp,
                    onClick = onClose,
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

                Column {
                    ClickText(
                        text = "ADD TIME ZONE",
                        type = Click.Typography.captionUpper,
                        color = ClickColors.accent,
                        isHeading = true,
                    )
                    ClickText(
                        text = "World Cities",
                        type = Click.Typography.sectionTitle,
                    )
                }
            }

            ClickDiscButton(
                size = 40.dp,
                onClick = onClose,
                clickLabel = stringResource(R.string.action_close),
            ) {
                ClickIcon(
                    imageVector = SolarIcons.Close,
                    contentDescription = null,
                    size = 20.dp,
                    tint = ClickColors.text,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ClickField(
            value = query,
            onValueChange = { query = it },
            label = stringResource(R.string.clock_search_cities),
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (results.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp),
                contentAlignment = Alignment.Center,
            ) {
                TactileCard(
                    variant = TactileCardVariant.Recessed,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ClickText(
                            text = stringResource(R.string.clock_no_results),
                            type = Click.Typography.cardHeader,
                            align = TextAlign.Center,
                        )
                        ClickText(
                            text = "Try searching by city name (e.g. Tokyo, London, Paris)",
                            type = Click.Typography.body,
                            color = ClickColors.textSecondary,
                            align = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(results, key = { it }) { zoneId ->
                    val zone = runCatching { ZoneId.of(zoneId) }.getOrNull()
                    val instant = Instant.ofEpochMilli(nowMillis)
                    val local = zone?.let {
                        instant.atZone(it).toLocalTime().let { t ->
                            String.format(Locale.getDefault(), "%02d:%02d", t.hour, t.minute)
                        }
                    } ?: "--:--"
                    val gmt = zone?.let {
                        ZoneFormat.gmtLabel(it.rules.getOffset(instant).totalSeconds)
                    } ?: ""
                    val isDay = zone?.let {
                        ZoneFormat.isDaytime(instant.atZone(it).hour)
                    } ?: true

                    val itemShape = RoundedCornerShape(Click.Radius.compact) // 20.dp
                    val cardBg = if (isDark) Click.Dark.surfaceCard else Click.Light.surfaceCard
                    val rimColor = if (isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.85f)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(itemShape)
                            .background(cardBg)
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    listOf(rimColor, Color.Transparent),
                                ),
                                shape = itemShape,
                            )
                            .clickPressable(
                                clickLabel = ZoneFormat.prettyName(zoneId),
                                onClick = { onPick(zoneId) },
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            // Day/Night mini indicator disc
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isDay) Click.Accent.amber else ClickColors.textTertiary),
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                ClickText(
                                    text = ZoneFormat.prettyName(zoneId),
                                    type = Click.Typography.cardHeader,
                                )
                                ClickText(
                                    text = zoneId,
                                    type = Click.Typography.captionUpper.copy(size = 11.sp),
                                    color = ClickColors.textSecondary,
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            BasicText(
                                text = local,
                                style = TextStyle(
                                    color = ClickColors.text,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = SwitzerFamily,
                                    fontFeatureSettings = Click.Typography.TNUM_FEATURE,
                                ),
                            )

                            // GMT Badge
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9999.dp))
                                    .background(if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.05f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                BasicText(
                                    text = gmt,
                                    style = TextStyle(
                                        color = ClickColors.textSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        fontFamily = SwitzerFamily,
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
