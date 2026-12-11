package com.amaro.vitatrack

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BodyMapNavigationTest {

    @get:Rule
    val composeRule =
        createAndroidComposeRule<MainActivity>()

    @Test
    fun navigation_opensReferenceAndPreservesRegion() {

        composeRule.onNodeWithText(
            "Entrenar"
        ).performClick()

        // La opción puede estar fuera de la
        // parte visible del selector horizontal.

        composeRule.onNode(
            hasText("Mapa muscular") and
                    hasClickAction()
        ).performScrollTo()
            .performClick()

        composeRule.onNodeWithText(
            "Vista anatómica"
        ).assertIsDisplayed()

        composeRule.onNode(
            hasText("Vista posterior") and
                    hasClickAction()
        ).performScrollTo()
            .performClick()

        val mapList =
            composeRule.onNode(
                hasScrollToIndexAction()
            )

        mapList.performScrollToIndex(1)

        composeRule.onNode(
            hasText("Espalda") and
                    hasClickAction()
        ).performScrollTo()
            .performClick()
            .assertIsSelected()

        // Referencias relacionadas con Espalda.

        mapList.performScrollToIndex(3)

        composeRule.onNodeWithText(
            "Consultar ficha"
        ).performScrollTo()
            .performClick()

        composeRule.onNodeWithText(
            "Ficha de ejercicio"
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            "Estiramiento de espalda sentado"
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            "← Volver al mapa muscular"
        ).performClick()

        composeRule.onNode(
            hasText("Mapa muscular") and
                    isSelected()
        ).assertExists()

        // Verificar que la región y la vista
        // seleccionadas se mantienen.

        composeRule.onNode(
            hasScrollToIndexAction()
        ).performScrollToIndex(1)

        composeRule.onNode(
            hasText("Vista posterior") and
                    hasClickAction()
        ).assertIsSelected()

        composeRule.onNode(
            hasText("Espalda") and
                    hasClickAction()
        ).performScrollTo()
            .assertIsSelected()
    }
}