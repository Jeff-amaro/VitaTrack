package com.amaro.vitatrack.feature.wellbeing

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaBackHeader
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaScreenHeader
import com.amaro.vitatrack.core.designsystem.components.VitaSmallTextButton
import com.amaro.vitatrack.core.designsystem.components.VitaTextField
import com.amaro.vitatrack.core.format.formattedDateTime
import com.amaro.vitatrack.domain.model.MoodType
import com.amaro.vitatrack.domain.model.RestQuality
import com.amaro.vitatrack.domain.validation.WellbeingValidator
import com.amaro.vitatrack.feature.wellbeing.components.WellbeingMoodTile
import com.amaro.vitatrack.feature.wellbeing.components.WellbeingOption
import com.amaro.vitatrack.feature.wellbeing.components.wellbeingMoodIcon
import com.amaro.vitatrack.ui.theme.VitaTextStyles
import com.amaro.vitatrack.ui.theme.VitaTheme
import com.amaro.vitatrack.ui.theme.VitaTrackTheme

@Composable
fun WellbeingFormScreen(
    uiState: WellbeingUiState,
    onMoodChange: (MoodType?) -> Unit,
    onRestQualityChange: (RestQuality?) -> Unit,
    onNotesChange: (String) -> Unit,
    onClearForm: () -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {

    val colors = VitaTheme.colors

    var showDiscardDialog by rememberSaveable {

        mutableStateOf(false)
    }

    var showClearDialog by rememberSaveable {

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

    if (!LocalInspectionMode.current) {

        BackHandler(enabled = true) {

            requestCancel()
        }
    }

    if (showDiscardDialog) {

        AlertDialog(
            onDismissRequest = {

                showDiscardDialog = false
            },
            title = {

                Text(
                    if (uiState.isEditing) {
                        "¿Descartar cambios?"
                    } else {
                        "¿Descartar registro?"
                    }
                )
            },
            text = {

                Text(
                    "La información que todavía no guardaste se perderá."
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

    if (showClearDialog) {

        AlertDialog(
            onDismissRequest = {

                showClearDialog = false
            },
            title = {

                Text("¿Limpiar formulario?")
            },
            text = {

                Text(
                    "Se quitarán las selecciones y observaciones del formulario. Los cambios no se guardarán hasta que lo confirmes."
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        showClearDialog = false
                        onClearForm()
                    }
                ) {

                    Text("Limpiar")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {

                        showClearDialog = false
                    }
                ) {

                    Text("Cancelar")
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(
            start = VitaDimensions.screenPadding,
            end = VitaDimensions.screenPadding,
            top = VitaDimensions.spaceSmall,
            bottom = VitaDimensions.spaceHuge
        ),
        verticalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceExtraLarge
        )
    ) {

        item(key = "header") {

            Column(
                verticalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                )
            ) {

                VitaBackHeader(
                    text = if (uiState.isEditing) {
                        "Volver al historial"
                    } else {
                        "Volver a bienestar"
                    },
                    onBack = requestCancel
                )

                VitaScreenHeader(
                    title = if (uiState.isEditing) {
                        "Editar registro"
                    } else {
                        "Nuevo registro"
                    },
                    subtitle = if (uiState.isEditing) {
                        "Corrige la información que guardaste anteriormente."
                    } else {
                        "Un espacio para registrar cómo te sientes."
                    }
                )

                if (uiState.isEditing) {

                    Text(
                        text = "Fecha original: ${
                            formattedDateTime(
                                uiState.recordedAtMillis
                            )
                        }",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }
        }

        item(key = "mood") {

            Column(
                verticalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
            ) {

                Column(
                    verticalArrangement = Arrangement.spacedBy(
                        VitaDimensions.spaceExtraSmall
                    )
                ) {

                    Text(
                        text = "¿Cómo te sientes?",
                        style = VitaTextStyles.sectionTitle,
                        color = colors.textPrimary
                    )

                    Text(
                        text = "Selecciona un estado de ánimo si deseas registrarlo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
                ) {

                    MoodType.entries
                        .chunked(3)
                        .forEach { moods ->

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(
                                    VitaDimensions.spaceSmall
                                )
                            ) {

                                moods.forEach { mood ->

                                    WellbeingMoodTile(
                                        label = mood.label,
                                        icon = wellbeingMoodIcon(mood),
                                        selected = uiState.isMoodSelected(mood),
                                        enabled = uiState.formEnabled,
                                        onClick = {

                                            onMoodChange(mood)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                repeat(3 - moods.size) {

                                    Spacer(
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "Opcional",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                        modifier = Modifier.weight(1f)
                    )

                    if (uiState.mood != null) {

                        VitaSmallTextButton(
                            text = "Quitar selección",
                            enabled = uiState.formEnabled,
                            onClick = {

                                onMoodChange(null)
                            }
                        )
                    }
                }
            }
        }

        item(key = "rest") {

            Column(
                verticalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
            ) {

                Column(
                    verticalArrangement = Arrangement.spacedBy(
                        VitaDimensions.spaceExtraSmall
                    )
                ) {

                    Text(
                        text = "¿Cómo fue tu descanso?",
                        style = VitaTextStyles.sectionTitle,
                        color = colors.textPrimary
                    )

                    Text(
                        text = "Registra cómo percibiste tu descanso.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
                ) {

                    RestQuality.entries.forEach { rest ->

                        WellbeingOption(
                            label = rest.label,
                            selected = uiState.isRestSelected(rest),
                            enabled = uiState.formEnabled,
                            onClick = {

                                onRestQualityChange(rest)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "Opcional",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                        modifier = Modifier.weight(1f)
                    )

                    if (uiState.restQuality != null) {

                        VitaSmallTextButton(
                            text = "Quitar selección",
                            enabled = uiState.formEnabled,
                            onClick = {

                                onRestQualityChange(null)
                            }
                        )
                    }
                }
            }
        }

        item(key = "notes") {

            VitaTextField(
                value = uiState.notes,
                onValueChange = onNotesChange,
                label = "Observaciones personales",
                placeholder = "Escribe lo que quieras recordar...",
                singleLine = false,
                enabled = uiState.formEnabled,
                isError = uiState.notesError != null,
                supportingText = uiState.notesError
                    ?: "${uiState.notesCharacterCount}/${WellbeingValidator.MAX_NOTES_LENGTH} caracteres"
            )
        }

        uiState.saveError?.let { error ->

            item(key = "save_error") {

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(
                        VitaDimensions.radiusLarge
                    ),
                    color = colors.card,
                    border = BorderStroke(
                        VitaDimensions.hairline,
                        colors.error
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(
                            VitaDimensions.spaceLarge
                        ),
                        verticalArrangement = Arrangement.spacedBy(
                            VitaDimensions.spaceExtraSmall
                        )
                    ) {

                        Text(
                            text = "No se pudo guardar",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.error
                        )

                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textPrimary
                        )

                        Text(
                            text = "La información sigue disponible en el formulario.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }

        if (uiState.isSaving) {

            item(key = "saving") {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    CircularProgressIndicator(
                        color = colors.blue
                    )
                }
            }
        }

        item(key = "actions") {

            Column(
                verticalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
            ) {

                if (uiState.contentError != null && !uiState.hasContent) {

                    Text(
                        text = "Agrega al menos un dato para guardar el registro.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }

                VitaButton(
                    text = when {

                        uiState.isSaving -> "Guardando..."

                        uiState.isEditing -> "Guardar cambios"

                        else -> "Guardar registro"
                    },
                    enabled = uiState.canSave,
                    onClick = onSave,
                    modifier = Modifier.fillMaxWidth()
                )

                VitaOutlinedButton(
                    text = "Limpiar formulario",
                    enabled = uiState.formEnabled && uiState.hasContent,
                    onClick = {

                        showClearDialog = true
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                VitaSmallTextButton(
                    text = "Cancelar",
                    enabled = !uiState.isBusy,
                    onClick = requestCancel,
                    modifier = Modifier.fillMaxWidth(),
                    color = colors.textSecondary
                )

                Text(
                    text = "Tu información se almacena localmente en este dispositivo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Preview(
    name = "Bienestar - Modo claro",
    showBackground = true,
    widthDp = 390,
    heightDp = 1000
)
@Composable
private fun WellbeingFormLightPreview() {

    WellbeingFormPreview(darkTheme = false)
}

@Preview(
    name = "Bienestar - Modo oscuro",
    showBackground = true,
    widthDp = 390,
    heightDp = 1000
)
@Composable
private fun WellbeingFormDarkPreview() {

    WellbeingFormPreview(darkTheme = true)
}

@Composable
private fun WellbeingFormPreview(
    darkTheme: Boolean
) {

    val previewState = remember {

        WellbeingUiState(
            mood = MoodType.CALM,
            restQuality = RestQuality.RESTED,
            notes = "Observación de ejemplo.",
            recordedAtMillis = 1000L,
            isLoading = false,
            isFormOpen = true
        )
    }

    VitaTrackTheme(darkTheme = darkTheme) {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {

            WellbeingFormScreen(
                uiState = previewState,
                onMoodChange = {},
                onRestQualityChange = {},
                onNotesChange = {},
                onClearForm = {},
                onSave = {},
                onCancel = {}
            )
        }
    }
}
