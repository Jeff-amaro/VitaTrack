package com.amaro.vitatrack

import com.amaro.vitatrack.domain.model.WeightRecord
import com.amaro.vitatrack.domain.weight.WeightAnalytics
import com.amaro.vitatrack.domain.weight.WeightTrend
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class WeightAnalyticsTest {

    @Test
    fun summary_calculatesWeeklyAverageAndTrend() {

        val now = millisAt(
            2026,
            Calendar.DECEMBER,
            16,
            12
        )

        val records = listOf(
            record(70.0, 14, 8),
            record(70.2, 15, 8),
            record(70.4, 16, 8),
            record(70.4, 9, 8),
            record(70.8, 10, 8)
        )

        val summary = WeightAnalytics.summarize(
            records = records,
            nowMillis = now
        )

        assertKg(70.2, summary.currentAverageKg!!)

        assertKg(70.6, summary.previousAverageKg!!)

        assertEquals(
            WeightTrend.DECREASING,
            summary.trend
        )

        assertKg(-0.4, summary.differenceKg!!)

        assertKg(0.4, summary.absoluteDifferenceKg!!)

        assertEquals(
            6,
            summary.weeks.size
        )

        assertEquals(
            summary.currentWeek,
            summary.weeks.last()
        )

        assertEquals(
            3,
            summary.currentWeek.recordCount
        )

        assertTrue(summary.hasCurrentRecords)
    }

    @Test
    fun summary_marksSmallChangesAsStable() {

        val now = millisAt(
            2026,
            Calendar.DECEMBER,
            16,
            12
        )

        val stable = WeightAnalytics.summarize(
            records = listOf(
                record(70.3, 14, 8),
                record(70.4, 9, 8)
            ),
            nowMillis = now
        )

        assertEquals(
            WeightTrend.STABLE,
            stable.trend
        )

        assertKg(-0.1, stable.differenceKg!!)

        val increasing = WeightAnalytics.summarize(
            records = listOf(
                record(70.4, 14, 8),
                record(70.0, 9, 8)
            ),
            nowMillis = now
        )

        assertEquals(
            WeightTrend.INCREASING,
            increasing.trend
        )

        assertKg(0.4, increasing.differenceKg!!)
    }

    @Test
    fun summary_handlesMissingWeeks() {

        val now = millisAt(
            2026,
            Calendar.DECEMBER,
            16,
            12
        )

        val summary = WeightAnalytics.summarize(
            records = listOf(
                record(70.2, 16, 8)
            ),
            nowMillis = now
        )

        assertEquals(
            WeightTrend.UNKNOWN,
            summary.trend
        )

        assertNull(summary.differenceKg)
        assertNull(summary.previousAverageKg)
        assertTrue(summary.hasCurrentRecords)

        val empty = WeightAnalytics.summarize(
            records = emptyList(),
            nowMillis = now
        )

        assertNull(empty.currentAverageKg)
        assertNull(empty.differenceKg)
        assertFalse(empty.hasCurrentRecords)
        assertTrue(
            empty.weeks.all {
                it.averageKg == null
            }
        )
    }

    @Test
    fun weekStart_usesMondayAndRoundsAverages() {

        val tuesday = millisAt(
            2026,
            Calendar.DECEMBER,
            15,
            23
        )

        val start = WeightAnalytics.weekStartMillis(
            tuesday
        )

        assertEquals(
            2026,
            calendarFor(start).get(Calendar.YEAR)
        )

        assertEquals(
            14,
            calendarFor(start).get(
                Calendar.DAY_OF_MONTH
            )
        )

        val now = millisAt(
            2026,
            Calendar.DECEMBER,
            16,
            12
        )

        val summary = WeightAnalytics.summarize(
            records = listOf(
                record(70.0, 14, 8),
                record(70.1, 15, 8),
                record(70.2, 16, 8)
            ),
            nowMillis = now
        )

        assertKg(70.1, summary.currentAverageKg!!)
    }

    private fun assertKg(
        expected: Double,
        actual: Double
    ) {

        assertEquals(
            expected,
            actual,
            0.0001
        )
    }

    private fun record(
        weightKg: Double,
        day: Int,
        hour: Int
    ): WeightRecord {

        return WeightRecord(
            weightKg = weightKg,
            recordedAtMillis = millisAt(
                2026,
                Calendar.DECEMBER,
                day,
                hour
            )
        )
    }

    private fun millisAt(
        year: Int,
        month: Int,
        day: Int,
        hour: Int
    ): Long {

        return Calendar.getInstance().apply {

            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun calendarFor(
        millis: Long
    ): Calendar {

        return Calendar.getInstance().apply {
            timeInMillis = millis
        }
    }
}
