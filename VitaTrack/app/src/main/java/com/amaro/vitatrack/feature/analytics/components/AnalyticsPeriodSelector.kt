package com.amaro.vitatrack.feature.analytics.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.components.VitaSegmentedTabs
import com.amaro.vitatrack.domain.model.AnalyticsDateRange
import com.amaro.vitatrack.domain.model.AnalyticsPeriod

private val periodTabs = listOf(
    "7 días",
    "30 días",
    "Este mes"
)

@Composable
fun AnalyticsPeriodSelector(
    selectedPeriod: AnalyticsPeriod,
    dateRange: AnalyticsDateRange,
    onPeriodChange: (AnalyticsPeriod) -> Unit,
    modifier: Modifier = Modifier
) {

    val selectedIndex =
        AnalyticsPeriod.entries.indexOf(selectedPeriod)

    VitaSegmentedTabs(
        tabs = periodTabs,
        selectedIndex = if (selectedIndex >= 0) {
            selectedIndex
        } else {
            0
        },
        onSelected = { index ->

            AnalyticsPeriod.entries.getOrNull(index)?.let {
                period ->
                onPeriodChange(period)
            }
        },
        modifier = modifier
    )
}
