package com.amaro.vitatrack.feature.sessions

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.text.input.KeyboardType
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaTextField
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.validation.SessionValidator
import com.amaro.vitatrack.feature.library.components.ExerciseCategoryIcon

@Composable
fun SessionFormScreen(
    uiState: SessionUiState,
    onTitleChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onDurationChange: (String) -> Unit,
    onRoutineChange: (Long?) -> Unit,
    onExerciseToggle: (String) -> Unit,
    onClearExercises: () -> Unit,
    onRetryCatalog: () -> Unit,
    onRetryRoutines: () -> Unit,
    onReview: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {

    var showDiscardDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var routineMenuExpanded by rememberSaveable {
        mutableStateOf(false)
    }

    val requestCancel: () -> Unit = {

        if (!uiState.isBusy) {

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

    val showTitleError =
        uiState.title.isNotEmpty() &&
                uiState.titleError != null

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
                    onClick = requestCancel,
                    enabled = !uiState.isBusy
                ) {
                    Text(
                        if (uiState.isEditing) {
                            "← Volver al historial"
                        } else {
                            "← Volver a sesiones"
                        }
                    )
                }

                Text(
                    text = if (uiState.isEditing) {
                        "Editar sesión"
                    } else {
                        "Registrar sesión"
                    },
                    style =
                        MaterialTheme.typography.headlineLarge
                )

                Text(
                    text = if (uiState.isEditing) {
                        "Corrige la información de tu registro."
                    } else {
                        "Registra las actividades que realizaste."
                    },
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

                    Text(
                        text = "Rutina de origen",
                        style =
                            MaterialTheme.typography.labelLarge
                    )

                    if (uiState.isEditing) {

                        Text(
                            text =
                                uiState.sourceRoutine?.name
                                    ?: if (
                                        uiState.sourceRoutineId != null
                                    ) {
                                        "Registro desde una rutina"
                                    } else {
                                        "Registro individual"
                                    }
                        )

                        Text(
                            text = "Se conserva el origen del registro.",
                            style =
                                MaterialTheme.typography.bodySmall,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )

                    } else {

                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            VitaOutlinedButton(
                                text =
                                    uiState.sourceRoutine?.name
                                        ?: "Registro individual",
                                enabled = uiState.formEnabled,
                                onClick = {
                                    routineMenuExpanded = true
                                }
                            )

                            DropdownMenu(
                                expanded = routineMenuExpanded,
                                onDismissRequest = {
                                    routineMenuExpanded = false
                                }
                            ) {

                                DropdownMenuItem(
                                    text = {
                                        Text("Registro individual")
                                    },
                                    onClick = {
                                        routineMenuExpanded = false
                                        onRoutineChange(null)
                                    }
                                )

                                if (
                                    !uiState.isRoutinesLoading &&
                                    uiState.routinesError == null
                                ) {

                                    uiState.routines.forEach {
                                            routine ->

                                        DropdownMenuItem(
                                            text = {
                                                Text(routine.name)
                                            },
                                            onClick = {
                                                routineMenuExpanded =
                                                    false

                                                onRoutineChange(
                                                    routine.id
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        if (uiState.isRoutinesLoading) {
                            Text("Cargando rutinas...")
                        }

                        uiState.routinesError?.let { error ->

                            Text(
                                text = error,
                                color =
                                    MaterialTheme.colorScheme.error
                            )

                            VitaOutlinedButton(
                                text = "Reintentar rutinas",
                                onClick = onRetryRoutines
                            )
                        }
                    }

                    VitaTextField(
                        value = uiState.title,
                        onValueChange = onTitleChange,
                        label = "Nombre de la sesión",
                        placeholder = "Ej. Actividad de hoy",
                        enabled = uiState.formEnabled,
                        isError = showTitleError,
                        supportingText =
                            if (showTitleError) {
                                uiState.titleError
                            } else {
                                "${uiState.title.length}/${SessionValidator.MAX_TITLE_LENGTH} caracteres"
                            }
                    )

                    VitaTextField(
                        value = uiState.durationInput,
                        onValueChange = onDurationChange,
                        label = "Duración registrada (opcional)",
                        placeholder = "Minutos",
                        enabled = uiState.formEnabled,
                        isError =
                            uiState.durationError != null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        supportingText =
                            uiState.durationError
                                ?: "Puedes dejar este campo vacío."
                    )
                }
            }
        }

        item {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
            ) {

                Text(
                    text = "Actividades realizadas",
                    style =
                        MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Selecciona únicamente las actividades realizadas.",
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (
                    uiState.selectedExerciseIds.isNotEmpty()
                ) {

                    TextButton(
                        enabled = uiState.formEnabled,
                        onClick = onClearExercises
                    ) {
                        Text("Limpiar selección")
                    }
                }

                uiState.exercisesError?.let { error ->

                    Text(
                        text = error,
                        style =
                            MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        if (uiState.unavailableSelectedIds.isNotEmpty()) {

            item {

                VitaCard {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceSmall
                            )
                    ) {

                        Text(
                            text = "Referencias anteriores",
                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "Estas actividades no están disponibles en el catálogo actual.",
                            style =
                                MaterialTheme.typography.bodySmall
                        )

                        uiState.unavailableSelectedIds.forEach {
                                exerciseId ->

                            Row(
                                modifier =
                                    Modifier.fillMaxWidth(),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Text(
                                    text = exerciseId,
                                    modifier =
                                        Modifier.weight(1f)
                                )

                                TextButton(
                                    enabled = uiState.formEnabled,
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
                    }
                }
            }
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
                            text =
                                uiState.catalogError.orEmpty(),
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

            uiState.selectableExercises.isEmpty() -> {

                item {
                    Text("No hay ejercicios disponibles.")
                }
            }

            else -> {

                items(
                    items = uiState.selectableExercises,
                    key = { it.id }
                ) { exercise ->

                    SessionExerciseOption(
                        exercise = exercise,
                        selected =
                            uiState.isExerciseSelected(
                                exercise.id
                            ),
                        belongsToRoutine =
                            uiState.sourceRoutine
                                ?.exerciseIds
                                ?.contains(exercise.id)
                                    == true,
                        enabled =
                            uiState.formEnabled &&
                                    uiState.catalogAvailable,
                        onToggle = {
                            onExerciseToggle(exercise.id)
                        }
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
                        text = "Observaciones",
                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    VitaTextField(
                        value = uiState.notes,
                        onValueChange = onNotesChange,
                        label = "Observaciones opcionales",
                        placeholder = "¿Cómo te sentiste?",
                        enabled = uiState.formEnabled,
                        singleLine = false,
                        isError = uiState.notesError != null,
                        supportingText =
                            uiState.notesError
                                ?: "${uiState.notes.length}/${SessionValidator.MAX_NOTES_LENGTH} caracteres"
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
                    text = if (uiState.isEditing) {
                        "Revisar cambios"
                    } else {
                        "Ver resumen"
                    },
                    enabled = uiState.canReview,
                    onClick = onReview
                )

                VitaOutlinedButton(
                    text = "Cancelar",
                    enabled = !uiState.isBusy,
                    onClick = requestCancel
                )
            }
        }
    }
}

@Composable
private fun SessionExerciseOption(
    exercise: Exercise,
    selected: Boolean,
    belongsToRoutine: Boolean,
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
                        MaterialTheme.typography.bodySmall,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (belongsToRoutine) {

                    Text(
                        text = "De tu rutina",
                        style =
                            MaterialTheme.typography.labelSmall,
                        color =
                            MaterialTheme.colorScheme.primary
                    )
                }
            }

            Checkbox(
                checked = selected,
                enabled = enabled,
                onCheckedChange = null
            )
        }
    }
}