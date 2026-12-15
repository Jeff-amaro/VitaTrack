package com.amaro.vitatrack.feature.calendar.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaChip
import com.amaro.vitatrack.domain.model.CalendarEntryType

@Composable
fun CalendarFilters(
    selectedType: CalendarEntryType?,
    onFilterChange: (CalendarEntryType?) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(
                rememberScrollState()
            ),
        horizontalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceSmall
        )
    ) {

        VitaChip(
            text = "Todos",
            selected = selectedType == null,
            enabled = enabled,
            onClick = {

                onFilterChange(null)
            }
        )

        CalendarEntryType.entries.forEach { type ->

            VitaChip(
                text = type.label,
                selected = selectedType == type,
                enabled = enabled,
                onClick = {

                    onFilterChange(type)
                }
            )
        }
    }
}
