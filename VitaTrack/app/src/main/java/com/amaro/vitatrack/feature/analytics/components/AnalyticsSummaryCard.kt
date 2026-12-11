package com.amaro.vitatrack.feature.analytics.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.domain.model.AnalyticsSummary
import com.amaro.vitatrack.domain.model.CalendarEntryType
import com.amaro.vitatrack.feature.calendar.components.calendarEntryColor

@Composable
fun AnalyticsSummaryCard(
    summary: AnalyticsSummary,
    modifier: Modifier = Modifier
) {

    VitaCard(modifier = modifier) {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceLarge
                )
        ) {

            Text(
                text = "Estadísticas personales",
                style =
                    MaterialTheme.typography.titleLarge
            )

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceExtraSmall
                    )
            ) {

                Text(
                    text = "Total de registros almacenados",
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text =
                        summary.totalRecords.toString(),
                    style =
                        MaterialTheme.typography.displaySmall,
                    fontWeight =
                        FontWeight.SemiBold,
                    color =
                        MaterialTheme.colorScheme.onSurface
                )
            }

            HorizontalDivider(
                color =
                    MaterialTheme.colorScheme.outlineVariant
            )

            CalendarEntryType.entries.forEach { type ->

                AnalyticsSummaryRow(

                    type = type,

                    count = summary.countFor(type)
                )
            }
        }
    }
}

@Composable
private fun AnalyticsSummaryRow(
    type: CalendarEntryType,
    count: Int
) {

    val color =
        calendarEntryColor(type)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment =
            Alignment.CenterVertically,
        horizontalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceMedium
            )
    ) {

        Box(
            modifier = Modifier
                .size(42.dp)
                .background(
                    color = color.copy(
                        alpha = 0.12f
                    ),
                    shape = RoundedCornerShape(
                        VitaDimensions.radiusMedium
                    )
                ),
            contentAlignment =
                Alignment.Center
        ) {

            Text(
                text = when (type) {

                    CalendarEntryType.ACTIVITY ->
                        "A"

                    CalendarEntryType.SESSION ->
                        "S"

                    CalendarEntryType.WELLBEING ->
                        "B"
                },
                style =
                    MaterialTheme.typography.titleMedium,
                fontWeight =
                    FontWeight.SemiBold,
                color = color
            )
        }

        Text(
            text = type.label,
            modifier = Modifier.weight(1f),
            style =
                MaterialTheme.typography.bodyLarge
        )

        Text(
            text = count.toString(),
            style =
                MaterialTheme.typography.titleLarge,
            fontWeight =
                FontWeight.Medium
        )
    }
}