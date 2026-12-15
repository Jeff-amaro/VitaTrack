package com.amaro.vitatrack.feature.records

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaBackHeader
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaChip
import com.amaro.vitatrack.core.designsystem.components.VitaEmptyState
import com.amaro.vitatrack.core.designsystem.components.VitaListRow
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaScreenHeader
import com.amaro.vitatrack.core.designsystem.components.VitaSearchField
import com.amaro.vitatrack.core.designsystem.components.VitaTextField
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.core.format.relativeDayLabel
import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ActivityType
import com.amaro.vitatrack.domain.validation.ActivityValidator
import com.amaro.vitatrack.feature.records.components.DeleteActivityDialog
import com.amaro.vitatrack.ui.theme.VitaTextStyles
import com.amaro.vitatrack.ui.theme.VitaTheme
import com.amaro.vitatrack.ui.theme.VitaTrackTheme

private fun activityTypeIcon(type: ActivityType): ImageVector = when (type) {

    ActivityType.STRENGTH -> VitaIcons.Dumbbell

    ActivityType.CARDIO -> VitaIcons.Heart

    ActivityType.MOBILITY -> VitaIcons.PersonStanding

    ActivityType.WALKING -> VitaIcons.Activity

    ActivityType.STRETCHING -> VitaIcons.PersonStanding

    ActivityType.REST -> VitaIcons.Moon

    ActivityType.OTHER -> VitaIcons.StickyNote
}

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
    modifier: Modifier = Modifier,
    onFormVisibilityChange: (Boolean) -> Unit = {}
) {

    var formOpen by rememberSaveable {

        mutableStateOf(false)
    }

    LaunchedEffect(formOpen) {

        onFormVisibilityChange(formOpen)
    }

    LaunchedEffect(uiState.isEditing) {

        if (uiState.isEditing) {
            formOpen = true
        }
    }

    LaunchedEffect(uiState.successMessage) {

        if (formOpen &&
            uiState.successMessage != null &&
            !uiState.isEditing &&
            !uiState.isBusy &&
            !uiState.hasDraft
        ) {
            formOpen = false
        }
    }

    val closeForm: () -> Unit = {

        formOpen = false
        onFormVisibilityChange(false)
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

    if (formOpen) {

        ActivityFormContent(
            uiState = uiState,
            onTitleChange = onTitleChange,
            onTypeChange = onTypeChange,
            onNotesChange = onNotesChange,
            onSave = onSave,
            onCancelForm = onCancelForm,
            onClose = closeForm,
            modifier = modifier
        )

    } else {

        ActivityListContent(
            uiState = uiState,
            onEdit = { activity ->

                onEdit(activity)
                formOpen = true
            },
            onDeleteRequest = onDeleteRequest,
            onSearchChange = onSearchChange,
            onFilterChange = onFilterChange,
            onClearFilters = onClearFilters,
            onRetry = onRetry,
            onCreate = {

                if (!uiState.hasDraft) {
                    onCancelForm()
                }
                formOpen = true
            },
            modifier = modifier
        )
    }
}

@Composable
private fun ActivityListContent(
    uiState: RecordsUiState,
    onEdit: (ActivityRecord) -> Unit,
    onDeleteRequest: (ActivityRecord) -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterChange: (ActivityType?) -> Unit,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier
) {

    val colors = VitaTheme.colors

    val filteredActivities = remember(
        uiState.activities,
        uiState.searchQuery,
        uiState.selectedFilter
    ) {
        uiState.filteredActivities
    }

    val canCreate = uiState.formEnabled && !uiState.isEditing

    val canEdit =
        uiState.formEnabled &&
                !uiState.isEditing &&
                !uiState.hasDraft

    val canDelete =
        uiState.formEnabled &&
                !uiState.isEditing

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = VitaDimensions.screenPadding,
            end = VitaDimensions.screenPadding,
            top = VitaDimensions.spaceExtraSmall,
            bottom = VitaDimensions.spaceHuge
        ),
        verticalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceMedium
        )
    ) {

        item(key = "search") {

            VitaSearchField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = "Nombre de la actividad"
            )
        }

        item(key = "type_filters") {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                )
            ) {

                VitaChip(
                    text = "Todas",
                    selected = uiState.selectedFilter == null,
                    enabled = uiState.formEnabled,
                    onClick = {
                        onFilterChange(null)
                    }
                )

                ActivityType.entries.forEach { type ->

                    VitaChip(
                        text = type.label,
                        selected = uiState.selectedFilter == type,
                        enabled = uiState.formEnabled,
                        onClick = {
                            onFilterChange(type)
                        }
                    )
                }
            }
        }

        uiState.successMessage?.let { message ->

            item(key = "success") {

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(
                        VitaDimensions.radiusLarge
                    ),
                    color = colors.card,
                    border = BorderStroke(
                        VitaDimensions.hairline,
                        colors.line
                    )
                ) {

                    Row(
                        modifier = Modifier.padding(
                            VitaDimensions.spaceMedium
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(
                            VitaDimensions.spaceSmall
                        )
                    ) {

                        VitaIcon(
                            imageVector = VitaIcons.Check,
                            contentDescription = null,
                            tint = colors.grana,
                            size = VitaDimensions.iconMedium
                        )

                        Text(
                            text = message,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }

        when {

            uiState.isLoading -> {

                item(key = "loading") {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(VitaDimensions.spaceHuge),
                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = colors.blue
                        )
                    }
                }
            }

            uiState.loadError != null -> {

                item(key = "load_error") {

                    VitaCard {

                        Column(
                            verticalArrangement = Arrangement.spacedBy(
                                VitaDimensions.spaceMedium
                            )
                        ) {

                            Text(
                                text = "No pudimos cargar tus actividades",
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
                                enabled = uiState.formEnabled,
                                onClick = onRetry
                            )
                        }
                    }
                }
            }

            uiState.activities.isEmpty() -> {

                item(key = "empty") {

                    VitaEmptyState(
                        title = "Aún no tienes actividades",
                        message = "Cuando guardes una actividad, aparecerá en este espacio.",
                        icon = VitaIcons.ClipboardList
                    )
                }
            }

            filteredActivities.isEmpty() -> {

                item(key = "filtered_empty") {

                    VitaEmptyState(
                        title = "Sin resultados",
                        message = "Prueba con otro nombre o cambia el filtro seleccionado.",
                        icon = VitaIcons.Search,
                        actionText = "Mostrar todas",
                        onActionClick = onClearFilters
                    )
                }
            }

            else -> {

                items(
                    items = filteredActivities,
                    key = { activity -> activity.id }
                ) { activity ->

                    VitaListRow(
                        title = activity.title,
                        subtitle = listOf(
                            activity.type.label,
                            relativeDayLabel(activity.recordedAtMillis)
                        ).joinToString(" · "),
                        leadingIcon = activityTypeIcon(activity.type),
                        onClick = if (canEdit) {

                            {
                                onEdit(activity)
                            }

                        } else {

                            null
                        },
                        trailingIcon = null,
                        trailingContent = {

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(
                                    VitaDimensions.spaceExtraSmall
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                RowIconAction(
                                    icon = VitaIcons.Pencil,
                                    description = "Editar actividad",
                                    enabled = canEdit,
                                    tint = colors.blue,
                                    onClick = {
                                        onEdit(activity)
                                    }
                                )

                                RowIconAction(
                                    icon = VitaIcons.Trash,
                                    description = "Eliminar actividad",
                                    enabled = canDelete,
                                    tint = colors.grana,
                                    onClick = {
                                        onDeleteRequest(activity)
                                    }
                                )
                            }
                        }
                    )
                }
            }
        }

        item(key = "new_activity") {

            VitaButton(
                text = "Nueva actividad",
                enabled = canCreate,
                onClick = onCreate,
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {

                    VitaIcon(
                        imageVector = VitaIcons.Plus,
                        contentDescription = null,
                        tint = colors.onButtonPrimary,
                        size = VitaDimensions.iconMedium
                    )
                }
            )
        }
    }
}

@Composable
private fun RowIconAction(
    icon: ImageVector,
    description: String,
    enabled: Boolean,
    tint: Color,
    onClick: () -> Unit
) {

    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .semantics {
                contentDescription = description
            },
        contentAlignment = Alignment.Center
    ) {

        VitaIcon(
            imageVector = icon,
            contentDescription = null,
            tint = tint.copy(alpha = if (enabled) 1f else 0.38f),
            size = VitaDimensions.iconSmall
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActivityFormContent(
    uiState: RecordsUiState,
    onTitleChange: (String) -> Unit,
    onTypeChange: (ActivityType) -> Unit,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancelForm: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {

    val colors = VitaTheme.colors

    val showTitleError =
        uiState.title.isNotEmpty() &&
                uiState.titleError != null

    val showNotesError =
        uiState.notesError != null

    val requestClose: () -> Unit = {

        if (uiState.formEnabled) {

            onCancelForm()
            onClose()
        }
    }

    BackHandler(enabled = true) {

        requestClose()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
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
            text = "Volver a mis registros",
            onBack = requestClose
        )

        VitaScreenHeader(
            title = if (uiState.isEditing) {
                "Editar actividad"
            } else {
                "Nueva actividad"
            },
            subtitle = "Guarda lo que hiciste"
        )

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

        Column(
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceSmall
            )
        ) {

            Text(
                text = "Tipo de actividad",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                ),
                verticalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                )
            ) {

                ActivityType.entries.forEach { type ->

                    VitaChip(
                        text = type.label,
                        selected = uiState.type == type,
                        enabled = uiState.formEnabled,
                        onClick = {
                            onTypeChange(type)
                        }
                    )
                }
            }
        }

        VitaTextField(
            value = uiState.notes,
            onValueChange = onNotesChange,
            label = "Observaciones (opcional)",
            placeholder = "¿Cómo te fue?",
            singleLine = false,
            enabled = uiState.formEnabled,
            isError = showNotesError,
            supportingText = if (showNotesError) {
                uiState.notesError
            } else {
                "${uiState.notes.length}/${ActivityValidator.MAX_NOTES_LENGTH} caracteres"
            }
        )

        uiState.saveError?.let { error ->

            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = colors.error
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceMedium
            )
        ) {

            VitaButton(
                text = when {

                    uiState.isSaving -> "Guardando..."

                    uiState.isEditing -> "Guardar cambios"

                    else -> "Guardar actividad"
                },
                enabled = uiState.canSave,
                onClick = onSave,
                modifier = Modifier.fillMaxWidth()
            )

            if (uiState.isEditing || uiState.hasDraft) {

                VitaOutlinedButton(
                    text = if (uiState.isEditing) {
                        "Cancelar edición"
                    } else {
                        "Limpiar formulario"
                    },
                    enabled = uiState.formEnabled,
                    onClick = if (uiState.isEditing) {
                        requestClose
                    } else {
                        {
                            onCancelForm()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Text(
            text = "Tu información se guarda localmente en este dispositivo.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
        )
    }
}

@Preview(
    name = "Registros - Modo claro",
    showBackground = true,
    widthDp = 390,
    heightDp = 900
)
@Composable
private fun RecordsLightPreview() {

    RecordsPreview(darkTheme = false)
}

@Preview(
    name = "Registros - Modo oscuro",
    showBackground = true,
    widthDp = 390,
    heightDp = 900
)
@Composable
private fun RecordsDarkPreview() {

    RecordsPreview(darkTheme = true)
}

@Composable
private fun RecordsPreview(darkTheme: Boolean) {

    val now = remember {
        System.currentTimeMillis()
    }

    val previewState = remember(now) {

        RecordsUiState(
            activities = listOf(
                ActivityRecord(
                    id = 1L,
                    title = "Caminata",
                    type = ActivityType.WALKING,
                    recordedAtMillis = now,
                    notes = "20 minutos"
                ),
                ActivityRecord(
                    id = 2L,
                    title = "Fuerza en casa",
                    type = ActivityType.STRENGTH,
                    recordedAtMillis = now - 86_400_000L
                )
            ),
            isLoading = false
        )
    }

    VitaTrackTheme(darkTheme = darkTheme) {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {

            ActivityListContent(
                uiState = previewState,
                onEdit = {},
                onDeleteRequest = {},
                onSearchChange = {},
                onFilterChange = {},
                onClearFilters = {},
                onRetry = {},
                onCreate = {}
            )
        }
    }
}
