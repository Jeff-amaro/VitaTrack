package com.amaro.vitatrack.feature.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.domain.model.Exercise

@Composable
fun ExerciseDetailScreen(
    exercise: Exercise,
    uiState: LibraryUiState,
    onFavoriteClick: () -> Unit,
    onRetryFavorites: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {

    val isFavorite =
        uiState.isFavorite(exercise.id)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(
                VitaDimensions.screenPadding
            ),
        verticalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceLarge
            )
    ) {

        VitaOutlinedButton(
            text = "Volver a la biblioteca",
            onClick = onBack
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color =
                MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(
                VitaDimensions.radiusExtraLarge
            )
        ) {

            Column(
                modifier = Modifier.padding(
                    VitaDimensions.spaceExtraLarge
                ),
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
            ) {

                Text(
                    text = "Ficha de ejercicio",
                    style =
                        MaterialTheme.typography.labelLarge,
                    color =
                        MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = exercise.name,
                    style =
                        MaterialTheme.typography.headlineMedium,
                    color =
                        MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = exercise.category.label,
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        VitaOutlinedButton(
            text = if (isFavorite) {

                "♥ Quitar de favoritos"

            } else {

                "♡ Guardar en favoritos"
            },
            enabled = uiState.canUpdateFavorites,
            onClick = onFavoriteClick
        )

        FavoriteStatus(
            uiState = uiState,
            onRetry = onRetryFavorites
        )

        ExerciseInformationCard(
            title = "Descripción",
            content = exercise.description
        )

        ExerciseInformationCard(
            title = "Materiales",
            content = exercise.equipmentLabel
        )

        ExerciseInformationCard(
            title = "Regiones relacionadas",
            content = if (
                exercise.bodyRegions.isEmpty()
            ) {

                "Información no disponible"

            } else {

                exercise.bodyRegions.joinToString(
                    separator = " · "
                ) {
                    it.label
                }
            }
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color =
                MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(
                VitaDimensions.radiusExtraLarge
            )
        ) {

            Column(
                modifier = Modifier.padding(
                    VitaDimensions.spaceLarge
                ),
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
            ) {

                Text(
                    text = "Seguridad",
                    style =
                        MaterialTheme.typography.titleMedium,
                    color =
                        MaterialTheme.colorScheme.onSecondaryContainer
                )

                Text(
                    text = exercise.safetyNote.ifBlank {
                        "Respeta tus límites y evita continuar si aparece dolor."
                    },
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        Text(
            text = "Contenido informativo. Adapta las actividades a tus necesidades y posibilidades.",
            style =
                MaterialTheme.typography.bodySmall,
            color =
                MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ExerciseInformationCard(
    title: String,
    content: String
) {

    VitaCard {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                )
        ) {

            Text(
                text = title,
                style =
                    MaterialTheme.typography.titleMedium,
                color =
                    MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = content,
                style =
                    MaterialTheme.typography.bodyMedium,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}