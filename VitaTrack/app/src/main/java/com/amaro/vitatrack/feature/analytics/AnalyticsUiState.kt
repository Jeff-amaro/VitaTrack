package com.amaro.vitatrack.feature.analytics

import com.amaro.vitatrack.domain.calendar.CalendarDateUtils
import com.amaro.vitatrack.domain.model.AnalyticsDateRange
import com.amaro.vitatrack.domain.model.AnalyticsPeriod
import com.amaro.vitatrack.domain.model.AnalyticsSummary
import com.amaro.vitatrack.domain.model.CalendarDate
import com.amaro.vitatrack.domain.model.CalendarEntryType

data class AnalyticsUiState(

    val today: CalendarDate =
        CalendarDateUtils.today(),

    val selectedPeriod: AnalyticsPeriod =
        AnalyticsPeriod.THIS_MONTH,

    val summary: AnalyticsSummary? = null,

    val loadError: String? = null

) {

    val dateRange: AnalyticsDateRange
        get() = selectedPeriod.dateRange(
            today
        )

    val currentSummary: AnalyticsSummary?
        get() {

            if (loadError != null) {

                return null
            }

            return summary?.takeIf {

                it.dateRange == dateRange
            }
        }

    val isLoading: Boolean
        get() = loadError == null &&
                currentSummary == null

    val hasError: Boolean
        get() = loadError != null

    val isReady: Boolean
        get() = currentSummary != null

    val isEmpty: Boolean
        get() = currentSummary?.isEmpty == true

    val hasRecords: Boolean
        get() = currentSummary?.hasRecords == true

    val totalRecords: Long
        get() = currentSummary?.totalRecords
            ?: 0L

    val canRetry: Boolean
        get() = hasError && !isLoading

    fun isPeriodSelected(
        period: AnalyticsPeriod
    ): Boolean {

        return selectedPeriod == period
    }

    fun countFor(
        type: CalendarEntryType
    ): Int {

        return currentSummary?.countFor(type)
            ?: 0
    }

    fun proportionFor(
        type: CalendarEntryType
    ): Float {

        return currentSummary?.proportionFor(type)
            ?: 0f
    }
}