package com.amaro.vitatrack.feature.datamanagement

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaBackHeader
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaDangerButton
import com.amaro.vitatrack.core.designsystem.components.VitaIconBadge
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaScreenHeader
import com.amaro.vitatrack.core.designsystem.components.VitaSectionHeader
import com.amaro.vitatrack.core.designsystem.components.VitaSegmentedTabs
import com.amaro.vitatrack.core.designsystem.components.VitaSmallTextButton
import com.amaro.vitatrack.core.designsystem.components.VitaStatCard
import com.amaro.vitatrack.core.designsystem.components.VitaTag
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.domain.model.DataInventory
import com.amaro.vitatrack.domain.model.ExportCategory
import com.amaro.vitatrack.domain.model.ExportDocument
import com.amaro.vitatrack.domain.model.ExportFormat
import com.amaro.vitatrack.domain.model.ExportRequest
import com.amaro.vitatrack.ui.theme.VitaTextStyles
import com.amaro.vitatrack.ui.theme.VitaTheme
import com.amaro.vitatrack.ui.theme.VitaTrackTheme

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

    val colors = VitaTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = VitaDimensions.screenPadding
            )
            .padding(
                top = VitaDimensions.spaceSmall,
                bottom = VitaDimensions.spaceHuge
            ),
        verticalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceLarge
        )
    ) {

        VitaBackHeader(
            text = "Volver al perfil",
            onBack = {
                if (uiState.canNavigateBack) {
                    onBack()
                }
            },
            modifier = Modifier.alpha(
                if (uiState.canNavigateBack) 1f else 0.5f
            )
        )

        VitaScreenHeader(
            title = "Gestionar datos",
            subtitle = "Consulta, exporta o elimina tus registros personales."
        )

        if (uiState.isBusy) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = colors.blue,
                trackColor = colors.line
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
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(
                            VitaDimensions.spaceMedium
                        )
                    ) {
                        CircularProgressIndicator(
                            color = colors.blue
                        )

                        Text(
                            text = "Consultando información almacenada...",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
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
                            text = "No se pudo consultar la información",
                            style = VitaTextStyles.sectionTitle,
                            color = colors.textPrimary
                        )

                        Text(
                            text = uiState.loadError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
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

                DataInventorySection(
                    uiState = uiState,
                    onRefresh = onRefresh
                )

                VitaSectionHeader(
                    title = "Exportar información"
                )

                ExportConfigurationSection(
                    uiState = uiState,
                    onFormatChange = onFormatChange,
                    onCategoryToggle = onExportCategoryToggle,
                    onIncludeNotesChange = onIncludeNotesChange,
                    onSelectAll = onSelectAllExport,
                    onClear = onClearExport,
                    onPrepare = onPrepareExport
                )

                uiState.pendingDocument?.let { document ->
                    PreparedExportCard(
                        document = document,
                        uiState = uiState,
                        onSaveDocument = onSaveDocument,
                        onCancelExport = onCancelExport
                    )
                }

                VitaSectionHeader(
                    title = "Eliminar información"
                )

                DeletionSection(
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
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )

                Text(
                    text = "La exportación se realiza localmente. Elige una ubicación de confianza para guardar tus archivos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )

                Text(
                    text = "Los archivos CSV y JSON no están cifrados y pueden contener información personal.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )

                Text(
                    text = "Eliminar registros no afecta tu perfil, favoritos, apariencia ni recordatorios.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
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
                        color = colors.error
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
                        color = colors.error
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
private fun DataInventorySection(
    uiState: DataManagementUiState,
    onRefresh: () -> Unit
) {

    val colors = VitaTheme.colors

    Column(
        verticalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceSmall
        )
    ) {
        ExportCategory.entries
            .chunked(3)
            .forEach { rowCategories ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
                ) {
                    rowCategories.forEach { category ->
                        VitaStatCard(
                            value = uiState.countFor(
                                category
                            ).toString(),
                            label = category.label,
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterHorizontally
                        )
                    }

                    repeat(3 - rowCategories.size) {
                        Spacer(
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

        if (!uiState.hasRecords) {
            Text(
                text = "Todavía no tienes registros guardados.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            VitaSmallTextButton(
                text = "Actualizar información",
                onClick = onRefresh,
                enabled = uiState.canRefresh
            )
        }
    }
}

@Composable
private fun ExportConfigurationSection(
    uiState: DataManagementUiState,
    onFormatChange: (ExportFormat) -> Unit,
    onCategoryToggle: (ExportCategory) -> Unit,
    onIncludeNotesChange: (Boolean) -> Unit,
    onSelectAll: () -> Unit,
    onClear: () -> Unit,
    onPrepare: () -> Unit
) {

    val colors = VitaTheme.colors
    val formats = ExportFormat.entries

    Column(
        verticalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceMedium
        )
    ) {

        VitaSegmentedTabs(
            tabs = formats.map { it.label },
            selectedIndex = formats
                .indexOf(uiState.exportRequest.format)
                .coerceAtLeast(0),
            onSelected = { index ->
                onFormatChange(formats[index])
            },
            enabled = uiState.canEdit
        )

        Text(
            text = uiState.exportRequest.format.description,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
        )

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

        DataCategoryRow(
            label = "Incluir notas y descripciones personales",
            count = null,
            checked = uiState.exportRequest.includeNotes,
            enabled = uiState.canEdit,
            onToggle = {
                onIncludeNotesChange(
                    !uiState.exportRequest.includeNotes
                )
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            VitaSmallTextButton(
                text = if (uiState.exportRequest.allCategoriesSelected) {
                    "Deseleccionar todo"
                } else {
                    "Seleccionar todo"
                },
                onClick = {
                    if (uiState.exportRequest.allCategoriesSelected) {
                        onClear()
                    } else {
                        onSelectAll()
                    }
                },
                enabled = uiState.canEdit
            )
        }

        Text(
            text = "${uiState.selectedExportCount} registros seleccionados",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textPrimary
        )

        Text(
            text = "Los títulos y los datos de las categorías seleccionadas también se incluyen.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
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

@Composable
private fun PreparedExportCard(
    document: ExportDocument,
    uiState: DataManagementUiState,
    onSaveDocument: () -> Unit,
    onCancelExport: () -> Unit
) {

    val colors = VitaTheme.colors

    VitaCard {
        Column(
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceMedium
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
            ) {
                VitaIconBadge(
                    icon = VitaIcons.Download,
                    tint = colors.grana,
                    background = colors.granaSoft
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Archivo preparado",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )

                    Text(
                        text = document.fileName,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                )
            ) {
                VitaTag(
                    text = document.format.label
                )

                Text(
                    text = "${document.totalRecords} registros",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
            }

            Text(
                text = "${document.sizeInBytes} bytes",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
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

@Composable
private fun DeletionSection(
    uiState: DataManagementUiState,
    onCategoryToggle: (ExportCategory) -> Unit,
    onClear: () -> Unit,
    onRequest: () -> Unit
) {

    val colors = VitaTheme.colors

    Column(
        verticalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceMedium
        )
    ) {
        Text(
            text = "Puedes exportar tus datos antes de eliminarlos. Esta acción no se puede deshacer.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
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
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textPrimary
        )

        VitaDangerButton(
            text = if (uiState.isDeleting) {
                "Eliminando registros..."
            } else {
                "Eliminar selección"
            },
            onClick = onRequest,
            enabled = uiState.canRequestDeletion
        )

        if (uiState.deletionCategories.isNotEmpty()) {
            VitaOutlinedButton(
                text = "Limpiar selección",
                onClick = onClear,
                enabled = uiState.canEdit
            )
        }
    }
}

@Composable
private fun DataCategoryRow(
    label: String,
    count: Int?,
    checked: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit
) {

    val colors = VitaTheme.colors
    val shape = RoundedCornerShape(
        VitaDimensions.radiusLarge
    )
    val checkboxShape = RoundedCornerShape(6.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .background(colors.card)
            .border(
                VitaDimensions.hairline,
                colors.line,
                shape
            )
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = {
                    onToggle()
                }
            )
            .padding(
                horizontal = VitaDimensions.spaceLarge,
                vertical = VitaDimensions.spaceSmall
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceMedium
        )
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(checkboxShape)
                .background(
                    if (checked) colors.blue else Color.Transparent
                )
                .border(
                    VitaDimensions.hairline,
                    if (checked) colors.blue else colors.textSecondary,
                    checkboxShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                VitaIcon(
                    imageVector = VitaIcons.Check,
                    contentDescription = null,
                    tint = colors.onBlue,
                    size = 14.dp
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )

            if (count != null) {
                Text(
                    text = "$count registros",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun DataMessageCard(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit
) {

    val colors = VitaTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            VitaDimensions.radiusLarge
        ),
        color = colors.card,
        border = BorderStroke(
            VitaDimensions.hairline,
            if (isError) colors.error else colors.line
        )
    ) {
        Row(
            modifier = Modifier.padding(
                start = VitaDimensions.spaceLarge,
                end = VitaDimensions.spaceSmall,
                top = VitaDimensions.spaceSmall,
                bottom = VitaDimensions.spaceSmall
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceSmall
            )
        ) {
            VitaIcon(
                imageVector = if (isError) {
                    VitaIcons.Info
                } else {
                    VitaIcons.Check
                },
                contentDescription = null,
                tint = if (isError) {
                    colors.error
                } else {
                    colors.grana
                },
                size = VitaDimensions.iconMedium
            )

            Text(
                text = message,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = colors.textPrimary
            )

            VitaSmallTextButton(
                text = "Cerrar mensaje",
                onClick = onDismiss
            )
        }
    }
}

@Preview(
    name = "Gestionar datos - Claro",
    showBackground = true,
    widthDp = 390,
    heightDp = 1500
)
@Composable
private fun DataManagementLightPreview() {

    DataManagementPreview(
        darkTheme = false
    )
}

@Preview(
    name = "Gestionar datos - Oscuro",
    showBackground = true,
    widthDp = 390,
    heightDp = 1500
)
@Composable
private fun DataManagementDarkPreview() {

    DataManagementPreview(
        darkTheme = true
    )
}

@Composable
private fun DataManagementPreview(
    darkTheme: Boolean
) {

    var state by remember {
        mutableStateOf(
            DataManagementUiState(
                inventory = DataInventory(
                    activityCount = 5,
                    sessionCount = 2,
                    wellbeingCount = 3,
                    routineCount = 1
                ),
                isLoading = false
            )
        )
    }

    VitaTrackTheme(
        darkTheme = darkTheme
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            DataManagementScreen(
                uiState = state,
                onFormatChange = { format ->
                    state = state.copy(
                        exportRequest = state.exportRequest
                            .withFormat(format)
                    )
                },
                onExportCategoryToggle = { category ->
                    state = state.copy(
                        exportRequest = state.exportRequest
                            .toggleCategory(category)
                    )
                },
                onIncludeNotesChange = { include ->
                    state = state.copy(
                        exportRequest = state.exportRequest
                            .withNotes(include)
                    )
                },
                onSelectAllExport = {
                    state = state.copy(
                        exportRequest = state.exportRequest
                            .selectAll()
                    )
                },
                onClearExport = {
                    state = state.copy(
                        exportRequest = state.exportRequest
                            .clearCategories()
                    )
                },
                onPrepareExport = {},
                onSaveDocument = {},
                onCancelExport = {},
                onDeletionCategoryToggle = { category ->
                    state = state.copy(
                        deletionCategories = if (
                            category in state.deletionCategories
                        ) {
                            state.deletionCategories - category
                        } else {
                            state.deletionCategories + category
                        }
                    )
                },
                onClearDeletion = {
                    state = state.copy(
                        deletionCategories = emptySet()
                    )
                },
                onRequestDeletion = {},
                onConfirmDeletion = {},
                onCancelDeletion = {},
                onRefresh = {},
                onRetry = {},
                onDismissSuccess = {},
                onDismissError = {},
                onBack = {}
            )
        }
    }
}
