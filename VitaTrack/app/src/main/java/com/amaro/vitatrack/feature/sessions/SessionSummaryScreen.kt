package com.amaro.vitatrack.feature.sessions

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.feature.library.components.ExerciseCategoryIcon
import java.text.DateFormat
import java.util.Date

@Composable
fun SessionSummaryScreen(
    uiState: SessionUiState,
    onSave: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {

    val session = uiState.pendingSession ?: return

    var showConfirmation by rememberSaveable {
        mutableStateOf(false)
    }

    val exercisesById =
        uiState.availableExercises.associateBy {
            it.id
        }

    val formattedDate =
        DateFormat.getDateTimeInstance(
            DateFormat.MEDIUM,
            DateFormat.SHORT
        ).format(
            Date(session.recordedAtMillis)
        )

    BackHandler(enabled = true) {

        if (!uiState.isBusy) {
            onBack()
        }
    }

    if (showConfirmation && !uiState.isBusy) {

        AlertDialog(
            onDismissRequest = {
                showConfirmation = false
            },
            title = {
                Text(
                    if (uiState.isEditing) {
                        "¿Guardar cambios?"
                    } else {
                        "¿Guardar sesión?"
                    }
                )
            },
            text = {
                Text(
                    if (uiState.isEditing) {
                        "Se actualizará el registro existente."
                    } else {
                        "El registro se almacenará en tu dispositivo."
                    }
                )
            },
            confirmButton = {

                TextButton(
                    enabled = uiState.canSave,
                    onClick = {
                        showConfirmation = false
                        onSave()
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showConfirmation = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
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

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
            ) {

                TextButton(
                    enabled = !uiState.isBusy,
                    onClick = onBack
                ) {
                    Text("← Volver al formulario")
                }

                Text(
                    text = if (uiState.isEditing) {
                        "Resumen de cambios"
                    } else {
                        "Resumen de sesión"
                    },
                    style =
                        MaterialTheme.typography.headlineLarge
                )

                Text(
                    text = "Revisa la información antes de guardarla.",
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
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
                        text = "Información de la sesión",
                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    HorizontalDivider()

                    SessionSummaryField(
                        label = "Nombre",
                        value = session.title
                    )

                    SessionSummaryField(
                        label = "Fecha del registro",
                        value = formattedDate
                    )

                    SessionSummaryField(
                        label = "Origen",
                        value = if (session.hasRoutine) {
                            uiState.sourceRoutine?.name
                                ?: "Registro desde una rutina"
                        } else {
                            "Registro individual"
                        }
                    )

                    SessionSummaryField(
                        label = "Duración registrada",
                        value =
                            session.durationMinutes?.let {
                                "$it minutos"
                            } ?: "No especificada"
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
                        text = "Actividades realizadas",
                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    HorizontalDivider()

                    session.exerciseIds.forEachIndexed {
                            index, exerciseId ->

                        val exercise =
                            exercisesById[exerciseId]

                        Row(
                            modifier =
                                Modifier.fillMaxWidth(),
                            verticalAlignment =
                                Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceMedium
                                )
                        ) {

                            Text(
                                text = "${index + 1}.",
                                style =
                                    MaterialTheme.typography.labelLarge
                            )

                            if (exercise != null) {
                                ExerciseCategoryIcon(
                                    category = exercise.category
                                )
                            }

                            Column(
                                modifier =
                                    Modifier.weight(1f)
                            ) {

                                Text(
                                    text = exercise?.name
                                        ?: "Ejercicio no disponible",
                                    style =
                                        MaterialTheme.typography.titleSmall
                                )

                                Text(
                                    text =
                                        exercise?.category?.label
                                            ?: exerciseId,
                                    style =
                                        MaterialTheme.typography.bodySmall,
                                    color =
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (
                            index <
                            session.exerciseIds.lastIndex
                        ) {
                            HorizontalDivider()
                        }
                    }
                }
            }
        }

        item {

            VitaCard {

                SessionSummaryField(
                    label = "Observaciones",
                    value = session.notes.ifBlank {
                        "Sin observaciones"
                    }
                )
            }
        }

        uiState.saveError?.let { error ->

            item {

                VitaCard {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceSmall
                            )
                    ) {

                        Text(
                            text = error,
                            color =
                                MaterialTheme.colorScheme.error
                        )

                        Text(
                            text = "Tu registro sigue disponible. Puedes reintentar el guardado.",
                            style =
                                MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        if (uiState.isSaving) {

            item {

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        item {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceMedium
                    )
            ) {

                Text(
                    text = "La información se almacenará localmente en este dispositivo.",
                    style =
                        MaterialTheme.typography.bodySmall,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                VitaButton(
                    text = when {

                        uiState.isSaving ->
                            "Guardando..."

                        uiState.isEditing ->
                            "Guardar cambios"

                        else ->
                            "Guardar sesión"
                    },
                    enabled = uiState.canSave,
                    onClick = {
                        showConfirmation = true
                    }
                )

                VitaOutlinedButton(
                    text = "Volver al formulario",
                    enabled = !uiState.isBusy,
                    onClick = onBack
                )
            }
        }
    }
}

@Composable
private fun SessionSummaryField(
    label: String,
    value: String
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceExtraSmall
            )
    ) {

        Text(
            text = label,
            style =
                MaterialTheme.typography.labelMedium,
            color =
                MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style =
                MaterialTheme.typography.bodyLarge,
            color =
                MaterialTheme.colorScheme.onSurface
        )
    }
}