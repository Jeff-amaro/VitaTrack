package com.amaro.vitatrack

import com.amaro.vitatrack.domain.calendar.CalendarDateUtils
import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ActivityType
import com.amaro.vitatrack.domain.model.CalendarDate
import com.amaro.vitatrack.domain.model.CalendarEntry
import com.amaro.vitatrack.domain.model.CalendarEntryType
import com.amaro.vitatrack.domain.model.CalendarMonth
import com.amaro.vitatrack.domain.model.ExerciseSession
import com.amaro.vitatrack.domain.model.WellbeingRecord
import com.amaro.vitatrack.feature.calendar.CalendarUiState
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone

class CalendarValidationTest {

    @Test
    fun month_calculatesLeapYearsAndDays() {

        assertTrue(
            CalendarMonth(2024, 2).isLeapYear
        )

        assertFalse(
            CalendarMonth(2026, 2).isLeapYear
        )

        assertFalse(
            CalendarMonth(1900, 2).isLeapYear
        )

        assertTrue(
            CalendarMonth(2000, 2).isLeapYear
        )

        assertEquals(
            29,
            CalendarMonth(2024, 2).daysInMonth
        )

        assertEquals(
            28,
            CalendarMonth(2026, 2).daysInMonth
        )

        assertEquals(
            30,
            CalendarMonth(2026, 4).daysInMonth
        )

        assertEquals(
            31,
            CalendarMonth(2026, 12).daysInMonth
        )
    }

    @Test
    fun date_rejectsInvalidValues() {

        val invalidCases = listOf<() -> Unit>(

            { CalendarMonth(0, 1) },

            { CalendarMonth(2026, 13) },

            { CalendarMonth(10000, 1) },

            { CalendarDate(2026, 2, 29) },

            { CalendarDate(2026, 4, 31) },

            { CalendarDate(2026, 12, 0) }
        )

        invalidCases.forEach { invalidCase ->

            val result = runCatching {
                invalidCase()
            }

            assertTrue(
                result.exceptionOrNull()
                        is IllegalArgumentException
            )
        }

        assertEquals(
            29,
            CalendarDate(2024, 2, 29).day
        )
    }

    @Test
    fun month_handlesYearTransitionsAndLimits() {

        assertEquals(
            CalendarMonth(2025, 12),
            CalendarMonth(2026, 1)
                .previousMonth()
        )

        assertEquals(
            CalendarMonth(2027, 1),
            CalendarMonth(2026, 12)
                .nextMonth()
        )

        assertEquals(
            CalendarMonth(2026, 6),
            CalendarMonth(2026, 5)
                .nextMonth()
        )

        assertNull(
            CalendarMonth(1, 1)
                .previousMonth()
        )

        assertNull(
            CalendarMonth(9999, 12)
                .nextMonth()
        )
    }

    @Test
    fun grid_contains42CellsWithCorrectOffset() {

        val month = CalendarMonth(2026, 12)

        val grid =
            CalendarDateUtils.buildMonthGrid(month)

        assertEquals(42, grid.size)

        assertEquals(
            1,
            CalendarDateUtils.firstDayOffset(month)
        )

        assertNull(grid.first())

        assertEquals(
            CalendarDate(2026, 12, 1),
            grid[1]
        )

        assertEquals(
            CalendarDate(2026, 12, 31),
            grid[31]
        )

        assertEquals(
            31,
            grid.filterNotNull().size
        )

        assertTrue(
            grid.drop(32).all {
                it == null
            }
        )

        val leapGrid =
            CalendarDateUtils.buildMonthGrid(
                CalendarMonth(2024, 2)
            )

        assertEquals(42, leapGrid.size)

        assertEquals(
            29,
            leapGrid.filterNotNull().size
        )
    }

    @Test
    fun dates_respectDeviceTimeZone() {

        val utc = TimeZone.getTimeZone("UTC")

        val lima =
            TimeZone.getTimeZone("America/Lima")

        val beforeMidnight =
            GregorianCalendar(utc).apply {

                clear()

                set(
                    2026,
                    Calendar.DECEMBER,
                    11,
                    4,
                    59,
                    0
                )

            }.timeInMillis

        val afterMidnight =
            beforeMidnight + 60000L

        assertEquals(
            CalendarDate(2026, 12, 11),
            CalendarDateUtils.dateOf(
                beforeMidnight,
                utc
            )
        )

        assertEquals(
            CalendarDate(2026, 12, 10),
            CalendarDateUtils.dateOf(
                beforeMidnight,
                lima
            )
        )

        assertEquals(
            CalendarDate(2026, 12, 11),
            CalendarDateUtils.dateOf(
                afterMidnight,
                lima
            )
        )
    }

    @Test
    fun date_comparesChronologically() {

        val first =
            CalendarDate(2026, 12, 31)

        val second =
            CalendarDate(2027, 1, 1)

        assertTrue(first < second)

        assertTrue(second > first)

        assertEquals(
            0,
            first.compareTo(first.copy())
        )

        assertTrue(
            first.calendarMonth.contains(first)
        )

        assertFalse(
            first.calendarMonth.contains(second)
        )
    }

    @Test
    fun entries_haveUniqueKeysAcrossTypes() {

        val entries = sampleEntries()

        assertEquals(
            listOf(
                "ACTIVITY:1",
                "SESSION:1",
                "WELLBEING:1"
            ),
            entries.map { it.key }
        )

        assertEquals(
            3,
            entries.map {
                it.key
            }.toSet().size
        )

        assertEquals(
            "Registro personal",
            entries.last().title
        )
    }

    @Test
    fun state_filtersEntriesAndHandlesEmptyStates() {

        val date =
            CalendarDate(2026, 12, 11)

        val entries = sampleEntries()

        val state = CalendarUiState(
            today = date,
            selectedDate = date,
            visibleMonth = date.calendarMonth,
            entriesByDate = mapOf(
                date to entries
            ),
            isLoading = false
        )

        assertEquals(
            3,
            state.filteredEntries.size
        )

        val filtered = state.copy(
            selectedType =
                CalendarEntryType.WELLBEING
        )

        assertEquals(
            listOf(entries.last()),
            filtered.filteredEntries
        )

        assertEquals(
            3,
            filtered.typesForDate(date).size
        )

        val emptyFilter = state.copy(
            entriesByDate = mapOf(
                date to listOf(entries.first())
            ),
            selectedType =
                CalendarEntryType.SESSION
        )

        assertTrue(emptyFilter.isFilterEmpty)

        assertFalse(
            emptyFilter.isSelectedDateEmpty
        )

        val emptyDate = state.copy(
            selectedDate =
                CalendarDate(2026, 12, 12)
        )

        assertTrue(
            emptyDate.isSelectedDateEmpty
        )

        assertFalse(
            emptyDate.isFilterEmpty
        )

        val loading = state.copy(
            isLoading = true
        )

        assertFalse(loading.entriesAvailable)

        assertTrue(
            loading.filteredEntries.isEmpty()
        )

        val error = state.copy(
            loadError = "Error simulado"
        )

        assertFalse(error.entriesAvailable)

        assertTrue(
            error.filteredEntries.isEmpty()
        )
    }

    private fun sampleEntries():
            List<CalendarEntry> {

        return listOf(

            CalendarEntry.Activity(
                ActivityRecord(
                    id = 1L,
                    title = "Actividad de prueba",
                    type = ActivityType.WALKING,
                    recordedAtMillis = 1000L
                )
            ),

            CalendarEntry.Session(
                ExerciseSession(
                    id = 1L,
                    title = "Sesión de prueba",
                    exerciseIds = listOf(
                        "mobility_001"
                    ),
                    recordedAtMillis = 1000L
                )
            ),

            CalendarEntry.Wellbeing(
                WellbeingRecord(
                    id = 1L,
                    notes = "Observación temporal",
                    recordedAtMillis = 1000L
                )
            )
        )
    }
}