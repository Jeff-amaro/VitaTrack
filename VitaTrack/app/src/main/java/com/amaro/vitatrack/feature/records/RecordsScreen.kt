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
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaSectionHeader
import com.amaro.vitatrack.core.designsystem.components.VitaTextField
import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ActivityType

@Composable
fun RecordsScreen(
    uiState: RecordsUiState,
    onTitleChange: (String) -> Unit,
    onTypeChange: (ActivityType) -> Unit,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit,
    onEdit: (ActivityRecord) -> Unit,
    onCancelForm: () -> Unit,
    modifier: Modifier = Modifier
) {

    var menuExpanded by remember {
        mutableStateOf(false)
    }

    val listState = rememberLazyListState()

    LaunchedEffect(uiState.editingActivity?.id) {

        if (uiState.isEditing) {
            listState.animateScrollToItem(0)
        }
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
                        enabled = !uiState.isSaving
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
                            enabled = !uiState.isSaving,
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
                        enabled = !uiState.isSaving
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
                            !uiState.isSaving &&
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
                            enabled = !uiState.isSaving,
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

                    uiState.successMessage?.let {

                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.secondary,
                            style = MaterialTheme.typography.bodyMedium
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

            else -> {

                items(
                    items = uiState.activities,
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

                            VitaOutlinedButton(
                                text = if (
                                    uiState.editingActivity?.id ==
                                    activity.id
                                ) {
                                    "Editando..."
                                } else {
                                    "Editar"
                                },
                                enabled =
                                    !uiState.isSaving &&
                                            !uiState.isEditing &&
                                            !uiState.hasDraft,
                                onClick = {
                                    onEdit(activity)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}