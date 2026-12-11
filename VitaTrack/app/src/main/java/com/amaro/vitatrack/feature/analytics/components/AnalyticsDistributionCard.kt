package com.amaro.vitatrack.feature.analytics.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.domain.model.AnalyticsSummary
import com.amaro.vitatrack.domain.model.CalendarEntryType
import com.amaro.vitatrack.feature.calendar.components.calendarEntryColor
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AnalyticsDistributionCard(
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
                text = "Distribución de registros",
                style =
                    MaterialTheme.typography.titleLarge
            )

            if (summary.isEmpty) {

                Text(
                    text = "No hay información para representar.",
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

            } else {

                DistributionBar(
                    summary = summary
                )

                CalendarEntryType.entries.forEach { type ->

                    DistributionLegendItem(

                        type = type,

                        proportion =
                            summary.proportionFor(type)
                    )
                }

                Text(
                    text = "Los porcentajes representan únicamente la distribución de los registros guardados.",
                    style =
                        MaterialTheme.typography.bodySmall,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DistributionBar(
    summary: AnalyticsSummary
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(20.dp)
            .clip(
                RoundedCornerShape(
                    VitaDimensions.radiusSmall
                )
            )
            .background(
                MaterialTheme.colorScheme.surfaceVariant
            )
    ) {

        CalendarEntryType.entries.forEach { type ->

            val proportion =
                summary.proportionFor(type)

            if (proportion > 0f) {

                Box(
                    modifier = Modifier
                        .weight(proportion)
                        .fillMaxHeight()
                        .background(
                            calendarEntryColor(type)
                        )
                )
            }
        }
    }
}

@Composable
private fun DistributionLegendItem(
    type: CalendarEntryType,
    proportion: Float
) {

    val formatter =
        NumberFormat.getPercentInstance(
            Locale.forLanguageTag("es-PE")
        ).apply {

            minimumFractionDigits = 0

            maximumFractionDigits = 1
        }

    val percentage =
        formatter.format(
            proportion.toDouble()
        )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment =
            Alignment.CenterVertically,
        horizontalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceSmall
            )
    ) {

        Box(
            modifier = Modifier
                .size(9.dp)
                .background(
                    color =
                        calendarEntryColor(type),
                    shape = CircleShape
                )
        )

        Text(
            text = type.label,
            modifier = Modifier.weight(1f),
            style =
                MaterialTheme.typography.bodyMedium
        )

        Text(
            text = percentage,
            style =
                MaterialTheme.typography.labelLarge
        )
    }
}