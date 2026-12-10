package com.amaro.vitatrack.feature.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.feature.routines.components.DeleteRoutineDialog
import com.amaro.vitatrack.feature.routines.components.RoutineCard

@Composable
fun RoutineScreen(
    uiState: RoutineUiState,
    onRetry: () -> Unit,
    onRetryCatalog: () -> Unit,
    onClearSuccessMessage: () -> Unit,
    onCreate: () -> Unit,
    onEdit: (Long) -> Unit,
    onDeleteRequest: (Long) -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier
) {

    val catalogAvailable =
        !uiState.isCatalogLoading &&
                uiState.catalogError == null

    uiState.routineToDelete?.let { routine ->

        DeleteRoutineDialog(
            routine = routine,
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
        verticalArrangement =
            Arrangement.spacedBy(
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

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceMedium
                    )
            ) {

                Text(
                    text = "Mis rutinas",
                    style =
                        MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = "Organiza tus colecciones de ejercicios a tu ritmo.",
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                VitaButton(
                    text = "+ Crear rutina",
                    enabled =
                        uiState.canManageRoutines &&
                                catalogAvailable &&
                                uiState.availableExercises.isNotEmpty(),
                    onClick = onCreate
                )
            }
        }

        uiState.successMessage?.let { message ->

            item {

                VitaCard {

                    Text(
                        text = message,
                        style =
                            MaterialTheme.typography.bodyMedium,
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
                                text = "No pudimos cargar las rutinas",
                                style =
                                    MaterialTheme.typography.titleMedium,
                                color =
                                    MaterialTheme.colorScheme.error
                            )

                            Text(
                                text = uiState.loadError.orEmpty()
                            )

                            VitaOutlinedButton(
                                text = "Reintentar",
                                enabled = !uiState.isBusy,
                                onClick = onRetry
                            )
                        }
                    }
                }
            }

            else -> {

                if (uiState.isCatalogLoading) {

                    item {

                        Text(
                            text = "Cargando catálogo de ejercicios...",
                            style =
                                MaterialTheme.typography.bodySmall
                        )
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
                                    enabled = !uiState.isBusy,
                                    onClick = onRetryCatalog
                                )
                            }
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
                            text = "Rutinas guardadas",
                            modifier = Modifier.weight(1f),
                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = if (uiState.totalRoutines == 1) {
                                "1 rutina"
                            } else {
                                "${uiState.totalRoutines} rutinas"
                            },
                            style =
                                MaterialTheme.typography.labelMedium,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (uiState.isEmpty) {

                    item {

                        VitaCard {

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment =
                                    Alignment.CenterHorizontally,
                                verticalArrangement =
                                    Arrangement.spacedBy(
                                        VitaDimensions.spaceMedium
                                    )
                            ) {

                                Text(
                                    text = "Todavía no tienes rutinas",
                                    style =
                                        MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    text = "Presiona Crear rutina para guardar tu primera colección de ejercicios.",
                                    style =
                                        MaterialTheme.typography.bodyMedium,
                                    color =
                                        MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                } else {

                    items(
                        items = uiState.routines,
                        key = { routine -> routine.id }
                    ) { routine ->

                        RoutineCard(
                            routine = routine,
                            availableExercises =
                                uiState.availableExercises,
                            catalogAvailable =
                                catalogAvailable,
                            actionsEnabled =
                                uiState.canManageRoutines,
                            onEdit = {
                                onEdit(routine.id)
                            },
                            onDelete = {
                                onDeleteRequest(routine.id)
                            }
                        )
                    }
                }
            }
        }
    }
}