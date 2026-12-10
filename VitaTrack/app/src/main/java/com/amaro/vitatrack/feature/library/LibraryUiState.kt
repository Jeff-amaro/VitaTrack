package com.amaro.vitatrack.feature.library

import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.model.ExerciseCategory
import com.amaro.vitatrack.domain.model.ExerciseEquipment
import java.text.Normalizer
import java.util.Locale

enum class LibraryEquipmentFilter(
    val label: String,
    val equipment: ExerciseEquipment? = null
) {

    ALL("Todos los materiales"),

    NONE("Sin equipo"),

    WALL("Pared", ExerciseEquipment.WALL),

    CHAIR("Silla estable", ExerciseEquipment.CHAIR),

    MAT("Colchoneta", ExerciseEquipment.MAT)
}

data class LibraryUiState(

    val exercises: List<Exercise> = emptyList(),

    val searchQuery: String = "",

    val selectedCategory: ExerciseCategory? = null,

    val selectedEquipment: LibraryEquipmentFilter =
        LibraryEquipmentFilter.ALL,

    val favoriteIds: Set<String> = emptySet(),

    val showOnlyFavorites: Boolean = false,

    val favoritesLoading: Boolean = true,

    val isUpdatingFavorite: Boolean = false,

    val favoritesReadError: String? = null,

    val favoriteSaveError: String? = null,

    val isLoading: Boolean = true,

    val error: String? = null

) {

    val totalExercises: Int
        get() = exercises.size

    val favoriteCount: Int
        get() = exercises.count {
            it.id in favoriteIds
        }

    val canUpdateFavorites: Boolean
        get() = !favoritesLoading &&
                !isUpdatingFavorite &&
                favoritesReadError == null

    val isEmpty: Boolean
        get() = !isLoading &&
                error == null &&
                exercises.isEmpty()

    val hasActiveFilters: Boolean
        get() = searchQuery.isNotEmpty() ||
                selectedCategory != null ||
                selectedEquipment != LibraryEquipmentFilter.ALL ||
                showOnlyFavorites

    fun isFavorite(exerciseId: String): Boolean {

        return exerciseId in favoriteIds
    }

    val filteredExercises: List<Exercise>
        get() {

            val query = normalizeText(
                searchQuery
            ).trim()

            return exercises.filter { exercise ->

                val matchesSearch =
                    normalizeText(exercise.name)
                        .contains(query)

                val matchesCategory =
                    selectedCategory == null ||
                            exercise.category == selectedCategory

                val matchesEquipment =
                    when (selectedEquipment) {

                        LibraryEquipmentFilter.ALL ->
                            true

                        LibraryEquipmentFilter.NONE ->
                            exercise.equipment.isEmpty()

                        else ->
                            selectedEquipment.equipment?.let {
                                it in exercise.equipment
                            } ?: false
                    }

                val matchesFavorites =
                    !showOnlyFavorites ||
                            exercise.id in favoriteIds

                matchesSearch &&
                        matchesCategory &&
                        matchesEquipment &&
                        matchesFavorites
            }
        }

    val filteredCount: Int
        get() = filteredExercises.size

    private fun normalizeText(
        value: String
    ): String {

        return Normalizer.normalize(
            value,
            Normalizer.Form.NFD
        ).replace(
            Regex("\\p{M}+"),
            ""
        ).lowercase(Locale.ROOT)
    }
}