package com.amaro.vitatrack.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaSectionHeader
import com.amaro.vitatrack.domain.model.ActivityRecord

@Composable
fun HomeScreen(
    activities: List<ActivityRecord>,
    activitiesLoading: Boolean,
    activitiesError: String?,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel()
) {

    val uiState by viewModel.uiState
        .collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(VitaDimensions.screenPadding),
        verticalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceLarge
        )
    ) {

        Text(
            text = uiState.title,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = uiState.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        VitaCard {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
            ) {

                Text(
                    text = "Tu espacio personal",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Organiza tus actividades y registros.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        VitaSectionHeader(
            title = "Actividades recientes"
        )

        when {

            activitiesLoading -> {
                CircularProgressIndicator()
            }

            activitiesError != null -> {

                Text(
                    text = activitiesError,
                    color = MaterialTheme.colorScheme.error
                )
            }

            activities.isEmpty() -> {

                VitaCard {

                    Text(
                        text = "Todavía no tienes actividades",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            else -> {

                activities.take(3).forEach { activity ->

                    VitaCard {

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceSmall
                                )
                        ) {

                            Text(
                                text = activity.title,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = activity.type.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}