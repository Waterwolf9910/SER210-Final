package com.ser210.finalproject

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ser210.finalproject.ui.components.HiddenTextComponent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HiddenTextComponentTest {
    @get:Rule val rule = createComposeRule()

    @Test fun shows_value_when_not_hidden() {
        rule.setContent { MaterialTheme { HiddenTextComponent(Modifier, null, "v: {}", false, "12345") } }
        rule.onNodeWithText("v: 12345").assertIsDisplayed()
    }

    @Test fun masks_value_when_hidden() {
        rule.setContent { MaterialTheme { HiddenTextComponent(Modifier, null, "v: {}", true, "12345") } }
        rule.onNodeWithText("v: *****").assertIsDisplayed()
    }
}
