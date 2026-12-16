package com.amaro.vitatrack.feature.weight

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaListRow
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaSectionHeader
import com.amaro.vitatrack.core.designsystem.components.VitaSmallTextButton
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.domain.model.WeightRecord
import com.amaro.vitatrack.domain.weight.WeightAnalytics
import com.amaro.vitatrack.domain.weight.WeightAnalyticsSummary
import com.amaro.vitatrack.domain.weight.WeightTrend
import com.amaro.vitatrack.domain.weight.WeightWeek
import com.amaro.vitatrack.ui.theme.VitaTextStyles
import com.amaro.vitatrack.ui.theme.VitaTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val SpanishLocale =
    Locale.forLanguageTag("es-PE")

@Composable
fun WeightScreen(
    uiState: WeightUiState,
    onRegisterWeight: () -> Unit,
    onRecordClick: (WeightRecord) -> Unit,
    onDismissSuccess: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {

    val colors = VitaTheme.colors

    when {

        uiState.isLoading -> {

            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator()
            }
        }

        uiState.loadError != null -> {

            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(
                        horizontal =
                            VitaDimensions.screenPadding
                    ),
                contentAlignment = Alignment.Center
            ) {

                VitaCard {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceMedium
                            )
                    ) {

                        Text(
                            text =
                                "No pudimos cargar tu peso",
                            style =
                                MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )

                        Text(
                            text =
                                uiState.loadError.orEmpty(),
                            style =
                                MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )

                        VitaOutlinedButton(
                            text = "Reintentar",
                            onClick = onRetry
                        )
                    }
                }
            }
        }

        else -> {

            val summary = uiState.summary

            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start =
                        VitaDimensions.screenPadding,
                    end =
                        VitaDimensions.screenPadding,
                    bottom =
                        VitaDimensions.spaceLarge
                ),
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceLarge
                    )
            ) {

                if (uiState.successMessage != null) {

                    item {

                        VitaCard {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(),

                                verticalAlignment =
                                    Alignment.CenterVertically,

                                horizontalArrangement =
                                    Arrangement.spacedBy(
                                        VitaDimensions.spaceMedium
                                    )
                            ) {

                                Text(
                                    text =
                                        uiState.successMessage,

                                    modifier =
                                        Modifier.weight(1f),

                                    style =
                                        MaterialTheme.typography.bodyMedium,

                                    color = colors.textPrimary
                                )

                                VitaSmallTextButton(
                                    text = "Cerrar",
                                    onClick =
                                        onDismissSuccess
                                )
                            }
                        }
                    }
                }

                if (summary != null) {

                    item {

                        AverageCard(
                            summary = summary
                        )
                    }

                    item {

                        WeightChartCard(
                            weeks = summary.weeks
                        )
                    }

                    item {

                        VitaSectionHeader(
                            title =
                                "Registros de la semana"
                        )
                    }

                    if (
                        uiState.currentWeekRecords
                            .isEmpty()
                    ) {

                        item {

                            Text(
                                text =
                                    "Aún no registraste tu peso esta semana.",
                                style =
                                    MaterialTheme.typography.bodyMedium,
                                color =
                                    colors.textSecondary
                            )
                        }

                    } else {

                        items(
                            count =
                                uiState.currentWeekRecords.size,

                            key = { index ->

                                uiState.currentWeekRecords[
                                        index
                                ].id
                            }
                        ) { index ->

                            val record =
                                uiState.currentWeekRecords[
                                        index
                                ]

                            WeightRecordRow(
                                record = record,
                                onClick = {
                                    onRecordClick(record)
                                }
                            )
                        }
                    }

                } else {

                    item {

                        Text(
                            text =
                                "Aún no hay datos de peso.",
                            style =
                                MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                }

                item {

                    VitaButton(
                        text = "Registrar peso",
                        onClick = onRegisterWeight
                    )
                }
            }
        }
    }
}

@Composable
private fun AverageCard(
    summary: WeightAnalyticsSummary
) {

    val colors = VitaTheme.colors

    VitaCard {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                )
        ) {

            Text(
                text =
                    weekRangeLabel(
                        summary.currentWeek
                    ).uppercase(SpanishLocale),

                style =
                    VitaTextStyles.overline,

                color = colors.textSecondary
            )

            Text(
                text = summary.currentAverageKg
                    ?.let { "${formatKg(it)} kg" }
                    ?: "—",

                style =
                    VitaTextStyles.heroNumber,

                color = colors.textPrimary
            )

            TrendLabel(
                summary = summary
            )

            Text(
                text = summary.previousAverageKg
                    ?.let { previous ->

                        "Semana anterior: " +
                                formatKg(previous) +
                                " kg"
                    }
                    ?: "Semana anterior: sin registros",

                style =
                    MaterialTheme.typography.bodySmall,

                color = colors.textSecondary
            )
        }
    }
}

@Composable
private fun TrendLabel(
    summary: WeightAnalyticsSummary
) {

    val colors = VitaTheme.colors

    val currentAverage =
        summary.currentAverageKg

    if (currentAverage == null) {

        Text(
            text =
                "Registra tu peso para ver tu promedio semanal.",

            style =
                MaterialTheme.typography.bodyMedium,

            color = colors.textSecondary
        )

        return
    }

    val absoluteDifference =
        summary.absoluteDifferenceKg

    if (
        summary.trend == WeightTrend.UNKNOWN ||
        absoluteDifference == null
    ) {

        Text(
            text =
                "Aún no hay una semana anterior para comparar.",

            style =
                MaterialTheme.typography.bodyMedium,

            color = colors.textSecondary
        )

        return
    }

    val icon = when (summary.trend) {

        WeightTrend.INCREASING ->
            VitaIcons.ArrowUp

        WeightTrend.DECREASING ->
            VitaIcons.ArrowDown

        else -> null
    }

    val text = when (summary.trend) {

        WeightTrend.INCREASING ->
            "Subiendo ${formatKg(absoluteDifference)} kg"

        WeightTrend.DECREASING ->
            "Bajando ${formatKg(absoluteDifference)} kg"

        WeightTrend.STABLE ->
            "Se mantiene"

        WeightTrend.UNKNOWN ->
            ""
    }

    Row(
        verticalAlignment =
            Alignment.CenterVertically,
        horizontalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceSmall
            )
    ) {

        if (icon != null) {

            VitaIcon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.blue,
                size = VitaDimensions.iconSmall
            )
        }

        Text(
            text = text,
            style =
                MaterialTheme.typography.labelLarge,
            color = colors.textPrimary
        )
    }
}

@Composable
private fun WeightChartCard(
    weeks: List<WeightWeek>
) {

    val colors = VitaTheme.colors

    VitaSectionHeader(title = "Últimas 6 semanas")

    VitaCard {

        val values = weeks.mapNotNull {
            it.averageKg
        }

        if (values.isEmpty()) {

            Text(
                text =
                    "Cuando registres tu peso verás aquí la evolución de las últimas semanas.",

                style =
                    MaterialTheme.typography.bodyMedium,

                color = colors.textSecondary
            )

            return@VitaCard
        }

        val minValue = values.minOrNull()
            ?: 0.0

        val maxValue = values.maxOrNull()
            ?: 0.0

        val spread =
            (maxValue - minValue).coerceAtLeast(
                0.4
            )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp),

            verticalAlignment =
                Alignment.Bottom,

            horizontalArrangement =
                Arrangement.spacedBy(
                    4.dp
                )
        ) {

            weeks.forEach { week ->

                val isCurrentWeek =
                    week == weeks.last()

                val average = week.averageKg

                val fraction = average?.let {

                    ((it - minValue) / spread)
                        .coerceIn(0.0, 1.0)
                        .toFloat()

                } ?: 0f

                val barHeight = if (average == null) {

                    6.dp

                } else {

                    (18f + 72f * fraction).dp
                }

                Column(
                    modifier = Modifier.weight(1f),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.Bottom
                ) {

                    Text(
                        text = average?.let {
                            formatKg(it)
                        } ?: "—",

                        style =
                            MaterialTheme.typography.labelSmall,

                        color = colors.textSecondary,

                        maxLines = 1
                    )

                    Box(
                        modifier = Modifier
                            .height(96.dp)
                            .fillMaxWidth(),

                        contentAlignment =
                            Alignment.BottomCenter
                    ) {

                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .height(barHeight)
                                .clip(
                                    RoundedCornerShape(
                                        6.dp
                                    )
                                )
                                .background(
                                    if (isCurrentWeek) {
                                        colors.blue
                                    } else {
                                        colors.blueSoft
                                    }
                                )
                        )
                    }

                    Text(
                        text =
                            chartDateLabel(
                                week.startMillis
                            ),

                        style =
                            MaterialTheme.typography.labelSmall,

                        color = colors.textSecondary,

                        maxLines = 1,

                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun WeightRecordRow(
    record: WeightRecord,
    onClick: () -> Unit
) {

    val colors = VitaTheme.colors

    VitaListRow(
        title = weekdayDateLabel(
            record.recordedAtMillis
        ),

        subtitle = timeLabel(
            record.recordedAtMillis
        ),

        leadingIcon = null,

        onClick = onClick,

        trailingContent = {

            Row(
                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = formatKg(record.weightKg),

                    style =
                        VitaTextStyles.metricNumber,

                    color = colors.textPrimary
                )

                Text(
                    text = "kg",

                    style =
                        MaterialTheme.typography.bodySmall,

                    color = colors.textSecondary
                )
            }
        }
    )
}

private fun formatKg(
    value: Double
): String {

    return String.format(
        Locale.US,
        "%.1f",
        WeightAnalytics.roundToTenths(value)
    )
}

private fun weekRangeLabel(
    week: WeightWeek
): String {

    val start = Calendar.getInstance().apply {
        timeInMillis = week.startMillis
    }

    val end = Calendar.getInstance().apply {

        timeInMillis = week.endMillis

        add(Calendar.DAY_OF_MONTH, -1)
    }

    val monthFormat = SimpleDateFormat(
        "MMM",
        SpanishLocale
    )

    val month = monthFormat
        .format(Date(start.timeInMillis))
        .trimEnd('.')
        .uppercase(SpanishLocale)

    return "Esta semana · " +
            "${start.get(Calendar.DAY_OF_MONTH)} - " +
            "${end.get(Calendar.DAY_OF_MONTH)} " +
            month
}

private fun chartDateLabel(
    millis: Long
): String {

    val format = SimpleDateFormat(
        "d MMM",
        SpanishLocale
    )

    return format
        .format(Date(millis))
        .replace(".", "")
        .lowercase(SpanishLocale)
}

private fun weekdayDateLabel(
    millis: Long
): String {

    val format = SimpleDateFormat(
        "EEEE d",
        SpanishLocale
    )

    val text = format.format(Date(millis))

    return text.replaceFirstChar { char ->

        if (char.isLowerCase()) {
            char.titlecase(SpanishLocale)
        } else {
            char.toString()
        }
    }
}

private fun timeLabel(
    millis: Long
): String {

    return SimpleDateFormat(
        "HH:mm",
        SpanishLocale
    ).format(Date(millis))
}
