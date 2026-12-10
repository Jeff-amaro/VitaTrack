package com.amaro.vitatrack.feature.sessions

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.feature.sessions.components.SessionCard

@Composable
fun SessionHistoryScreen(
    uiState: SessionUiState,
    onRetry: () -> Unit,
    onRetryCatalog: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {

    BackHandler(enabled = true) {
        onBack()
    }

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

        item {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
            ) {

                TextButton(
                    onClick = onBack
                ) {

                    Text("← Volver a sesiones")
                }

                Text(
                    text = "Historial de sesiones",
                    style =
                        MaterialTheme.typography.headlineLarge
                )

                Text(
                    text = "Consulta tus registros anteriores y sus observaciones.",
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        when {

            uiState.isLoading -> {

                item {

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment =
                            Alignment.Center
                    ) {

                        CircularProgressIndicator()
                    }
                }
            }

            uiState.loadError != null -> {

                item {

                    VitaCard {

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceMedium
                                )
                        ) {

                            Text(
                                text = "No pudimos cargar el historial",
                                style =
                                    MaterialTheme.typography.titleMedium,
                                color =
                                    MaterialTheme.colorScheme.error
                            )

                            Text(
                                text = uiState.loadError.orEmpty()
                            )

                            VitaOutlinedButton(
                                text = "Reintentar",
                                onClick = onRetry
                            )
                        }
                    }
                }
            }

            uiState.isEmpty -> {

                item {

                    VitaCard {

                        Column(
                            modifier =
                                Modifier.fillMaxWidth(),
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceMedium
                                )
                        ) {

                            Text(
                                text = "Todavía no tienes sesiones registradas",
                                style =
                                    MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Aquí aparecerán los registros que decidas guardar.",
                                style =
                                    MaterialTheme.typography.bodyMedium,
                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            VitaOutlinedButton(
                                text = "Volver a sesiones",
                                onClick = onBack
                            )
                        }
                    }
                }
            }

            else -> {

                if (uiState.isCatalogLoading) {

                    item {

                        Text(
                            text = "Cargando información del catálogo...",
                            style =
                                MaterialTheme.typography.bodySmall
                        )
                    }
                }

                uiState.catalogError?.let { error ->

                    item {

                        VitaCard {

                            Column(
                                verticalArrangement =
                                    Arrangement.spacedBy(
                                        VitaDimensions.spaceMedium
                                    )
                            ) {

                                Text(
                                    text = error,
                                    color =
                                        MaterialTheme.colorScheme.error
                                )

                                Text(
                                    text = "Tus sesiones siguen disponibles."
                                )

                                VitaOutlinedButton(
                                    text = "Reintentar catálogo",
                                    onClick = onRetryCatalog
                                )
                            }
                        }
                    }
                }

                item {

                    Text(
                        text = "Registros anteriores",
                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Del más reciente al más antiguo",
                        style =
                            MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(
                    items = uiState.sessions,
                    key = { session -> session.id }
                ) { session ->

                    SessionCard(
                        session = session,
                        availableExercises =
                            uiState.availableExercises
                    )
                }
            }
        }
    }
}