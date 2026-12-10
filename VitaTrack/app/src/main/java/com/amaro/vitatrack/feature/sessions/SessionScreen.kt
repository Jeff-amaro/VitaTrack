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

        uiState.isHistoryOpen -> {

            SessionHistoryScreen(
                uiState = uiState,
                onRetry =
                    viewModel::retryLoading,
                onRetryCatalog =
                    viewModel::retryCatalog,
                onEdit =
                    viewModel::startEditing,
                onDeleteRequest =
                    viewModel::requestDelete,
                onDeleteConfirm =
                    viewModel::confirmDelete,
                onDeleteCancel =
                    viewModel::cancelDelete,
                onClearSuccessMessage =
                    viewModel::clearSuccessMessage,
                onBack =
                    viewModel::closeHistory,
                modifier = modifier
            )
        }

        else -> {

            BackHandler(enabled = true) {

                if (!uiState.isBusy) {
                    onBackToLibrary()
                }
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
                onOpenHistory =
                    viewModel::openHistory,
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

                    Text(
                        text = message,
                        style =
                            MaterialTheme.typography.titleMedium,
                        color =
                            MaterialTheme.colorScheme.primary
                    )

                    TextButton(
                        onClick = onClearSuccessMessage
                    ) {
                        Text("Cerrar")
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

                            Text("Cargando registros...")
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
                                enabled = !uiState.isBusy,
                                onClick = onRetryLoading
                            )
                        }

                        uiState.isEmpty -> {

                            Text(
                                text = "Todavía no tienes sesiones guardadas."
                            )
                        }

                        else -> {

                            Text(
                                text = "Consulta y administra tus registros anteriores."
                            )
                        }
                    }

                    VitaOutlinedButton(
                        text = "Ver historial",
                        enabled = !uiState.isBusy,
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

                    Text(
                        text = error,
                        color =
                            MaterialTheme.colorScheme.error
                    )

                    VitaOutlinedButton(
                        text = "Reintentar catálogo",
                        enabled = !uiState.isBusy,
                        onClick = onRetryCatalog
                    )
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

                        Text(
                            text =
                                uiState.routinesError.orEmpty(),
                            color =
                                MaterialTheme.colorScheme.error
                        )

                        VitaOutlinedButton(
                            text = "Reintentar rutinas",
                            enabled = !uiState.isBusy,
                            onClick = onRetryRoutines
                        )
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

                            if (routine.description.isNotBlank()) {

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