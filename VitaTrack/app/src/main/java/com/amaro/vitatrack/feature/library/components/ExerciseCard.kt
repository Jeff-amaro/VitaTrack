package com.amaro.vitatrack.feature.library.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.domain.model.Exercise

@Composable
fun ExerciseCard(
    exercise: Exercise,
    modifier: Modifier = Modifier
) {

    VitaCard(
        modifier = modifier
    ) {

        Column(
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceSmall
            )
        ) {

            Row {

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
                            horizontal = VitaDimensions.spaceMedium,
                            vertical = VitaDimensions.spaceExtraSmall
                        ),
                        style =
                            MaterialTheme.typography.labelMedium,
                        color =
                            MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Text(
                text = exercise.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = exercise.equipmentLabel,
                style = MaterialTheme.typography.bodySmall,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = exercise.description,
                style = MaterialTheme.typography.bodyMedium,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}