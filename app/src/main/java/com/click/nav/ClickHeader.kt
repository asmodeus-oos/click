package com.click.nav

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.click.R
import com.click.icon.ClickIcon
import com.click.icon.SolarIcons
import com.click.ui.components.TactileFab
import com.click.ui.components.TactileFabVariant
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickText
import com.click.ui.theme.SunMoonToggle

/**
 * Top application header.
 *
 * Directive:
 * - Single authoritative screen title (current tab label)
 * - Trailing:
 *   1. Custom animated Sun/Moon toggle (Canvas morph)
 *   2. Custom Settings FAB (TactileFab Surface variant, circular 40dp disc)
 * - Fades softly over scrolled content with solid background gradient
 * - Zero Material.
 */
@Composable
fun ClickHeader(
    currentTab: ClickTab,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ClickColors.background,
                        ClickColors.background.copy(alpha = 0.95f),
                        ClickColors.background.copy(alpha = 0f),
                    ),
                    startY = 0f,
                    endY = 220f,
                ),
            )
            .statusBarsPadding()
            .padding(
                horizontal = Click.Space.screenPad,
                vertical = 10.dp,
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Brand emblem + Title row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Tactile Brand Emblem Disc
                val rimGradient = Brush.verticalGradient(
                    listOf(
                        if (isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.90f),
                        Color.Transparent,
                    ),
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ClickColors.surfaceCard)
                        .border(1.dp, rimGradient, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_click_clock),
                        contentDescription = "Click Brand Emblem",
                        colorFilter = ColorFilter.tint(ClickColors.accent),
                        modifier = Modifier.size(20.dp),
                    )
                }

                ClickText(
                    text = currentTab.label,
                    type = Click.Typography.sectionTitle,
                    color = ClickColors.text,
                    isHeading = true,
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Theme toggle: Apple-style tactile disc with Solar Sun/Moon icon
                TactileFab(
                    onClick = onToggleTheme,
                    variant = TactileFabVariant.Surface,
                    size = 40.dp,
                    contentDescription = if (isDark) "Switch to Light Mode" else "Switch to Dark Mode",
                ) {
                    ClickIcon(
                        imageVector = if (isDark) SolarIcons.Sun else SolarIcons.Moon,
                        contentDescription = null,
                        size = 20.dp,
                        tint = if (isDark) ClickColors.accent else ClickColors.text,
                    )
                }

                // Settings FAB: Surface variant 40dp disc with Solar Settings icon
                TactileFab(
                    onClick = onOpenSettings,
                    variant = TactileFabVariant.Surface,
                    size = 40.dp,
                    contentDescription = "Settings",
                ) {
                    ClickIcon(
                        imageVector = SolarIcons.Settings,
                        contentDescription = null,
                        size = 20.dp,
                        tint = ClickColors.text,
                    )
                }
            }
        }
    }
}
