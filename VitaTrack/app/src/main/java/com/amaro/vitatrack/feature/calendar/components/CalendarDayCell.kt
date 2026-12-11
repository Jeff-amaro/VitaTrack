package com.amaro.vitatrack.feature.calendar.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.domain.model.CalendarDate
import com.amaro.vitatrack.domain.model.CalendarEntryType

@Composable
fun calendarEntryColor(
    type: CalendarEntryType
): Color {

    val colorScheme =
        MaterialTheme.colorScheme

    val isDark =
        colorScheme.surface.luminance() < 0.5f

    return when (type) {

        CalendarEntryType.ACTIVITY ->
            colorScheme.primary

        CalendarEntryType.SESSION ->
            colorScheme.secondary

        CalendarEntryType.WELLBEING ->
            if (isDark) {

                Color(0xFF90C8FF)

            } else {

                Color(0xFF357ABD)
            }
    }
}

@Composable
fun CalendarDayCell(
    date: CalendarDate?,
    selected: Boolean,
    isToday: Boolean,
    entryTypes: Set<CalendarEntryType>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    if (date == null) {

        Spacer(
            modifier = modifier.heightIn(
                min = 48.dp
            )
        )

        return
    }

    val colorScheme =
        MaterialTheme.colorScheme

    val orderedTypes =
        CalendarEntryType.entries.filter {
            it in entryTypes
        }

    val description = buildString {

        append(
            "${date.day}/${date.month}/${date.year}"
        )

        if (isToday) {

            append(", hoy")
        }

        if (orderedTypes.isNotEmpty()) {

            append(", registros: ")

            append(
                orderedTypes.joinToString(", ") {
                    it.label
                }
            )
        }
    }

    Surface(
        modifier = modifier.heightIn(
            min = 48.dp
        ),
        shape = RoundedCornerShape(
            VitaDimensions.radiusSmall
        ),
        color = if (selected) {

            colorScheme.primaryContainer

        } else {

            Color.Transparent
        },
        contentColor = if (selected) {

            colorScheme.onPrimaryContainer

        } else {

            colorScheme.onSurface
        },
        border = if (isToday) {

            BorderStroke(
                width = 1.dp,
                color = colorScheme.primary
            )

        } else {

            null
        }
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .selectable(
                    selected = selected,
                    role = Role.Button,
                    onClick = onClick
                )
                .semantics {
                    contentDescription = description
                }
                .padding(vertical = 6.dp),
            horizontalAlignment =
                Alignment.CenterHorizontally,
            verticalArrangement =
                Arrangement.Center
        ) {

            Text(
                text = date.day.toString(),
                style =
                    MaterialTheme.typography.bodyMedium,
                fontWeight = if (
                    selected || isToday
                ) {

                    FontWeight.SemiBold

                } else {

                    FontWeight.Normal
                }
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Row(
                modifier = Modifier.height(6.dp),
                horizontalArrangement =
                    Arrangement.spacedBy(2.dp),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                orderedTypes.forEach { type ->

                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .background(
                                color =
                                    calendarEntryColor(type),
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}