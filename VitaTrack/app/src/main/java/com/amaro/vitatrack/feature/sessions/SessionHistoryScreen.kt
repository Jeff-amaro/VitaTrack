package com.amaro.vitatrack.feature.sessions

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.DialogProperties
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.feature.sessions.components.SessionCard

@Composable
fun SessionHistoryScreen(
    uiState: SessionUiState,
    onRetry: () -> Unit,
    onRetryCatalog: () -> Unit,
    onEdit: (Long) -> Unit,
    onDeleteRequest: (Long) -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit,
    onClearSuccessMessage: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {

    BackHandler(enabled = true) {

        when {

            uiState.isBusy -> Unit

            uiState.sessionToDelete != null ->
                onDeleteCancel()

            else ->
                onBack()
        }
    }

    uiState.sessionToDelete?.let { session ->

        AlertDialog(
            onDismissRequest = {

                if (!uiState.isDeleting) {
                    onDeleteCancel()
                }
            },
            title = {
                Text("¿Eliminar sesión?")
            },
            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceMedium
                        )
                ) {

                    Text(
                        "Se eliminará el registro \"${session.title}\"."
                    )

                    Text(
                        text = "La rutina original y los demás registros se conservarán.",
                        style =
                            MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "Esta acción no se puede deshacer.",
                        style =
                            MaterialTheme.typography.bodySmall
                    )

                    uiState.deleteError?.let { error ->

                        Text(
                            text = error,
                            color =
                                MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {

                TextButton(
                    enabled = !uiState.isDeleting,
                    onClick = onDeleteConfirm
                ) {

                    Text(
                        text = if (uiState.isDeleting) {
                            "Eliminando..."
                        } else {
                            "Eliminar"
                        },
                        color = if (uiState.isDeleting) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                }
            },
            dismissButton = {

                TextButton(
                    enabled = !uiState.isDeleting,
                    onClick = onDeleteCancel
                ) {
                    Text("Cancelar")
                }
            },
            properties = DialogProperties(
                dismissOnBackPress =
                    !uiState.isDeleting,
                dismissOnClickOutside =
                    !uiState.isDeleting
            )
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
                    enabled =
                        !uiState.isBusy &&
                                uiState.sessionToDelete == null,
                    onClick = onBack
                ) {
                    Text("← Volver a sesiones")
                }

                Text(
                    text = "Historial de sesiones",
                    style =
                        MaterialTheme.typography.headlineLarge
                )

                Text(
                    text = "Consulta y administra tus registros anteriores.",
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        uiState.successMessage?.let { message ->

            item {

                VitaCard {

                    Text(
                        text = message,
                        style =
                            MaterialTheme.typography.titleMedium,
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
                        contentAlignment =
                            Alignment.Center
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
                                style =
                                    MaterialTheme.typography.titleMedium,
                                color =
                                    MaterialTheme.colorScheme.error
                            )

                            Text(
                                text =
                                    uiState.loadError.orEmpty()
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

            uiState.isEmpty -> {

                item {

                    VitaCard {

                        Column(
                            modifier =
                                Modifier.fillMaxWidth(),
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceMedium
                                )
                        ) {

                            Text(
                                text = "Todavía no tienes sesiones registradas",
                                style =
                                    MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Aquí aparecerán los registros que decidas guardar.",
                                style =
                                    MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            VitaOutlinedButton(
                                text = "Volver a sesiones",
                                enabled = !uiState.isBusy,
                                onClick = onBack
                            )
                        }
                    }
                }
            }

            else -> {

                if (uiState.isCatalogLoading) {

                    item {
                        Text("Cargando catálogo...")
                    }
                }

                uiState.catalogError?.let { error ->

                    item {

                        VitaCard {

                            Text(
                                text = error,
                                color =
                                    MaterialTheme.colorScheme.error
                            )

                            Text(
                                text = "Tus sesiones siguen disponibles."
                            )

                            VitaOutlinedButton(
                                text = "Reintentar catálogo",
                                enabled = !uiState.isBusy,
                                onClick = onRetryCatalog
                            )
                        }
                    }
                }

                item {

                    Text(
                        text = "Registros anteriores",
                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Del más reciente al más antiguo",
                        style =
                            MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(
                    items = uiState.sessions,
                    key = { it.id }
                ) { session ->

                    SessionCard(
                        session = session,
                        availableExercises =
                            uiState.availableExercises,
                        actionsEnabled =
                            uiState.canManageSessions,
                        onEdit = {
                            onEdit(session.id)
                        },
                        onDelete = {
                            onDeleteRequest(session.id)
                        }
                    )
                }
            }
        }
    }
}