package com.amaro.vitatrack.domain.analytics

import com.amaro.vitatrack.domain.calendar.CalendarDateUtils
import com.amaro.vitatrack.domain.model.AnalyticsDateRange
import com.amaro.vitatrack.domain.model.AnalyticsSummary
import com.amaro.vitatrack.domain.model.CalendarEntry
import com.amaro.vitatrack.domain.model.CalendarEntryType
import java.util.TimeZone

object AnalyticsCalculator {

    fun calculate(
        entries: List<CalendarEntry>,
        dateRange: AnalyticsDateRange,
        timeZone: TimeZone =
            TimeZone.getDefault()
    ): AnalyticsSummary {

        var activityCount = 0

        var sessionCount = 0

        var wellbeingCount = 0

        entries.forEach { entry ->

            val date =
                CalendarDateUtils.dateOf(
                    timestamp =
                        entry.recordedAtMillis,
                    timeZone = timeZone
                )

            if (date in dateRange) {

                when (entry.type) {

                    CalendarEntryType.ACTIVITY -> {

                        activityCount++
                    }

                    CalendarEntryType.SESSION -> {

                        sessionCount++
                    }

                    CalendarEntryType.WELLBEING -> {

                        wellbeingCount++
                    }
                }
            }
        }

        return AnalyticsSummary(

            dateRange = dateRange,

            activityCount = activityCount,

            sessionCount = sessionCount,

            wellbeingCount = wellbeingCount
        )
    }
}