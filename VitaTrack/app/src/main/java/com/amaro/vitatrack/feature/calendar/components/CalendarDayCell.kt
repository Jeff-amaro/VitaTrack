package com.amaro.vitatrack.feature.calendar.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.domain.model.CalendarDate
import com.amaro.vitatrack.domain.model.CalendarEntryType
import com.amaro.vitatrack.ui.theme.VitaTheme

@Composable
fun calendarEntryColor(
    type: CalendarEntryType
): Color {

    val colors = VitaTheme.colors

    return when (type) {

        CalendarEntryType.ACTIVITY -> colors.blue

        CalendarEntryType.SESSION -> colors.grana

        CalendarEntryType.WELLBEING -> colors.goldInk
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
                min = 44.dp
            )
        )

        return
    }

    val colors = VitaTheme.colors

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
            min = 44.dp
        ),
        shape = RoundedCornerShape(
            VitaDimensions.radiusMedium
        ),
        color = if (selected) {

            colors.blue

        } else {

            Color.Transparent
        },
        contentColor = if (selected) {

            colors.onBlue

        } else {

            colors.textPrimary
        },
        border = if (isToday && !selected) {

            BorderStroke(
                width = VitaDimensions.hairline,
                color = colors.blue
            )

        } else {

            null
        }
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .selectable(
                    selected = selected,
                    role = Role.Button,
                    onClick = onClick
                )
                .semantics {
                    contentDescription = description
                }
                .padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = date.day.toString(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = if (selected || isToday) {
                        FontWeight.Bold
                    } else {
                        FontWeight.SemiBold
                    }
                )
            )

            Spacer(
                modifier = Modifier.size(4.dp)
            )

            Row(
                modifier = Modifier.heightIn(min = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                orderedTypes.forEach { type ->

                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .background(
                                color = if (selected) {
                                    colors.onBlue
                                } else {
                                    calendarEntryColor(type)
                                },
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}
