package com.amaro.vitatrack.feature.wellbeing

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaTextField
import com.amaro.vitatrack.domain.model.MoodType
import com.amaro.vitatrack.domain.model.RestQuality
import com.amaro.vitatrack.domain.validation.WellbeingValidator
import com.amaro.vitatrack.feature.wellbeing.components.WellbeingOption
import com.amaro.vitatrack.ui.theme.VitaTrackTheme
import java.text.DateFormat
import java.util.Date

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
                    enabled = !uiState.isBusy,
                    onClick = requestCancel
                ) {

                    Text(
                        if (uiState.isEditing) {
                            "← Volver al historial"
                        } else {
                            "← Volver a bienestar"
                        }
                    )
                }

                Text(
                    text = if (uiState.isEditing) {
                        "Editar registro"
                    } else {
                        "Nuevo registro"
                    },
                    style =
                        MaterialTheme.typography.headlineLarge
                )

                Text(
                    text = if (uiState.isEditing) {
                        "Corrige la información que guardaste anteriormente."
                    } else {
                        "Un espacio para registrar cómo te sientes."
                    },
                    style =
                        MaterialTheme.typography.bodyLarge,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (uiState.isEditing) {

                    val formattedDate =
                        DateFormat.getDateTimeInstance(
                            DateFormat.MEDIUM,
                            DateFormat.SHORT
                        ).format(
                            Date(uiState.recordedAtMillis)
                        )

                    Text(
                        text = "Fecha original: $formattedDate",
                        style =
                            MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {

            VitaCard {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceMedium
                        )
                ) {

                    Text(
                        text = "¿Cómo te sientes?",
                        style =
                            MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Selecciona un estado de ánimo si deseas registrarlo.",
                        style =
                            MaterialTheme.typography.bodyMedium,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup(),
                        verticalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceSmall
                            )
                    ) {

                        MoodType.entries
                            .chunked(2)
                            .forEach { moods ->

                                Row(
                                    modifier =
                                        Modifier.fillMaxWidth(),
                                    horizontalArrangement =
                                        Arrangement.spacedBy(
                                            VitaDimensions.spaceSmall
                                        )
                                ) {

                                    moods.forEach { mood ->

                                        WellbeingOption(
                                            label = mood.label,
                                            selected =
                                                uiState.isMoodSelected(mood),
                                            enabled =
                                                uiState.formEnabled,
                                            onClick = {
                                                onMoodChange(mood)
                                            },
                                            modifier =
                                                Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                    }

                    if (uiState.mood != null) {

                        TextButton(
                            enabled = uiState.formEnabled,
                            onClick = {
                                onMoodChange(null)
                            }
                        ) {
                            Text("Quitar selección")
                        }
                    }

                    Text(
                        text = "Opcional",
                        style =
                            MaterialTheme.typography.labelSmall,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {

            VitaCard {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceMedium
                        )
                ) {

                    Text(
                        text = "¿Cómo fue tu descanso?",
                        style =
                            MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Registra cómo percibiste tu descanso.",
                        style =
                            MaterialTheme.typography.bodyMedium,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup(),
                        verticalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceSmall
                            )
                    ) {

                        RestQuality.entries.forEach { rest ->

                            WellbeingOption(
                                label = rest.label,
                                selected =
                                    uiState.isRestSelected(rest),
                                enabled =
                                    uiState.formEnabled,
                                onClick = {
                                    onRestQualityChange(rest)
                                },
                                modifier =
                                    Modifier.fillMaxWidth()
                            )
                        }
                    }

                    if (uiState.restQuality != null) {

                        TextButton(
                            enabled = uiState.formEnabled,
                            onClick = {
                                onRestQualityChange(null)
                            }
                        ) {
                            Text("Quitar selección")
                        }
                    }

                    Text(
                        text = "Opcional",
                        style =
                            MaterialTheme.typography.labelSmall,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {

            VitaCard {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceMedium
                        )
                ) {

                    Text(
                        text = "Observaciones personales",
                        style =
                            MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Puedes escribir lo que quieras recordar de este momento.",
                        style =
                            MaterialTheme.typography.bodyMedium,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    VitaTextField(
                        value = uiState.notes,
                        onValueChange = onNotesChange,
                        label = "Observaciones opcionales",
                        placeholder =
                            "Escribe lo que quieras recordar...",
                        singleLine = false,
                        enabled = uiState.formEnabled,
                        isError = uiState.notesError != null,
                        supportingText =
                            uiState.notesError
                                ?: "${uiState.notesCharacterCount}/${WellbeingValidator.MAX_NOTES_LENGTH} caracteres"
                    )
                }
            }
        }

        uiState.saveError?.let { error ->

            item {

                VitaCard {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceSmall
                            )
                    ) {

                        Text(
                            text = "No se pudo guardar",
                            style =
                                MaterialTheme.typography.titleMedium,
                            color =
                                MaterialTheme.colorScheme.error
                        )

                        Text(text = error)

                        Text(
                            text = "La información sigue disponible en el formulario.",
                            style =
                                MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        if (uiState.isSaving) {

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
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
                    text = "Tu información se almacena localmente en este dispositivo.",
                    style =
                        MaterialTheme.typography.bodySmall,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (uiState.contentError != null) {

                    Text(
                        text = "Agrega al menos un dato para guardar el registro.",
                        style =
                            MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                VitaButton(
                    text = when {
                        uiState.isSaving ->
                            "Guardando..."

                        uiState.isEditing ->
                            "Guardar cambios"

                        else ->
                            "Guardar registro"
                    },
                    enabled = uiState.canSave,
                    onClick = onSave
                )

                VitaOutlinedButton(
                    text = "Limpiar formulario",
                    enabled =
                        uiState.formEnabled &&
                                uiState.hasContent,
                    onClick = {
                        showClearDialog = true
                    }
                )

                TextButton(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isBusy,
                    onClick = requestCancel
                ) {
                    Text("Cancelar")
                }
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

    VitaTrackTheme(darkTheme = darkTheme) {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color =
                MaterialTheme.colorScheme.background
        ) {

            WellbeingFormScreen(
                uiState = WellbeingUiState(
                    mood = MoodType.CALM,
                    restQuality = RestQuality.RESTED,
                    notes = "Observación de ejemplo.",
                    recordedAtMillis = 1000L,
                    isLoading = false,
                    isFormOpen = true
                ),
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