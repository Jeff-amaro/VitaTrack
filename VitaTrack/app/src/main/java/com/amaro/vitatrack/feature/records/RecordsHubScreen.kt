package com.amaro.vitatrack.feature.records

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaScreenHeader
import com.amaro.vitatrack.core.designsystem.components.VitaSegmentedTabs
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.data.repository.WeightRepositoryImpl
import com.amaro.vitatrack.data.repository.WellbeingRepositoryImpl
import com.amaro.vitatrack.feature.calendar.CalendarRoute
import com.amaro.vitatrack.feature.weight.WeightFormScreen
import com.amaro.vitatrack.feature.weight.WeightScreen
import com.amaro.vitatrack.feature.weight.WeightViewModel
import com.amaro.vitatrack.feature.wellbeing.WellbeingScreen
import com.amaro.vitatrack.feature.wellbeing.WellbeingViewModel

private val hubTabs = listOf(
    "Actividades",
    "Bienestar",
    "Calendario",
    "Peso"
)

@Composable
fun RecordsHubScreen(
    recordsViewModel: RecordsViewModel,
    modifier: Modifier = Modifier
) {

    val context =
        LocalContext.current.applicationContext

    val wellbeingFactory = remember(context) {

        val database =
            VitaTrackDatabase.getInstance(context)

        val repository =
            WellbeingRepositoryImpl(
                wellbeingDao =
                    database.wellbeingDao()
            )

        WellbeingViewModel.factory(
            repository = repository
        )
    }

    val wellbeingViewModel: WellbeingViewModel =
        viewModel(
            factory = wellbeingFactory
        )

    val weightFactory = remember(context) {

        val database =
            VitaTrackDatabase.getInstance(context)

        val repository =
            WeightRepositoryImpl(
                weightRecordDao =
                    database.weightRecordDao()
            )

        WeightViewModel.factory(
            repository = repository
        )
    }

    val weightViewModel: WeightViewModel =
        viewModel(
            factory = weightFactory
        )

    val recordsState by recordsViewModel.uiState
        .collectAsStateWithLifecycle()

    val wellbeingState by wellbeingViewModel.uiState
        .collectAsStateWithLifecycle()

    val weightState by weightViewModel.uiState
        .collectAsStateWithLifecycle()

    var selectedSection by rememberSaveable {

        mutableStateOf("activities")
    }

    var recordsFormOpen by rememberSaveable {

        mutableStateOf(false)
    }

    val stateHolder =
        rememberSaveableStateHolder()

    val wellbeingRequiresAttention =
        wellbeingState.isFormOpen ||
                wellbeingState.isBusy ||
                wellbeingState.recordToDelete != null

    val activeSection = if (
        wellbeingRequiresAttention
    ) {

        "wellbeing"

    } else {

        selectedSection
    }

    val navigationEnabled =
        !recordsState.isBusy &&
                recordsState.activityToDelete == null &&
                !wellbeingRequiresAttention &&
                !weightState.isFormOpen

    val showHubHeader = when (activeSection) {

        "activities" -> !recordsFormOpen

        "wellbeing" -> !wellbeingState.isFormOpen &&
                !wellbeingState.isHistoryOpen

        "weight" -> !weightState.isFormOpen

        else -> true
    }

    val headerTitle = when (activeSection) {

        "activities" -> "Mis registros"

        "wellbeing" -> "Bienestar"

        "weight" -> "Mi peso"

        else -> "Calendario"
    }

    val headerSubtitle = when (activeSection) {

        "activities" -> "Tu historial en un solo lugar"

        "wellbeing" ->
            "Tú decides cuándo registrar y qué información guardar."

        "weight" ->
            "Promedio semanal de tus registros"

        else -> "Consulta tus registros por fecha."
    }

    BackHandler(
        enabled = activeSection == "calendar"
    ) {

        if (navigationEnabled) {

            selectedSection = "activities"
        }
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {

        if (showHubHeader) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal =
                            VitaDimensions.screenPadding
                    )
                    .padding(
                        top = VitaDimensions.spaceLarge
                    ),
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceMedium
                    )
            ) {

                VitaScreenHeader(
                    title = headerTitle,
                    subtitle = headerSubtitle
                )

                VitaSegmentedTabs(
                    tabs = hubTabs,
                    selectedIndex = when (activeSection) {

                        "wellbeing" -> 1

                        "calendar" -> 2

                        "weight" -> 3

                        else -> 0
                    },
                    enabled = navigationEnabled,
                    onSelected = { index ->

                        if (navigationEnabled) {

                            when (index) {

                                0 -> {

                                    wellbeingViewModel
                                        .closeHistory()

                                    selectedSection =
                                        "activities"
                                }

                                1 -> {

                                    selectedSection =
                                        "wellbeing"
                                }

                                2 -> {

                                    wellbeingViewModel
                                        .closeHistory()

                                    selectedSection =
                                        "calendar"
                                }

                                3 -> {

                                    wellbeingViewModel
                                        .closeHistory()

                                    selectedSection =
                                        "weight"
                                }
                            }
                        }
                    }
                )
            }
        }

        Spacer(
            modifier = Modifier.height(
                VitaDimensions.spaceSmall
            )
        )

        when (activeSection) {

            "wellbeing" -> {

                WellbeingScreen(
                    uiState = wellbeingState,

                    viewModel = wellbeingViewModel,

                    onBackToActivities = {

                        if (navigationEnabled) {

                            wellbeingViewModel.closeHistory()

                            selectedSection =
                                "activities"
                        }
                    },

                    modifier = Modifier.weight(1f)
                )
            }

            "calendar" -> {

                stateHolder.SaveableStateProvider(
                    key = "calendar"
                ) {

                    CalendarRoute(
                        modifier =
                            Modifier.weight(1f)
                    )
                }
            }

            "weight" -> {

                if (weightState.isFormOpen) {

                    WeightFormScreen(
                        uiState = weightState,

                        onBack =
                            weightViewModel::cancelForm,

                        onWeightChange =
                            weightViewModel::updateWeightInput,

                        onStepWeight =
                            weightViewModel::stepWeight,

                        onDateSelected =
                            weightViewModel::updateSelectedDate,

                        onNotesChange =
                            weightViewModel::updateNotes,

                        onSave = weightViewModel::save,

                        onRequestDelete =
                            weightViewModel::requestDeleteEditing,

                        onCancelDelete =
                            weightViewModel::cancelDelete,

                        onConfirmDelete =
                            weightViewModel::confirmDelete,

                        modifier = Modifier.weight(1f)
                    )

                } else {

                    WeightScreen(
                        uiState = weightState,

                        onRegisterWeight =
                            weightViewModel::startCreating,

                        onRecordClick =
                            weightViewModel::startEditing,

                        onDismissSuccess =
                            weightViewModel::dismissSuccessMessage,

                        onRetry =
                            weightViewModel::retryLoading,

                        modifier = Modifier.weight(1f)
                    )
                }
            }

            else -> {

                stateHolder.SaveableStateProvider(
                    key = "activities"
                ) {

                    RecordsScreen(
                        uiState = recordsState,

                        onTitleChange =
                            recordsViewModel::onTitleChange,

                        onTypeChange =
                            recordsViewModel::onTypeChange,

                        onNotesChange =
                            recordsViewModel::onNotesChange,

                        onSave =
                            recordsViewModel::saveActivity,

                        onEdit =
                            recordsViewModel::startEditing,

                        onCancelForm =
                            recordsViewModel::cancelForm,

                        onDeleteRequest =
                            recordsViewModel::requestDelete,

                        onDeleteConfirm =
                            recordsViewModel::confirmDelete,

                        onDeleteCancel =
                            recordsViewModel::cancelDelete,

                        onSearchChange =
                            recordsViewModel::onSearchQueryChange,

                        onFilterChange =
                            recordsViewModel::onFilterChange,

                        onClearFilters =
                            recordsViewModel::clearFilters,

                        onRetry =
                            recordsViewModel::retryLoading,

                        onFormVisibilityChange = { open ->

                            recordsFormOpen = open
                        },

                        modifier =
                            Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
