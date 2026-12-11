package com.amaro.vitatrack

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VitaTrackNavigationTest {

    @get:Rule
    val composeRule =
        createAndroidComposeRule<MainActivity>()

    @Test
    fun navigation_allMainScreensAreAccessible() {

        composeRule.onNodeWithText("VitaTrack")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Inicio")
            .assertIsSelected()

        composeRule.onNodeWithText("Entrenar")
            .performClick()

        composeRule.onNodeWithText("Entrenamiento en casa")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Entrenar")
            .assertIsSelected()

        composeRule.onNodeWithText("Registro")
            .performClick()

        composeRule.onNodeWithText("Bienestar personal")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Análisis")
            .performClick()

        composeRule.onNodeWithText("Período de consulta")
            .assertIsDisplayed()

        composeRule.onNode(
            hasText("Análisis") and isSelected()
        ).assertIsDisplayed()

        composeRule.onNodeWithText("Perfil")
            .performClick()

        composeRule.onNodeWithText("Mi perfil")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Inicio")
            .performClick()

        composeRule.onNodeWithText("VitaTrack")
            .assertIsDisplayed()
    }

    @Test
    fun theme_canBeChangedAndRestored() {

        composeRule.onNodeWithText("Perfil")
            .performClick()

        composeRule.waitForIdle()

        val toggle = composeRule.onNode(
            isToggleable()
        )

        val darkModeEnabled = composeRule
            .onAllNodesWithText("Activado")
            .fetchSemanticsNodes()
            .isNotEmpty()

        if (!darkModeEnabled) {

            toggle.performClick()
        }

        composeRule.waitUntil(
            timeoutMillis = 5000
        ) {

            composeRule.onAllNodesWithText("Activado")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        toggle.assertIsOn()

        composeRule.activityRule.scenario.recreate()

        composeRule.waitUntil(
            timeoutMillis = 5000
        ) {

            composeRule.onAllNodesWithText("Activado")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeRule.onNode(isToggleable())
            .assertIsOn()

        composeRule.onNode(isToggleable())
            .performClick()

        composeRule.waitUntil(
            timeoutMillis = 5000
        ) {

            composeRule.onAllNodesWithText("Desactivado")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeRule.onNode(isToggleable())
            .assertIsOff()
    }
}