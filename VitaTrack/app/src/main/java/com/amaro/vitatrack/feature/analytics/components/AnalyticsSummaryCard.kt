package com.amaro.vitatrack.feature.analytics.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaHeroCard
import com.amaro.vitatrack.core.designsystem.components.VitaStatCard
import com.amaro.vitatrack.domain.model.AnalyticsDateRange
import com.amaro.vitatrack.domain.model.AnalyticsSummary
import com.amaro.vitatrack.feature.calendar.components.calendarMonthName
import com.amaro.vitatrack.ui.theme.VitaTextStyles
import com.amaro.vitatrack.ui.theme.VitaTheme

fun formatAnalyticsRange(range: AnalyticsDateRange): String {

    val start = range.startDate
    val end = range.endDate

    val startMonth = calendarMonthName(start.calendarMonth)
    val endMonth = calendarMonthName(end.calendarMonth)

    return when {

        start == end -> "${start.day} de $startMonth"

        start.year == end.year && start.month == end.month ->
            "${start.day} - ${end.day} de $startMonth"

        start.year == end.year ->
            "${start.day} $startMonth - ${end.day} $endMonth"

        else ->
            "${start.day} $startMonth ${start.year} - ${end.day} $endMonth ${end.year}"
    }
}

@Composable
fun AnalyticsHeroCard(
    summary: AnalyticsSummary,
    modifier: Modifier = Modifier
) {

    val colors = VitaTheme.colors

    val total = summary.totalRecords

    val totalLabel = if (total == 1L) {
        "REGISTRO"
    } else {
        "REGISTROS"
    }

    VitaHeroCard(modifier = modifier) {

        Text(
            text = formatAnalyticsRange(summary.dateRange)
                .uppercase(),
            style = VitaTextStyles.overline,
            color = colors.heroMuted
        )

        Spacer(
            modifier = Modifier.height(
                VitaDimensions.spaceSmall
            )
        )

        Text(
            text = "$total\n$totalLabel",
            style = MaterialTheme.typography.displayMedium,
            color = colors.heroText
        )

        Spacer(
            modifier = Modifier.height(
                VitaDimensions.spaceSmall
            )
        )

        Text(
            text = "Total de registros almacenados",
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                lineHeight = 18.sp
            ),
            color = colors.heroMuted
        )
    }
}

@Composable
fun AnalyticsStatsRow(
    summary: AnalyticsSummary,
    modifier: Modifier = Modifier
) {

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceSmall
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {

        VitaStatCard(
            value = summary.activityCount.toString(),
            label = "Actividades",
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterHorizontally
        )

        VitaStatCard(
            value = summary.sessionCount.toString(),
            label = "Sesiones",
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterHorizontally
        )

        VitaStatCard(
            value = summary.wellbeingCount.toString(),
            label = "Bienestar",
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterHorizontally
        )
    }
}
