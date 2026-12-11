package com.amaro.vitatrack.feature.wellbeing.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.domain.model.WellbeingRecord
import java.text.DateFormat
import java.util.Date

@Composable
fun WellbeingRecordCard(
    record: WellbeingRecord,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    actionsEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {

    var expanded by remember(record.id) {
        mutableStateOf(false)
    }

    val formattedDate =
        DateFormat.getDateTimeInstance(
            DateFormat.MEDIUM,
            DateFormat.SHORT
        ).format(
            Date(record.recordedAtMillis)
        )

    VitaCard(modifier = modifier) {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
        ) {

            Text(
                text = formattedDate,
                style =
                    MaterialTheme.typography.labelMedium,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Registro personal",
                style =
                    MaterialTheme.typography.titleLarge
            )

            if (expanded) {

                HorizontalDivider()

                WellbeingRecordField(
                    label = "Estado de ánimo",
                    value = record.mood?.label
                        ?: "Sin especificar"
                )

                WellbeingRecordField(
                    label = "Descanso",
                    value = record.restQuality?.label
                        ?: "Sin especificar"
                )

                HorizontalDivider()

                WellbeingRecordField(
                    label = "Observaciones personales",
                    value = record.notes.ifBlank {
                        "Sin observaciones"
                    }
                )
            }

            TextButton(
                modifier = Modifier.fillMaxWidth(),
                enabled = actionsEnabled,
                onClick = {
                    expanded = !expanded
                }
            ) {

                Text(
                    if (expanded) {
                        "Ocultar detalles"
                    } else {
                        "Ver detalles"
                    }
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                TextButton(
                    enabled = actionsEnabled,
                    onClick = onEdit
                ) {
                    Text("Editar")
                }

                TextButton(
                    enabled = actionsEnabled,
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor =
                            MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Eliminar")
                }
            }
        }
    }
}

@Composable
private fun WellbeingRecordField(
    label: String,
    value: String
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceExtraSmall
            )
    ) {

        Text(
            text = label,
            style =
                MaterialTheme.typography.labelMedium,
            color =
                MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style =
                MaterialTheme.typography.bodyLarge,
            color =
                MaterialTheme.colorScheme.onSurface
        )
    }
}