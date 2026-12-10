package com.amaro.vitatrack.feature.sessions

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton

@Composable
fun SessionScreen(
    viewModel: SessionViewModel,
    onBackToLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {

    val uiState by viewModel.uiState
        .collectAsStateWithLifecycle()

    var showHistory by rememberSaveable {
        mutableStateOf(false)
    }

    when {

        uiState.isSummaryOpen -> {

            SessionSummaryScreen(
                uiState = uiState,
                onSave =
                    viewModel::saveSession,
                onBack =
                    viewModel::backToForm,
                modifier = modifier
            )
        }

        uiState.isFormOpen -> {

            SessionFormScreen(
                uiState = uiState,
                onTitleChange =
                    viewModel::onTitleChange,
                onNotesChange =
                    viewModel::onNotesChange,
                onDurationChange =
                    viewModel::onDurationChange,
                onRoutineChange =
                    viewModel::onRoutineChange,
                onExerciseToggle =
                    viewModel::toggleExercise,
                onClearExercises =
                    viewModel::clearSelectedExercises,
                onRetryCatalog =
                    viewModel::retryCatalog,
                onRetryRoutines =
                    viewModel::retryRoutines,
                onReview =
                    viewModel::reviewSession,
                onCancel =
                    viewModel::cancelSession,
                modifier = modifier
            )
        }

        showHistory -> {

            SessionHistoryScreen(
                uiState = uiState,
                onRetry =
                    viewModel::retryLoading,
                onRetryCatalog =
                    viewModel::retryCatalog,
                onBack = {
                    showHistory = false
                },
                modifier = modifier
            )
        }

        else -> {

            BackHandler(enabled = true) {

                onBackToLibrary()
            }

            SessionStartScreen(
                uiState = uiState,
                onCreate =
                    viewModel::startCreating,
                onStartFromRoutine =
                    viewModel::startFromRoutine,
                onRetryCatalog =
                    viewModel::retryCatalog,
                onRetryRoutines =
                    viewModel::retryRoutines,
                onRetryLoading =
                    viewModel::retryLoading,
                onClearSuccessMessage =
                    viewModel::clearSuccessMessage,
                onOpenHistory = {
                    showHistory = true
                },
                modifier = modifier
            )
        }
    }
}

@Composable
private fun SessionStartScreen(
    uiState: SessionUiState,
    onCreate: () -> Unit,
    onStartFromRoutine: (Long) -> Unit,
    onRetryCatalog: () -> Unit,
    onRetryRoutines: () -> Unit,
    onRetryLoading: () -> Unit,
    onClearSuccessMessage: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier
) {

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            VitaDimensions.screenPadding
        ),
        verticalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceLarge
            )
    ) {

        item {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
            ) {

                Text(
                    text = "Entrenamiento",
                    style =
                        MaterialTheme.typography.headlineLarge
                )

                Text(
                    text = "Entrenamiento en casa",
                    style =
                        MaterialTheme.typography.bodyLarge,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {

            Text(
                text = "Sesiones de actividad",
                style =
                    MaterialTheme.typography.headlineSmall
            )
        }

        uiState.successMessage?.let { message ->

            item {

                VitaCard {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceSmall
                            )
                    ) {

                        Text(
                            text = message,
                            style =
                                MaterialTheme.typography.titleMedium,
                            color =
                                MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "Tu información se ha guardado en este dispositivo.",
                            style =
                                MaterialTheme.typography.bodyMedium,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        TextButton(
                            onClick =
                                onClearSuccessMessage
                        ) {

                            Text("Cerrar")
                        }
                    }
                }
            }
        }

        item {

            VitaCard {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceMedium
                        )
                ) {

                    Text(
                        text = "Registrar sesión",
                        style =
                            MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Guarda las actividades realizadas y tus observaciones personales.",
                        style =
                            MaterialTheme.typography.bodyMedium,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    VitaButton(
                        text = "Nuevo registro",
                        enabled =
                            uiState.canStartSession,
                        onClick = onCreate
                    )
                }
            }
        }

        item {

            VitaCard {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceMedium
                        )
                ) {

                    Text(
                        text = "Registros guardados",
                        style =
                            MaterialTheme.typography.titleLarge
                    )

                    when {

                        uiState.isLoading -> {

                            Text(
                                text = "Cargando registros...",
                                style =
                                    MaterialTheme.typography.bodySmall
                            )
                        }

                        uiState.loadError != null -> {

                            Text(
                                text =
                                    uiState.loadError.orEmpty(),
                                color =
                                    MaterialTheme.colorScheme.error
                            )

                            VitaOutlinedButton(
                                text = "Reintentar registros",
                                onClick = onRetryLoading
                            )
                        }

                        uiState.isEmpty -> {

                            Text(
                                text = "Todavía no tienes sesiones guardadas.",
                                style =
                                    MaterialTheme.typography.bodyMedium,
                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        else -> {

                            Text(
                                text = "Consulta tus sesiones anteriores y sus detalles.",
                                style =
                                    MaterialTheme.typography.bodyMedium,
                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    VitaOutlinedButton(
                        text = "Ver historial",
                        enabled = !uiState.isSaving,
                        onClick = onOpenHistory
                    )
                }
            }
        }

        if (uiState.isCatalogLoading) {

            item {

                CircularProgressIndicator()
            }
        }

        uiState.catalogError?.let { error ->

            item {

                VitaCard {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceMedium
                            )
                    ) {

                        Text(
                            text = error,
                            color =
                                MaterialTheme.colorScheme.error
                        )

                        VitaOutlinedButton(
                            text = "Reintentar catálogo",
                            onClick = onRetryCatalog
                        )
                    }
                }
            }
        }

        item {

            Text(
                text = "Registrar desde una rutina",
                style =
                    MaterialTheme.typography.titleLarge
            )
        }

        when {

            uiState.isRoutinesLoading -> {

                item {

                    CircularProgressIndicator()
                }
            }

            uiState.routinesError != null -> {

                item {

                    VitaCard {

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceMedium
                                )
                        ) {

                            Text(
                                text =
                                    uiState.routinesError.orEmpty(),
                                color =
                                    MaterialTheme.colorScheme.error
                            )

                            VitaOutlinedButton(
                                text = "Reintentar rutinas",
                                onClick = onRetryRoutines
                            )
                        }
                    }
                }
            }

            uiState.routines.isEmpty() -> {

                item {

                    VitaCard {

                        Text(
                            text = "Todavía no tienes rutinas guardadas.",
                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "Puedes crear una en Mis rutinas o realizar un registro individual.",
                            style =
                                MaterialTheme.typography.bodyMedium,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            else -> {

                items(
                    items = uiState.routines,
                    key = { it.id }
                ) { routine ->

                    VitaCard {

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceMedium
                                )
                        ) {

                            Text(
                                text = routine.name,
                                style =
                                    MaterialTheme.typography.titleMedium
                            )

                            if (
                                routine.description.isNotBlank()
                            ) {

                                Text(
                                    text = routine.description,
                                    style =
                                        MaterialTheme.typography.bodyMedium,
                                    color =
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            VitaOutlinedButton(
                                text = "Registrar sesión",
                                enabled =
                                    uiState.canStartSession,
                                onClick = {

                                    onStartFromRoutine(
                                        routine.id
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}