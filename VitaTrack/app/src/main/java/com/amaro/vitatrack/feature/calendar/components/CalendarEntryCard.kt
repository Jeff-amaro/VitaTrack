package com.amaro.vitatrack.feature.calendar.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.domain.model.CalendarEntry
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CalendarEntryCard(
    entry: CalendarEntry,
    modifier: Modifier = Modifier,
    exerciseNames: Map<String, String> = emptyMap()
) {

    var expanded by remember(entry.key) {
        mutableStateOf(false)
    }

    val formattedTime =
        DateFormat.getTimeInstance(
            DateFormat.SHORT,
            Locale.forLanguageTag("es-PE")
        ).format(
            Date(entry.recordedAtMillis)
        )

    VitaCard(modifier = modifier) {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
            ) {

                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(
                            color =
                                calendarEntryColor(entry.type),
                            shape = CircleShape
                        )
                )

                Text(
                    text = entry.type.label,
                    modifier = Modifier.weight(1f),
                    style =
                        MaterialTheme.typography.labelMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = formattedTime,
                    style =
                        MaterialTheme.typography.labelMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = entry.title,
                style =
                    MaterialTheme.typography.titleLarge
            )

            if (expanded) {

                HorizontalDivider(
                    color =
                        MaterialTheme.colorScheme.outlineVariant
                )

                when (entry) {

                    is CalendarEntry.Activity -> {

                        ActivityEntryDetails(
                            entry = entry
                        )
                    }

                    is CalendarEntry.Session -> {

                        SessionEntryDetails(
                            entry = entry,
                            exerciseNames = exerciseNames
                        )
                    }

                    is CalendarEntry.Wellbeing -> {

                        WellbeingEntryDetails(
                            entry = entry
                        )
                    }
                }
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
private fun ActivityEntryDetails(
    entry: CalendarEntry.Activity
) {

    val record = entry.record

    Column(
        verticalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceMedium
            )
    ) {

        CalendarDetailField(
            label = "Tipo de actividad",
            value = record.type.label
        )

        CalendarDetailField(
            label = "Duración registrada",
            value = record.durationMinutes?.let {

                "$it minutos"

            } ?: "Sin especificar"
        )

        CalendarDetailField(
            label = "Observaciones",
            value = record.notes.ifBlank {

                "Sin observaciones"
            }
        )
    }
}

@Composable
private fun SessionEntryDetails(
    entry: CalendarEntry.Session,
    exerciseNames: Map<String, String>
) {

    val record = entry.record

    Column(
        verticalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceMedium
            )
    ) {

        CalendarDetailField(
            label = "Origen",
            value = if (record.hasRoutine) {

                "Rutina personalizada"

            } else {

                "Sesión independiente"
            }
        )

        CalendarDetailField(
            label = "Duración registrada",
            value = record.durationMinutes?.let {

                "$it minutos"

            } ?: "Sin especificar"
        )

        Text(
            text = "Actividades registradas",
            style =
                MaterialTheme.typography.labelMedium,
            color =
                MaterialTheme.colorScheme.onSurfaceVariant
        )

        record.exerciseIds.forEach { exerciseId ->

            Text(
                text = exerciseNames[exerciseId]
                    ?: "Actividad no disponible ($exerciseId)",
                style =
                    MaterialTheme.typography.bodyMedium
            )
        }

        HorizontalDivider(
            color =
                MaterialTheme.colorScheme.outlineVariant
        )

        CalendarDetailField(
            label = "Observaciones",
            value = record.notes.ifBlank {

                "Sin observaciones"
            }
        )
    }
}

@Composable
private fun WellbeingEntryDetails(
    entry: CalendarEntry.Wellbeing
) {

    val record = entry.record

    Column(
        verticalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceMedium
            )
    ) {

        CalendarDetailField(
            label = "Estado de ánimo",
            value = record.mood?.label
                ?: "Sin especificar"
        )

        CalendarDetailField(
            label = "Descanso",
            value = record.restQuality?.label
                ?: "Sin especificar"
        )

        CalendarDetailField(
            label = "Observaciones personales",
            value = record.notes.ifBlank {

                "Sin observaciones"
            }
        )
    }
}

@Composable
private fun CalendarDetailField(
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
                MaterialTheme.typography.bodyMedium,
            color =
                MaterialTheme.colorScheme.onSurface
        )
    }
}