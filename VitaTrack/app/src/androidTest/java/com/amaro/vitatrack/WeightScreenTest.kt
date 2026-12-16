package com.amaro.vitatrack

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amaro.vitatrack.domain.model.WeightRecord
import com.amaro.vitatrack.domain.weight.WeightAnalytics
import com.amaro.vitatrack.feature.weight.WeightScreen
import com.amaro.vitatrack.feature.weight.WeightUiState
import com.amaro.vitatrack.ui.theme.VitaTrackTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeightScreenTest {

    @get:Rule
    val composeRule =
        createComposeRule()

    private var registerClicks = 0

    private fun openScreen(
        state: WeightUiState
    ) {

        composeRule.setContent {

            VitaTrackTheme {

                WeightScreen(
                    uiState = state,
                    onRegisterWeight = {
                        registerClicks += 1
                    },
                    onRecordClick = {},
                    onDismissSuccess = {},
                    onRetry = {}
                )
            }
        }
    }

    @Test
    fun screen_showsEmptySummaryAndOpensForm() {

        val summary =
            WeightAnalytics.summarize(
                records = emptyList()
            )

        openScreen(
            WeightUiState(
                summary = summary,
                isLoading = false
            )
        )

        composeRule.onNode(
            hasText("Registrar peso") and
                    hasClickAction()
        ).performScrollTo()
            .performClick()

        composeRule.runOnIdle {

            assertEquals(1, registerClicks)
        }
    }

    @Test
    fun screen_showsWeeklyAverageAndRecord() {

        val now =
            System.currentTimeMillis()

        val record = WeightRecord(
            id = 1L,
            weightKg = 70.2,
            recordedAtMillis = now
        )

        val summary =
            WeightAnalytics.summarize(
                records = listOf(record),
                nowMillis = now
            )

        openScreen(
            WeightUiState(
                records = listOf(record),
                summary = summary,
                isLoading = false
            )
        )

        assertTrue(
            composeRule.onAllNodesWithText(
                "70.2 kg"
            ).fetchSemanticsNodes().isNotEmpty()
        )

        composeRule.onNodeWithText(
            "Registrar peso"
        ).performScrollTo()
            .assertIsDisplayed()
    }
}
