package com.amaro.vitatrack.feature.calendar.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaIconBadge
import com.amaro.vitatrack.core.designsystem.components.VitaSmallTextButton
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.domain.model.CalendarEntry
import com.amaro.vitatrack.domain.model.CalendarEntryType
import com.amaro.vitatrack.ui.theme.VitaTheme
import java.text.DateFormat
import java.util.Date
import java.util.Locale

private fun calendarEntryIcon(type: CalendarEntryType): ImageVector = when (type) {

    CalendarEntryType.ACTIVITY -> VitaIcons.Activity

    CalendarEntryType.SESSION -> VitaIcons.Dumbbell

    CalendarEntryType.WELLBEING -> VitaIcons.Heart
}

@Composable
fun CalendarEntryCard(
    entry: CalendarEntry,
    modifier: Modifier = Modifier,
    exerciseNames: Map<String, String> = emptyMap()
) {

    val colors = VitaTheme.colors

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

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            VitaDimensions.radiusLarge
        ),
        color = colors.card,
        border = BorderStroke(
            VitaDimensions.hairline,
            colors.line
        )
    ) {

        Column(
            modifier = Modifier.padding(
                VitaDimensions.spaceMedium
            ),
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceMedium
            )
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
            ) {

                VitaIconBadge(
                    icon = calendarEntryIcon(entry.type),
                    tint = colors.blue,
                    background = colors.blueSoft
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {

                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "${entry.type.label} · $formattedTime",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }

            if (expanded) {

                HorizontalDivider(
                    color = colors.line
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

            VitaSmallTextButton(
                text = if (expanded) {
                    "Ocultar detalles"
                } else {
                    "Ver detalles"
                },
                onClick = {

                    expanded = !expanded
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ActivityEntryDetails(
    entry: CalendarEntry.Activity
) {

    val record = entry.record

    Column(
        verticalArrangement = Arrangement.spacedBy(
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

    val colors = VitaTheme.colors

    val record = entry.record

    Column(
        verticalArrangement = Arrangement.spacedBy(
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
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
        )

        record.exerciseIds.forEach { exerciseId ->

            Text(
                text = exerciseNames[exerciseId]
                    ?: "Actividad no disponible ($exerciseId)",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textPrimary
            )
        }

        HorizontalDivider(
            color = colors.line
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
        verticalArrangement = Arrangement.spacedBy(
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

    val colors = VitaTheme.colors

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceExtraSmall
        )
    ) {

        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textPrimary
        )
    }
}
