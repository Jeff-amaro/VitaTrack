package com.amaro.vitatrack.feature.routines

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.semantics.Role
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaTextField
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.validation.RoutineValidator
import com.amaro.vitatrack.feature.library.components.ExerciseCategoryIcon

@Composable
fun RoutineFormScreen(
    uiState: RoutineUiState,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onExerciseToggle: (String) -> Unit,
    onClearExercises: () -> Unit,
    onRetryCatalog: () -> Unit,
    onRetryLoading: () -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {

    var showDiscardDialog by rememberSaveable {

        mutableStateOf(false)
    }

    val requestCancel: () -> Unit = {

        if (!uiState.isSaving) {

            if (uiState.hasDraft) {

                showDiscardDialog = true

            } else {

                onCancel()
            }
        }
    }

    BackHandler(enabled = true) {

        requestCancel()
    }

    if (showDiscardDialog) {

        AlertDialog(
            onDismissRequest = {
                showDiscardDialog = false
            },
            title = {
                Text("¿Descartar cambios?")
            },
            text = {
                Text(
                    "Los cambios que todavía no guardaste se perderán."
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onCancel()
                    }
                ) {

                    Text("Descartar")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showDiscardDialog = false
                    }
                ) {

                    Text("Seguir editando")
                }
            }
        )
    }

    val showNameError =
        uiState.name.isNotEmpty() &&
                uiState.nameError != null

    val catalogAvailable =
        !uiState.isCatalogLoading &&
                uiState.catalogError == null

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

            TextButton(
                enabled = !uiState.isSaving,
                onClick = requestCancel
            ) {

                Text("← Volver a mis rutinas")
            }

            Text(
                text = if (uiState.isEditing) {
                    "Editar rutina"
                } else {
                    "Nueva rutina"
                },
                style =
                    MaterialTheme.typography.headlineLarge
            )

            Text(
                text = "Organiza los ejercicios que quieras consultar.",
                style =
                    MaterialTheme.typography.bodyMedium,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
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
                        text = "Información de la rutina",
                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    VitaTextField(
                        value = uiState.name,
                        onValueChange = onNameChange,
                        label = "Nombre",
                        placeholder =
                            "Ej. Movilidad en casa",
                        enabled = uiState.formEnabled,
                        isError = showNameError,
                        supportingText =
                            if (showNameError) {

                                uiState.nameError

                            } else {

                                "${uiState.name.length}/${RoutineValidator.MAX_NAME_LENGTH} caracteres"
                            }
                    )

                    VitaTextField(
                        value = uiState.description,
                        onValueChange =
                            onDescriptionChange,
                        label = "Descripción opcional",
                        placeholder =
                            "Escribe una breve descripción",
                        enabled = uiState.formEnabled,
                        singleLine = false,
                        isError =
                            uiState.descriptionError != null,
                        supportingText =
                            uiState.descriptionError
                                ?: "${uiState.description.length}/${RoutineValidator.MAX_DESCRIPTION_LENGTH} caracteres"
                    )
                }
            }
        }

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Ejercicios seleccionados",
                    modifier = Modifier.weight(1f),
                    style =
                        MaterialTheme.typography.titleMedium
                )

                Text(
                    text =
                        "${uiState.selectedExerciseCount}",
                    style =
                        MaterialTheme.typography.labelLarge,
                    color =
                        MaterialTheme.colorScheme.primary
                )
            }
        }

        item {

            VitaCard {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceSmall
                        )
                ) {

                    if (
                        uiState.selectedExerciseIds.isEmpty()
                    ) {

                        Text(
                            text = "Selecciona al menos un ejercicio del catálogo.",
                            style =
                                MaterialTheme.typography.bodyMedium,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )

                    } else {

                        uiState.selectedExerciseIds
                            .forEachIndexed {
                                    index, exerciseId ->

                                val exercise =
                                    uiState.availableExercises
                                        .firstOrNull {
                                            it.id == exerciseId
                                        }

                                Row(
                                    modifier =
                                        Modifier.fillMaxWidth(),
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {

                                    Text(
                                        text = "${index + 1}. ${exercise?.name ?: exerciseId}",
                                        modifier =
                                            Modifier.weight(1f),
                                        style =
                                            MaterialTheme.typography.bodyMedium
                                    )

                                    TextButton(
                                        enabled =
                                            uiState.formEnabled,
                                        onClick = {

                                            onExerciseToggle(
                                                exerciseId
                                            )
                                        }
                                    ) {

                                        Text("Quitar")
                                    }
                                }
                            }

                        VitaOutlinedButton(
                            text = "Limpiar selección",
                            enabled = uiState.formEnabled,
                            onClick = onClearExercises
                        )
                    }

                    if (
                        uiState.selectedExerciseIds
                            .isNotEmpty() &&
                        uiState.exercisesError != null
                    ) {

                        Text(
                            text = uiState.exercisesError.orEmpty(),
                            color =
                                MaterialTheme.colorScheme.error,
                            style =
                                MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        item {

            Text(
                text = "Catálogo de ejercicios",
                style =
                    MaterialTheme.typography.titleLarge
            )
        }

        when {

            uiState.isCatalogLoading -> {

                item {

                    CircularProgressIndicator()
                }
            }

            uiState.catalogError != null -> {

                item {

                    VitaCard {

                        Text(
                            text = uiState.catalogError,
                            color =
                                MaterialTheme.colorScheme.error
                        )

                        VitaOutlinedButton(
                            text = "Reintentar catálogo",
                            enabled = !uiState.isSaving,
                            onClick = onRetryCatalog
                        )
                    }
                }
            }

            uiState.availableExercises.isEmpty() -> {

                item {

                    Text(
                        text = "No hay ejercicios disponibles."
                    )
                }
            }

            else -> {

                items(
                    items = uiState.availableExercises,
                    key = { it.id }
                ) { exercise ->

                    RoutineExerciseOption(

                        exercise = exercise,

                        selected =
                            uiState.isExerciseSelected(
                                exercise.id
                            ),

                        enabled =
                            uiState.formEnabled &&
                                    catalogAvailable,

                        onToggle = {

                            onExerciseToggle(
                                exercise.id
                            )
                        }
                    )
                }
            }
        }

        uiState.loadError?.let { error ->

            item {

                VitaCard {

                    Text(
                        text = error,
                        color =
                            MaterialTheme.colorScheme.error
                    )

                    VitaOutlinedButton(
                        text = "Reintentar rutinas",
                        enabled = !uiState.isSaving,
                        onClick = onRetryLoading
                    )
                }
            }
        }

        uiState.saveError?.let { error ->

            item {

                Text(
                    text = error,
                    color =
                        MaterialTheme.colorScheme.error
                )
            }
        }

        item {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceMedium
                    )
            ) {

                VitaButton(
                    text = when {

                        uiState.isSaving ->
                            "Guardando..."

                        uiState.isEditing ->
                            "Guardar cambios"

                        else ->
                            "Guardar rutina"
                    },
                    enabled = uiState.canSave,
                    onClick = onSave
                )

                VitaOutlinedButton(
                    text = "Cancelar",
                    enabled = !uiState.isSaving,
                    onClick = requestCancel
                )
            }
        }
    }
}

@Composable
private fun RoutineExerciseOption(
    exercise: Exercise,
    selected: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit
) {

    VitaCard {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = selected,
                    enabled = enabled,
                    role = Role.Checkbox,
                    onValueChange = {
                        onToggle()
                    }
                )
                .padding(
                    vertical =
                        VitaDimensions.spaceSmall
                ),
            verticalAlignment =
                Alignment.CenterVertically,
            horizontalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
        ) {

            ExerciseCategoryIcon(
                category = exercise.category
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceExtraSmall
                    )
            ) {

                Text(
                    text = exercise.name,
                    style =
                        MaterialTheme.typography.titleSmall
                )

                Text(
                    text = exercise.category.label,
                    style =
                        MaterialTheme.typography.labelMedium,
                    color =
                        MaterialTheme.colorScheme.primary
                )

                Text(
                    text = exercise.equipmentLabel,
                    style =
                        MaterialTheme.typography.bodySmall,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Checkbox(
                checked = selected,
                enabled = enabled,
                onCheckedChange = null
            )
        }
    }
}