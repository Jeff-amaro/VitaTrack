package com.amaro.vitatrack.feature.bodymap

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.data.repository.BodyMapRepositoryImpl
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.domain.model.BodyMapView
import com.amaro.vitatrack.domain.model.BodyRegion
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.feature.bodymap.components.BodyMapCanvas
import com.amaro.vitatrack.feature.bodymap.components.BodyRegionInfoCard
import com.amaro.vitatrack.ui.theme.VitaTrackTheme

@Composable
fun BodyMapScreen(

    uiState: BodyMapUiState,

    onViewChange: (BodyMapView) -> Unit,

    onRegionSelected: (BodyRegion) -> Unit,

    onReset: () -> Unit,

    onRetry: () -> Unit,

    onExerciseClick: (String) -> Unit,

    modifier: Modifier = Modifier

) {

    val selectedInfo =
        uiState.selectedRegionInfo

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding =
            PaddingValues(
                VitaDimensions.screenPadding
            ),
        verticalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceLarge
            )
    ) {

        item(key = "bodymap_header") {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceExtraSmall
                    )
            ) {

                Text(
                    text = "Mapa muscular",
                    style =
                        MaterialTheme.typography.headlineLarge
                )

                Text(
                    text = "Explora las regiones del cuerpo humano.",
                    style =
                        MaterialTheme.typography.bodyLarge,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        when {

            uiState.isLoading -> {

                item(key = "bodymap_loading") {

                    VitaCard {

                        Column(
                            modifier =
                                Modifier.fillMaxWidth(),
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceMedium
                                )
                        ) {

                            CircularProgressIndicator()

                            Text(
                                text = "Cargando información anatómica..."
                            )
                        }
                    }
                }
            }

            uiState.hasError -> {

                item(key = "bodymap_error") {

                    VitaCard {

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceMedium
                                )
                        ) {

                            Text(
                                text = "No se pudo cargar el mapa",
                                style =
                                    MaterialTheme.typography.titleMedium,
                                color =
                                    MaterialTheme.colorScheme.error
                            )

                            Text(
                                text =
                                    uiState.loadError.orEmpty()
                            )

                            OutlinedButton(
                                modifier =
                                    Modifier.fillMaxWidth(),
                                onClick = onRetry
                            ) {

                                Text("Reintentar")
                            }
                        }
                    }
                }
            }

            uiState.isEmpty -> {

                item(key = "bodymap_empty") {

                    VitaCard {

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceMedium
                                )
                        ) {

                            Text(
                                text = "Sin regiones disponibles",
                                style =
                                    MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "No hay información para esta vista."
                            )

                            OutlinedButton(
                                modifier =
                                    Modifier.fillMaxWidth(),
                                onClick = onReset
                            ) {

                                Text("Restablecer")
                            }
                        }
                    }
                }
            }

            else -> {

                item(key = "bodymap_interactive") {

                    BodyMapContentCard(

                        uiState = uiState,

                        onViewChange =
                            onViewChange,

                        onRegionSelected =
                            onRegionSelected,

                        onReset = onReset
                    )
                }

                selectedInfo?.let { info ->

                    item(key = "bodymap_information") {

                        BodyRegionInfoCard(
                            info = info
                        )
                    }

                    item(key = "bodymap_references") {

                        RelatedExercisesCard(

                            exercises =
                                uiState.relatedExercises,

                            onExerciseClick =
                                onExerciseClick
                        )
                    }
                }
            }
        }

        item(key = "bodymap_notice") {

            Text(
                text = "Esquema anatómico simplificado con fines educativos. No representa mediciones corporales ni una evaluación médica.",
                style =
                    MaterialTheme.typography.bodySmall,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BodyMapContentCard(

    uiState: BodyMapUiState,

    onViewChange: (BodyMapView) -> Unit,

    onRegionSelected: (BodyRegion) -> Unit,

    onReset: () -> Unit

) {

    VitaCard {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
        ) {

            Text(
                text = "Vista anatómica",
                style =
                    MaterialTheme.typography.titleMedium
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(
                        rememberScrollState()
                    ),
                horizontalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
            ) {

                BodyMapView.entries.forEach { view ->

                    FilterChip(
                        selected =
                            uiState.isViewSelected(view),
                        onClick = {

                            onViewChange(view)
                        },
                        label = {

                            Text(view.label)
                        }
                    )
                }
            }

            Box(
                modifier =
                    Modifier.fillMaxWidth(),
                contentAlignment =
                    Alignment.Center
            ) {

                BodyMapCanvas(

                    view =
                        uiState.selectedView,

                    selectedRegion =
                        uiState.selectedRegion,

                    availableRegions =
                        uiState.availableRegions
                            .map { it.region }
                            .toSet(),

                    onRegionSelected =
                        onRegionSelected,

                    modifier = Modifier
                        .widthIn(max = 250.dp)
                )
            }

            Text(
                text = "Toca una región del mapa o selecciónala en la lista.",
                style =
                    MaterialTheme.typography.bodySmall,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(
                color =
                    MaterialTheme.colorScheme.outlineVariant
            )

            Text(
                text = "Regiones corporales",
                style =
                    MaterialTheme.typography.titleMedium
            )

            uiState.availableRegions
                .chunked(2)
                .forEach { rowRegions ->

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceSmall
                            )
                    ) {

                        rowRegions.forEach { info ->

                            FilterChip(
                                modifier =
                                    Modifier.weight(1f),
                                selected =
                                    uiState.isRegionSelected(
                                        info.region
                                    ),
                                onClick = {

                                    onRegionSelected(
                                        info.region
                                    )
                                },
                                label = {

                                    Text(info.title)
                                }
                            )
                        }

                        if (rowRegions.size == 1) {

                            Spacer(
                                modifier =
                                    Modifier.weight(1f)
                            )
                        }
                    }
                }

            OutlinedButton(
                modifier =
                    Modifier.fillMaxWidth(),
                onClick = onReset
            ) {

                Text("Restablecer selección")
            }
        }
    }
}

@Composable
private fun RelatedExercisesCard(

    exercises: List<Exercise>,

    onExerciseClick: (String) -> Unit

) {

    VitaCard {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
        ) {

            Text(
                text = "Referencias de la biblioteca",
                style =
                    MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Consulta las fichas del catálogo relacionadas con esta región.",
                style =
                    MaterialTheme.typography.bodySmall,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (exercises.isEmpty()) {

                Text(
                    text = "No hay referencias disponibles.",
                    style =
                        MaterialTheme.typography.bodyMedium
                )

            } else {

                exercises.forEachIndexed { index, exercise ->

                    if (index > 0) {

                        HorizontalDivider(
                            color =
                                MaterialTheme.colorScheme.outlineVariant
                        )
                    }

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceExtraSmall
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

                        TextButton(
                            onClick = {

                                onExerciseClick(
                                    exercise.id
                                )
                            }
                        ) {

                            Text("Consultar ficha")
                        }
                    }
                }
            }
        }
    }
}

@Preview(
    name = "Mapa muscular - Claro",
    showBackground = true,
    widthDp = 390,
    heightDp = 1500
)
@Composable
private fun BodyMapLightPreview() {

    BodyMapPreview(
        darkTheme = false
    )
}

@Preview(
    name = "Mapa muscular - Oscuro",
    showBackground = true,
    widthDp = 390,
    heightDp = 1500
)
@Composable
private fun BodyMapDarkPreview() {

    BodyMapPreview(
        darkTheme = true
    )
}

@Composable
private fun BodyMapPreview(
    darkTheme: Boolean
) {

    val repository = remember {

        BodyMapRepositoryImpl(
            ExerciseRepositoryImpl()
        )
    }

    val regions = remember {

        repository.getAll()
    }

    var selectedView by remember {

        mutableStateOf(
            BodyMapView.FRONT
        )
    }

    var selectedRegion by remember {

        mutableStateOf(
            BodyRegion.SHOULDERS
        )
    }

    val relatedExercises = remember(
        selectedRegion
    ) {

        repository.getRelatedExercises(
            selectedRegion
        )
    }

    VitaTrackTheme(
        darkTheme = darkTheme
    ) {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color =
                MaterialTheme.colorScheme.background
        ) {

            BodyMapScreen(

                uiState = BodyMapUiState(

                    regions = regions,

                    selectedView =
                        selectedView,

                    selectedRegion =
                        selectedRegion,

                    relatedExercises =
                        relatedExercises,

                    isLoading = false
                ),

                onViewChange = { view ->

                    selectedView = view

                    val available =
                        regions.filter {

                            it.isVisibleIn(view)
                        }

                    if (
                        available.none {

                            it.region ==
                                    selectedRegion
                        }
                    ) {

                        selectedRegion =
                            BodyRegion.FULL_BODY
                    }
                },

                onRegionSelected = { region ->

                    selectedRegion = region
                },

                onReset = {

                    selectedView =
                        BodyMapView.FRONT

                    selectedRegion =
                        BodyRegion.SHOULDERS
                },

                onRetry = {},

                onExerciseClick = {}
            )
        }
    }
}