package com.amaro.vitatrack.feature.analytics.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.domain.model.AnalyticsSummary
import com.amaro.vitatrack.domain.model.CalendarEntryType
import com.amaro.vitatrack.feature.calendar.components.calendarEntryColor
import com.amaro.vitatrack.ui.theme.VitaTextStyles
import com.amaro.vitatrack.ui.theme.VitaTheme
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AnalyticsDistributionCard(
    summary: AnalyticsSummary,
    modifier: Modifier = Modifier
) {

    val colors = VitaTheme.colors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            VitaDimensions.radiusExtraLarge
        ),
        color = colors.card,
        border = BorderStroke(
            VitaDimensions.hairline,
            colors.line
        )
    ) {

        Column(
            modifier = Modifier.padding(
                VitaDimensions.spaceLarge
            ),
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceMedium
            )
        ) {

            Text(
                text = "DISTRIBUCIÓN",
                style = VitaTextStyles.sectionTitle,
                color = colors.textPrimary
            )

            if (summary.isEmpty) {

                Text(
                    text = "No hay información para representar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )

            } else {

                DistributionBar(
                    summary = summary
                )

                CalendarEntryType.entries.forEach { type ->

                    DistributionLegendItem(
                        type = type,
                        proportion = summary.proportionFor(type)
                    )
                }
            }
        }
    }
}

@Composable
private fun DistributionBar(
    summary: AnalyticsSummary
) {

    val colors = VitaTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(
                RoundedCornerShape(
                    VitaDimensions.radiusPill
                )
            )
            .background(colors.line)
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

    val colors = VitaTheme.colors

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
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceSmall
        )
    ) {

        Box(
            modifier = Modifier
                .size(8.dp)
                .background(
                    color = calendarEntryColor(type),
                    shape = CircleShape
                )
        )

        Text(
            text = "${type.label} · $percentage",
            style = MaterialTheme.typography.labelMedium,
            color = colors.textPrimary
        )
    }
}
