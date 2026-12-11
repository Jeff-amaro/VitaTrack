package com.amaro.vitatrack.data.repository

import com.amaro.vitatrack.domain.analytics.AnalyticsCalculator
import com.amaro.vitatrack.domain.model.AnalyticsDateRange
import com.amaro.vitatrack.domain.model.AnalyticsSummary
import com.amaro.vitatrack.domain.repository.AnalyticsRepository
import com.amaro.vitatrack.domain.repository.CalendarRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import java.util.TimeZone

class AnalyticsRepositoryImpl(

    private val calendarRepository:
    CalendarRepository

) : AnalyticsRepository {

    override fun observeSummary(

        dateRanges: Flow<AnalyticsDateRange>,

        timeZone: TimeZone

    ): Flow<AnalyticsSummary> {

        val analyticsTimeZone =
            timeZone.clone() as TimeZone

        return combine(

            calendarRepository.observeAll(),

            dateRanges.distinctUntilChanged()

        ) { entries, dateRange ->

            AnalyticsCalculator.calculate(

                entries = entries,

                dateRange = dateRange,

                timeZone = analyticsTimeZone
            )

        }.distinctUntilChanged()
            .flowOn(Dispatchers.Default)
    }
}