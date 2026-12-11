package com.amaro.vitatrack.feature.analytics.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.domain.model.AnalyticsDateRange
import com.amaro.vitatrack.domain.model.AnalyticsPeriod
import com.amaro.vitatrack.feature.calendar.components.formatCalendarDate

@Composable
fun AnalyticsPeriodSelector(
    selectedPeriod: AnalyticsPeriod,
    dateRange: AnalyticsDateRange,
    onPeriodChange: (AnalyticsPeriod) -> Unit,
    modifier: Modifier = Modifier
) {

    VitaCard(modifier = modifier) {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
        ) {

            Text(
                text = "Período de consulta",
                style =
                    MaterialTheme.typography.titleMedium
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(
                        rememberScrollState()
                    ),
                horizontalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
            ) {

                AnalyticsPeriod.entries.forEach { period ->

                    FilterChip(
                        selected =
                            selectedPeriod == period,
                        onClick = {

                            onPeriodChange(period)
                        },
                        label = {

                            Text(period.label)
                        }
                    )
                }
            }

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceExtraSmall
                    )
            ) {

                Text(
                    text = "Rango seleccionado",
                    style =
                        MaterialTheme.typography.labelMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = formatCalendarDate(
                        dateRange.startDate
                    ),
                    style =
                        MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Hasta ${
                        formatCalendarDate(
                            dateRange.endDate
                        )
                    }",
                    style =
                        MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}