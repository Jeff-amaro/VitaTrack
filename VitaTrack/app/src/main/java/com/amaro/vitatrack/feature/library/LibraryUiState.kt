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

    val isLoading: Boolean = true,

    val error: String? = null

) {

    val totalExercises: Int
        get() = exercises.size

    val isEmpty: Boolean
        get() = !isLoading &&
                error == null &&
                exercises.isEmpty()

    val hasActiveFilters: Boolean
        get() = searchQuery.isNotEmpty() ||
                selectedCategory != null ||
                selectedEquipment != LibraryEquipmentFilter.ALL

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

                matchesSearch &&
                        matchesCategory &&
                        matchesEquipment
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