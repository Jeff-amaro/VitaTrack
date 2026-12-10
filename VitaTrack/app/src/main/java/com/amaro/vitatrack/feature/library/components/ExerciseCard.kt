package com.amaro.vitatrack.feature.library.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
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
        modifier = modifier
    ) {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        onClickLabel =
                            "Ver detalles de ${exercise.name}",
                        role = Role.Button,
                        onClick = onClick
                    ),
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceMedium
                    )
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceMedium
                        ),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    ExerciseCategoryIcon(
                        category = exercise.category
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceExtraSmall
                            )
                    ) {

                        Text(
                            text = exercise.category.label,
                            style =
                                MaterialTheme.typography.labelMedium,
                            color =
                                MaterialTheme.colorScheme.primary
                        )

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
                    }
                }

                Text(
                    text = exercise.description,
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(
                color =
                    MaterialTheme.colorScheme.outlineVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                TextButton(
                    onClick = onClick
                ) {

                    Text(
                        text = "Ver detalles",
                        style =
                            MaterialTheme.typography.labelLarge
                    )
                }

                ExerciseFavoriteButton(
                    isFavorite = isFavorite,
                    enabled = favoriteEnabled,
                    onClick = onFavoriteClick
                )
            }
        }
    }
}