package com.amaro.vitatrack.feature.calendar.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.domain.model.CalendarEntryType

@Composable
fun CalendarFilters(
    selectedType: CalendarEntryType?,
    onFilterChange: (CalendarEntryType?) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceSmall
            )
    ) {

        Text(
            text = "Tipo de registro",
            style =
                MaterialTheme.typography.titleSmall
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(
                    rememberScrollState()
                ),
            horizontalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                )
        ) {

            FilterChip(
                selected = selectedType == null,
                enabled = enabled,
                onClick = {
                    onFilterChange(null)
                },
                label = {
                    Text("Todos")
                }
            )

            CalendarEntryType.entries.forEach { type ->

                FilterChip(
                    selected = selectedType == type,
                    enabled = enabled,
                    onClick = {
                        onFilterChange(type)
                    },
                    label = {
                        Text(type.label)
                    },
                    leadingIcon = {

                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    color =
                                        calendarEntryColor(type),
                                    shape = CircleShape
                                )
                        )
                    }
                )
            }
        }

        Text(
            text = "El filtro se aplica a los registros de la fecha seleccionada.",
            style =
                MaterialTheme.typography.bodySmall,
            color =
                MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}