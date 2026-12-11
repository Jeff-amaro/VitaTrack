package com.amaro.vitatrack

import com.amaro.vitatrack.domain.analytics.AnalyticsCalculator
import com.amaro.vitatrack.domain.model.*
import com.amaro.vitatrack.feature.analytics.AnalyticsUiState
import org.junit.Assert.*
import org.junit.Test
import java.util.GregorianCalendar
import java.util.TimeZone

class AnalyticsValidationTest {

    private val utc =
        TimeZone.getTimeZone("UTC")

    private val today =
        CalendarDate(2026, 12, 11)

    @Test
    fun periods_calculateExpectedDateRanges() {

        assertEquals(
            AnalyticsDateRange(
                CalendarDate(2026, 12, 5),
                today
            ),
            AnalyticsPeriod.LAST_7_DAYS
                .dateRange(today)
        )

        assertEquals(
            AnalyticsDateRange(
                CalendarDate(2026, 11, 12),
                today
            ),
            AnalyticsPeriod.LAST_30_DAYS
                .dateRange(today)
        )

        assertEquals(
            AnalyticsDateRange(
                CalendarDate(2026, 12, 1),
                today
            ),
            AnalyticsPeriod.THIS_MONTH
                .dateRange(today)
        )
    }

    @Test
    fun periods_handleYearChangesAndLeapYears() {

        val january =
            CalendarDate(2027, 1, 3)

        assertEquals(
            CalendarDate(2026, 12, 28),
            AnalyticsPeriod.LAST_7_DAYS
                .dateRange(january)
                .startDate
        )

        val leapYear =
            CalendarDate(2024, 3, 3)

        assertEquals(
            CalendarDate(2024, 2, 26),
            AnalyticsPeriod.LAST_7_DAYS
                .dateRange(leapYear)
                .startDate
        )

        val regularYear =
            CalendarDate(2026, 3, 3)

        assertEquals(
            CalendarDate(2026, 2, 25),
            AnalyticsPeriod.LAST_7_DAYS
                .dateRange(regularYear)
                .startDate
        )

        assertEquals(
            CalendarDate(1, 1, 1),
            AnalyticsPeriod.LAST_30_DAYS
                .dateRange(
                    CalendarDate(1, 1, 2)
                ).startDate
        )
    }

    @Test
    fun range_validatesAndIncludesBoundaries() {

        val range =
            AnalyticsPeriod.LAST_7_DAYS
                .dateRange(today)

        assertTrue(range.startDate in range)

        assertTrue(range.endDate in range)

        assertFalse(
            CalendarDate(2026, 12, 4) in range
        )

        assertFalse(
            CalendarDate(2026, 12, 12) in range
        )

        val invalid = runCatching {

            AnalyticsDateRange(
                startDate = range.endDate,
                endDate = range.startDate
            )
        }

        assertTrue(
            invalid.exceptionOrNull()
                    is IllegalArgumentException
        )
    }

    @Test
    fun summary_calculatesTotalsAndProportions() {

        val summary = AnalyticsSummary(
            dateRange =
                AnalyticsPeriod.THIS_MONTH
                    .dateRange(today),
            activityCount = 3,
            sessionCount = 2,
            wellbeingCount = 5
        )

        assertEquals(
            10L,
            summary.totalRecords
        )

        assertTrue(summary.hasRecords)

        assertFalse(summary.isEmpty)

        assertEquals(
            3,
            summary.countFor(
                CalendarEntryType.ACTIVITY
            )
        )

        assertEquals(
            0.3f,
            summary.proportionFor(
                CalendarEntryType.ACTIVITY
            ),
            0.0001f
        )

        assertEquals(
            0.2f,
            summary.proportionFor(
                CalendarEntryType.SESSION
            ),
            0.0001f
        )

        assertEquals(
            0.5f,
            summary.proportionFor(
                CalendarEntryType.WELLBEING
            ),
            0.0001f
        )
    }

    @Test
    fun summary_handlesEmptyAndRejectsNegativeCounts() {

        val range =
            AnalyticsPeriod.THIS_MONTH
                .dateRange(today)

        val empty =
            AnalyticsSummary.empty(range)

        assertEquals(
            0L,
            empty.totalRecords
        )

        assertTrue(empty.isEmpty)

        assertFalse(empty.hasRecords)

        CalendarEntryType.entries.forEach { type ->

            assertEquals(
                0f,
                empty.proportionFor(type),
                0.0001f
            )
        }

        val invalidCases = listOf<() -> Unit>(

            {
                empty.copy(activityCount = -1)
            },

            {
                empty.copy(sessionCount = -1)
            },

            {
                empty.copy(wellbeingCount = -1)
            }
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
    }

    @Test
    fun calculator_countsOnlyRecordsInsideRange() {

        val entries = listOf(

            activity(
                id = 1L,
                timestamp = timestamp(4)
            ),

            activity(
                id = 2L,
                timestamp = timestamp(5)
            ),

            CalendarEntry.Session(
                ExerciseSession(
                    id = 1L,
                    title = "Sesión de prueba",
                    exerciseIds = listOf(
                        "mobility_001"
                    ),
                    recordedAtMillis =
                        timestamp(8)
                )
            ),

            CalendarEntry.Wellbeing(
                WellbeingRecord(
                    id = 1L,
                    notes = "Registro temporal",
                    recordedAtMillis =
                        timestamp(11)
                )
            ),

            activity(
                id = 3L,
                timestamp = timestamp(12)
            )
        )

        val range =
            AnalyticsPeriod.LAST_7_DAYS
                .dateRange(today)

        val summary =
            AnalyticsCalculator.calculate(
                entries = entries,
                dateRange = range,
                timeZone = utc
            )

        assertEquals(range, summary.dateRange)

        assertEquals(1, summary.activityCount)

        assertEquals(1, summary.sessionCount)

        assertEquals(1, summary.wellbeingCount)

        assertEquals(3L, summary.totalRecords)

        assertTrue(
            AnalyticsCalculator.calculate(
                entries = emptyList(),
                dateRange = range,
                timeZone = utc
            ).isEmpty
        )
    }

    @Test
    fun calculator_respectsLocalTimeZone() {

        val entries = listOf(

            activity(
                id = 1L,
                timestamp =
                    timestamp(11, 4, 59)
            ),

            activity(
                id = 2L,
                timestamp =
                    timestamp(11, 5, 0)
            )
        )

        val range =
            AnalyticsDateRange(
                startDate = today,
                endDate = today
            )

        val utcSummary =
            AnalyticsCalculator.calculate(
                entries,
                range,
                utc
            )

        val limaSummary =
            AnalyticsCalculator.calculate(
                entries,
                range,
                TimeZone.getTimeZone(
                    "America/Lima"
                )
            )

        assertEquals(
            2,
            utcSummary.activityCount
        )

        assertEquals(
            1,
            limaSummary.activityCount
        )
    }

    @Test
    fun state_hidesOutdatedResultsAndHandlesErrors() {

        val initial = AnalyticsUiState(
            today = today
        )

        assertTrue(initial.isLoading)

        assertFalse(initial.isReady)

        val loaded = initial.copy(
            summary = AnalyticsSummary(
                dateRange = initial.dateRange,
                activityCount = 1
            )
        )

        assertTrue(loaded.isReady)

        assertEquals(1L, loaded.totalRecords)

        val changed = loaded.copy(
            selectedPeriod =
                AnalyticsPeriod.LAST_7_DAYS
        )

        assertTrue(changed.isLoading)

        assertNull(changed.currentSummary)

        val empty = changed.copy(
            summary = AnalyticsSummary.empty(
                changed.dateRange
            )
        )

        assertTrue(empty.isReady)

        assertTrue(empty.isEmpty)

        assertFalse(empty.isLoading)

        val error = loaded.copy(
            loadError = "Error simulado"
        )

        assertTrue(error.hasError)

        assertTrue(error.canRetry)

        assertNull(error.currentSummary)

        assertFalse(error.isLoading)
    }

    private fun activity(
        id: Long,
        timestamp: Long
    ): CalendarEntry.Activity {

        return CalendarEntry.Activity(
            ActivityRecord(
                id = id,
                title = "Actividad de prueba",
                type = ActivityType.OTHER,
                recordedAtMillis = timestamp
            )
        )
    }

    private fun timestamp(
        day: Int,
        hour: Int = 12,
        minute: Int = 0
    ): Long {

        return GregorianCalendar(utc).apply {

            clear()

            set(
                2026,
                11,
                day,
                hour,
                minute,
                0
            )
        }.timeInMillis
    }
}