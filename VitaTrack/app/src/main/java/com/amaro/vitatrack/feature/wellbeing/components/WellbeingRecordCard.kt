package com.amaro.vitatrack.feature.wellbeing.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.domain.model.WellbeingRecord
import java.text.DateFormat
import java.util.Date

@Composable
fun WellbeingRecordCard(
    record: WellbeingRecord,
    modifier: Modifier = Modifier
) {

    var expanded by rememberSaveable(record.id) {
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

                HorizontalDivider(
                    color =
                        MaterialTheme.colorScheme.outlineVariant
                )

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

                HorizontalDivider(
                    color =
                        MaterialTheme.colorScheme.outlineVariant
                )

                WellbeingRecordField(
                    label = "Observaciones personales",
                    value = record.notes.ifBlank {

                        "Sin observaciones"
                    }
                )
            }

            TextButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = {

                    expanded = !expanded
                }
            ) {

                Text(
                    text = if (expanded) {

                        "Ocultar detalles"

                    } else {

                        "Ver detalles"
                    }
                )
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