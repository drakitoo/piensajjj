package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `navigation and inicio buttons work end to end`() {
        composeTestRule.waitForIdle()

        // 1. Verify Inicio is shown
        composeTestRule.onNodeWithText("Entrena tu capacidad de reacción").assertIsDisplayed()

        // 2. Click "Iniciar prueba" CTA on Inicio screen
        composeTestRule.onNodeWithTag("start_test_cta").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Prueba de reacción").assertIsDisplayed()

        // 3. Click "Progreso" in bottom nav
        composeTestRule.onNodeWithTag("nav_progreso").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Tu evolución").assertIsDisplayed()

        // 4. Click "Inicio" in bottom nav from Progreso
        composeTestRule.onNodeWithTag("nav_inicio").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Entrena tu capacidad de reacción").assertIsDisplayed()

        // 5. Click "Prueba" in bottom nav, run a test, finish it, and return to Inicio
        composeTestRule.onNodeWithTag("nav_prueba").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("begin_test_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("manual_tap_button").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("finish_test_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("¡Prueba completada!").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_inicio").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Entrena tu capacidad de reacción").assertIsDisplayed()

        // 6. Click "Ver más" on Inicio -> goes to Progreso
        composeTestRule.onNodeWithTag("see_more_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Tu evolución").assertIsDisplayed()
    }
}
