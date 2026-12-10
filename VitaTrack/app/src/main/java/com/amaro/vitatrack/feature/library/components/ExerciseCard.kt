package com.amaro.vitatrack.feature.library.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.domain.model.Exercise

@Composable
fun ExerciseCard(
    exercise: Exercise,
    isFavorite: Boolean,
    favoriteEnabled: Boolean,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    VitaCard(
        modifier = modifier.clickable(
            onClickLabel =
                "Ver detalles de ${exercise.name}",
            role = Role.Button,
            onClick = onClick
        )
    ) {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceSmall
                )
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Surface(
                    color =
                        MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(
                        VitaDimensions.radiusSmall
                    )
                ) {

                    Text(
                        text = exercise.category.label,
                        modifier = Modifier.padding(
                            horizontal =
                                VitaDimensions.spaceMedium,
                            vertical =
                                VitaDimensions.spaceExtraSmall
                        ),
                        style =
                            MaterialTheme.typography.labelMedium,
                        color =
                            MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                TextButton(
                    onClick = onFavoriteClick,
                    enabled = favoriteEnabled
                ) {

                    Text(
                        text = if (isFavorite) {

                            "♥ Quitar"

                        } else {

                            "♡ Guardar"
                        }
                    )
                }
            }

            Text(
                text = exercise.name,
                style =
                    MaterialTheme.typography.titleMedium,
                color =
                    MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = exercise.equipmentLabel,
                style =
                    MaterialTheme.typography.bodySmall,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = exercise.description,
                style =
                    MaterialTheme.typography.bodyMedium,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(
                color =
                    MaterialTheme.colorScheme.outlineVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {

                Text(
                    text = "Ver detalles",
                    style =
                        MaterialTheme.typography.labelLarge,
                    color =
                        MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}