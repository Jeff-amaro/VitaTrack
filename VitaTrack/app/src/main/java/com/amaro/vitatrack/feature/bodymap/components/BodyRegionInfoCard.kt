package com.amaro.vitatrack.feature.bodymap.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.domain.model.BodyRegionInfo

@Composable
fun BodyRegionInfoCard(

    info: BodyRegionInfo,

    modifier: Modifier = Modifier

) {

    VitaCard(modifier = modifier) {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceLarge
                )
        ) {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
            ) {

                Text(
                    text = "Información anatómica",
                    style =
                        MaterialTheme.typography.labelMedium,
                    color =
                        MaterialTheme.colorScheme.primary
                )

                Text(
                    text = info.title,
                    style =
                        MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = info.description,
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(
                color =
                    MaterialTheme.colorScheme.outlineVariant
            )

            if (info.hasMuscleInformation) {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceSmall
                        )
                ) {

                    Text(
                        text = "Principales músculos",
                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    info.muscleNames.forEach { name ->

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceSmall
                                )
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(
                                        color =
                                            MaterialTheme.colorScheme.primary,
                                        shape =
                                            CircleShape
                                    )
                            )

                            Text(
                                text = name,
                                style =
                                    MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color =
                        MaterialTheme.colorScheme.outlineVariant
                )
            }

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
            ) {

                Text(
                    text = "Función general",
                    style =
                        MaterialTheme.typography.titleMedium
                )

                Text(
                    text = info.generalFunction,
                    style =
                        MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}