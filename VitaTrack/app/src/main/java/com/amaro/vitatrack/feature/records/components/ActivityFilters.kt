package com.amaro.vitatrack.feature.records.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import com.amaro.vitatrack.domain.model.ActivityType

@Composable
fun ActivityFilters(
    searchQuery: String,
    selectedFilter: ActivityType?,
    hasActiveFilters: Boolean,
    onSearchChange: (String) -> Unit,
    onFilterChange: (ActivityType?) -> Unit,
    onClearFilters: () -> Unit,
    enabled: Boolean = true
) {

    var menuExpanded by remember {
        mutableStateOf(false)
    }

    VitaCard {

        Column(
            verticalArrangement = Arrangement.spacedBy(
                VitaDimensions.spaceMedium
            )
        ) {

            VitaTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                label = "Buscar por nombre",
                placeholder = "Buscar actividad...",
                enabled = enabled
            )

            Text(
                text = "Filtrar por tipo",
                style = MaterialTheme.typography.titleSmall
            )

            Box(
                modifier = Modifier.fillMaxWidth()
            ) {

                VitaOutlinedButton(
                    text = selectedFilter?.label
                        ?: "Todos los tipos",
                    enabled = enabled,
                    onClick = {
                        menuExpanded = true
                    }
                )

                DropdownMenu(
                    expanded = menuExpanded && enabled,
                    onDismissRequest = {
                        menuExpanded = false
                    }
                ) {

                    DropdownMenuItem(
                        text = {
                            Text("Todos los tipos")
                        },
                        onClick = {
                            onFilterChange(null)
                            menuExpanded = false
                        }
                    )

                    ActivityType.entries.forEach { type ->

                        DropdownMenuItem(
                            text = {
                                Text(type.label)
                            },
                            onClick = {
                                onFilterChange(type)
                                menuExpanded = false
                            }
                        )
                    }
                }
            }

            if (hasActiveFilters) {

                VitaOutlinedButton(
                    text = "Limpiar filtros",
                    enabled = enabled,
                    onClick = onClearFilters
                )
            }
        }
    }
}