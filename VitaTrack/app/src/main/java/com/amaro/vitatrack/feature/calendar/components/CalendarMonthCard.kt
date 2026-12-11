package com.amaro.vitatrack.feature.calendar.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.domain.model.CalendarDate
import com.amaro.vitatrack.domain.model.CalendarEntryType
import com.amaro.vitatrack.domain.model.CalendarMonth
import com.amaro.vitatrack.feature.calendar.CalendarUiState
import java.text.DateFormatSymbols
import java.util.Locale

private val calendarLocale =
    Locale.forLanguageTag("es-PE")

fun calendarMonthName(
    month: CalendarMonth
): String {

    return DateFormatSymbols
        .getInstance(calendarLocale)
        .months[month.month - 1]
}

fun formatCalendarMonth(
    month: CalendarMonth
): String {

    val monthName =
        calendarMonthName(month)
            .replaceFirstChar {
                it.titlecase(calendarLocale)
            }

    return "$monthName ${month.year}"
}

fun formatCalendarDate(
    date: CalendarDate
): String {

    val monthName =
        calendarMonthName(
            date.calendarMonth
        )

    return "${date.day} de $monthName de ${date.year}"
}

@Composable
fun CalendarMonthCard(
    uiState: CalendarUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDateSelected: (CalendarDate) -> Unit,
    onGoToToday: () -> Unit,
    modifier: Modifier = Modifier
) {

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
                    Alignment.CenterVertically
            ) {

                IconButton(
                    enabled =
                        uiState.canGoPrevious,
                    onClick = onPreviousMonth,
                    modifier = Modifier.semantics {
                        contentDescription =
                            "Mes anterior"
                    }
                ) {

                    Text(
                        text = "‹",
                        style =
                            MaterialTheme.typography.headlineMedium
                    )
                }

                Text(
                    text = formatCalendarMonth(
                        uiState.visibleMonth
                    ),
                    modifier = Modifier.weight(1f),
                    style =
                        MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )

                IconButton(
                    enabled =
                        uiState.canGoNext,
                    onClick = onNextMonth,
                    modifier = Modifier.semantics {
                        contentDescription =
                            "Mes siguiente"
                    }
                ) {

                    Text(
                        text = "›",
                        style =
                            MaterialTheme.typography.headlineMedium
                    )
                }
            }

            CalendarWeekHeader()

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(2.dp)
            ) {

                uiState.monthGrid
                    .chunked(7)
                    .forEach { week ->

                        Row(
                            modifier =
                                Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.spacedBy(2.dp)
                        ) {

                            week.forEach { date ->

                                CalendarDayCell(
                                    date = date,
                                    selected = date != null &&
                                            uiState.isSelected(date),
                                    isToday = date != null &&
                                            uiState.isToday(date),
                                    entryTypes = if (
                                        date != null
                                    ) {

                                        uiState.typesForDate(date)

                                    } else {

                                        emptySet()
                                    },
                                    onClick = {

                                        date?.let {
                                            onDateSelected(it)
                                        }
                                    },
                                    modifier =
                                        Modifier.weight(1f)
                                )
                            }
                        }
                    }
            }

            HorizontalDivider(
                color =
                    MaterialTheme.colorScheme.outlineVariant
            )

            CalendarLegend()

            VitaOutlinedButton(
                text = "Ir a hoy",
                enabled = !uiState.isTodaySelected,
                onClick = onGoToToday
            )
        }
    }
}

@Composable
private fun CalendarWeekHeader() {

    val weekdays = listOf(
        "Lun",
        "Mar",
        "Mié",
        "Jue",
        "Vie",
        "Sáb",
        "Dom"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.spacedBy(2.dp)
    ) {

        weekdays.forEach { day ->

            Text(
                text = day,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style =
                    MaterialTheme.typography.labelSmall,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CalendarLegend() {

    Column(
        verticalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceSmall
            )
    ) {

        CalendarEntryType.entries.forEach { type ->

            Row(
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
                                calendarEntryColor(type),
                            shape = CircleShape
                        )
                )

                Text(
                    text = type.label,
                    style =
                        MaterialTheme.typography.bodySmall,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            text = "Los puntos indican los tipos de registros guardados.",
            style =
                MaterialTheme.typography.labelSmall,
            color =
                MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}