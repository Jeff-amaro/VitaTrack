package com.amaro.vitatrack.feature.wellbeing

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.DialogProperties
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.feature.wellbeing.components.WellbeingRecordCard
import java.text.DateFormat
import java.util.Date

@Composable
fun WellbeingHistoryScreen(
    uiState: WellbeingUiState,
    onRetry: () -> Unit,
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

            uiState.recordToDelete != null ->
                onDeleteCancel()

            else ->
                onBack()
        }
    }

    uiState.recordToDelete?.let { record ->

        val formattedDate =
            DateFormat.getDateTimeInstance(
                DateFormat.MEDIUM,
                DateFormat.SHORT
            ).format(
                Date(record.recordedAtMillis)
            )

        AlertDialog(
            onDismissRequest = {

                if (!uiState.isDeleting) {
                    onDeleteCancel()
                }
            },
            title = {
                Text("¿Eliminar registro?")
            },
            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceMedium
                        )
                ) {

                    Text(
                        "Se eliminará el registro del $formattedDate."
                    )

                    Text(
                        text = "Los demás registros permanecerán guardados.",
                        style =
                            MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = "Esta acción no se puede deshacer.",
                        style =
                            MaterialTheme.typography.bodySmall
                    )

                    if (uiState.isDeleting) {

                        CircularProgressIndicator()
                    }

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
                    enabled = !uiState.isBusy,
                    onClick = onDeleteConfirm,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor =
                            MaterialTheme.colorScheme.error
                    )
                ) {

                    Text(
                        if (uiState.isDeleting) {
                            "Eliminando..."
                        } else {
                            "Eliminar"
                        }
                    )
                }
            },
            dismissButton = {

                TextButton(
                    enabled = !uiState.isBusy,
                    onClick = onDeleteCancel
                ) {
                    Text("Cancelar")
                }
            },
            properties = DialogProperties(
                dismissOnBackPress = !uiState.isDeleting,
                dismissOnClickOutside = !uiState.isDeleting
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
                                uiState.recordToDelete == null,
                    onClick = onBack
                ) {
                    Text("← Volver a bienestar")
                }

                Text(
                    text = "Historial de bienestar",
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
                            MaterialTheme.colorScheme.secondary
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
                                text = "No pudimos cargar el historial",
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

            uiState.isEmpty -> {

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
                                text = "Todavía no tienes registros de bienestar",
                                style =
                                    MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Aquí aparecerá la información que decidas guardar.",
                                style =
                                    MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            VitaOutlinedButton(
                                text = "Volver a bienestar",
                                enabled =
                                    !uiState.isBusy &&
                                            uiState.recordToDelete == null,
                                onClick = onBack
                            )
                        }
                    }
                }
            }

            else -> {

                item {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceExtraSmall
                            )
                    ) {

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
                }

                items(
                    items = uiState.records,
                    key = { it.id }
                ) { record ->

                    WellbeingRecordCard(
                        record = record,
                        actionsEnabled =
                            uiState.canManageRecords,
                        onEdit = {
                            onEdit(record.id)
                        },
                        onDelete = {
                            onDeleteRequest(record.id)
                        }
                    )
                }
            }
        }
    }
}