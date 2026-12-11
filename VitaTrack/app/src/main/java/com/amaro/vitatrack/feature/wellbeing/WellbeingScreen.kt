package com.amaro.vitatrack.feature.wellbeing

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaButton
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton

@Composable
fun WellbeingScreen(
    uiState: WellbeingUiState,
    viewModel: WellbeingViewModel,
    onBackToActivities: () -> Unit,
    modifier: Modifier = Modifier
) {

    var showHistory by rememberSaveable {
        mutableStateOf(false)
    }

    when {

        uiState.isFormOpen -> {

            WellbeingFormScreen(
                uiState = uiState,
                onMoodChange =
                    viewModel::onMoodChange,
                onRestQualityChange =
                    viewModel::onRestQualityChange,
                onNotesChange =
                    viewModel::onNotesChange,
                onClearForm =
                    viewModel::clearForm,
                onSave =
                    viewModel::saveRecord,
                onCancel =
                    viewModel::cancelForm,
                modifier = modifier
            )
        }

        showHistory -> {

            WellbeingHistoryScreen(
                uiState = uiState,
                onRetry =
                    viewModel::retryLoading,
                onBack = {

                    showHistory = false
                },
                modifier = modifier
            )
        }

        else -> {

            BackHandler(enabled = true) {

                if (!uiState.isSaving) {

                    onBackToActivities()
                }
            }

            WellbeingStartScreen(
                uiState = uiState,
                onCreate =
                    viewModel::startCreating,
                onRetry =
                    viewModel::retryLoading,
                onClearSuccessMessage =
                    viewModel::clearSuccessMessage,
                onOpenHistory = {

                    showHistory = true
                },
                modifier = modifier
            )
        }
    }
}

@Composable
private fun WellbeingStartScreen(
    uiState: WellbeingUiState,
    onCreate: () -> Unit,
    onRetry: () -> Unit,
    onClearSuccessMessage: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier
) {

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
                        VitaDimensions.spaceExtraSmall
                    )
            ) {

                Text(
                    text = "Mis registros",
                    style =
                        MaterialTheme.typography.headlineLarge,
                    color =
                        MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Bienestar personal",
                    style =
                        MaterialTheme.typography.bodyLarge,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        uiState.successMessage?.let { message ->

            item {

                VitaCard {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceSmall
                            )
                    ) {

                        Text(
                            text = message,
                            style =
                                MaterialTheme.typography.titleMedium,
                            color =
                                MaterialTheme.colorScheme.secondary
                        )

                        Text(
                            text = "Tu información se ha guardado en este dispositivo.",
                            style =
                                MaterialTheme.typography.bodyMedium,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        TextButton(
                            onClick =
                                onClearSuccessMessage
                        ) {

                            Text("Cerrar")
                        }
                    }
                }
            }
        }

        item {

            VitaCard {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceMedium
                        )
                ) {

                    Text(
                        text = "Un espacio para ti",
                        style =
                            MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Registra cómo te sientes, tu descanso y las observaciones que quieras recordar.",
                        style =
                            MaterialTheme.typography.bodyMedium,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "Tú decides cuándo registrar y qué información guardar.",
                        style =
                            MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    VitaButton(
                        text = "+ Nuevo registro",
                        enabled =
                            uiState.canStartRecord,
                        onClick = onCreate
                    )
                }
            }
        }

        item {

            VitaCard {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceMedium
                        )
                ) {

                    Text(
                        text = "Registros guardados",
                        style =
                            MaterialTheme.typography.titleLarge
                    )

                    when {

                        uiState.isLoading -> {

                            Box(
                                modifier =
                                    Modifier.fillMaxWidth(),
                                contentAlignment =
                                    Alignment.Center
                            ) {

                                CircularProgressIndicator()
                            }
                        }

                        uiState.loadError != null -> {

                            Text(
                                text =
                                    uiState.loadError.orEmpty(),
                                style =
                                    MaterialTheme.typography.bodyMedium,
                                color =
                                    MaterialTheme.colorScheme.error
                            )

                            VitaOutlinedButton(
                                text = "Reintentar",
                                enabled =
                                    !uiState.isSaving,
                                onClick = onRetry
                            )
                        }

                        uiState.isEmpty -> {

                            Text(
                                text = "Todavía no tienes registros de bienestar.",
                                style =
                                    MaterialTheme.typography.bodyMedium,
                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        else -> {

                            Text(
                                text = "Consulta tus registros anteriores y sus observaciones.",
                                style =
                                    MaterialTheme.typography.bodyMedium,
                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    VitaOutlinedButton(
                        text = "Ver historial",
                        enabled =
                            !uiState.isSaving,
                        onClick = onOpenHistory
                    )
                }
            }
        }

        item {

            VitaCard {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceSmall
                        )
                ) {

                    Text(
                        text = "Tu información personal",
                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Los registros de bienestar se almacenan localmente. Esta sección no realiza diagnósticos ni evaluaciones de salud.",
                        style =
                            MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}