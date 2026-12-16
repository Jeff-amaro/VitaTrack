package com.amaro.vitatrack.feature.routines.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.amaro.vitatrack.domain.model.ExerciseRoutine
import com.amaro.vitatrack.feature.library.components.ExerciseCategoryIcon

@Composable
fun RoutineCard(
    routine: ExerciseRoutine,
    availableExercises: List<Exercise>,
    catalogAvailable: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    actionsEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {

    var expanded by rememberSaveable(routine.id) {
        mutableStateOf(false)
    }

    val exercisesById =
        availableExercises.associateBy {
            it.id
        }

    VitaCard(modifier = modifier) {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
        ) {

            Text(
                text = routine.name,
                style =
                    MaterialTheme.typography.titleLarge,
                color =
                    MaterialTheme.colorScheme.onSurface
            )

            Surface(
                color =
                    MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(
                    VitaDimensions.radiusSmall
                )
            ) {

                Text(
                    text = if (routine.exerciseCount == 1) {
                        "1 ejercicio"
                    } else {
                        "${routine.exerciseCount} ejercicios"
                    },
                    modifier = Modifier.padding(
                        horizontal = VitaDimensions.spaceMedium,
                        vertical = VitaDimensions.spaceExtraSmall
                    ),
                    style =
                        MaterialTheme.typography.labelMedium,
                    color =
                        MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            if (routine.description.isNotBlank()) {

                Text(
                    text = routine.description,
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(
                color =
                    MaterialTheme.colorScheme.outlineVariant
            )

            TextButton(
                onClick = {
                    expanded = !expanded
                },
                enabled = actionsEnabled
            ) {

                Text(
                    text = if (expanded) {
                        "Ocultar ejercicios"
                    } else {
                        "Ver ejercicios"
                    }
                )
            }

            if (expanded) {

                if (!catalogAvailable) {

                    Text(
                        text = "La información del catálogo no está disponible en este momento.",
                        style =
                            MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                routine.exercises.forEachIndexed {
                        index, routineExercise ->

                    val exerciseId =
                        routineExercise.exerciseId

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
                                MaterialTheme.typography.labelLarge,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (exercise != null) {

                            ExerciseCategoryIcon(
                                category = exercise.category
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceExtraSmall
                                )
                        ) {

                            Text(
                                text = exercise?.name
                                    ?: "Ejercicio no disponible",
                                style =
                                    MaterialTheme.typography.titleSmall
                            )

                            Text(
                                text = buildString {

                                    append(
                                        exercise?.category?.label
                                            ?: exerciseId
                                    )

                                    append(" · ")
                                    append(
                                        routineExercise.summary
                                    )
                                },
                                style =
                                    MaterialTheme.typography.bodySmall,
                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (index < routine.exercises.lastIndex) {

                        HorizontalDivider(
                            color =
                                MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }

            HorizontalDivider(
                color =
                    MaterialTheme.colorScheme.outlineVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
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