package com.click.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.click.ui.rememberAppLocale
import com.click.ui.theme.Click
import com.click.ui.theme.ClickFx
import com.click.ui.theme.ClickText
import com.click.ui.theme.LocalPalette

/**
 * Labelled field with inline validation (§16: validate inline, never only on
 * submit). Error appearance fires the ERROR chord once, on the frame the
 * message shows (§13 Causality). Reused by alarm label (Phase 5) and search.
 */
@Composable
fun ClickField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "",
    placeholder: String? = null,
    modifier: Modifier = Modifier,
    error: String? = null,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val palette = LocalPalette.current
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    var focused by remember { mutableStateOf(false) }
    val locale = rememberAppLocale()
    LaunchedEffect(error) {
        if (error != null) ClickFx.perform(haptics, Click.Feedback.ERROR)
    }
    Column(modifier = modifier.fillMaxWidth()) {
        if (label.isNotBlank()) {
            ClickText(
                text = label.uppercase(locale),
                type = Click.Typography.micro,
                color = if (error != null) palette.danger else palette.textMuted,
            )
            Spacer(modifier = Modifier.height(Click.Space.xs))
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            textStyle = TextStyle(
                fontSize = Click.Typography.body.size,
                fontWeight = FontWeight(400),
                color = palette.text,
            ),
            cursorBrush = SolidColor(palette.accent),
            decorationBox = @Composable { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty() && placeholder != null) {
                        ClickText(
                            text = placeholder,
                            type = Click.Typography.body,
                            color = palette.textMuted,
                        )
                    }
                    innerTextField()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focused = it.isFocused }
                .border(
                    1.dp,
                    when {
                        error != null -> palette.danger
                        focused -> palette.accent
                        else -> palette.hairline
                    },
                    RoundedCornerShape(Click.Radius.m),
                )
                .backgroundField()
                .padding(Click.Space.l),
        )
        if (error != null) {
            Spacer(modifier = Modifier.height(Click.Space.xs))
            ClickText(text = error, type = Click.Typography.label, color = palette.danger)
        }
    }
}
@Composable
private fun Modifier.backgroundField(): Modifier {
    val palette = LocalPalette.current
    return background(
        palette.text.copy(alpha = 0.04f),
        RoundedCornerShape(Click.Radius.m),
    )
}
