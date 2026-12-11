package com.amaro.vitatrack.feature.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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
import com.amaro.vitatrack.domain.model.CalendarEntryType
import com.amaro.vitatrack.domain.model.ExerciseSession
import com.amaro.vitatrack.domain.model.MoodType
import com.amaro.vitatrack.domain.model.WellbeingRecord
import com.amaro.vitatrack.feature.calendar.components.CalendarEntryCard
import com.amaro.vitatrack.feature.calendar.components.CalendarFilters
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
    onFilterChange: (CalendarEntryType?) -> Unit,
    onClearFilter: () -> Unit,
    modifier: Modifier = Modifier,
    exerciseNames: Map<String, String> = emptyMap()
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

        item(key = "calendar_header") {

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

        item(key = "calendar_month") {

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

        item(key = "selected_date") {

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

        item(key = "calendar_filters") {

            CalendarFilters(
                selectedType =
                    uiState.selectedType,
                onFilterChange =
                    onFilterChange,
                enabled =
                    uiState.entriesAvailable
            )
        }

        when {

            uiState.isLoading -> {

                item(key = "calendar_loading") {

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

                item(key = "calendar_error") {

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

                item(key = "calendar_empty_date") {

                    CalendarEmptyState(
                        title = "Sin registros",
                        description =
                            "No hay información guardada para esta fecha."
                    )
                }
            }

            uiState.isFilterEmpty -> {

                item(key = "calendar_empty_filter") {

                    VitaCard {

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceMedium
                                )
                        ) {

                            Text(
                                text = "Sin registros de este tipo",
                                style =
                                    MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "Esta fecha tiene registros de otros tipos. Puedes cambiar o quitar el filtro.",
                                style =
                                    MaterialTheme.typography.bodyMedium,
                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            VitaOutlinedButton(
                                text = "Mostrar todos",
                                onClick = onClearFilter
                            )
                        }
                    }
                }
            }

            else -> {

                items(
                    items = uiState.filteredEntries,
                    key = { entry -> entry.key },
                    contentType = { entry -> entry.type }
                ) { entry ->

                    CalendarEntryCard(
                        entry = entry,
                        exerciseNames =
                            exerciseNames
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarEmptyState(
    title: String,
    description: String
) {

    VitaCard {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                )
        ) {

            Text(
                text = title,
                style =
                    MaterialTheme.typography.titleMedium
            )

            Text(
                text = description,
                style =
                    MaterialTheme.typography.bodyMedium,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(
    name = "Calendario - Modo claro",
    showBackground = true,
    widthDp = 390,
    heightDp = 1450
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
    heightDp = 1450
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

    val timestamp = remember {
        System.currentTimeMillis()
    }

    val today = remember {
        CalendarDateUtils.dateOf(timestamp)
    }

    val entries = remember {

        listOf(

            CalendarEntry.Wellbeing(
                record = WellbeingRecord(
                    id = 1L,
                    mood = MoodType.CALM,
                    notes = "Observación temporal",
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

            CalendarEntry.Activity(
                record = ActivityRecord(
                    id = 1L,
                    title = "Caminata de ejemplo",
                    type = ActivityType.WALKING,
                    recordedAtMillis = timestamp
                )
            )
        )
    }

    var previewState by remember {

        mutableStateOf(
            CalendarUiState(
                today = today,
                selectedDate = today,
                visibleMonth =
                    today.calendarMonth,
                entriesByDate = mapOf(
                    today to entries
                ),
                isLoading = false
            )
        )
    }

    VitaTrackTheme(
        darkTheme = darkTheme
    ) {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color =
                MaterialTheme.colorScheme.background
        ) {

            CalendarScreen(
                uiState = previewState,

                onPreviousMonth = {

                    previewState.visibleMonth
                        .previousMonth()
                        ?.let { month ->

                            previewState =
                                previewState.copy(
                                    visibleMonth = month,
                                    selectedDate =
                                        CalendarDate(
                                            month.year,
                                            month.month,
                                            1
                                        )
                                )
                        }
                },

                onNextMonth = {

                    previewState.visibleMonth
                        .nextMonth()
                        ?.let { month ->

                            previewState =
                                previewState.copy(
                                    visibleMonth = month,
                                    selectedDate =
                                        CalendarDate(
                                            month.year,
                                            month.month,
                                            1
                                        )
                                )
                        }
                },

                onDateSelected = { date ->

                    previewState =
                        previewState.copy(
                            selectedDate = date
                        )
                },

                onGoToToday = {

                    previewState =
                        previewState.copy(
                            selectedDate = today,
                            visibleMonth =
                                today.calendarMonth
                        )
                },

                onRetry = {},

                onFilterChange = { type ->

                    previewState =
                        previewState.copy(
                            selectedType = type
                        )
                },

                onClearFilter = {

                    previewState =
                        previewState.copy(
                            selectedType = null
                        )
                },

                exerciseNames = mapOf(
                    "mobility_001" to
                            "Movilidad de hombros"
                )
            )
        }
    }
}