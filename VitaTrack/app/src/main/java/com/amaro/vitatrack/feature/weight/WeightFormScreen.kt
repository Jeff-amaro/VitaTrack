package com.amaro.vitatrack.feature.weight

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaDangerButton
import com.amaro.vitatrack.core.designsystem.components.VitaListRow
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaTextField
import com.amaro.vitatrack.domain.model.WeightRecord
import com.amaro.vitatrack.ui.theme.VitaTextStyles
import com.amaro.vitatrack.ui.theme.VitaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeightFormScreen(
    uiState: WeightUiState,
    onBack: () -> Unit,
    onWeightChange: (String) -> Unit,
    onStepWeight: (Double) -> Unit,
    onDateSelected: (Long) -> Unit,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit,
    onRequestDelete: () -> Unit,
    onCancelDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier
) {

    val colors = VitaTheme.colors
    val focusManager = LocalFocusManager.current

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    BackHandler(
        enabled = uiState.formEnabled,
        onBack = onBack
    )

    Column(
        modifier = modifier.fillMaxSize()
    ) {

        TextButton(
            onClick = onBack,
            enabled = uiState.formEnabled,
            modifier = Modifier.padding(
                start = VitaDimensions.spaceSmall,
                top = VitaDimensions.spaceExtraSmall
            )
        ) {

            Text(
                text = "← Volver a mi peso",
                style = MaterialTheme.typography.labelLarge
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                start = VitaDimensions.screenPadding,
                end = VitaDimensions.screenPadding,
                bottom = VitaDimensions.spaceLarge
            ),
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceLarge
            )
        ) {

            item {

                Text(
                    text = if (uiState.isEditing) {

                        "EDITAR PESO"

                    } else {

                        "REGISTRAR PESO"
                    },

                    style = VitaTextStyles.screenTitle,

                    color = colors.textPrimary
                )
            }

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

                        BasicTextField(
                            value = uiState.weightInput,
                            onValueChange = onWeightChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics {

                                    contentDescription =
                                        "Peso en kilogramos"
                                },
                            enabled = uiState.formEnabled,
                            textStyle =
                                VitaTextStyles.bigNumber.copy(
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center
                                ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType =
                                    KeyboardType.Decimal,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {

                                    focusManager.clearFocus()
                                }
                            ),
                            singleLine = true,
                            cursorBrush =
                                SolidColor(colors.blue)
                        )

                        Text(
                            text = "kilogramos",
                            style =
                                MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceSmall
                                )
                        ) {

                            WeightStepButton(
                                label = "− 0.5",
                                enabled = uiState.formEnabled,
                                onClick = {
                                    onStepWeight(-0.5)
                                },
                                modifier = Modifier.weight(1f)
                            )

                            WeightStepButton(
                                label = "− 0.1",
                                enabled = uiState.formEnabled,
                                onClick = {
                                    onStepWeight(-0.1)
                                },
                                modifier = Modifier.weight(1f)
                            )

                            WeightStepButton(
                                label = "+ 0.1",
                                enabled = uiState.formEnabled,
                                onClick = {
                                    onStepWeight(0.1)
                                },
                                modifier = Modifier.weight(1f)
                            )

                            WeightStepButton(
                                label = "+ 0.5",
                                enabled = uiState.formEnabled,
                                onClick = {
                                    onStepWeight(0.5)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (uiState.weightError != null) {

                item {

                    Text(
                        text = uiState.weightError.orEmpty(),
                        style =
                            MaterialTheme.typography.bodySmall,
                        color = colors.error
                    )
                }
            }

            item {

                VitaListRow(
                    title = "Fecha",

                    subtitle =
                        WeightDateUtils.formattedDate(
                            uiState.selectedDateMillis
                        ),

                    trailingContent = {

                        Text(
                            text =
                                WeightDateUtils.dateBadge(
                                    uiState.selectedDateMillis
                                ),

                            style =
                                VitaTextStyles.metricNumber.copy(
                                    fontSize = 26.sp,
                                    lineHeight = 30.sp
                                ),

                            color = colors.textPrimary
                        )
                    },

                    onClick = {

                        focusManager.clearFocus()

                        showDatePicker = true
                    }
                )
            }

            item {

                VitaTextField(
                    value = uiState.notes,
                    onValueChange = onNotesChange,
                    label = "Nota opcional",
                    placeholder =
                        "Ej. en ayunas, después de entrenar…",
                    enabled = uiState.formEnabled,
                    isError = uiState.notesError != null,
                    singleLine = false,
                    supportingText =
                        uiState.notesError
                            ?: "${uiState.notes.length} / " +
                            "${WeightRecord.MAX_NOTES_LENGTH}"
                )
            }

            item {

                Text(
                    text = "Para comparar mejor, pésate a una " +
                            "hora parecida. Tu información se " +
                            "guarda solo en este dispositivo.",

                    style =
                        MaterialTheme.typography.bodySmall,

                    color = colors.textSecondary
                )
            }

            if (uiState.saveError != null) {

                item {

                    Text(
                        text = uiState.saveError,
                        style =
                            MaterialTheme.typography.bodySmall,
                        color = colors.error
                    )
                }
            }

            item {

                VitaButton(
                    text = if (uiState.isEditing) {

                        "Guardar cambios"

                    } else {

                        "Guardar peso"
                    },

                    onClick = {

                        focusManager.clearFocus()

                        onSave()
                    },

                    enabled = uiState.canSave
                )
            }

            item {

                VitaOutlinedButton(
                    text = "Cancelar",
                    onClick = onBack,
                    enabled = uiState.formEnabled
                )
            }

            if (uiState.isEditing) {

                item {

                    VitaDangerButton(
                        text = "Eliminar registro",
                        onClick = onRequestDelete,
                        enabled = uiState.formEnabled
                    )
                }
            }
        }
    }

    if (showDatePicker) {

        val datePickerState =
            rememberDatePickerState(
                initialSelectedDateMillis =
                    WeightDateUtils.localDayToUtcMillis(
                        uiState.selectedDateMillis
                    )
            )

        DatePickerDialog(
            onDismissRequest = {

                showDatePicker = false
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        datePickerState
                            .selectedDateMillis
                            ?.let { utcMillis ->

                                onDateSelected(
                                    WeightDateUtils
                                        .utcMillisToLocalDay(
                                            utcMillis
                                        )
                                )
                            }

                        showDatePicker = false
                    }
                ) {

                    Text(text = "Aceptar")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {

                        showDatePicker = false
                    }
                ) {

                    Text(text = "Cancelar")
                }
            }
        ) {

            DatePicker(
                state = datePickerState
            )
        }
    }

    if (uiState.recordToDelete != null) {

        val record = uiState.recordToDelete

        AlertDialog(
            onDismissRequest = onCancelDelete,

            title = {

                Text(text = "¿Eliminar registro?")
            },

            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceSmall
                        )
                ) {

                    Text(
                        text = "Se eliminará el registro de " +
                                formatKg(record.weightKg) +
                                " kg del " +
                                WeightDateUtils.formattedDate(
                                    record.recordedAtMillis
                                ) +
                                ". Esta acción no se puede deshacer."
                    )

                    if (uiState.deleteError != null) {

                        Text(
                            text = uiState.deleteError,
                            color = colors.error
                        )
                    }
                }
            },

            confirmButton = {

                TextButton(
                    onClick = onConfirmDelete,
                    enabled = !uiState.isDeleting
                ) {

                    Text(
                        text = if (uiState.isDeleting) {

                            "Eliminando…"

                        } else {

                            "Eliminar"
                        },

                        color = colors.grana
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = onCancelDelete,
                    enabled = !uiState.isDeleting
                ) {

                    Text(text = "Cancelar")
                }
            }
        )
    }
}

@Composable
private fun WeightStepButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val colors = VitaTheme.colors
    val shape = RoundedCornerShape(
        VitaDimensions.radiusMedium
    )

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(colors.card)
            .border(
                BorderStroke(
                    VitaDimensions.hairline,
                    colors.line
                ),
                shape
            )
            .clickable(
                enabled = enabled,
                onClick = onClick
            )
            .padding(
                horizontal = VitaDimensions.spaceExtraSmall,
                vertical = VitaDimensions.spaceSmall
            ),

        contentAlignment = Alignment.Center
    ) {

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) {

                colors.textPrimary

            } else {

                colors.textSecondary
            },
            maxLines = 1
        )
    }
}

private fun formatKg(
    value: Double
): String {

    return String.format(
        java.util.Locale.US,
        "%.1f",
        com.amaro.vitatrack.domain.weight
            .WeightAnalytics
            .roundToTenths(value)
    )
}
