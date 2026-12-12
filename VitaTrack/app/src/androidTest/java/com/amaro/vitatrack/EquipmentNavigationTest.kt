package com.amaro.vitatrack

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EquipmentNavigationTest {

    @get:Rule
    val composeRule =
        createAndroidComposeRule<MainActivity>()

    private fun openMaterials() {

        composeRule.onNodeWithText(
            "Entrenar"
        ).performClick()

        composeRule.onNode(
            hasText("Materiales") and
                    isSelectable() and
                    hasClickAction()
        ).performScrollTo()
            .performClick()

        composeRule.onNodeWithText(
            "Materiales y equipamiento"
        ).assertIsDisplayed()
    }

    private fun scrollToText(
        text: String
    ) {

        composeRule.onNode(
            hasScrollToIndexAction()
        ).performScrollToNode(
            hasText(text)
        )
    }

    private fun openCard(
        text: String
    ) {

        val matcher =
            hasText(text) and
                    hasClickAction()

        composeRule.onNode(
            hasScrollToIndexAction()
        ).performScrollToNode(
            matcher
        )

        composeRule.onNode(
            matcher
        ).performScrollTo()
            .performClick()
    }

    private fun backToMaterials() {

        scrollToText(
            "← Volver a materiales"
        )

        composeRule.onNodeWithText(
            "← Volver a materiales"
        ).performScrollTo()
            .performClick()
    }

    @Test
    fun navigation_opensReferenceAndPreservesMaterialFilters() {

        openMaterials()

        scrollToText(
            "Categorías"
        )

        val categoryMatcher =
            hasText("Apoyo fijo") and
                    isSelectable() and
                    hasClickAction()

        composeRule.onNode(
            categoryMatcher
        ).performScrollTo()
            .performClick()
            .assertIsSelected()

        scrollToText(
            "1 de 3 materiales"
        )

        composeRule.onNodeWithText(
            "1 de 3 materiales"
        ).assertIsDisplayed()

        openCard(
            "Pared"
        )

        scrollToText(
            "Ficha de material"
        )

        composeRule.onNodeWithText(
            "Ficha de material"
        ).assertIsDisplayed()

        openCard(
            "Flexiones en pared"
        )

        composeRule.onNodeWithText(
            "Ficha de ejercicio"
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            "Flexiones en pared"
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            "← Volver a materiales"
        ).performClick()

        // Regreso a la ficha del material.

        scrollToText(
            "Ficha de material"
        )

        composeRule.onNodeWithText(
            "Pared"
        ).assertIsDisplayed()

        // Regreso al catálogo.

        backToMaterials()

        scrollToText(
            "Categorías"
        )

        composeRule.onNode(
            categoryMatcher
        ).performScrollTo()
            .assertIsSelected()

        scrollToText(
            "1 de 3 materiales"
        )

        composeRule.onNodeWithText(
            "1 de 3 materiales"
        ).assertIsDisplayed()
    }

    @Test
    fun navigation_handlesEmptyAndWithoutEquipmentReferences() {

        openMaterials()

        openCard(
            "Colchoneta"
        )

        scrollToText(
            "No hay fichas relacionadas actualmente."
        )

        composeRule.onNodeWithText(
            "No hay fichas relacionadas actualmente."
        ).assertIsDisplayed()

        backToMaterials()

        openCard(
            "Sin equipamiento"
        )

        scrollToText(
            "6 fichas relacionadas"
        )

        composeRule.onNodeWithText(
            "6 fichas relacionadas"
        ).assertIsDisplayed()

        openCard(
            "Caminata"
        )

        composeRule.onNodeWithText(
            "Ficha de ejercicio"
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            "Caminata"
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            "← Volver a materiales"
        ).performClick()

        scrollToText(
            "Sin equipamiento"
        )

        composeRule.onNodeWithText(
            "Sin equipamiento"
        ).assertIsDisplayed()

        backToMaterials()

        scrollToText(
            "Materiales y equipamiento"
        )

        composeRule.onNodeWithText(
            "Materiales y equipamiento"
        ).assertIsDisplayed()
    }
}