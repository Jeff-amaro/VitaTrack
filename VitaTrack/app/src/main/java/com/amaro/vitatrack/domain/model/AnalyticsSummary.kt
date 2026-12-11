package com.amaro.vitatrack.domain.model

data class AnalyticsSummary(

    val dateRange: AnalyticsDateRange,

    val activityCount: Int = 0,

    val sessionCount: Int = 0,

    val wellbeingCount: Int = 0

) {

    init {

        require(
            activityCount >= 0 &&
                    sessionCount >= 0 &&
                    wellbeingCount >= 0
        ) {

            "La cantidad de registros no puede ser negativa"
        }
    }

    val totalRecords: Long
        get() = activityCount.toLong() +
                sessionCount.toLong() +
                wellbeingCount.toLong()

    val hasRecords: Boolean
        get() = totalRecords > 0L

    val isEmpty: Boolean
        get() = !hasRecords

    fun countFor(
        type: CalendarEntryType
    ): Int {

        return when (type) {

            CalendarEntryType.ACTIVITY ->
                activityCount

            CalendarEntryType.SESSION ->
                sessionCount

            CalendarEntryType.WELLBEING ->
                wellbeingCount
        }
    }

    fun proportionFor(
        type: CalendarEntryType
    ): Float {

        if (isEmpty) {
            return 0f
        }

        return countFor(type).toFloat() /
                totalRecords.toFloat()
    }

    companion object {

        fun empty(
            dateRange: AnalyticsDateRange
        ): AnalyticsSummary {

            return AnalyticsSummary(
                dateRange = dateRange
            )
        }
    }
}