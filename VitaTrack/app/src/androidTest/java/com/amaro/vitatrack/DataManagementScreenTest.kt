package com.amaro.vitatrack

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.amaro.vitatrack.domain.model.*
import com.amaro.vitatrack.feature.datamanagement.DataManagementScreen
import com.amaro.vitatrack.feature.datamanagement.DataManagementUiState
import com.amaro.vitatrack.ui.theme.VitaTrackTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DataManagementScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var state by mutableStateOf(
        DataManagementUiState()
    )

    private fun openScreen(
        initialState: DataManagementUiState
    ) {

        state = initialState

        composeRule.setContent {

            VitaTrackTheme {

                DataManagementScreen(

                    uiState = state,

                    onFormatChange = { format ->

                        state = state.copy(
                            exportRequest =
                                state.exportRequest
                                    .withFormat(format)
                        )
                    },

                    onExportCategoryToggle = { category ->

                        state = state.copy(
                            exportRequest =
                                state.exportRequest
                                    .toggleCategory(category)
                        )
                    },

                    onIncludeNotesChange = { include ->

                        state = state.copy(
                            exportRequest =
                                state.exportRequest
                                    .withNotes(include)
                        )
                    },

                    onSelectAllExport = {

                        state = state.copy(
                            exportRequest =
                                state.exportRequest.selectAll()
                        )
                    },

                    onClearExport = {

                        state = state.copy(
                            exportRequest =
                                state.exportRequest.clearCategories()
                        )
                    },

                    onPrepareExport = {

                        if (state.canPrepareExport) {

                            val document = ExportDocument(
                                fileName = "vitatrack_prueba.csv",
                                format = ExportFormat.CSV,
                                content = "categoria,id\r\nACTIVITIES,1",
                                totalRecords = state.selectedExportCount
                            )

                            state = state.copy(
                                pendingDocument = document
                            )
                        }
                    },

                    onSaveDocument = {

                        state = state.copy(
                            pendingDocument = null,
                            successMessage =
                                "Archivo exportado correctamente."
                        )
                    },

                    onCancelExport = {

                        state = state.copy(
                            pendingDocument = null
                        )
                    },

                    onDeletionCategoryToggle = { category ->

                        val selected =
                            if (category in state.deletionCategories) {

                                state.deletionCategories - category

                            } else {

                                state.deletionCategories + category
                            }

                        state = state.copy(
                            deletionCategories = selected
                        )
                    },

                    onClearDeletion = {

                        state = state.copy(
                            deletionCategories = emptySet()
                        )
                    },

                    onRequestDeletion = {

                        if (state.canRequestDeletion) {

                            state = state.copy(
                                pendingDeletion = DataDeletionRequest(
                                    categories =
                                        state.deletionCategories,
                                    expectedCounts =
                                        requireNotNull(state.inventory)
                                )
                            )
                        }
                    },

                    onConfirmDeletion = {

                        val request = state.pendingDeletion

                        if (request != null &&
                            state.canConfirmDeletion
                        ) {

                            val deleted = request.selectedCounts

                            val inventory =
                                requireNotNull(state.inventory)

                            state = state.copy(
                                inventory = DataInventory(
                                    activityCount =
                                        inventory.activityCount -
                                                deleted.activityCount,
                                    sessionCount =
                                        inventory.sessionCount -
                                                deleted.sessionCount,
                                    wellbeingCount =
                                        inventory.wellbeingCount -
                                                deleted.wellbeingCount,
                                    routineCount =
                                        inventory.routineCount -
                                                deleted.routineCount
                                ),
                                pendingDeletion = null,
                                deletionCategories = emptySet(),
                                successMessage =
                                    "Se eliminaron ${deleted.totalRecords} registros."
                            )
                        }
                    },

                    onCancelDeletion = {

                        state = state.copy(
                            pendingDeletion = null
                        )
                    },

                    onRefresh = {},

                    onRetry = {},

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

    private fun clickButton(text: String) {

        composeRule.onNode(
            hasText(text) and hasClickAction()
        ).performScrollTo()
            .performClick()
    }

    @Test
    fun screen_requiresSelectionAndAllowsCancelingExport() {

        openScreen(
            DataManagementUiState(
                inventory = DataInventory(
                    activityCount = 2
                ),
                isLoading = false
            )
        )

        composeRule.onNode(
            hasText("Preparar exportación") and
                    hasClickAction()
        ).performScrollTo()
            .assertIsNotEnabled()

        clickButton("Seleccionar todo")

        clickButton("Preparar exportación")

        composeRule.onNodeWithText(
            "Archivo preparado"
        ).performScrollTo()
            .assertIsDisplayed()

        clickButton("Cancelar exportación")

        composeRule.runOnIdle {

            assertNull(state.pendingDocument)
            assertEquals(2, state.totalRecords)
            assertTrue(state.canPrepareExport)
        }
    }

    @Test
    fun screen_confirmsDeletionAndPreservesOtherCategories() {

        openScreen(
            DataManagementUiState(
                inventory = DataInventory(
                    activityCount = 2,
                    wellbeingCount = 1
                ),
                deletionCategories = setOf(
                    ExportCategory.ACTIVITIES
                ),
                isLoading = false
            )
        )

        clickButton("Eliminar selección")

        composeRule.onNodeWithText(
            "Confirmar eliminación"
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            "Cancelar"
        ).performClick()

        composeRule.runOnIdle {

            assertNull(state.pendingDeletion)
            assertEquals(3, state.totalRecords)
        }

        clickButton("Eliminar selección")

        composeRule.onNodeWithText(
            "Eliminar definitivamente"
        ).performClick()

        composeRule.onNodeWithText(
            "Se eliminaron 2 registros."
        ).performScrollTo()
            .assertIsDisplayed()

        composeRule.runOnIdle {

            assertEquals(1, state.totalRecords)

            assertEquals(
                0,
                state.countFor(ExportCategory.ACTIVITIES)
            )

            assertEquals(
                1,
                state.countFor(ExportCategory.WELLBEING)
            )

            assertTrue(state.deletionCategories.isEmpty())
        }
    }
}