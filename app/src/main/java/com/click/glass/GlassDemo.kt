package com.click.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickText

/**
 * Device test screen (debug entry, GlassDemoActivity): thin/regular/thick
 * glass over a moving colorful atmosphere, plus the reduce-transparency
 * fallback. Uses ClickText only — no Material3 Text anywhere.
 *
 * What to look at on a real device:
 * 1. Frost reads as frost (blurred colorful blobs behind cards), not a flat
 *    translucent box. If it looks flat, the backdrop has no color there —
 *    glass needs an aura behind it.
 * 2. Tap the dots: cards stay glued, no lag, no tearing at edges.
 * 3. Rims catch light on top edges; dark mode rims brighter than light.
 * 4. Toggle reduce-transparency: cards go near-solid instantly, no blur cost.
 * 5. Rotate + resize (foldable): no crashes, corners stay round, no garbage
 *    pixels (that would mean nested sampling or a stale layer).
 */
@Composable
fun GlassDemo() {
    val atmosphere = remember { previewAtmosphere() }
    val backdrop = rememberGlassBackdrop(atmosphere)
    var reduce by remember { mutableStateOf(false) }
    var drift by remember { mutableIntStateOf(0) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFF1B1040), Color(0xFF0B3B54)))),
    ) {
        // Atmosphere field: the paint the frost samples. Same object feeds
        // the glass cards below, so alignment is exact by construction.
        GlassAtmosphereField(
            atmosphere = atmosphere,
            modifier = Modifier
                .glassSource(backdrop)
                .fillMaxSize(),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Click.Space.xl),
            verticalArrangement = Arrangement.spacedBy(Click.Space.l),
        ) {
            ClickText(
                text = "LIQUID GLASS",
                type = Click.Typography.micro,
                color = ClickColors.accent,
                align = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                isHeading = true,
            )
            GlassCard(
                backdrop = backdrop, level = GlassLevel.THIN, reduce = reduce,
                title = "Thin · chips", body = "Blur 12 · sat 1.6",
            )
            GlassCard(
                backdrop = backdrop, level = GlassLevel.REGULAR, reduce = reduce,
                title = "Regular · panels", body = "Blur 24 · sat 1.8",
            )
            GlassCard(
                backdrop = backdrop, level = GlassLevel.THICK, reduce = reduce,
                title = "Thick · hero", body = "Blur 36 · sat 2.0",
            )
            Spacer(modifier = Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                repeat(5) { i ->
                    val on = (drift + i) % 2 == 0
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() },
                            ) { drift += i + 1 }
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(
                                if (on) ClickColors.accent
                                else ClickColors.text.copy(alpha = 0.2f),
                            ),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                    ) { reduce = !reduce }
                    .padding(Click.Space.m),
            ) {
                ClickText(
                    text = if (reduce) "REDUCED · TAP FOR GLASS" else "GLASS · TAP TO REDUCE",
                    type = Click.Typography.label,
                    color = ClickColors.accent,
                    align = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun GlassCard(
    backdrop: GlassBackdrop,
    level: GlassLevel,
    reduce: Boolean,
    title: String,
    body: String,
) {
    val style = glassStyle(level, ClickColors, reduce)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(backdrop, style, Click.Radius.xl, invalidateKey = body)
            .padding(Click.Space.xl),
    ) {
        ClickText(text = title, type = Click.Typography.title)
        ClickText(text = body, type = Click.Typography.body, color = ClickColors.textMuted)
    }
}
