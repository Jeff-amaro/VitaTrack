package com.amaro.vitatrack.feature.records

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaSectionHeader
import com.amaro.vitatrack.core.designsystem.components.VitaTextField
import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ActivityType
import com.amaro.vitatrack.feature.records.components.ActivityFilters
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

            Text(
                text = "Mis registros",
                style = MaterialTheme.typography.headlineLarge
            )
        }

        item {

            Text(
                text = "Bienestar personal",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
                        enabled = !uiState.isBusy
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
                            enabled = !uiState.isBusy,
                            onClick = {
                                menuExpanded = true
                            }
                        )

                        DropdownMenu(
                            expanded = menuExpanded,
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
                        enabled = !uiState.isBusy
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
                        enabled =
                            !uiState.isBusy &&
                                    uiState.title.isNotBlank(),
                        onClick = onSave
                    )

                    if (uiState.isEditing || uiState.hasDraft) {

                        VitaOutlinedButton(
                            text = if (uiState.isEditing) {
                                "Cancelar edición"
                            } else {
                                "Limpiar formulario"
                            },
                            enabled = !uiState.isBusy,
                            onClick = onCancelForm
                        )
                    }

                    uiState.saveError?.let {

                        Text(
                            text = it,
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
                enabled = !uiState.isBusy &&
                        uiState.activityToDelete == null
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
                    style = MaterialTheme.typography.bodySmall,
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
                    CircularProgressIndicator()
                }
            }

            uiState.loadError != null -> {

                item {

                    Text(
                        text = uiState.loadError,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            uiState.activities.isEmpty() -> {

                item {

                    VitaCard {

                        Text(
                            text = "Todavía no tienes actividades registradas",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            filteredActivities.isEmpty() -> {

                item {

                    VitaCard {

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
                            enabled = !uiState.isBusy,
                            onClick = onClearFilters
                        )
                    }
                }
            }

            else -> {

                items(
                    items = filteredActivities,
                    key = { it.id }
                ) { activity ->

                    VitaCard {

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceSmall
                                )
                        ) {

                            Text(
                                text = activity.title,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = activity.type.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )

                            if (activity.notes.isNotBlank()) {

                                Text(
                                    text = activity.notes,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.spacedBy(
                                        VitaDimensions.spaceSmall
                                    )
                            ) {

                                VitaOutlinedButton(
                                    text = if (
                                        uiState.editingActivity?.id ==
                                        activity.id
                                    ) {
                                        "Editando..."
                                    } else {
                                        "Editar"
                                    },
                                    modifier = Modifier.weight(1f),
                                    enabled =
                                        !uiState.isBusy &&
                                                !uiState.isEditing &&
                                                !uiState.hasDraft &&
                                                uiState.activityToDelete == null,
                                    onClick = {
                                        onEdit(activity)
                                    }
                                )

                                val canDelete =
                                    !uiState.isBusy &&
                                            !uiState.isEditing &&
                                            uiState.activityToDelete == null

                                OutlinedButton(
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        onDeleteRequest(activity)
                                    },
                                    enabled = canDelete,
                                    shape = RoundedCornerShape(
                                        VitaDimensions.radiusLarge
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.error.copy(
                                            alpha = if (canDelete) {
                                                1f
                                            } else {
                                                0.35f
                                            }
                                        )
                                    )
                                ) {

                                    Text(
                                        text = "Eliminar",
                                        color = if (canDelete) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}