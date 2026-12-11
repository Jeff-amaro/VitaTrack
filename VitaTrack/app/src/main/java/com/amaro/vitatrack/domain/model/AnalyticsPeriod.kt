package com.amaro.vitatrack.domain.model

data class AnalyticsDateRange(
    val startDate: CalendarDate,
    val endDate: CalendarDate
) {

    init {

        require(startDate <= endDate) {

            "El rango de fechas no es válido"
        }
    }

    operator fun contains(
        date: CalendarDate
    ): Boolean {

        return date >= startDate &&
                date <= endDate
    }
}

enum class AnalyticsPeriod(
    val label: String
) {

    LAST_7_DAYS("Últimos 7 días"),

    LAST_30_DAYS("Últimos 30 días"),

    THIS_MONTH("Este mes");

    fun dateRange(
        today: CalendarDate
    ): AnalyticsDateRange {

        val startDate = when (this) {

            LAST_7_DAYS ->
                subtractDays(
                    date = today,
                    days = 6
                )

            LAST_30_DAYS ->
                subtractDays(
                    date = today,
                    days = 29
                )

            THIS_MONTH ->
                CalendarDate(
                    year = today.year,
                    month = today.month,
                    day = 1
                )
        }

        return AnalyticsDateRange(
            startDate = startDate,
            endDate = today
        )
    }

    private fun subtractDays(
        date: CalendarDate,
        days: Int
    ): CalendarDate {

        require(days >= 0) {
            "La cantidad de días no es válida"
        }

        var current = date

        repeat(days) {

            current = if (current.day > 1) {

                current.copy(
                    day = current.day - 1
                )

            } else {

                val previousMonth =
                    current.calendarMonth
                        .previousMonth()
                        ?: return current

                CalendarDate(
                    year = previousMonth.year,
                    month = previousMonth.month,
                    day = previousMonth.daysInMonth
                )
            }
        }

        return current
    }
}