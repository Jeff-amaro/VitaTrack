package com.amaro.vitatrack

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amaro.vitatrack.core.notification.ReminderNotificationStatus
import com.amaro.vitatrack.domain.model.ReminderSettings
import com.amaro.vitatrack.feature.reminder.ReminderScreen
import com.amaro.vitatrack.feature.reminder.ReminderUiState
import com.amaro.vitatrack.ui.theme.VitaTrackTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReminderScreenTest {

    @get:Rule
    val composeRule =
        createComposeRule()

    private var state by mutableStateOf(
        ReminderUiState()
    )

    private fun openScreen(
        initialState: ReminderUiState
    ) {

        state = initialState

        composeRule.setContent {

            VitaTrackTheme {

                ReminderScreen(

                    uiState = state,

                    onEnabledChange = { enabled ->

                        state = state.copy(
                            draftEnabled = enabled,
                            successMessage = null
                        )
                    },

                    onWeightReminderChange = { enabled ->

                        state = state.copy(
                            draftWeightReminderEnabled =
                                enabled,
                            successMessage = null
                        )
                    },

                    onSelectTime = {

                        state = state.copy(
                            draftHour = 8,
                            draftMinute = 30
                        )
                    },

                    onRequestPermission = {

                        state = state.copy(
                            notificationStatus =
                                ReminderNotificationStatus.AVAILABLE
                        )
                    },

                    onOpenSettings = {},

                    onSave = {

                        if (state.canSave) {

                            val updated =
                                ReminderSettings(
                                    enabled =
                                        state.draftEnabled,
                                    hour =
                                        state.draftHour,
                                    minute =
                                        state.draftMinute,
                                    weightReminderEnabled =
                                        state
                                            .draftWeightReminderEnabled
                                )

                            state = state.copy(
                                settings = updated,
                                successMessage =
                                    if (updated.enabled ||
                                        updated
                                            .weightReminderEnabled
                                    ) {
                                        "Recordatorio guardado y programado."
                                    } else {
                                        "Recordatorio desactivado."
                                    }
                            )
                        }
                    },

                    onCancelChanges = {

                        state = state.copy(
                            draftEnabled =
                                state.settings.enabled,
                            draftHour =
                                state.settings.hour,
                            draftMinute =
                                state.settings.minute,
                            draftWeightReminderEnabled =
                                state.settings
                                    .weightReminderEnabled
                        )
                    },

                    onRetryLoading = {},

                    onRetryScheduling = {},

                    onDismissSuccess = {

                        state = state.copy(
                            successMessage = null
                        )
                    },

                    onDismissError = {

                        state = state.copy(
                            actionError = null
                        )
                    },

                    onBack = {}
                )
            }
        }
    }

    private fun clickButton(
        text: String
    ) {

        composeRule.onNode(
            hasText(text) and hasClickAction()
        ).performScrollTo()
            .performClick()
    }

    private fun toggleReminder() {

        composeRule.onAllNodes(
            isToggleable()
        )[0].performScrollTo()
            .performClick()
    }

    private fun toggleWeightReminder() {

        composeRule.onAllNodes(
            isToggleable()
        )[1].performScrollTo()
            .performClick()
    }

    @Test
    fun screen_requiresPermissionBeforeSaving() {

        openScreen(
            ReminderUiState(
                isLoading = false,
                notificationStatus =
                    ReminderNotificationStatus.PERMISSION_REQUIRED
            )
        )

        toggleReminder()

        composeRule.onNode(
            hasText("Guardar recordatorio") and
                    hasClickAction()
        ).performScrollTo()
            .assertIsNotEnabled()

        clickButton(
            "Permitir notificaciones"
        )

        clickButton(
            "Seleccionar hora"
        )

        composeRule.onNodeWithText(
            "08:30"
        ).performScrollTo()
            .assertIsDisplayed()

        clickButton(
            "Guardar recordatorio"
        )

        composeRule.onNodeWithText(
            "Recordatorio guardado y programado."
        ).performScrollTo()
            .assertIsDisplayed()

        composeRule.runOnIdle {

            assertTrue(state.settings.enabled)
            assertEquals(8, state.settings.hour)
            assertEquals(30, state.settings.minute)
        }
    }

    @Test
    fun screen_discardsChangesAndAllowsDisabling() {

        val initial = ReminderSettings(
            enabled = true,
            hour = 19,
            minute = 0
        )

        openScreen(
            ReminderUiState(
                settings = initial,
                draftEnabled = true,
                draftHour = 19,
                draftMinute = 0,
                isLoading = false,
                notificationStatus =
                    ReminderNotificationStatus.APP_BLOCKED
            )
        )

        toggleReminder()

        clickButton(
            "Descartar cambios"
        )

        composeRule.runOnIdle {

            assertTrue(state.draftEnabled)
            assertFalse(state.hasChanges)
        }

        toggleReminder()

        clickButton(
            "Guardar recordatorio"
        )

        composeRule.onNodeWithText(
            "Recordatorio desactivado."
        ).performScrollTo()
            .assertIsDisplayed()

        composeRule.runOnIdle {

            assertFalse(state.settings.enabled)
            assertFalse(state.hasChanges)
        }
    }

    @Test
    fun screen_savesWeeklyWeightReminder() {

        openScreen(
            ReminderUiState(
                isLoading = false,
                notificationStatus =
                    ReminderNotificationStatus.AVAILABLE
            )
        )

        toggleWeightReminder()

        composeRule.onNodeWithText(
            "Domingos a las 19:00"
        ).performScrollTo()
            .assertIsDisplayed()

        clickButton(
            "Guardar recordatorio"
        )

        composeRule.onNodeWithText(
            "Recordatorio guardado y programado."
        ).performScrollTo()
            .assertIsDisplayed()

        composeRule.runOnIdle {

            assertTrue(
                state.settings
                    .weightReminderEnabled
            )
            assertFalse(state.settings.enabled)
            assertFalse(state.hasChanges)
        }
    }
}