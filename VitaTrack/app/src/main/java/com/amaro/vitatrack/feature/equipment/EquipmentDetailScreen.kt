package com.amaro.vitatrack.feature.equipment

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.domain.model.EquipmentInfo
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.feature.equipment.components.EquipmentIcon

@Composable
fun EquipmentDetailScreen(
    info: EquipmentInfo?,
    relatedExercises: List<Exercise>,
    onBack: () -> Unit,
    onExerciseClick: (String) -> Unit,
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

        item(key = "equipment_back") {

            TextButton(
                onClick = onBack
            ) {

                Text("← Volver a materiales")
            }
        }

        item(key = "equipment_header") {

            if (info != null) {

                VitaCard {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceLarge
                            )
                    ) {

                        EquipmentIcon(
                            equipment = info.equipment,
                            modifier = Modifier.size(88.dp)
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceSmall
                                )
                        ) {

                            Text(
                                text = "Ficha de material",
                                style =
                                    MaterialTheme.typography.labelMedium,
                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = info.title,
                                style =
                                    MaterialTheme.typography.headlineSmall
                            )

                            Text(
                                text = info.categoryLabel,
                                color =
                                    MaterialTheme.colorScheme.primary,
                                style =
                                    MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

            } else {

                VitaCard {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceSmall
                            )
                    ) {

                        Text(
                            text = "Sin equipamiento",
                            style =
                                MaterialTheme.typography.headlineSmall
                        )

                        Text(
                            text = "Fichas de la biblioteca que no tienen materiales asociados.",
                            style =
                                MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        if (info != null) {

            item(key = "equipment_description") {

                VitaCard {

                    EquipmentInformation(
                        title = "Descripción",
                        description = info.description
                    )
                }
            }

            item(key = "equipment_characteristics") {

                VitaCard {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceMedium
                            )
                    ) {

                        Text(
                            text = "Características",
                            style =
                                MaterialTheme.typography.titleLarge
                        )

                        info.characteristics.forEach { value ->

                            Text(
                                text = "• $value",
                                style =
                                    MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            item(key = "equipment_safety") {

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(
                        VitaDimensions.radiusExtraLarge
                    ),
                    color =
                        MaterialTheme.colorScheme.secondaryContainer,
                    contentColor =
                        MaterialTheme.colorScheme.onSecondaryContainer
                ) {

                    Column(
                        modifier = Modifier.padding(
                            VitaDimensions.spaceLarge
                        )
                    ) {

                        EquipmentInformation(
                            title = "Seguridad",
                            description = info.safetyNote
                        )
                    }
                }
            }

            item(key = "equipment_care") {

                VitaCard {

                    EquipmentInformation(
                        title = "Cuidado y mantenimiento",
                        description = info.careNote
                    )
                }
            }
        }

        item(key = "equipment_references_header") {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
            ) {

                Text(
                    text = "Referencias de la biblioteca",
                    style =
                        MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "${relatedExercises.size} fichas relacionadas",
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (relatedExercises.isEmpty()) {

            item(key = "equipment_empty_references") {

                VitaCard {

                    Text(
                        text = "No hay fichas relacionadas actualmente.",
                        style =
                            MaterialTheme.typography.bodyMedium
                    )
                }
            }

        } else {

            items(
                items = relatedExercises,
                key = { exercise ->
                    "equipment_reference_${exercise.id}"
                }
            ) { exercise ->

                VitaCard(
                    modifier = Modifier
                        .clip(
                            RoundedCornerShape(
                                VitaDimensions.radiusExtraLarge
                            )
                        )
                        .clickable {

                            onExerciseClick(
                                exercise.id
                            )
                        }
                ) {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceSmall
                            )
                    ) {

                        Text(
                            text = exercise.name,
                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = exercise.category.label,
                            style =
                                MaterialTheme.typography.bodySmall,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = "Consultar ficha →",
                            style =
                                MaterialTheme.typography.labelLarge,
                            color =
                                MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        item(key = "equipment_notice") {

            Text(
                text = "Información educativa del catálogo. No es necesario adquirir materiales para utilizar VitaTrack.",
                style =
                    MaterialTheme.typography.bodySmall,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EquipmentInformation(
    title: String,
    description: String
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
                MaterialTheme.typography.titleMedium
        )

        Text(
            text = description,
            style =
                MaterialTheme.typography.bodyMedium
        )
    }
}