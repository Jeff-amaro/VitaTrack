package com.amaro.vitatrack.feature.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.feature.library.components.ExerciseCategoryIcon

@Composable
fun ExerciseDetailScreen(

    exercise: Exercise,

    uiState: LibraryUiState,

    onFavoriteClick: () -> Unit,

    onRetryFavorites: () -> Unit,

    onBack: () -> Unit,

    modifier: Modifier = Modifier,

    backLabel: String =
        "← Volver a la biblioteca"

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

        TextButton(
            onClick = onBack
        ) {

            Text(
                text = backLabel,

                style =
                    MaterialTheme.typography.labelLarge
            )
        }

        VitaCard {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceLarge
                    )
            ) {

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceLarge
                        ),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    ExerciseCategoryIcon(

                        category =
                            exercise.category,

                        modifier =
                            Modifier.size(72.dp)
                    )

                    Column(
                        modifier =
                            Modifier.weight(1f),

                        verticalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceExtraSmall
                            )
                    ) {

                        Text(
                            text = "Ficha de ejercicio",

                            style =
                                MaterialTheme.typography.labelMedium,

                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = exercise.name,

                            style =
                                MaterialTheme.typography.headlineSmall,

                            color =
                                MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text =
                                exercise.category.label,

                            style =
                                MaterialTheme.typography.labelLarge,

                            color =
                                MaterialTheme.colorScheme.primary
                        )
                    }
                }

                HorizontalDivider(
                    color =
                        MaterialTheme.colorScheme.outlineVariant
                )

                VitaOutlinedButton(

                    text = if (isFavorite) {

                        "♥ Quitar de favoritos"

                    } else {

                        "♡ Guardar en favoritos"
                    },

                    enabled =
                        uiState.canUpdateFavorites &&
                                uiState.exercises.any {

                                    it.id == exercise.id
                                },

                    onClick = onFavoriteClick
                )
            }
        }

        if (
            uiState.favoritesLoading ||
            uiState.favoritesReadError != null ||
            uiState.favoriteSaveError != null
        ) {

            FavoriteStatus(

                uiState = uiState,

                onRetry =
                    onRetryFavorites
            )
        }

        VitaCard {

            InformationSection(

                title = "Descripción",

                content =
                    exercise.description
            )
        }

        VitaCard {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceLarge
                    )
            ) {

                Text(
                    text = "Información del ejercicio",

                    style =
                        MaterialTheme.typography.titleLarge,

                    color =
                        MaterialTheme.colorScheme.onSurface
                )

                InformationSection(

                    title = "Materiales",

                    content =
                        exercise.equipmentLabel
                )

                HorizontalDivider(
                    color =
                        MaterialTheme.colorScheme.outlineVariant
                )

                InformationSection(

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
            }
        }

        Surface(
            modifier =
                Modifier.fillMaxWidth(),

            color =
                MaterialTheme.colorScheme.secondaryContainer,

            shape =
                RoundedCornerShape(
                    VitaDimensions.radiusExtraLarge
                )
        ) {

            Column(
                modifier =
                    Modifier.padding(
                        VitaDimensions.spaceLarge
                    ),

                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
            ) {

                Text(
                    text = "Seguridad y bienestar",

                    style =
                        MaterialTheme.typography.titleMedium,

                    color =
                        MaterialTheme.colorScheme.onSecondaryContainer
                )

                Text(
                    text =
                        exercise.safetyNote.ifBlank {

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
private fun InformationSection(

    title: String,

    content: String

) {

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