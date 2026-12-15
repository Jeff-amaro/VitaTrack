package com.amaro.vitatrack.feature.analytics

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaEmptyState
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaScreenHeader
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.domain.model.AnalyticsPeriod
import com.amaro.vitatrack.domain.model.AnalyticsSummary
import com.amaro.vitatrack.domain.model.CalendarDate
import com.amaro.vitatrack.feature.analytics.components.AnalyticsDistributionCard
import com.amaro.vitatrack.feature.analytics.components.AnalyticsHeroCard
import com.amaro.vitatrack.feature.analytics.components.AnalyticsPeriodSelector
import com.amaro.vitatrack.feature.analytics.components.AnalyticsStatsRow
import com.amaro.vitatrack.ui.theme.VitaTextStyles
import com.amaro.vitatrack.ui.theme.VitaTheme
import com.amaro.vitatrack.ui.theme.VitaTrackTheme

@Composable
fun AnalyticsScreen(
    uiState: AnalyticsUiState,
    onPeriodChange: (AnalyticsPeriod) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {

    val colors = VitaTheme.colors

    val summary = uiState.currentSummary

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = VitaDimensions.screenPadding,
            end = VitaDimensions.screenPadding,
            top = VitaDimensions.spaceExtraLarge,
            bottom = VitaDimensions.spaceHuge
        ),
        verticalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceLarge
        )
    ) {

        item(key = "analytics_header") {

            VitaScreenHeader(
                title = "Análisis",
                subtitle = "Consulta un resumen de tus registros guardados."
            )
        }

        item(key = "analytics_period") {

            AnalyticsPeriodSelector(
                selectedPeriod = uiState.selectedPeriod,
                dateRange = uiState.dateRange,
                onPeriodChange = onPeriodChange
            )
        }

        when {

            uiState.isLoading -> {

                item(key = "analytics_loading") {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(VitaDimensions.spaceHuge),
                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator(
                            color = colors.blue
                        )
                    }
                }
            }

            uiState.hasError -> {

                item(key = "analytics_error") {

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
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
                                text = "No se pudo cargar el análisis",
                                style = VitaTextStyles.sectionTitle,
                                color = colors.textPrimary
                            )

                            Text(
                                text = uiState.loadError.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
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

            summary != null && summary.isEmpty -> {

                item(key = "analytics_empty") {

                    VitaEmptyState(
                        title = "Sin registros",
                        message = "No hay información guardada para este período. Puedes consultar otro rango de fechas.",
                        icon = VitaIcons.ChartColumn
                    )
                }
            }

            summary != null -> {

                item(key = "analytics_hero") {

                    AnalyticsHeroCard(
                        summary = summary
                    )
                }

                item(key = "analytics_stats") {

                    AnalyticsStatsRow(
                        summary = summary
                    )
                }

                item(key = "analytics_distribution") {

                    AnalyticsDistributionCard(
                        summary = summary
                    )
                }
            }
        }

        item(key = "analytics_privacy") {

            Text(
                text = "No representa una evaluación de salud ni de rendimiento.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
        }
    }
}

@Preview(
    name = "Análisis - Modo claro",
    showBackground = true,
    widthDp = 390,
    heightDp = 900
)
@Composable
private fun AnalyticsLightPreview() {

    AnalyticsPreview(darkTheme = false)
}

@Preview(
    name = "Análisis - Modo oscuro",
    showBackground = true,
    widthDp = 390,
    heightDp = 900
)
@Composable
private fun AnalyticsDarkPreview() {

    AnalyticsPreview(darkTheme = true)
}

@Preview(
    name = "Análisis - Sin registros",
    showBackground = true,
    widthDp = 390,
    heightDp = 700
)
@Composable
private fun AnalyticsEmptyPreview() {

    AnalyticsPreview(
        darkTheme = false,
        empty = true
    )
}

@Composable
private fun AnalyticsPreview(
    darkTheme: Boolean,
    empty: Boolean = false
) {

    val today = CalendarDate(2026, 12, 13)

    val summary = AnalyticsSummary(
        dateRange = AnalyticsPeriod.LAST_7_DAYS.dateRange(today),
        activityCount = if (empty) 0 else 5,
        sessionCount = if (empty) 0 else 2,
        wellbeingCount = if (empty) 0 else 3
    )

    val previewState = AnalyticsUiState(
        today = today,
        selectedPeriod = AnalyticsPeriod.LAST_7_DAYS,
        summary = summary
    )

    VitaTrackTheme(darkTheme = darkTheme) {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {

            AnalyticsScreen(
                uiState = previewState,
                onPeriodChange = {},
                onRetry = {}
            )
        }
    }
}
