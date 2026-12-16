package com.amaro.vitatrack.domain.weight

import com.amaro.vitatrack.domain.model.WeightRecord
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.round

data class WeightWeek(

    val startMillis: Long,

    val endMillis: Long,

    val averageKg: Double?,

    val recordCount: Int
) {

    val hasRecords: Boolean
        get() = recordCount > 0
}

enum class WeightTrend {

    INCREASING,

    DECREASING,

    STABLE,

    UNKNOWN
}

data class WeightAnalyticsSummary(

    val currentWeek: WeightWeek,

    val previousWeek: WeightWeek,

    val trend: WeightTrend,

    val differenceKg: Double?,

    val weeks: List<WeightWeek>
) {

    val currentAverageKg: Double?
        get() = currentWeek.averageKg

    val previousAverageKg: Double?
        get() = previousWeek.averageKg

    val hasCurrentRecords: Boolean
        get() = currentWeek.hasRecords

    val absoluteDifferenceKg: Double?
        get() = differenceKg?.let { abs(it) }
}

object WeightAnalytics {

    const val DEFAULT_WEEK_COUNT = 6

    const val TREND_THRESHOLD_KG = 0.2

    fun summarize(
        records: List<WeightRecord>,
        nowMillis: Long = System.currentTimeMillis(),
        weekCount: Int = DEFAULT_WEEK_COUNT
    ): WeightAnalyticsSummary {

        require(weekCount >= 2) {
            "Se necesitan al menos dos semanas"
        }

        val currentWeekStart =
            weekStartMillis(nowMillis)

        val weeks = (weekCount - 1 downTo 0)
            .map { offset ->

                val start = shiftWeeks(
                    currentWeekStart,
                    -offset
                )

                buildWeek(records, start)
            }

        val currentWeek =
            weeks.last()

        val previousWeek =
            weeks[weeks.lastIndex - 1]

        val currentAverage =
            currentWeek.averageKg

        val previousAverage =
            previousWeek.averageKg

        val difference =
            if (
                currentAverage != null &&
                previousAverage != null
            ) {

                roundToTenths(
                    currentAverage - previousAverage
                )

            } else {

                null
            }

        val trend = when {

            difference == null ->
                WeightTrend.UNKNOWN

            difference >= TREND_THRESHOLD_KG ->
                WeightTrend.INCREASING

            difference <= -TREND_THRESHOLD_KG ->
                WeightTrend.DECREASING

            else ->
                WeightTrend.STABLE
        }

        return WeightAnalyticsSummary(
            currentWeek = currentWeek,
            previousWeek = previousWeek,
            trend = trend,
            differenceKg = difference,
            weeks = weeks
        )
    }

    fun weekStartMillis(
        millis: Long
    ): Long {

        val calendar = Calendar.getInstance().apply {

            timeInMillis = millis

            firstDayOfWeek = Calendar.MONDAY

            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val offset =
            (calendar.get(Calendar.DAY_OF_WEEK) -
                    Calendar.MONDAY + 7) % 7

        calendar.add(
            Calendar.DAY_OF_MONTH,
            -offset
        )

        return calendar.timeInMillis
    }

    fun roundToTenths(value: Double): Double {

        return round(value * 10.0) / 10.0
    }

    private fun buildWeek(
        records: List<WeightRecord>,
        startMillis: Long
    ): WeightWeek {

        val endMillis =
            shiftDays(startMillis, 7)

        val weekRecords = records.filter {
            it.recordedAtMillis in
                    startMillis until endMillis
        }

        val average = if (weekRecords.isEmpty()) {

            null

        } else {

            roundToTenths(
                weekRecords.sumOf { it.weightKg } /
                        weekRecords.size
            )
        }

        return WeightWeek(
            startMillis = startMillis,
            endMillis = endMillis,
            averageKg = average,
            recordCount = weekRecords.size
        )
    }

    private fun shiftWeeks(
        millis: Long,
        weeks: Int
    ): Long {

        return shiftDays(millis, weeks * 7L)
    }

    private fun shiftDays(
        millis: Long,
        days: Long
    ): Long {

        val calendar = Calendar.getInstance().apply {
            timeInMillis = millis
        }

        calendar.add(
            Calendar.DAY_OF_MONTH,
            days.toInt()
        )

        return calendar.timeInMillis
    }
}
