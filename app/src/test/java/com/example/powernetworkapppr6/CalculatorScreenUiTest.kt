package com.example.powernetworkapppr6

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.powernetworkapppr6.composables.CalculatorScreen
import org.junit.Rule
import org.junit.Test

class CalculatorScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testValidInputCalculatesLossesAndEfficiency() {
        composeTestRule.setContent {
            CalculatorScreen(simulateDelayMs = 0L)
        }

        composeTestRule.onNodeWithTag("input_current").performTextInput("1000")
        composeTestRule.onNodeWithTag("input_resistance").performTextInput("10")
        composeTestRule.onNodeWithTag("input_power").performTextInput("200")
        composeTestRule.onNodeWithTag("calc_button").performClick()

        composeTestRule.onNodeWithTag("result_text")
            .assertIsDisplayed()
            .assertTextContains("Втрати: 10.0 МВт | ККД: 95.0%")
    }

    @Test
    fun testEmptyFieldsShowsValidationMessage() {
        composeTestRule.setContent {
            CalculatorScreen(simulateDelayMs = 0L)
        }

        composeTestRule.onNodeWithTag("calc_button").performClick()

        composeTestRule.onNodeWithTag("result_text")
            .assertIsDisplayed()
            .assertTextContains("Заповніть усі поля")
    }
}