package com.amaro.vitatrack

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amaro.vitatrack.core.designsystem.components.VitaSectionHeader
import com.amaro.vitatrack.ui.theme.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VitaAccessibilityTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun lightTheme_textColorsHaveReadableContrast() {

        assertReadable(
            LightTextPrimary,
            LightBackground
        )

        assertReadable(
            LightTextSecondary,
            LightSurface
        )

        assertReadable(
            LightTextSecondary,
            LightSurfaceVariant
        )

        assertReadable(
            LightOnPrimary,
            LightPrimary
        )

        assertReadable(
            LightOnSecondary,
            LightSecondary
        )
    }

    @Test
    fun darkTheme_textColorsHaveReadableContrast() {

        assertReadable(
            DarkTextPrimary,
            DarkBackground
        )

        assertReadable(
            DarkTextSecondary,
            DarkSurface
        )

        assertReadable(
            DarkTextSecondary,
            DarkSurfaceVariant
        )

        assertReadable(
            DarkOnPrimary,
            DarkPrimary
        )

        assertReadable(
            DarkOnSecondary,
            DarkSecondary
        )
    }

    @Test
    fun sectionHeader_hasHeadingSemanticsAndWorkingAction() {

        var clickCount = 0

        composeRule.setContent {

            VitaTrackTheme {

                VitaSectionHeader(
                    title = "Mis registros",
                    actionText = "Ver todos",
                    onActionClick = {
                        clickCount++
                    }
                )
            }
        }

        composeRule.onNodeWithText(
            "Mis registros"
        ).assertIsDisplayed()
            .assert(
                SemanticsMatcher.keyIsDefined(
                    SemanticsProperties.Heading
                )
            )

        composeRule.onNodeWithText(
            "Ver todos"
        ).assertIsDisplayed()
            .performClick()

        composeRule.runOnIdle {

            assertEquals(
                1,
                clickCount
            )
        }
    }

    private fun contrastRatio(
        foreground: Color,
        background: Color
    ): Double {

        val first =
            foreground.luminance().toDouble()

        val second =
            background.luminance().toDouble()

        val lighter =
            maxOf(first, second)

        val darker =
            minOf(first, second)

        return (lighter + 0.05) /
                (darker + 0.05)
    }

    private fun assertReadable(
        foreground: Color,
        background: Color
    ) {

        val ratio =
            contrastRatio(
                foreground,
                background
            )

        assertTrue(
            "Contraste insuficiente: $ratio",
            ratio >= 4.5
        )
    }
}