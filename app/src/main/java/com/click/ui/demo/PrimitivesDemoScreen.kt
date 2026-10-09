package com.click.ui.demo

import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.click.icon.ClickIcon
import com.click.icon.SolarIcons
import com.click.ui.components.ButtonInButton
import com.click.ui.components.ButtonKind
import com.click.ui.components.ClickButton
import com.click.ui.components.ClickDiscButton
import com.click.ui.components.ClickSegmented
import com.click.ui.components.DotMatrixTimeDisplay
import com.click.ui.components.TactileCard
import com.click.ui.components.TactileCardVariant
import com.click.ui.components.TactileFab
import com.click.ui.components.TactileFabVariant
import com.click.ui.components.TactileSwitch
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickText
import com.click.ui.theme.GeistMonoFamily
import com.click.ui.theme.SunMoonToggle
import kotlinx.coroutines.delay

/**
 * Phase 2 Demo Screen: Interactive Core Primitives Playground.
 *
 * Demonstrates 100% Foundation-built primitives synthesized from the Pinterest design skill:
 * 1. Tactile Surfaces & Squircles (Hero R40, Bento Tile R32, Recessed Well R20)
 * 2. Specular Top-Rim Light Gradients (Directional ambient rim reflection)
 * 3. High-Contrast Typography & 5x7 LED Dot-Matrix Display
 * 4. Button-in-Button Nested CTA Architecture (Archetype 4)
 * 5. Tactile Switches & Segmented Wells
 * 6. Floating Action Discs (FABs) with Solar Linear Icons
 * 7. Live Animated Sun/Moon Theme Morphing
 */
@Composable
fun PrimitivesDemoScreen(
    isDark: Boolean = ClickColors.isDark,
    onToggleTheme: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var switchChecked by remember { mutableStateOf(true) }
    var selectedSegment by remember { mutableIntStateOf(0) }
    var buttonTapCount by remember { mutableIntStateOf(0) }
    var nestedTapCount by remember { mutableIntStateOf(0) }
    var liveSeconds by remember { mutableIntStateOf(42) }

    // Live ticking ticker for the LED dot-matrix display
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            liveSeconds = (liveSeconds + 1) % 60
        }
    }

    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ClickColors.background)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = Click.Space.screenPad, vertical = Click.Space.md),
            verticalArrangement = Arrangement.spacedBy(Click.Space.lg)
        ) {
            // ── HEADER WITH SUN/MOON MORPH ───────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    ClickText(
                        text = "Click Primitives",
                        type = Click.Typography.sectionTitle,
                        color = ClickColors.text,
                        isHeading = true,
                    )
                    ClickText(
                        text = "Pinterest Tactile & Neu-Minimalist System",
                        type = Click.Typography.captionUpper,
                        color = ClickColors.textTertiary,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Click.Space.sm)
                ) {
                    if (onBack != null) {
                        ClickDiscButton(
                            onClick = onBack,
                            size = 40.dp
                        ) {
                            ClickIcon(
                                imageVector = SolarIcons.Close,
                                contentDescription = "Close",
                                tint = ClickColors.text,
                                size = 18.dp
                            )
                        }
                    }
                    SunMoonToggle(
                        isDark = isDark,
                        onToggle = onToggleTheme,
                    )
                }
            }

            // ── 1. SURFACES & HERO SQUIRCLE CARD ──────────────────────
            SectionHeader("1. Tactile Surfaces & Specular Rims")

            TactileCard(
                variant = TactileCardVariant.Hero, // R40dp Squircle
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(Click.Space.sm)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ClickText(
                            text = "Hero Squircle Container (R40)",
                            type = Click.Typography.cardHeader,
                            color = ClickColors.text,
                        )
                        Box(
                            modifier = Modifier
                                .background(ClickColors.accentGlow, androidx.compose.foundation.shape.RoundedCornerShape(Click.Radius.pill))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            ClickText(
                                text = "Archetype 2",
                                type = Click.Typography.captionUpper,
                                color = ClickColors.accent,
                            )
                        }
                    }

                    ClickText(
                        text = "Solid elevated surface with directional 1px top-rim specular gradient. No glass blur, no flat dead borders, no harsh drop shadows.",
                        type = Click.Typography.body,
                        color = ClickColors.textSecondary,
                    )
                }
            }

            // Bento Cards Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Click.Space.md)
            ) {
                TactileCard(
                    variant = TactileCardVariant.Standard, // R32dp
                    modifier = Modifier.weight(1f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ClickText(text = "Bento Standard", type = Click.Typography.cardHeader, color = ClickColors.text)
                        ClickText(text = "R32 squircle tile", type = Click.Typography.captionUpper, color = ClickColors.textTertiary)
                    }
                }

                TactileCard(
                    variant = TactileCardVariant.Recessed, // R20dp debossed well
                    modifier = Modifier.weight(1f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ClickText(text = "Recessed Well", type = Click.Typography.cardHeader, color = ClickColors.text)
                        ClickText(text = "Debossed segment", type = Click.Typography.captionUpper, color = ClickColors.textTertiary)
                    }
                }
            }

            // ── 2. TYPOGRAPHY & LED DOT MATRIX ──────────────────────
            SectionHeader("2. Metric Typography & LED Dot Matrix")

            TactileCard(
                variant = TactileCardVariant.Standard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(Click.Space.md)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ClickText(
                            text = "5x7 LED Dot Matrix",
                            type = Click.Typography.cardHeader,
                            color = ClickColors.text,
                        )
                        ClickText(
                            text = "Live Ticker: ${String.format("%02d", liveSeconds)}s",
                            type = Click.Typography.captionUpper,
                            color = ClickColors.accent,
                        )
                    }

                    // Interactive Live LED Dot-Matrix Display
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                ClickColors.surfaceRecessed,
                                androidx.compose.foundation.shape.RoundedCornerShape(Click.Radius.compact)
                            )
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        DotMatrixTimeDisplay(
                            text = "10:${String.format("%02d", liveSeconds)}",
                            activeColor = ClickColors.accent,
                            inactiveColor = ClickColors.text.copy(alpha = 0.08f),
                            dotSize = 4.dp,
                            dotSpacing = 2.dp,
                            digitSpacing = 8.dp
                        )
                    }

                    // Instrument Monospace Numeral
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            ClickText(
                                text = "Instrument Numeral",
                                type = Click.Typography.captionUpper,
                                color = ClickColors.textTertiary,
                            )
                            ClickText(
                                text = "09:41:28",
                                type = Click.Typography.instrumentTimer,
                                color = ClickColors.text,
                                fontFamily = GeistMonoFamily,
                                tabular = true
                            )
                        }
                    }
                }
            }

            // ── 3. BUTTONS & BUTTON-IN-BUTTON NESTED CTA ─────────────
            SectionHeader("3. Buttons & Button-in-Button (Archetype 4)")

            // Archetype 4 Button-in-Button Master CTA
            ButtonInButton(
                text = "Nested CTA (Tapped $nestedTapCount)",
                onClick = { nestedTapCount++ },
                innerGlyph = {
                    ClickIcon(
                        imageVector = SolarIcons.Play,
                        contentDescription = "Start",
                        tint = ClickColors.onAccent,
                        size = 20.dp
                    )
                },
                outerContainerColor = ClickColors.surfaceElevated,
                innerDiscColor = ClickColors.accent,
                textColor = ClickColors.text,
            )

            // Primary and Secondary Pill Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Click.Space.md)
            ) {
                ClickButton(
                    text = "Primary ($buttonTapCount)",
                    onClick = { buttonTapCount++ },
                    kind = ButtonKind.Primary,
                    modifier = Modifier.weight(1f),
                    icon = {
                        ClickIcon(
                            imageVector = SolarIcons.Add,
                            contentDescription = null,
                            tint = ClickColors.onAccent,
                            size = 18.dp
                        )
                    }
                )

                ClickButton(
                    text = "Secondary",
                    onClick = { /* noop */ },
                    kind = ButtonKind.Secondary,
                    modifier = Modifier.weight(1f),
                )
            }

            // ── 4. TOGGLES & SEGMENTED CONTROLS ─────────────────────
            SectionHeader("4. Tactile Switches & Segmented Wells")

            TactileCard(
                variant = TactileCardVariant.Standard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(Click.Space.md)) {
                    // TactileSwitch Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            ClickText(
                                text = "Tactile Capsule Switch",
                                type = Click.Typography.cardHeader,
                                color = ClickColors.text
                            )
                            ClickText(
                                text = if (switchChecked) "State: ACTIVE" else "State: INACTIVE",
                                type = Click.Typography.captionUpper,
                                color = if (switchChecked) ClickColors.accent else ClickColors.textTertiary
                            )
                        }

                        TactileSwitch(
                            checked = switchChecked,
                            onCheckedChange = { switchChecked = it },
                        )
                    }

                    // ClickSegmented 3-Option Filter
                    Column(verticalArrangement = Arrangement.spacedBy(Click.Space.xs)) {
                        ClickText(
                            text = "Filter Mode (Debossed Well)",
                            type = Click.Typography.captionUpper,
                            color = ClickColors.textTertiary
                        )
                        ClickSegmented(
                            options = listOf("All", "Active", "Preset"),
                            selected = selectedSegment,
                            onSelect = { selectedSegment = it },
                        )
                    }
                }
            }

            // ── 5. FLOATING ACTION DISCS (FABS) ──────────────────────
            SectionHeader("5. Floating Action Discs (Archetype 3)")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TactileFab(
                        onClick = { /* Action */ },
                        variant = TactileFabVariant.Accent,
                        icon = {
                            ClickIcon(
                                imageVector = SolarIcons.Add,
                                contentDescription = "Add",
                                tint = ClickColors.onAccent,
                                size = 26.dp
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ClickText(text = "Accent FAB", type = Click.Typography.captionUpper, color = ClickColors.textTertiary)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TactileFab(
                        onClick = { /* Action */ },
                        variant = TactileFabVariant.Surface,
                        icon = {
                            ClickIcon(
                                imageVector = SolarIcons.Settings,
                                contentDescription = "Settings",
                                tint = ClickColors.text,
                                size = 24.dp
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ClickText(text = "Surface FAB", type = Click.Typography.captionUpper, color = ClickColors.textTertiary)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ClickDiscButton(
                        onClick = { /* Action */ },
                        size = 56.dp
                    ) {
                        ClickIcon(
                            imageVector = SolarIcons.Location,
                            contentDescription = "Location",
                            tint = ClickColors.accent,
                            size = 24.dp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    ClickText(text = "Action Disc", type = Click.Typography.captionUpper, color = ClickColors.textTertiary)
                }
            }

            Spacer(modifier = Modifier.height(Click.Space.screenPad))
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    ClickText(
        text = title,
        type = Click.Typography.captionUpper,
        color = ClickColors.accent,
        modifier = Modifier.padding(top = 8.dp)
    )
}
