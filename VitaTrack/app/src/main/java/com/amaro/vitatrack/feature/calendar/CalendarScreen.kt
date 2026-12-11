package com.amaro.vitatrack.feature.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.domain.calendar.CalendarDateUtils
import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ActivityType
import com.amaro.vitatrack.domain.model.CalendarDate
import com.amaro.vitatrack.domain.model.CalendarEntry
import com.amaro.vitatrack.domain.model.ExerciseSession
import com.amaro.vitatrack.domain.model.MoodType
import com.amaro.vitatrack.domain.model.WellbeingRecord
import com.amaro.vitatrack.feature.calendar.components.CalendarMonthCard
import com.amaro.vitatrack.feature.calendar.components.formatCalendarDate
import com.amaro.vitatrack.ui.theme.VitaTrackTheme

@Composable
fun CalendarScreen(
    uiState: CalendarUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDateSelected: (CalendarDate) -> Unit,
    onGoToToday: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            VitaDimensions.screenPadding
        ),
        verticalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceLarge
            )
    ) {

        item {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceExtraSmall
                    )
            ) {

                Text(
                    text = "Calendario",
                    style =
                        MaterialTheme.typography.headlineLarge,
                    color =
                        MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Consulta tus registros por fecha.",
                    style =
                        MaterialTheme.typography.bodyLarge,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {

            CalendarMonthCard(
                uiState = uiState,
                onPreviousMonth =
                    onPreviousMonth,
                onNextMonth =
                    onNextMonth,
                onDateSelected =
                    onDateSelected,
                onGoToToday =
                    onGoToToday
            )
        }

        item {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
            ) {

                Text(
                    text = formatCalendarDate(
                        uiState.selectedDate
                    ),
                    style =
                        MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Registros de la fecha",
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        when {

            uiState.isLoading -> {

                item {

                    VitaCard {

                        Column(
                            modifier =
                                Modifier.fillMaxWidth(),
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceMedium
                                )
                        ) {

                            CircularProgressIndicator()

                            Text(
                                text = "Cargando registros...",
                                style =
                                    MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            uiState.loadError != null -> {

                item {

                    VitaCard {

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceMedium
                                )
                        ) {

                            Text(
                                text = "No pudimos cargar el calendario",
                                style =
                                    MaterialTheme.typography.titleMedium,
                                color =
                                    MaterialTheme.colorScheme.error
                            )

                            Text(
                                text =
                                    uiState.loadError.orEmpty(),
                                style =
                                    MaterialTheme.typography.bodyMedium
                            )

                            VitaOutlinedButton(
                                text = "Reintentar",
                                onClick = onRetry
                            )
                        }
                    }
                }
            }

            uiState.isSelectedDateEmpty -> {

                item {

                    VitaCard {

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceSmall
                                )
                        ) {

                            Text(
                                text = "Sin registros",
                                style =
                                    MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "No hay información guardada para esta fecha.",
                                style =
                                    MaterialTheme.typography.bodyMedium,
                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            else -> {

                item {

                    VitaCard {

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceSmall
                                )
                        ) {

                            Text(
                                text = "Información disponible",
                                style =
                                    MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "Hay registros guardados para esta fecha.",
                                style =
                                    MaterialTheme.typography.bodyMedium,
                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            CalendarEntryTypeSummary(
                                uiState = uiState
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarEntryTypeSummary(
    uiState: CalendarUiState
) {

    val types = uiState.typesForDate(
        uiState.selectedDate
    )

    types.forEach { type ->

        Text(
            text = "• ${type.label}",
            style =
                MaterialTheme.typography.bodyMedium
        )
    }
}

@Preview(
    name = "Calendario - Modo claro",
    showBackground = true,
    widthDp = 390,
    heightDp = 1050
)
@Composable
private fun CalendarLightPreview() {

    CalendarPreview(
        darkTheme = false
    )
}

@Preview(
    name = "Calendario - Modo oscuro",
    showBackground = true,
    widthDp = 390,
    heightDp = 1050
)
@Composable
private fun CalendarDarkPreview() {

    CalendarPreview(
        darkTheme = true
    )
}

@Composable
private fun CalendarPreview(
    darkTheme: Boolean
) {

    val timestamp =
        System.currentTimeMillis()

    val today =
        CalendarDateUtils.dateOf(timestamp)

    val entries = listOf(

        CalendarEntry.Activity(
            record = ActivityRecord(
                id = 1L,
                title = "Caminata de ejemplo",
                type = ActivityType.WALKING,
                recordedAtMillis = timestamp
            )
        ),

        CalendarEntry.Session(
            record = ExerciseSession(
                id = 1L,
                title = "Sesión de ejemplo",
                exerciseIds = listOf(
                    "mobility_001"
                ),
                recordedAtMillis = timestamp
            )
        ),

        CalendarEntry.Wellbeing(
            record = WellbeingRecord(
                id = 1L,
                mood = MoodType.CALM,
                notes = "Observación temporal",
                recordedAtMillis = timestamp
            )
        )
    )

    VitaTrackTheme(
        darkTheme = darkTheme
    ) {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color =
                MaterialTheme.colorScheme.background
        ) {

            CalendarScreen(
                uiState = CalendarUiState(
                    today = today,
                    selectedDate = today,
                    visibleMonth =
                        today.calendarMonth,
                    entriesByDate = mapOf(
                        today to entries
                    ),
                    isLoading = false
                ),
                onPreviousMonth = {},
                onNextMonth = {},
                onDateSelected = {},
                onGoToToday = {},
                onRetry = {}
            )
        }
    }
}