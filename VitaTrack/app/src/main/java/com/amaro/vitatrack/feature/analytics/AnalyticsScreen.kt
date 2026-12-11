package com.amaro.vitatrack.feature.analytics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.domain.model.AnalyticsPeriod
import com.amaro.vitatrack.domain.model.AnalyticsSummary
import com.amaro.vitatrack.domain.model.CalendarDate
import com.amaro.vitatrack.feature.analytics.components.AnalyticsDistributionCard
import com.amaro.vitatrack.feature.analytics.components.AnalyticsPeriodSelector
import com.amaro.vitatrack.feature.analytics.components.AnalyticsSummaryCard
import com.amaro.vitatrack.ui.theme.VitaTrackTheme

// Pantalla provisional para conservar la
// navegación hasta el commit 73.

@Composable
fun AnalyticsScreen(
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(
                VitaDimensions.screenPadding
            ),
        verticalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceLarge
            )
    ) {

        Text(
            text = "Análisis",
            style =
                MaterialTheme.typography.headlineLarge
        )

        VitaCard {

            Text(
                text = "Estadísticas personales",
                style =
                    MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Consulta tus actividades, hábitos e historial.",
                style =
                    MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// Nueva pantalla conectada mediante UiState
// y callbacks.

@Composable
fun AnalyticsScreen(
    uiState: AnalyticsUiState,
    onPeriodChange: (AnalyticsPeriod) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {

    val summary =
        uiState.currentSummary

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            VitaDimensions.screenPadding
        ),
        verticalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceLarge
            )
    ) {

        item(key = "analytics_header") {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceExtraSmall
                    )
            ) {

                Text(
                    text = "Análisis",
                    style =
                        MaterialTheme.typography.headlineLarge,
                    color =
                        MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Consulta un resumen de tus registros guardados.",
                    style =
                        MaterialTheme.typography.bodyLarge,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item(key = "analytics_period") {

            AnalyticsPeriodSelector(

                selectedPeriod =
                    uiState.selectedPeriod,

                dateRange =
                    uiState.dateRange,

                onPeriodChange =
                    onPeriodChange
            )
        }

        when {

            uiState.isLoading -> {

                item(key = "analytics_loading") {

                    AnalyticsLoadingState()
                }
            }

            uiState.hasError -> {

                item(key = "analytics_error") {

                    AnalyticsErrorState(

                        message =
                            uiState.loadError.orEmpty(),

                        onRetry = onRetry
                    )
                }
            }

            summary != null &&
                    summary.isEmpty -> {

                item(key = "analytics_empty") {

                    AnalyticsEmptyState()
                }
            }

            summary != null -> {

                item(key = "analytics_summary") {

                    AnalyticsSummaryCard(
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
                text = "Este resumen se genera a partir de tus registros locales. No representa una evaluación de salud ni de rendimiento.",
                style =
                    MaterialTheme.typography.bodySmall,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AnalyticsLoadingState() {

    VitaCard {

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment =
                Alignment.CenterHorizontally,
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
        ) {

            CircularProgressIndicator()

            Text(
                text = "Cargando información...",
                style =
                    MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Consultando los registros locales.",
                style =
                    MaterialTheme.typography.bodySmall,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AnalyticsErrorState(
    message: String,
    onRetry: () -> Unit
) {

    VitaCard {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
        ) {

            Text(
                text = "No se pudo cargar el análisis",
                style =
                    MaterialTheme.typography.titleMedium,
                color =
                    MaterialTheme.colorScheme.error
            )

            Text(
                text = message,
                style =
                    MaterialTheme.typography.bodyMedium
            )

            VitaOutlinedButton(

                text = "Reintentar",

                onClick = onRetry
            )
        }
    }
}

@Composable
private fun AnalyticsEmptyState() {

    VitaCard {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                )
        ) {

            Text(
                text = "Sin registros",
                style =
                    MaterialTheme.typography.titleMedium
            )

            Text(
                text = "No hay información guardada para este período.",
                style =
                    MaterialTheme.typography.bodyMedium,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Puedes consultar otro rango de fechas.",
                style =
                    MaterialTheme.typography.bodySmall,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(
    name = "Análisis - Modo claro",
    showBackground = true,
    widthDp = 390,
    heightDp = 1000
)
@Composable
private fun AnalyticsLightPreview() {

    AnalyticsPreview(
        darkTheme = false
    )
}

@Preview(
    name = "Análisis - Modo oscuro",
    showBackground = true,
    widthDp = 390,
    heightDp = 1000
)
@Composable
private fun AnalyticsDarkPreview() {

    AnalyticsPreview(
        darkTheme = true
    )
}

@Preview(
    name = "Análisis - Sin registros",
    showBackground = true,
    widthDp = 390,
    heightDp = 650
)
@Composable
private fun AnalyticsEmptyPreview() {

    AnalyticsPreview(
        darkTheme = false,
        empty = true
    )
}

@Preview(
    name = "Análisis - Error",
    showBackground = true,
    widthDp = 390,
    heightDp = 650
)
@Composable
private fun AnalyticsErrorPreview() {

    AnalyticsPreview(
        darkTheme = false,
        error = true
    )
}

@Composable
private fun AnalyticsPreview(
    darkTheme: Boolean,
    empty: Boolean = false,
    error: Boolean = false
) {

    val today =
        CalendarDate(2026, 12, 11)

    var selectedPeriod by remember {

        mutableStateOf(
            AnalyticsPeriod.THIS_MONTH
        )
    }

    var hasError by remember {

        mutableStateOf(error)
    }

    val dateRange =
        selectedPeriod.dateRange(today)

    val summary = if (empty) {

        AnalyticsSummary.empty(dateRange)

    } else {

        when (selectedPeriod) {

            AnalyticsPeriod.LAST_7_DAYS ->

                AnalyticsSummary(
                    dateRange = dateRange,
                    activityCount = 2,
                    sessionCount = 1,
                    wellbeingCount = 3
                )

            AnalyticsPeriod.LAST_30_DAYS ->

                AnalyticsSummary(
                    dateRange = dateRange,
                    activityCount = 5,
                    sessionCount = 3,
                    wellbeingCount = 8
                )

            AnalyticsPeriod.THIS_MONTH ->

                AnalyticsSummary(
                    dateRange = dateRange,
                    activityCount = 3,
                    sessionCount = 2,
                    wellbeingCount = 5
                )
        }
    }

    VitaTrackTheme(
        darkTheme = darkTheme
    ) {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color =
                MaterialTheme.colorScheme.background
        ) {

            AnalyticsScreen(

                uiState = AnalyticsUiState(

                    today = today,

                    selectedPeriod =
                        selectedPeriod,

                    summary = if (hasError) {

                        null

                    } else {

                        summary
                    },

                    loadError = if (hasError) {

                        "Error de lectura simulado."

                    } else {

                        null
                    }
                ),

                onPeriodChange = { period ->

                    selectedPeriod = period
                },

                onRetry = {

                    hasError = false
                }
            )
        }
    }
}