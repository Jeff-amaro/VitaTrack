package com.amaro.vitatrack.feature.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.model.ExerciseCategory
import com.amaro.vitatrack.feature.library.components.ExerciseCard
import com.amaro.vitatrack.feature.library.components.LibraryFilters

@Composable
fun LibraryScreen(
    uiState: LibraryUiState,
    onRetry: () -> Unit,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (ExerciseCategory?) -> Unit,
    onEquipmentChange: (LibraryEquipmentFilter) -> Unit,
    onClearFilters: () -> Unit,
    onExerciseClick: (Exercise) -> Unit,
    onFavoriteClick: (String) -> Unit,
    onFavoritesFilterChange: (Boolean) -> Unit,
    onRetryFavorites: () -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier
) {

    val filteredExercises =
        uiState.filteredExercises

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            VitaDimensions.screenPadding
        ),
        verticalArrangement = Arrangement.spacedBy(
            VitaDimensions.spaceLarge
        )
    ) {

        item {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceExtraSmall
                    )
            ) {

                Text(
                    text = "Entrenamiento",
                    style =
                        MaterialTheme.typography.headlineLarge,
                    color =
                        MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Entrenamiento en casa",
                    style =
                        MaterialTheme.typography.bodyLarge,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        VitaDimensions.spaceSmall
                    )
            ) {

                Text(
                    text = "Biblioteca de ejercicios",
                    style =
                        MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Consulta los ejercicios disponibles a tu ritmo.",
                    style =
                        MaterialTheme.typography.bodyMedium,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        when {

            uiState.isLoading -> {

                item {

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {

                        CircularProgressIndicator()
                    }
                }
            }

            uiState.error != null -> {

                item {

                    VitaCard {

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    VitaDimensions.spaceMedium
                                )
                        ) {

                            Text(
                                text = "No pudimos cargar la biblioteca",
                                style =
                                    MaterialTheme.typography.titleMedium,
                                color =
                                    MaterialTheme.colorScheme.error
                            )

                            Text(
                                text = uiState.error,
                                style =
                                    MaterialTheme.typography.bodyMedium
                            )

                            VitaOutlinedButton(
                                text = "Reintentar",
                                onClick = onRetry
                            )
                        }
                    }
                }
            }

            uiState.isEmpty -> {

                item {

                    VitaCard {

                        Text(
                            text = "No hay ejercicios disponibles",
                            style =
                                MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }

            else -> {

                item {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceSmall
                            )
                    ) {

                        FilterChip(
                            selected =
                                !uiState.showOnlyFavorites,
                            onClick = {
                                onFavoritesFilterChange(false)
                            },
                            label = {
                                Text("Todos")
                            }
                        )

                        FilterChip(
                            selected =
                                uiState.showOnlyFavorites,
                            enabled =
                                uiState.canUpdateFavorites,
                            onClick = {
                                onFavoritesFilterChange(true)
                            },
                            label = {

                                Text(
                                    "♥ Favoritos (${uiState.favoriteCount})"
                                )
                            }
                        )
                    }
                }

                if (uiState.favoritesLoading ||
                    uiState.favoritesReadError != null ||
                    uiState.favoriteSaveError != null
                ) {

                    item {

                        FavoriteStatus(
                            uiState = uiState,
                            onRetry = onRetryFavorites
                        )
                    }
                }

                item {

                    LibraryFilters(
                        uiState = uiState,
                        onSearchChange = onSearchChange,
                        onCategoryChange = onCategoryChange,
                        onEquipmentChange = onEquipmentChange,
                        onClearFilters = onClearFilters
                    )
                }

                item {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.spacedBy(
                                VitaDimensions.spaceSmall
                            ),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text = if (
                                uiState.showOnlyFavorites
                            ) {

                                "Mis favoritos"

                            } else {

                                "Explorar ejercicios"
                            },
                            modifier = Modifier.weight(1f),
                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = if (
                                uiState.hasActiveFilters
                            ) {

                                "${filteredExercises.size} de ${uiState.totalExercises}"

                            } else {

                                "${uiState.totalExercises} disponibles"
                            },
                            style =
                                MaterialTheme.typography.labelMedium,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (filteredExercises.isEmpty()) {

                    item {

                        val noFavorites =
                            uiState.showOnlyFavorites &&
                                    uiState.favoriteCount == 0

                        VitaCard {

                            Column(
                                verticalArrangement =
                                    Arrangement.spacedBy(
                                        VitaDimensions.spaceMedium
                                    )
                            ) {

                                Text(
                                    text = if (noFavorites) {

                                        "Aún no tienes favoritos"

                                    } else {

                                        "No se encontraron ejercicios"
                                    },
                                    style =
                                        MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = if (noFavorites) {

                                        "Guarda los ejercicios que quieras consultar después."

                                    } else {

                                        "Prueba con otro nombre o cambia los filtros."
                                    },
                                    style =
                                        MaterialTheme.typography.bodyMedium,
                                    color =
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                VitaOutlinedButton(
                                    text = "Mostrar todos los ejercicios",
                                    onClick = onClearFilters
                                )
                            }
                        }
                    }

                } else {

                    items(
                        items = filteredExercises,
                        key = { exercise -> exercise.id }
                    ) { exercise ->

                        ExerciseCard(
                            exercise = exercise,

                            isFavorite =
                                uiState.isFavorite(exercise.id),

                            favoriteEnabled =
                                uiState.canUpdateFavorites,

                            onFavoriteClick = {
                                onFavoriteClick(exercise.id)
                            },

                            onClick = {
                                onExerciseClick(exercise)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun FavoriteStatus(
    uiState: LibraryUiState,
    onRetry: () -> Unit
) {

    when {

        uiState.favoritesLoading -> {

            Text(
                text = "Cargando favoritos...",
                style =
                    MaterialTheme.typography.bodySmall
            )
        }

        uiState.favoritesReadError != null -> {

            VitaCard {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(
                            VitaDimensions.spaceSmall
                        )
                ) {

                    Text(
                        text = uiState.favoritesReadError,
                        color =
                            MaterialTheme.colorScheme.error,
                        style =
                            MaterialTheme.typography.bodyMedium
                    )

                    VitaOutlinedButton(
                        text = "Reintentar favoritos",
                        enabled =
                            !uiState.isUpdatingFavorite,
                        onClick = onRetry
                    )
                }
            }
        }
    }

    uiState.favoriteSaveError?.let { error ->

        Text(
            text = error,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}