package com.click.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.click.icon.ClickIcon
import com.click.icon.SolarIcons
import com.click.nav.clickPressable
import com.click.ui.components.ClickSlider
import com.click.ui.components.TactileSwitch
import com.click.ui.rememberAppLocale
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickText

/**
 * Custom Settings Primitives (zero Material).
 * Built to align strictly with the Pinterest design skill:
 * - Solid tactile planes with specular rim lighting (via TactileCard)
 * - Tactile capsule switches with spring physics
 * - 1:1 physical sliders with snap detents
 * - Clean semantic typography and touch targets >= 48dp
 */

@Composable
fun SettingSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    val locale = rememberAppLocale()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                top = 8.dp,
                bottom = 2.dp,
                start = 4.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (icon != null) {
            ClickIcon(
                imageVector = icon,
                contentDescription = null,
                size = 14.dp,
                tint = ClickColors.accent,
            )
        } else {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(ClickColors.accent),
            )
        }
        ClickText(
            text = title.uppercase(locale),
            type = Click.Typography.captionUpper,
            color = ClickColors.accent,
            isHeading = true,
        )
    }
}

@Composable
fun SettingRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickPressable(
                        clickLabel = title,
                        onClick = onClick,
                    )
                } else Modifier
            )
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ClickColors.surfaceRecessed),
                    contentAlignment = Alignment.Center,
                ) {
                    ClickIcon(
                        imageVector = icon,
                        contentDescription = null,
                        size = 18.dp,
                        tint = ClickColors.textSecondary,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                ClickText(
                    text = title,
                    type = Click.Typography.cardHeader,
                    color = ClickColors.text,
                )
                if (subtitle != null) {
                    ClickText(
                        text = subtitle,
                        type = Click.Typography.body.copy(size = 13.sp),
                        color = ClickColors.textTertiary,
                    )
                }
            }
        }

        Box(
            modifier = Modifier.padding(start = 12.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            trailing()
        }
    }
}

@Composable
fun SettingToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
) {
    SettingRow(
        title = title,
        subtitle = subtitle,
        icon = icon,
        onClick = { onCheckedChange(!checked) },
        modifier = modifier,
    ) {
        TactileSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
fun SettingNavigationRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    badge: String? = null,
    badgeColor: Color = Color.Unspecified,
) {
    SettingRow(
        title = title,
        subtitle = subtitle,
        icon = icon,
        onClick = onClick,
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (badge != null) {
                val resolvedColor = if (badgeColor != Color.Unspecified) badgeColor else ClickColors.accent
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Click.Radius.pill))
                        .background(resolvedColor.copy(alpha = 0.14f))
                        .border(
                            width = 1.dp,
                            color = resolvedColor.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(Click.Radius.pill),
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    ClickText(
                        text = badge,
                        type = Click.Typography.captionUpper.copy(size = 9.sp),
                        color = resolvedColor,
                    )
                }
            }

            ClickIcon(
                imageVector = SolarIcons.ChevronRight,
                contentDescription = null,
                size = 16.dp,
                tint = ClickColors.textTertiary,
                autoMirror = true,
            )
        }
    }
}

@Composable
fun SettingSliderRow(
    title: String,
    value: Float, // 0..1
    onValueChange: (Float) -> Unit,
    valueText: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onCommit: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                ClickText(
                    text = title,
                    type = Click.Typography.cardHeader,
                    color = ClickColors.text,
                )
                if (subtitle != null) {
                    ClickText(
                        text = subtitle,
                        type = Click.Typography.body.copy(size = 13.sp),
                        color = ClickColors.textTertiary,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(Click.Radius.pill))
                    .background(ClickColors.surfaceRecessed)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                ClickText(
                    text = valueText,
                    type = Click.Typography.captionUpper,
                    color = ClickColors.accent,
                    tabular = true,
                )
            }
        }

        ClickSlider(
            value = value,
            onValueChange = onValueChange,
            onCommit = onCommit,
            label = "",
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun SettingDivider(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(ClickColors.hairline),
    )
}
