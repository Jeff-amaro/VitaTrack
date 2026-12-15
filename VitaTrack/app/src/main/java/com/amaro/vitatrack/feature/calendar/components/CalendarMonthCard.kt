package com.amaro.vitatrack.feature.calendar.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.domain.model.CalendarDate
import com.amaro.vitatrack.domain.model.CalendarEntryType
import com.amaro.vitatrack.domain.model.CalendarMonth
import com.amaro.vitatrack.feature.calendar.CalendarUiState
import com.amaro.vitatrack.ui.theme.VitaTextStyles
import com.amaro.vitatrack.ui.theme.VitaTheme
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

    val colors = VitaTheme.colors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            VitaDimensions.radiusExtraLarge
        ),
        color = colors.card,
        border = BorderStroke(
            VitaDimensions.hairline,
            colors.line
        )
    ) {

        Column(
            modifier = Modifier.padding(
                VitaDimensions.spaceLarge
            ),
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceMedium
            )
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    enabled = uiState.canGoPrevious,
                    onClick = onPreviousMonth,
                    modifier = Modifier.semantics {
                        contentDescription = "Mes anterior"
                    }
                ) {

                    VitaIcon(
                        imageVector = VitaIcons.ChevronLeft,
                        contentDescription = null,
                        tint = if (uiState.canGoPrevious) {
                            colors.blue
                        } else {
                            colors.textSecondary.copy(alpha = 0.38f)
                        },
                        size = VitaDimensions.iconMedium
                    )
                }

                Text(
                    text = formatCalendarMonth(
                        uiState.visibleMonth
                    ).uppercase(),
                    modifier = Modifier.weight(1f),
                    style = VitaTextStyles.sectionTitle,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )

                IconButton(
                    enabled = uiState.canGoNext,
                    onClick = onNextMonth,
                    modifier = Modifier.semantics {
                        contentDescription = "Mes siguiente"
                    }
                ) {

                    VitaIcon(
                        imageVector = VitaIcons.ChevronRight,
                        contentDescription = null,
                        tint = if (uiState.canGoNext) {
                            colors.blue
                        } else {
                            colors.textSecondary.copy(alpha = 0.38f)
                        },
                        size = VitaDimensions.iconMedium
                    )
                }
            }

            CalendarWeekHeader()

            Column(
                verticalArrangement = Arrangement.spacedBy(
                    2.dp
                )
            ) {

                uiState.monthGrid
                    .chunked(7)
                    .forEach { week ->

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(
                                2.dp
                            )
                        ) {

                            week.forEach { date ->

                                CalendarDayCell(
                                    date = date,
                                    selected = date != null &&
                                            uiState.isSelected(date),
                                    isToday = date != null &&
                                            uiState.isToday(date),
                                    entryTypes = if (date != null) {

                                        uiState.typesForDate(date)

                                    } else {

                                        emptySet()
                                    },
                                    onClick = {

                                        date?.let {
                                            onDateSelected(it)
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
            }

            HorizontalDivider(
                color = colors.line
            )

            CalendarLegend()

            VitaOutlinedButton(
                text = "Ir a hoy",
                enabled = !uiState.isTodaySelected,
                onClick = onGoToToday,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CalendarWeekHeader() {

    val weekdays = listOf(
        "L",
        "M",
        "M",
        "J",
        "V",
        "S",
        "D"
    )

    val colors = VitaTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(
            2.dp
        )
    ) {

        weekdays.forEach { day ->

            Text(
                text = day,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = colors.textSecondary
            )
        }
    }
}

@Composable
private fun CalendarLegend() {

    val colors = VitaTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceMedium
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {

        CalendarEntryType.entries.forEach { type ->

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(
                    VitaDimensions.spaceExtraSmall
                )
            ) {

                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(
                            color = calendarEntryColor(type),
                            shape = CircleShape
                        )
                )

                Text(
                    text = type.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }
        }
    }
}
