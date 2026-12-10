package com.amaro.vitatrack.feature.library.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaTextField
import com.amaro.vitatrack.domain.model.ExerciseCategory
import com.amaro.vitatrack.feature.library.LibraryEquipmentFilter
import com.amaro.vitatrack.feature.library.LibraryUiState

@Composable
fun LibraryFilters(
    uiState: LibraryUiState,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (ExerciseCategory?) -> Unit,
    onEquipmentChange: (LibraryEquipmentFilter) -> Unit,
    onClearFilters: () -> Unit
) {

    var equipmentMenuExpanded by remember {
        mutableStateOf(false)
    }

    VitaCard {

        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    VitaDimensions.spaceMedium
                )
        ) {

            VitaTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                label = "Buscar ejercicio",
                placeholder = "Ej. Movilidad"
            )

            Text(
                text = "Categorías",
                style =
                    MaterialTheme.typography.titleSmall
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    ),
                contentPadding = PaddingValues(
                    horizontal =
                        VitaDimensions.spaceExtraSmall
                )
            ) {

                item {

                    FilterChip(
                        selected =
                            uiState.selectedCategory == null,
                        onClick = {
                            onCategoryChange(null)
                        },
                        label = {
                            Text("Todos")
                        }
                    )
                }

                items(
                    items = ExerciseCategory.entries,
                    key = { category -> category.name }
                ) { category ->

                    FilterChip(
                        selected =
                            uiState.selectedCategory == category,
                        onClick = {

                            onCategoryChange(
                                if (
                                    uiState.selectedCategory ==
                                    category
                                ) {
                                    null
                                } else {
                                    category
                                }
                            )
                        },
                        label = {
                            Text(category.label)
                        }
                    )
                }
            }

            Text(
                text = "Materiales",
                style =
                    MaterialTheme.typography.titleSmall
            )

            Box(
                modifier = Modifier.fillMaxWidth()
            ) {

                VitaOutlinedButton(
                    text = uiState.selectedEquipment.label,
                    onClick = {
                        equipmentMenuExpanded = true
                    }
                )

                DropdownMenu(
                    expanded = equipmentMenuExpanded,
                    onDismissRequest = {
                        equipmentMenuExpanded = false
                    }
                ) {

                    LibraryEquipmentFilter.entries.forEach {
                            equipment ->

                        DropdownMenuItem(
                            text = {
                                Text(equipment.label)
                            },
                            onClick = {

                                onEquipmentChange(equipment)

                                equipmentMenuExpanded = false
                            }
                        )
                    }
                }
            }

            if (uiState.hasActiveFilters) {

                VitaOutlinedButton(
                    text = "Limpiar filtros",
                    onClick = onClearFilters
                )
            }
        }
    }
}