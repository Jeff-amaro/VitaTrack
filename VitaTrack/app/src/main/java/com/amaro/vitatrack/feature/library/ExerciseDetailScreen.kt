package com.amaro.vitatrack.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaHeroCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaSectionHeader
import com.amaro.vitatrack.core.designsystem.components.VitaTag
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.feature.library.components.ExerciseAnimation
import com.amaro.vitatrack.ui.theme.VitaTextStyles
import com.amaro.vitatrack.ui.theme.VitaTheme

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

    val colors = VitaTheme.colors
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

        VitaHeroCard {

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceMedium
                    ),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f),

                    verticalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceSmall
                        )
                ) {

                    Text(
                        text = "FICHA DE EJERCICIO",

                        style =
                            VitaTextStyles.overline,

                        color = colors.heroMuted
                    )

                    Text(
                        text =
                            exercise.name.uppercase(),

                        style =
                            VitaTextStyles.heroTitle,

                        color = colors.heroText
                    )

                    Text(
                        text =
                            "${exercise.category.label} · " +
                                    exercise.level.label,

                        style =
                            MaterialTheme.typography.labelMedium,

                        color = colors.heroMuted
                    )
                }

                ExerciseAnimation(
                    exercise = exercise,
                    size = 116.dp
                )
            }
        }

        VitaOutlinedButton(

            text = if (isFavorite) {

                "Quitar de favoritos"

            } else {

                "Guardar en favoritos"
            },

            enabled =
                uiState.canUpdateFavorites &&
                        uiState.exercises.any {

                            it.id == exercise.id
                        },

            onClick = onFavoriteClick
        )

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

        VitaSectionHeader(title = "Descripción")

        Text(
            text = exercise.description,

            style =
                MaterialTheme.typography.bodyLarge,

            color = colors.textSecondary
        )

        if (exercise.steps.isNotEmpty()) {

            VitaSectionHeader(title = "Pasos")

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceMedium
                    )
            ) {

                exercise.steps.forEachIndexed {
                        index, step ->

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceMedium
                            ),

                        verticalAlignment =
                            Alignment.Top
                    ) {

                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    colors.blueSoft
                                ),

                            contentAlignment =
                                Alignment.Center
                        ) {

                            Text(
                                text = "${index + 1}",

                                style =
                                    MaterialTheme.typography.labelSmall,

                                color = colors.blue
                            )
                        }

                        Text(
                            text = step,

                            modifier =
                                Modifier.weight(1f),

                            style =
                                MaterialTheme.typography.bodyLarge,

                            color = colors.textPrimary
                        )
                    }
                }
            }
        }

        VitaSectionHeader(title = "Materiales")

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                )
        ) {

            VitaTag(
                text = exercise.equipmentLabel
            )
        }

        VitaSectionHeader(
            title = "Regiones relacionadas"
        )

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                )
        ) {

            exercise.bodyRegions
                .take(4)
                .forEach { region ->

                    VitaTag(
                        text = region.label
                    )
                }
        }

        VitaSectionHeader(
            title = "Seguridad y bienestar"
        )

        VitaCard {

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceMedium
                    ),

                verticalAlignment =
                    Alignment.Top
            ) {

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(
                            RoundedCornerShape(12.dp)
                        )
                        .background(colors.blueSoft),

                    contentAlignment =
                        Alignment.Center
                ) {

                    VitaIcon(
                        imageVector = VitaIcons.Shield,
                        contentDescription = null,
                        tint = colors.blue,
                        size = 20.dp
                    )
                }

                Text(
                    text =
                        exercise.safetyNote.ifBlank {

                            "Respeta tus límites y evita continuar si aparece dolor."
                        },

                    modifier = Modifier.weight(1f),

                    style =
                        MaterialTheme.typography.bodyMedium,

                    color = colors.textPrimary
                )
            }
        }

        Text(
            text = "Contenido informativo. Adapta las actividades a tus necesidades y posibilidades.",

            style =
                MaterialTheme.typography.bodySmall,

            color = colors.textSecondary
        )
    }
}
