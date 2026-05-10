package com.ser210.finalproject

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ser210.finalproject.data.misc.MainViewModel
import com.ser210.finalproject.ui.AppNavHost
import com.ser210.finalproject.ui.pages.LoginPage
import com.ser210.finalproject.ui.theme.FinalProjectTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginFlowTest {
    @get:Rule val rule = createComposeRule()

    @Test fun startScreen_getStarted_navigatesToEmailScreen() {
        val vm = MainViewModel()
        rule.setContent {
            val nav = rememberNavController()
            FinalProjectTheme {
                Scaffold(Modifier.fillMaxSize()) { p ->
                    AppNavHost(Modifier.padding(p), nav, vm)
                }
            }
        }

        rule.onNodeWithText("Money Manager").assertIsDisplayed()
        rule.onNodeWithText("Get Started").assertIsDisplayed().performClick()

        rule.onNodeWithText("Enter Email").assertIsDisplayed()
        rule.onNodeWithText("Sign In/Up").assertIsDisplayed()
    }

    @Test fun loginScreen_displaysPresetEmailAndCredentialsForm() {
        val vm = MainViewModel().apply { setEmail("demo@example.com") }
        rule.setContent {
            val nav = rememberNavController()
            FinalProjectTheme {
                Scaffold(Modifier.fillMaxSize()) { p ->
                    LoginPage(Modifier.padding(p), nav, vm)
                }
            }
        }

        rule.onNodeWithText("Money Manager").assertIsDisplayed()
        rule.onNodeWithText("demo@example.com").assertIsDisplayed()
        rule.onNodeWithText("Password").assertIsDisplayed()
        rule.onNodeWithText("Sign In").assertIsDisplayed()
    }

    @Test fun loginScreen_passwordField_acceptsInput() {
        val vm = MainViewModel().apply { setEmail("demo@example.com") }
        rule.setContent {
            val nav = rememberNavController()
            FinalProjectTheme {
                Scaffold(Modifier.fillMaxSize()) { p ->
                    LoginPage(Modifier.padding(p), nav, vm)
                }
            }
        }

        rule.onNodeWithText("Password").performTextInput("demo")
        rule.onNodeWithText("Sign In").assertIsDisplayed().performClick()
    }
}