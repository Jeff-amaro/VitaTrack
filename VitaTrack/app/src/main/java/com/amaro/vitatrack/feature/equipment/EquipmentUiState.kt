package com.amaro.vitatrack.feature.equipment

import com.amaro.vitatrack.domain.model.EquipmentCategory
import com.amaro.vitatrack.domain.model.EquipmentInfo
import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.model.ExerciseEquipment
import java.text.Normalizer
import java.util.Locale

data class EquipmentUiState(

    val materials: List<EquipmentInfo> =
        emptyList(),

    val exercisesByEquipment:
    Map<ExerciseEquipment, List<Exercise>> =
        emptyMap(),

    val exercisesWithoutEquipment:
    List<Exercise> = emptyList(),

    val searchQuery: String = "",

    val selectedCategory:
    EquipmentCategory? = null,

    val selectedEquipment:
    ExerciseEquipment? = null,

    val showWithoutEquipment:
    Boolean = false,

    val isLoading: Boolean = true,

    val loadError: String? = null

) {

    val isReady: Boolean
        get() = !isLoading &&
                loadError == null

    val hasError: Boolean
        get() = loadError != null

    val canRetry: Boolean
        get() = !isLoading &&
                hasError

    val totalMaterials: Int
        get() = materials.size

    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() ||
                selectedCategory != null

    val filteredMaterials: List<EquipmentInfo>
        get() {

            if (!isReady) {

                return emptyList()
            }

            val query =
                normalizeText(
                    searchQuery
                ).trim()

            return materials.filter { info ->

                val matchesSearch =
                    normalizeText(info.title)
                        .contains(query)

                val matchesCategory =
                    selectedCategory == null ||
                            info.category ==
                            selectedCategory

                matchesSearch &&
                        matchesCategory
            }
        }

    val filteredCount: Int
        get() = filteredMaterials.size

    val isEmpty: Boolean
        get() = isReady &&
                materials.isEmpty()

    val isFilterEmpty: Boolean
        get() = isReady &&
                materials.isNotEmpty() &&
                filteredMaterials.isEmpty()

    val selectedEquipmentInfo: EquipmentInfo?
        get() {

            if (!isReady) {

                return null
            }

            return materials.firstOrNull {

                it.equipment ==
                        selectedEquipment
            }
        }

    val isDetailOpen: Boolean
        get() = selectedEquipmentInfo != null

    val isWithoutEquipmentOpen: Boolean
        get() = isReady &&
                showWithoutEquipment

    val relatedExercises: List<Exercise>
        get() {

            if (!isReady) {

                return emptyList()
            }

            if (showWithoutEquipment) {

                return exercisesWithoutEquipment
            }

            val equipment =
                selectedEquipmentInfo?.equipment
                    ?: return emptyList()

            return exercisesByEquipment[
                equipment
            ].orEmpty()
        }

    val relatedExerciseCount: Int
        get() = relatedExercises.size

    val withoutEquipmentCount: Int
        get() = if (isReady) {

            exercisesWithoutEquipment.size

        } else {

            0
        }

    val hasRelatedExercises: Boolean
        get() = relatedExercises.isNotEmpty()

    val isRelatedExercisesEmpty: Boolean
        get() = isReady &&
                (
                        isDetailOpen ||
                                isWithoutEquipmentOpen
                        ) &&
                relatedExercises.isEmpty()

    fun isCategorySelected(
        category: EquipmentCategory?
    ): Boolean {

        return selectedCategory ==
                category
    }

    fun getRelatedCount(
        equipment: ExerciseEquipment
    ): Int {

        if (!isReady) {

            return 0
        }

        return exercisesByEquipment[
            equipment
        ].orEmpty().size
    }

    fun findRelatedExercise(
        exerciseId: String
    ): Exercise? {

        return relatedExercises.firstOrNull {

            it.id == exerciseId
        }
    }

    private fun normalizeText(
        value: String
    ): String {

        return Normalizer.normalize(

            value,

            Normalizer.Form.NFD

        ).replace(

            Regex("\\p{M}+"),

            ""

        ).lowercase(
            Locale.ROOT
        )
    }
}