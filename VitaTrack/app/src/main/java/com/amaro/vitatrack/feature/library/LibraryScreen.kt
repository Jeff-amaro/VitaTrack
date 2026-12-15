package com.amaro.vitatrack.feature.library

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.amaro.vitatrack.core.designsystem.VitaDimensions
import com.amaro.vitatrack.core.designsystem.components.VitaCard
import com.amaro.vitatrack.core.designsystem.components.VitaChip
import com.amaro.vitatrack.core.designsystem.components.VitaOutlinedButton
import com.amaro.vitatrack.core.designsystem.components.VitaScreenHeader
import com.amaro.vitatrack.core.designsystem.components.VitaSectionHeader
import com.amaro.vitatrack.core.designsystem.components.VitaTextField
import com.amaro.vitatrack.core.designsystem.icons.VitaIcon
import com.amaro.vitatrack.core.designsystem.icons.VitaIcons
import com.amaro.vitatrack.data.local.catalog.ExerciseCatalog
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.model.ExerciseCategory
import com.amaro.vitatrack.feature.library.components.ExerciseCard
import com.amaro.vitatrack.ui.theme.VitaTheme
import com.amaro.vitatrack.ui.theme.VitaTrackTheme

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
    modifier: Modifier = Modifier,
    selectedSection: String = "library",
    onOpenSection: (String) -> Unit = {}
) {
    val colors = VitaTheme.colors
    val filteredExercises = uiState.filteredExercises

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = VitaDimensions.screenPadding,
            end = VitaDimensions.screenPadding,
            top = VitaDimensions.spaceExtraLarge,
            bottom = VitaDimensions.spaceHuge
        ),
        verticalArrangement = Arrangement.spacedBy(VitaDimensions.spaceLarge)
    ) {
        item(key = "training_header") {
            TrainingHomeHeader(
                selectedSection = selectedSection,
                onOpenSection = onOpenSection
            )
        }

        item(key = "library_title") {
            VitaSectionHeader(title = "Biblioteca de ejercicios")
        }

        item(key = "search") {
            VitaTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                label = "Buscar ejercicio",
                placeholder = "Nombre del ejercicio"
            )
        }

        item(key = "chips") {
            Column(
                verticalArrangement = Arrangement.spacedBy(VitaDimensions.spaceSmall)
            ) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(VitaDimensions.spaceSmall)
                ) {
                    item(key = "all") {
                        VitaChip(
                            text = "Todos",
                            selected = uiState.selectedCategory == null &&
                                !uiState.showOnlyFavorites,
                            onClick = {
                                onFavoritesFilterChange(false)
                                onClearFilters()
                            }
                        )
                    }
                    items(
                        items = ExerciseCategory.entries,
                        key = { category -> category.name }
                    ) { category ->
                        VitaChip(
                            text = category.label,
                            selected = uiState.selectedCategory == category,
                            onClick = {
                                onFavoritesFilterChange(false)
                                onCategoryChange(
                                    if (uiState.selectedCategory == category) null else category
                                )
                            }
                        )
                    }
                    item(key = "favorites") {
                        VitaChip(
                            text = "Mis favoritos",
                            selected = uiState.showOnlyFavorites,
                            onClick = {
                                onFavoritesFilterChange(!uiState.showOnlyFavorites)
                            }
                        )
                    }
                }

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(VitaDimensions.spaceSmall)
                ) {
                    items(
                        items = LibraryEquipmentFilter.entries,
                        key = { filter -> filter.name }
                    ) { filter ->
                        VitaChip(
                            text = filter.label,
                            selected = uiState.selectedEquipment == filter,
                            onClick = {
                                onEquipmentChange(filter)
                            }
                        )
                    }
                }
            }
        }

        if (uiState.favoritesLoading ||
            uiState.favoritesReadError != null ||
            uiState.favoriteSaveError != null
        ) {
            item(key = "favorite_status") {
                FavoriteStatus(
                    uiState = uiState,
                    onRetry = onRetryFavorites
                )
            }
        }

        when {
            uiState.isLoading -> {
                item(key = "loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(VitaDimensions.spaceExtraLarge),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = colors.blue)
                    }
                }
            }

            uiState.error != null -> {
                item(key = "error") {
                    VitaCard {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(VitaDimensions.spaceMedium)
                        ) {
                            Text(
                                text = "No pudimos cargar la biblioteca",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.error
                            )
                            Text(
                                text = uiState.error,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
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
                item(key = "empty_catalog") {
                    VitaCard {
                        Text(
                            text = "No hay ejercicios disponibles",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                    }
                }
            }

            else -> {
                item(key = "count") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(VitaDimensions.spaceSmall),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (uiState.showOnlyFavorites) "Mis favoritos" else "Explorar ejercicios",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (uiState.hasActiveFilters) {
                                "${filteredExercises.size} de ${uiState.totalExercises}"
                            } else {
                                "${uiState.totalExercises} disponibles"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary
                        )
                    }
                }

                if (filteredExercises.isEmpty()) {
                    item(key = "empty_results") {
                        val noFavorites =
                            uiState.showOnlyFavorites && uiState.favoriteCount == 0
                        VitaCard {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(VitaDimensions.spaceMedium)
                            ) {
                                Text(
                                    text = if (noFavorites) {
                                        "Aún no tienes favoritos"
                                    } else {
                                        "No se encontraron ejercicios"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = if (noFavorites) {
                                        "Guarda los ejercicios que quieras consultar después."
                                    } else {
                                        "Prueba con otro nombre o cambia los filtros."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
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
                            isFavorite = uiState.isFavorite(exercise.id),
                            favoriteEnabled = uiState.canUpdateFavorites,
                            onFavoriteClick = { onFavoriteClick(exercise.id) },
                            onClick = { onExerciseClick(exercise) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrainingHomeHeader(
    selectedSection: String,
    onOpenSection: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(VitaDimensions.spaceLarge)
    ) {
        VitaScreenHeader(
            title = "Entrenar",
            subtitle = "Entrenamiento en casa"
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(VitaDimensions.spaceSmall)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(VitaDimensions.spaceSmall)
            ) {
                TrainingSectionCard(
                    label = "Mis rutinas",
                    icon = VitaIcons.ListChecks,
                    selected = selectedSection == "routines",
                    onClick = { onOpenSection("routines") },
                    modifier = Modifier.weight(1f)
                )
                TrainingSectionCard(
                    label = "Sesiones",
                    icon = VitaIcons.Dumbbell,
                    selected = selectedSection == "sessions",
                    onClick = { onOpenSection("sessions") },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(VitaDimensions.spaceSmall)
            ) {
                TrainingSectionCard(
                    label = "Mapa muscular",
                    icon = VitaIcons.PersonStanding,
                    selected = selectedSection == "bodymap",
                    onClick = { onOpenSection("bodymap") },
                    modifier = Modifier.weight(1f)
                )
                TrainingSectionCard(
                    label = "Materiales",
                    icon = VitaIcons.Layers,
                    selected = selectedSection == "equipment",
                    onClick = { onOpenSection("equipment") },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TrainingSectionCard(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VitaTheme.colors
    val shape = RoundedCornerShape(14.dp)

    Surface(
        modifier = modifier
            .height(50.dp)
            .clip(shape)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab
            )
            .semantics(mergeDescendants = true) {},
        shape = shape,
        color = if (selected) colors.blueSoft else colors.card,
        border = BorderStroke(
            VitaDimensions.hairline,
            if (selected) colors.blue else colors.line
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = VitaDimensions.spaceMedium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VitaIcon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.blue,
                size = VitaDimensions.iconMedium
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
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
                style = MaterialTheme.typography.bodySmall,
                color = VitaTheme.colors.textSecondary
            )
        }

        uiState.favoritesReadError != null -> {
            VitaCard {
                Column(
                    verticalArrangement = Arrangement.spacedBy(VitaDimensions.spaceSmall)
                ) {
                    Text(
                        text = uiState.favoritesReadError,
                        color = VitaTheme.colors.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    VitaOutlinedButton(
                        text = "Reintentar favoritos",
                        enabled = !uiState.isUpdatingFavorite,
                        onClick = onRetry
                    )
                }
            }
        }
    }

    uiState.favoriteSaveError?.let { error ->
        Text(
            text = error,
            color = VitaTheme.colors.error,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Preview(name = "Entrenar claro", showBackground = true, widthDp = 390, heightDp = 900)
@Preview(
    name = "Entrenar oscuro",
    showBackground = true,
    widthDp = 390,
    heightDp = 900,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun LibraryPreview() {
    VitaTrackTheme(darkTheme = isSystemInDarkTheme()) {
        Surface(color = VitaTheme.colors.background) {
            LibraryScreen(
                uiState = LibraryUiState(
                    exercises = ExerciseCatalog.getAll().take(4),
                    isLoading = false,
                    favoritesLoading = false,
                    favoriteIds = setOf(ExerciseCatalog.getAll().first().id)
                ),
                onRetry = {},
                onSearchChange = {},
                onCategoryChange = {},
                onEquipmentChange = {},
                onClearFilters = {},
                onExerciseClick = {},
                onFavoriteClick = {},
                onFavoritesFilterChange = {},
                onRetryFavorites = {},
                listState = rememberLazyListState()
            )
        }
    }
}
