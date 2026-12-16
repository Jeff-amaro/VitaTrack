package com.amaro.vitatrack.feature.equipment

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaTextField
import com.amaro.vitatrack.data.repository.EquipmentRepositoryImpl
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.domain.model.EquipmentCategory
import com.amaro.vitatrack.domain.model.EquipmentInfo
import com.amaro.vitatrack.domain.model.ExerciseMaterial
import com.amaro.vitatrack.feature.equipment.components.EquipmentIcon
import com.amaro.vitatrack.ui.theme.VitaTrackTheme

@Composable
fun EquipmentScreen(
    uiState: EquipmentUiState,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (EquipmentCategory?) -> Unit,
    onClearFilters: () -> Unit,
    onEquipmentClick: (ExerciseMaterial) -> Unit,
    onWithoutEquipmentClick: () -> Unit,
    onCloseDetail: () -> Unit,
    onRetry: () -> Unit,
    onExerciseClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    val listState =
        rememberLazyListState()

    val selectedInfo =
        uiState.selectedEquipmentInfo

    val detailOpen =
        uiState.isDetailOpen ||
                uiState.isWithoutEquipmentOpen

    BackHandler(
        enabled = detailOpen,
        onBack = onCloseDetail
    )

    if (detailOpen) {

        key(
            uiState.selectedEquipment,
            uiState.isWithoutEquipmentOpen
        ) {

            EquipmentDetailScreen(
                info = selectedInfo,
                relatedExercises =
                    uiState.relatedExercises,
                onBack = onCloseDetail,
                onExerciseClick = onExerciseClick,
                modifier = modifier
            )
        }

    } else {

        LazyColumn(
            state = listState,
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                VitaDimensions.screenPadding
            ),
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceLarge
                )
        ) {

            item(key = "equipment_title") {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceExtraSmall
                        )
                ) {

                    Text(
                        text = "Materiales y equipamiento",
                        style =
                            MaterialTheme.typography.headlineLarge
                    )

                    Text(
                        text = "Consulta los materiales del catálogo y sus características.",
                        style =
                            MaterialTheme.typography.bodyLarge,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when {

                uiState.isLoading -> {

                    item(key = "equipment_loading") {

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
                                    text = "Cargando materiales..."
                                )
                            }
                        }
                    }
                }

                uiState.hasError -> {

                    item(key = "equipment_error") {

                        VitaCard {

                            Column(
                                verticalArrangement =
                                    Arrangement.spacedBy(
                                        VitaDimensions.spaceMedium
                                    )
                            ) {

                                Text(
                                    text = "No se pudo cargar el catálogo",
                                    style =
                                        MaterialTheme.typography.titleMedium,
                                    color =
                                        MaterialTheme.colorScheme.error
                                )

                                Text(
                                    text =
                                        uiState.loadError.orEmpty()
                                )

                                VitaOutlinedButton(
                                    text = "Reintentar",
                                    onClick = onRetry
                                )
                            }
                        }
                    }
                }

                else -> {

                    item(key = "equipment_filters") {

                        EquipmentFilters(
                            uiState = uiState,
                            onSearchChange = onSearchChange,
                            onCategoryChange = onCategoryChange,
                            onClearFilters = onClearFilters
                        )
                    }

                    item(key = "equipment_count") {

                        Text(
                            text = "${uiState.filteredCount} de ${uiState.totalMaterials} materiales",
                            style =
                                MaterialTheme.typography.labelLarge,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    when {

                        uiState.isEmpty -> {

                            item(key = "equipment_empty") {

                                VitaCard {

                                    Text(
                                        text = "No hay materiales disponibles."
                                    )
                                }
                            }
                        }

                        uiState.isFilterEmpty -> {

                            item(key = "equipment_filter_empty") {

                                VitaCard {

                                    Column(
                                        verticalArrangement =
                                            Arrangement.spacedBy(
                                                VitaDimensions.spaceMedium
                                            )
                                    ) {

                                        Text(
                                            text = "No se encontraron materiales",
                                            style =
                                                MaterialTheme.typography.titleMedium
                                        )

                                        Text(
                                            text = "Prueba otra búsqueda o categoría."
                                        )

                                        VitaOutlinedButton(
                                            text = "Limpiar filtros",
                                            onClick = onClearFilters
                                        )
                                    }
                                }
                            }
                        }

                        else -> {

                            items(
                                items =
                                    uiState.filteredMaterials,
                                key = { info ->
                                    info.equipment.name
                                }
                            ) { info ->

                                EquipmentListCard(
                                    info = info,
                                    relatedCount =
                                        uiState.getRelatedCount(
                                            info.equipment
                                        ),
                                    onClick = {

                                        onEquipmentClick(
                                            info.equipment
                                        )
                                    }
                                )
                            }
                        }
                    }

                    item(key = "without_equipment") {

                        VitaCard(
                            modifier = Modifier
                                .clip(
                                    RoundedCornerShape(
                                        VitaDimensions.radiusExtraLarge
                                    )
                                )
                                .clickable(
                                    onClick =
                                        onWithoutEquipmentClick
                                )
                        ) {

                            Column(
                                verticalArrangement =
                                    Arrangement.spacedBy(
                                        VitaDimensions.spaceSmall
                                    )
                            ) {

                                Text(
                                    text = "Sin equipamiento",
                                    style =
                                        MaterialTheme.typography.titleLarge
                                )

                                Text(
                                    text = "${uiState.withoutEquipmentCount} fichas de la biblioteca",
                                    color =
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = "Consultar fichas →",
                                    style =
                                        MaterialTheme.typography.labelLarge,
                                    color =
                                        MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EquipmentFilters(
    uiState: EquipmentUiState,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (EquipmentCategory?) -> Unit,
    onClearFilters: () -> Unit
) {

    Column(
        verticalArrangement =
            Arrangement.spacedBy(
                VitaDimensions.spaceMedium
            )
    ) {

        VitaTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchChange,
            label = "Buscar material",
            placeholder = "Nombre del material"
        )

        Text(
            text = "Categorías",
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

            FilterChip(
                selected =
                    uiState.isCategorySelected(null),
                onClick = {

                    onCategoryChange(null)
                },
                label = {

                    Text("Todos")
                }
            )

            EquipmentCategory.entries.forEach { category ->

                FilterChip(
                    selected =
                        uiState.isCategorySelected(
                            category
                        ),
                    onClick = {

                        onCategoryChange(category)
                    },
                    label = {

                        Text(category.label)
                    }
                )
            }
        }

        if (uiState.hasActiveFilters) {

            TextButton(
                onClick = onClearFilters
            ) {

                Text("Restablecer filtros")
            }
        }
    }
}

@Composable
private fun EquipmentListCard(
    info: EquipmentInfo,
    relatedCount: Int,
    onClick: () -> Unit
) {

    VitaCard(
        modifier = Modifier
            .clip(
                RoundedCornerShape(
                    VitaDimensions.radiusExtraLarge
                )
            )
            .clickable(
                onClick = onClick
            )
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment =
                Alignment.CenterVertically,
            horizontalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceLarge
                )
        ) {

            EquipmentIcon(
                equipment = info.equipment
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceExtraSmall
                    )
            ) {

                Text(
                    text = info.title,
                    style =
                        MaterialTheme.typography.titleMedium
                )

                Text(
                    text = info.categoryLabel,
                    style =
                        MaterialTheme.typography.bodySmall,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "$relatedCount referencias",
                    style =
                        MaterialTheme.typography.labelMedium,
                    color =
                        MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "›",
                style =
                    MaterialTheme.typography.headlineSmall,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(
    name = "Materiales - Claro",
    showBackground = true,
    widthDp = 390,
    heightDp = 1000
)
@Composable
private fun EquipmentLightPreview() {

    EquipmentPreview(
        darkTheme = false
    )
}

@Preview(
    name = "Materiales - Oscuro",
    showBackground = true,
    widthDp = 390,
    heightDp = 1000
)
@Composable
private fun EquipmentDarkPreview() {

    EquipmentPreview(
        darkTheme = true
    )
}

@Preview(
    name = "Detalle de material",
    showBackground = true,
    widthDp = 390,
    heightDp = 1100
)
@Composable
private fun EquipmentDetailPreview() {

    EquipmentPreview(
        darkTheme = false,
        initialEquipment =
            ExerciseMaterial.DUMBBELLS
    )
}

@Composable
private fun EquipmentPreview(
    darkTheme: Boolean,
    initialEquipment: ExerciseMaterial? = null
) {

    val repository = remember {

        EquipmentRepositoryImpl(
            ExerciseRepositoryImpl()
        )
    }

    var state by remember {

        val materials =
            repository.getAll()

        mutableStateOf(

            EquipmentUiState(

                materials = materials,

                exercisesByEquipment =
                    materials.associate { info ->

                        info.equipment to
                                repository.getRelatedExercises(
                                    info.equipment
                                )
                    },

                exercisesWithoutEquipment =
                    repository
                        .getExercisesWithoutEquipment(),

                selectedEquipment =
                    initialEquipment,

                isLoading = false
            )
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

            EquipmentScreen(

                uiState = state,

                onSearchChange = { query ->

                    state = state.copy(
                        searchQuery = query
                    )
                },

                onCategoryChange = { category ->

                    state = state.copy(
                        selectedCategory = category
                    )
                },

                onClearFilters = {

                    state = state.copy(
                        searchQuery = "",
                        selectedCategory = null
                    )
                },

                onEquipmentClick = { equipment ->

                    state = state.copy(
                        selectedEquipment = equipment,
                        showWithoutEquipment = false
                    )
                },

                onWithoutEquipmentClick = {

                    state = state.copy(
                        selectedEquipment = null,
                        showWithoutEquipment = true
                    )
                },

                onCloseDetail = {

                    state = state.copy(
                        selectedEquipment = null,
                        showWithoutEquipment = false
                    )
                },

                onRetry = {},

                onExerciseClick = {}
            )
        }
    }
}