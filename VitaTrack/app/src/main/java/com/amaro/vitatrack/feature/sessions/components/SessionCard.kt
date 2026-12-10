package com.amaro.vitatrack.feature.sessions.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.model.ExerciseSession
import com.amaro.vitatrack.feature.library.components.ExerciseCategoryIcon
import java.text.DateFormat
import java.util.Date

@Composable
fun SessionCard(
    session: ExerciseSession,
    availableExercises: List<Exercise>,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    actionsEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {

    var expanded by rememberSaveable(session.id) {
        mutableStateOf(false)
    }

    val exercisesById =
        availableExercises.associateBy { it.id }

    val formattedDate =
        DateFormat.getDateTimeInstance(
            DateFormat.MEDIUM,
            DateFormat.SHORT
        ).format(
            Date(session.recordedAtMillis)
        )

    VitaCard(modifier = modifier) {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
        ) {

            Text(
                text = formattedDate,
                style =
                    MaterialTheme.typography.labelMedium,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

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
                style =
                    MaterialTheme.typography.bodySmall,
                color =
                    MaterialTheme.colorScheme.primary
            )

            HorizontalDivider()

            TextButton(
                enabled = actionsEnabled,
                onClick = {
                    expanded = !expanded
                }
            ) {

                Text(
                    if (expanded) {
                        "Ocultar detalles"
                    } else {
                        "Ver detalles"
                    }
                )
            }

            if (expanded) {

                Text(
                    text = "Actividades registradas",
                    style =
                        MaterialTheme.typography.titleMedium
                )

                session.exerciseIds.forEachIndexed {
                        index, exerciseId ->

                    val exercise =
                        exercisesById[exerciseId]

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceSmall
                            )
                    ) {

                        Text(
                            text = "${index + 1}.",
                            style =
                                MaterialTheme.typography.labelMedium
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
                                text = exercise?.category?.label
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
                    },
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                TextButton(
                    onClick = onEdit,
                    enabled = actionsEnabled
                ) {
                    Text("Editar")
                }

                TextButton(
                    onClick = onDelete,
                    enabled = actionsEnabled
                ) {

                    Text(
                        text = "Eliminar",
                        color = if (actionsEnabled) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurface
                                .copy(alpha = 0.38f)
                        }
                    )
                }
            }
        }
    }
}