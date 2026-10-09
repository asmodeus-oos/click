package com.click.nav

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.click.ui.rememberAppLocale
import com.click.ui.theme.Click
import com.click.ui.theme.ClickColors
import com.click.ui.theme.ClickText

/**
 * Preview headline page per tab, token-driven.
 */
@Composable
fun NavHeadlinePage(tab: ClickTab) {
    val locale = rememberAppLocale()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Click.Space.screenPad),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        ClickText(
            text = tab.label.uppercase(locale),
            type = Click.Typography.captionUpper,
            color = ClickColors.accent,
            align = TextAlign.Center,
            isHeading = true,
        )
        Spacer(modifier = Modifier.height(Click.Space.sm))
        ClickText(
            text = tab.label,
            type = Click.Typography.heroClock,
            align = TextAlign.Center,
        )
    }
}
