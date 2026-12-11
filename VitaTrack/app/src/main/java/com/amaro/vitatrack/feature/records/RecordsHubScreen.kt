package com.amaro.vitatrack.feature.records

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.data.repository.WellbeingRepositoryImpl
import com.amaro.vitatrack.feature.calendar.CalendarRoute
import com.amaro.vitatrack.feature.wellbeing.WellbeingScreen
import com.amaro.vitatrack.feature.wellbeing.WellbeingViewModel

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

    val recordsState by recordsViewModel.uiState
        .collectAsStateWithLifecycle()

    val wellbeingState by wellbeingViewModel.uiState
        .collectAsStateWithLifecycle()

    var selectedSection by rememberSaveable {

        mutableStateOf("activities")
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
                !wellbeingRequiresAttention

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

        if (!wellbeingState.isFormOpen) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(
                        rememberScrollState()
                    )
                    .padding(
                        horizontal =
                            VitaDimensions.screenPadding,
                        vertical =
                            VitaDimensions.spaceSmall
                    ),
                horizontalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceMedium
                    )
            ) {

                FilterChip(
                    selected =
                        activeSection == "activities",
                    enabled = navigationEnabled,
                    onClick = {

                        wellbeingViewModel.closeHistory()

                        selectedSection =
                            "activities"
                    },
                    label = {

                        Text("Actividades")
                    }
                )

                FilterChip(
                    selected =
                        activeSection == "wellbeing",
                    enabled = navigationEnabled,
                    onClick = {

                        selectedSection =
                            "wellbeing"
                    },
                    label = {

                        Text("Bienestar")
                    }
                )

                FilterChip(
                    selected =
                        activeSection == "calendar",
                    enabled = navigationEnabled,
                    onClick = {

                        wellbeingViewModel.closeHistory()

                        selectedSection =
                            "calendar"
                    },
                    label = {

                        Text("Calendario")
                    }
                )
            }
        }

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

                        modifier =
                            Modifier.weight(1f)
                    )
                }
            }
        }
    }
}