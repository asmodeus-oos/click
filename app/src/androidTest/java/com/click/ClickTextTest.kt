package com.click

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.click.ui.theme.Click
import com.click.ui.theme.ClickText
import com.click.ui.theme.ClickTheme
import org.junit.Rule
import org.junit.Test

class ClickTextTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun text_rendersWithTag() {
        compose.setContent {
            ClickTheme {
                ClickText(
                    text = "07:30",
                    type = Click.Typography.display,
                    tabular = true,
                    testTag = "alarm_time",
                )
            }
        }
        compose.onNodeWithTag("alarm_time").assertIsDisplayed()
    }
}
