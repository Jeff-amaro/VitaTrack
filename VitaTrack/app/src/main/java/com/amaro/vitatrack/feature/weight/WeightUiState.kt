package com.amaro.vitatrack.feature.weight

import com.amaro.vitatrack.domain.model.WeightRecord
import com.amaro.vitatrack.domain.weight.WeightAnalyticsSummary

data class WeightUiState(

    val records: List<WeightRecord> = emptyList(),

    val summary: WeightAnalyticsSummary? = null,

    val isLoading: Boolean = true,

    val loadError: String? = null
) {

    val currentWeekRecords: List<WeightRecord>
        get() {

            val week = summary?.currentWeek
                ?: return emptyList()

            return records.filter {
                it.recordedAtMillis in
                        week.startMillis until
                        week.endMillis
            }
        }
}
