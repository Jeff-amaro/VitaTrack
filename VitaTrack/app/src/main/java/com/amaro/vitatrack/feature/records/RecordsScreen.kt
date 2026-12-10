package com.amaro.vitatrack.feature.records

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaSectionHeader
import com.amaro.vitatrack.core.designsystem.components.VitaTextField
import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ActivityType
import com.amaro.vitatrack.domain.validation.ActivityValidator
import com.amaro.vitatrack.feature.records.components.ActivityFilters
import com.amaro.vitatrack.feature.records.components.ActivityRecordCard
import com.amaro.vitatrack.feature.records.components.DeleteActivityDialog

@Composable
fun RecordsScreen(
    uiState: RecordsUiState,
    onTitleChange: (String) -> Unit,
    onTypeChange: (ActivityType) -> Unit,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit,
    onEdit: (ActivityRecord) -> Unit,
    onCancelForm: () -> Unit,
    onDeleteRequest: (ActivityRecord) -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterChange: (ActivityType?) -> Unit,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {

    var menuExpanded by remember {
        mutableStateOf(false)
    }

    val listState = rememberLazyListState()

    val filteredActivities = remember(
        uiState.activities,
        uiState.searchQuery,
        uiState.selectedFilter
    ) {
        uiState.filteredActivities
    }

    val showTitleError =
        uiState.title.isNotEmpty() &&
                uiState.titleError != null

    val showNotesError =
        uiState.notesError != null

    LaunchedEffect(uiState.editingActivity?.id) {

        if (uiState.isEditing) {
            listState.animateScrollToItem(0)
        }
    }

    uiState.activityToDelete?.let { activity ->

        DeleteActivityDialog(
            activity = activity,
            isDeleting = uiState.isDeleting,
            errorMessage = uiState.deleteError,
            onConfirm = onDeleteConfirm,
            onDismiss = onDeleteCancel
        )
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            VitaDimensions.screenPadding
        ),
        verticalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceLarge
        )
    ) {

        item {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceExtraSmall
                    )
            ) {

                Text(
                    text = "Mis registros",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Bienestar personal",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {

            VitaSectionHeader(
                title = if (uiState.isEditing) {
                    "Editar actividad"
                } else {
                    "Nueva actividad"
                }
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

                    VitaTextField(
                        value = uiState.title,
                        onValueChange = onTitleChange,
                        label = "Nombre de la actividad",
                        placeholder = "Ej. Caminata",
                        enabled = uiState.formEnabled,
                        isError = showTitleError,
                        supportingText = if (showTitleError) {
                            uiState.titleError
                        } else {
                            "Campo obligatorio · ${uiState.title.length}/${ActivityValidator.MAX_TITLE_LENGTH}"
                        }
                    )

                    Text(
                        text = "Tipo de actividad",
                        style = MaterialTheme.typography.titleSmall
                    )

                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        VitaOutlinedButton(
                            text = uiState.type.label,
                            enabled = uiState.formEnabled,
                            onClick = {
                                menuExpanded = true
                            }
                        )

                        DropdownMenu(
                            expanded =
                                menuExpanded &&
                                        uiState.formEnabled,
                            onDismissRequest = {
                                menuExpanded = false
                            }
                        ) {

                            ActivityType.entries.forEach { type ->

                                DropdownMenuItem(
                                    text = {
                                        Text(type.label)
                                    },
                                    onClick = {
                                        onTypeChange(type)
                                        menuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    VitaTextField(
                        value = uiState.notes,
                        onValueChange = onNotesChange,
                        label = "Observaciones (opcional)",
                        singleLine = false,
                        enabled = uiState.formEnabled,
                        isError = showNotesError,
                        supportingText = if (showNotesError) {
                            uiState.notesError
                        } else {
                            "${uiState.notes.length}/${ActivityValidator.MAX_NOTES_LENGTH} caracteres"
                        }
                    )

                    VitaButton(
                        text = when {

                            uiState.isSaving ->
                                "Guardando..."

                            uiState.isEditing ->
                                "Guardar cambios"

                            else ->
                                "Guardar actividad"
                        },
                        enabled = uiState.canSave,
                        onClick = onSave
                    )

                    if (uiState.isEditing || uiState.hasDraft) {

                        VitaOutlinedButton(
                            text = if (uiState.isEditing) {
                                "Cancelar edición"
                            } else {
                                "Limpiar formulario"
                            },
                            enabled = uiState.formEnabled,
                            onClick = onCancelForm
                        )
                    }

                    uiState.saveError?.let { error ->

                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        item {

            VitaSectionHeader(
                title = "Historial de actividades"
            )
        }

        uiState.successMessage?.let { message ->

            item {

                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        item {

            ActivityFilters(
                searchQuery = uiState.searchQuery,
                selectedFilter = uiState.selectedFilter,
                hasActiveFilters = uiState.hasActiveFilters,
                onSearchChange = onSearchChange,
                onFilterChange = onFilterChange,
                onClearFilters = onClearFilters,
                enabled = uiState.formEnabled
            )
        }

        if (!uiState.isLoading &&
            uiState.loadError == null &&
            uiState.activities.isNotEmpty()
        ) {

            item {

                Text(
                    text = if (filteredActivities.size == 1) {
                        "1 resultado"
                    } else {
                        "${filteredActivities.size} resultados"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (uiState.hasDraft && !uiState.isEditing) {

            item {

                Text(
                    text = "Guarda o limpia el formulario antes de editar otro registro.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        when {

            uiState.isLoading -> {

                item {

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            uiState.loadError != null -> {

                item {

                    VitaCard {

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceMedium
                                )
                        ) {

                            Text(
                                text = "No pudimos cargar el historial",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error
                            )

                            Text(
                                text = uiState.loadError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            VitaOutlinedButton(
                                text = "Reintentar",
                                enabled = uiState.formEnabled,
                                onClick = onRetry
                            )
                        }
                    }
                }
            }

            uiState.activities.isEmpty() -> {

                item {

                    VitaCard {

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceSmall
                                )
                        ) {

                            Text(
                                text = "Todavía no tienes actividades registradas",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "Cuando guardes una actividad, aparecerá en este espacio.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            filteredActivities.isEmpty() -> {

                item {

                    VitaCard {

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceMedium
                                )
                        ) {

                            Text(
                                text = "No se encontraron actividades",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "Prueba con otro nombre o cambia el filtro seleccionado.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            VitaOutlinedButton(
                                text = "Mostrar todas las actividades",
                                enabled = uiState.formEnabled,
                                onClick = onClearFilters
                            )
                        }
                    }
                }
            }

            else -> {

                items(
                    items = filteredActivities,
                    key = { it.id }
                ) { activity ->

                    ActivityRecordCard(
                        activity = activity,

                        isEditing =
                            uiState.editingActivity?.id ==
                                    activity.id,

                        canEdit =
                            uiState.formEnabled &&
                                    !uiState.isEditing &&
                                    !uiState.hasDraft,

                        canDelete =
                            uiState.formEnabled &&
                                    !uiState.isEditing,

                        onEdit = {
                            onEdit(activity)
                        },

                        onDelete = {
                            onDeleteRequest(activity)
                        }
                    )
                }
            }
        }
    }
}