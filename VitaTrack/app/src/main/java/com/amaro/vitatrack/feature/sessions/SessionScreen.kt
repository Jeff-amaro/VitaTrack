package com.amaro.vitatrack.feature.sessions

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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

            SessionPreview(
                uiState = uiState,
                onBack = viewModel::backToForm,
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
                        enabled = uiState.canStartSession,
                        onClick = onCreate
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
                                text = uiState.routinesError.orEmpty(),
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
                                enabled = uiState.canStartSession,
                                onClick = {
                                    onStartFromRoutine(routine.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionPreview(
    uiState: SessionUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {

    val session =
        uiState.pendingSession ?: return

    val exercisesById =
        uiState.availableExercises.associateBy {
            it.id
        }

    BackHandler(enabled = true) {

        onBack()
    }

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

            Text(
                text = "Vista previa de sesión",
                style =
                    MaterialTheme.typography.headlineLarge
            )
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
                        text = session.title,
                        style =
                            MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = if (session.hasRoutine) {
                            "Registro desde una rutina"
                        } else {
                            "Registro individual"
                        },
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider()

                    Text(
                        text = "Actividades registradas",
                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    session.exerciseIds.forEach {
                            exerciseId ->

                        Text(
                            text = exercisesById[exerciseId]?.name
                                ?: "Ejercicio no disponible"
                        )
                    }

                    HorizontalDivider()

                    Text(
                        text = "Duración registrada",
                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = session.durationMinutes?.let {
                            "$it minutos"
                        } ?: "No especificada"
                    )

                    HorizontalDivider()

                    Text(
                        text = "Observaciones",
                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = session.notes.ifBlank {
                            "Sin observaciones"
                        }
                    )
                }
            }
        }

        item {

            Text(
                text = "Vista previa. El registro todavía no se ha guardado.",
                style =
                    MaterialTheme.typography.bodySmall,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            VitaOutlinedButton(
                text = "Volver al formulario",
                onClick = onBack
            )
        }
    }
}