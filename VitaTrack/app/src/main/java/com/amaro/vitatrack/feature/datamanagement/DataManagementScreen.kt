package com.amaro.vitatrack.feature.datamanagement

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaSectionHeader
import com.amaro.vitatrack.domain.model.ExportCategory
import com.amaro.vitatrack.domain.model.ExportFormat

@Composable
fun DataManagementScreen(
    uiState: DataManagementUiState,
    onFormatChange: (ExportFormat) -> Unit,
    onExportCategoryToggle: (ExportCategory) -> Unit,
    onIncludeNotesChange: (Boolean) -> Unit,
    onSelectAllExport: () -> Unit,
    onClearExport: () -> Unit,
    onPrepareExport: () -> Unit,
    onSaveDocument: () -> Unit,
    onCancelExport: () -> Unit,
    onDeletionCategoryToggle: (ExportCategory) -> Unit,
    onClearDeletion: () -> Unit,
    onRequestDeletion: () -> Unit,
    onConfirmDeletion: () -> Unit,
    onCancelDeletion: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onDismissSuccess: () -> Unit,
    onDismissError: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(VitaDimensions.screenPadding),
        verticalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceLarge
        )
    ) {

        TextButton(
            onClick = onBack,
            enabled = uiState.canNavigateBack
        ) {
            Text("← Volver al perfil")
        }

        Text(
            text = "Gestionar datos",
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            text = "Consulta, exporta o elimina tus registros personales.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (uiState.isBusy) {

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        uiState.successMessage?.let { message ->

            DataMessageCard(
                message = message,
                isError = false,
                onDismiss = onDismissSuccess
            )
        }

        uiState.actionError?.let { message ->

            DataMessageCard(
                message = message,
                isError = true,
                onDismiss = onDismissError
            )
        }

        when {

            uiState.isLoading -> {

                VitaCard {
                    Text("Consultando información almacenada...")
                }
            }

            uiState.loadError != null -> {

                VitaCard {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(
                            VitaDimensions.spaceMedium
                        )
                    ) {

                        Text(
                            text = uiState.loadError,
                            color = MaterialTheme.colorScheme.error
                        )

                        VitaOutlinedButton(
                            text = "Reintentar",
                            onClick = onRetry,
                            enabled = uiState.canRetryLoading
                        )
                    }
                }
            }

            else -> {

                VitaSectionHeader(
                    title = "Datos almacenados"
                )

                DataInventoryCard(
                    uiState = uiState,
                    onRefresh = onRefresh
                )

                VitaSectionHeader(
                    title = "Exportar información"
                )

                ExportConfigurationCard(
                    uiState = uiState,
                    onFormatChange = onFormatChange,
                    onCategoryToggle = onExportCategoryToggle,
                    onIncludeNotesChange = onIncludeNotesChange,
                    onSelectAll = onSelectAllExport,
                    onClear = onClearExport,
                    onPrepare = onPrepareExport
                )

                uiState.pendingDocument?.let { document ->

                    VitaCard {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(
                                VitaDimensions.spaceMedium
                            )
                        ) {

                            Text(
                                text = "Archivo preparado",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(document.fileName)

                            Text(
                                text = "${document.totalRecords} registros"
                            )

                            Text(
                                text = "${document.sizeInBytes} bytes",
                                style = MaterialTheme.typography.bodySmall
                            )

                            VitaButton(
                                text = "Guardar archivo",
                                onClick = onSaveDocument,
                                enabled = uiState.canSaveDocument
                            )

                            VitaOutlinedButton(
                                text = "Cancelar exportación",
                                onClick = onCancelExport,
                                enabled = uiState.canSaveDocument
                            )
                        }
                    }
                }

                VitaSectionHeader(
                    title = "Eliminar información"
                )

                DataDeletionCard(
                    uiState = uiState,
                    onCategoryToggle = onDeletionCategoryToggle,
                    onClear = onClearDeletion,
                    onRequest = onRequestDeletion
                )
            }
        }

        VitaSectionHeader(
            title = "Privacidad"
        )

        VitaCard {
            Column(
                verticalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                )
            ) {

                Text(
                    text = "Tus datos, tu decisión",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "La exportación se realiza localmente. Elige una ubicación de confianza para guardar tus archivos."
                )

                Text(
                    text = "Los archivos CSV y JSON no están cifrados y pueden contener información personal."
                )

                Text(
                    text = "Eliminar registros no afecta tu perfil, favoritos, apariencia ni recordatorios.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    uiState.pendingDeletion?.let { request ->

        AlertDialog(
            onDismissRequest = onCancelDeletion,

            title = {
                Text("Confirmar eliminación")
            },

            text = {

                Column(
                    verticalArrangement = Arrangement.spacedBy(
                        VitaDimensions.spaceMedium
                    )
                ) {

                    Text(
                        "Se eliminarán ${request.totalToDelete} registros:"
                    )

                    request.categories.forEach { category ->

                        Text(
                            "${category.label}: " +
                                    "${request.selectedCounts.countFor(category)}"
                        )
                    }

                    Text(
                        text = "Esta acción no se puede deshacer.",
                        color = MaterialTheme.colorScheme.error
                    )

                    Text(
                        text = "Los archivos exportados anteriormente no se eliminarán."
                    )
                }
            },

            confirmButton = {

                TextButton(
                    onClick = onConfirmDeletion,
                    enabled = uiState.canConfirmDeletion
                ) {

                    Text(
                        text = "Eliminar definitivamente",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = onCancelDeletion
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun DataInventoryCard(
    uiState: DataManagementUiState,
    onRefresh: () -> Unit
) {

    VitaCard {

        Column(
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceMedium
            )
        ) {

            Text(
                text = "${uiState.totalRecords}",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Registros almacenados",
                style = MaterialTheme.typography.bodyMedium
            )

            HorizontalDivider()

            ExportCategory.entries.forEach { category ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(category.label)

                    Text(
                        "${uiState.countFor(category)}"
                    )
                }
            }

            if (!uiState.hasRecords) {

                Text(
                    text = "Todavía no tienes registros guardados.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            VitaOutlinedButton(
                text = "Actualizar información",
                onClick = onRefresh,
                enabled = uiState.canRefresh
            )
        }
    }
}

@Composable
private fun ExportConfigurationCard(
    uiState: DataManagementUiState,
    onFormatChange: (ExportFormat) -> Unit,
    onCategoryToggle: (ExportCategory) -> Unit,
    onIncludeNotesChange: (Boolean) -> Unit,
    onSelectAll: () -> Unit,
    onClear: () -> Unit,
    onPrepare: () -> Unit
) {

    VitaCard {
        Column(
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceMedium
            )
        ) {

            Text(
                text = "Formato del archivo",
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                )
            ) {

                ExportFormat.entries.forEach { format ->

                    FilterChip(
                        selected = uiState.exportRequest.format == format,
                        onClick = {
                            onFormatChange(format)
                        },
                        enabled = uiState.canEdit,
                        label = {
                            Text(format.label)
                        }
                    )
                }
            }

            Text(
                text = uiState.exportRequest.format.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            Text(
                text = "Categorías para exportar",
                style = MaterialTheme.typography.titleMedium
            )

            TextButton(
                onClick = {
                    if (uiState.exportRequest.allCategoriesSelected) {
                        onClear()
                    } else {
                        onSelectAll()
                    }
                },
                enabled = uiState.canEdit
            ) {

                Text(
                    if (uiState.exportRequest.allCategoriesSelected) {
                        "Deseleccionar todo"
                    } else {
                        "Seleccionar todo"
                    }
                )
            }

            ExportCategory.entries.forEach { category ->

                DataCategoryRow(
                    label = category.label,
                    count = uiState.countFor(category),
                    checked = uiState.isExportSelected(category),
                    enabled = uiState.canEdit,
                    onToggle = {
                        onCategoryToggle(category)
                    }
                )
            }

            HorizontalDivider()

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Checkbox(
                    checked = uiState.exportRequest.includeNotes,
                    onCheckedChange = onIncludeNotesChange,
                    enabled = uiState.canEdit
                )

                Text(
                    text = "Incluir notas y descripciones personales",
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = "${uiState.selectedExportCount} registros seleccionados",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Los títulos y los datos de las categorías seleccionadas también se incluyen.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            VitaButton(
                text = if (uiState.isPreparingExport) {
                    "Preparando archivo..."
                } else {
                    "Preparar exportación"
                },
                onClick = onPrepare,
                enabled = uiState.canPrepareExport
            )
        }
    }
}

@Composable
private fun DataDeletionCard(
    uiState: DataManagementUiState,
    onCategoryToggle: (ExportCategory) -> Unit,
    onClear: () -> Unit,
    onRequest: () -> Unit
) {

    VitaCard {
        Column(
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceMedium
            )
        ) {

            Text(
                text = "Eliminar registros locales",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error
            )

            Text(
                text = "Selecciona únicamente las categorías que deseas eliminar.",
                style = MaterialTheme.typography.bodyMedium
            )

            ExportCategory.entries.forEach { category ->

                DataCategoryRow(
                    label = "Eliminar ${category.label.lowercase()}",
                    count = uiState.countFor(category),
                    checked = uiState.isDeletionSelected(category),
                    enabled = uiState.canEdit &&
                            uiState.countFor(category) > 0,
                    onToggle = {
                        onCategoryToggle(category)
                    }
                )
            }

            Text(
                text = "${uiState.selectedDeletionCount} registros para eliminar",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Puedes exportar tus datos antes de eliminarlos.",
                style = MaterialTheme.typography.bodySmall
            )

            Button(
                onClick = onRequest,
                enabled = uiState.canRequestDeletion,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = VitaDimensions.buttonHeight),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                shape = MaterialTheme.shapes.large
            ) {

                Text(
                    if (uiState.isDeleting) {
                        "Eliminando registros..."
                    } else {
                        "Eliminar selección"
                    }
                )
            }

            VitaOutlinedButton(
                text = "Limpiar selección",
                onClick = onClear,
                enabled = uiState.canEdit &&
                        uiState.deletionCategories.isNotEmpty()
            )
        }
    }
}

@Composable
private fun DataCategoryRow(
    label: String,
    count: Int,
    checked: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Checkbox(
            checked = checked,
            onCheckedChange = {
                onToggle()
            },
            enabled = enabled
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = "$count registros",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DataMessageCard(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit
) {

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = if (isError) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        contentColor = if (isError) {
            MaterialTheme.colorScheme.onErrorContainer
        } else {
            MaterialTheme.colorScheme.onSecondaryContainer
        }
    ) {

        Column(
            modifier = Modifier.padding(
                VitaDimensions.spaceLarge
            )
        ) {

            Text(message)

            TextButton(
                onClick = onDismiss
            ) {

                Text(
                    text = "Cerrar mensaje",
                    color = LocalContentColor.current
                )
            }
        }
    }
}