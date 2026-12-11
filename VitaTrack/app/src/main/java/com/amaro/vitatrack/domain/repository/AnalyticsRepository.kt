package com.amaro.vitatrack.domain.repository

import com.amaro.vitatrack.domain.model.AnalyticsDateRange
import com.amaro.vitatrack.domain.model.AnalyticsSummary
import kotlinx.coroutines.flow.Flow
import java.util.TimeZone

interface AnalyticsRepository {

    fun observeSummary(

        dateRanges: Flow<AnalyticsDateRange>,

        timeZone: TimeZone =
            TimeZone.getDefault()

    ): Flow<AnalyticsSummary>
}