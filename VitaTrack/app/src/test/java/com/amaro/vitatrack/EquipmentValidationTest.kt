package com.amaro.vitatrack

import com.amaro.vitatrack.data.local.catalog.EquipmentCatalog
import com.amaro.vitatrack.data.repository.EquipmentRepositoryImpl
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.domain.model.*
import com.amaro.vitatrack.domain.repository.ExerciseRepository
import com.amaro.vitatrack.feature.equipment.EquipmentUiState
import org.junit.Assert.*
import org.junit.Test

class EquipmentValidationTest {

    private val exerciseRepository =
        ExerciseRepositoryImpl()

    private val repository =
        EquipmentRepositoryImpl(
            exerciseRepository
        )

    @Test
    fun catalog_containsAllMaterialsAndCategories() {

        val materials =
            repository.getAll()

        assertEquals(5, materials.size)

        assertEquals(
            ExerciseMaterial.entries
                .filterNot {
                    it == ExerciseMaterial.NONE
                }
                .toSet(),
            materials.map {
                it.equipment
            }.toSet()
        )

        EquipmentCategory.entries.forEach { category ->

            val filtered =
                repository.getByCategory(category)

            assertTrue(
                filtered.isNotEmpty()
            )

            assertTrue(
                filtered.all {
                    it.category == category
                }
            )
        }

        materials.forEach { info ->

            assertEquals(
                info,
                repository.getByEquipment(
                    info.equipment
                )
            )

            assertEquals(
                info.equipment.label,
                info.title
            )

            assertEquals(
                info.category.label,
                info.categoryLabel
            )

            assertTrue(
                info.characteristicCount > 0
            )
        }

        assertNull(
            repository.getByEquipment(
                ExerciseMaterial.NONE
            )
        )
    }

    @Test
    fun equipmentInfo_rejectsInvalidRequiredFields() {

        val info = requireNotNull(
            repository.getByEquipment(
                ExerciseMaterial.DUMBBELLS
            )
        )

        assertInvalid {
            info.copy(description = "")
        }

        assertInvalid {
            info.copy(safetyNote = " ")
        }

        assertInvalid {
            info.copy(careNote = "")
        }
    }

    @Test
    fun equipmentInfo_validatesCharacteristics() {

        val info = requireNotNull(
            repository.getByEquipment(
                ExerciseMaterial.DUMBBELLS
            )
        )

        assertEquals(
            4,
            info.characteristicCount
        )

        assertInvalid {

            info.copy(
                characteristics = emptyList()
            )
        }

        assertInvalid {

            info.copy(
                characteristics = listOf("")
            )
        }

        assertInvalid {

            info.copy(
                characteristics = listOf(
                    "Peso ligero y fácil de sujetar",
                    "Peso ligero y fácil de sujetar"
                )
            )
        }
    }

    @Test
    fun repository_returnsExactEquipmentRelationships() {

        val exercises =
            exerciseRepository.getAll()

        ExerciseMaterial.entries.forEach { equipment ->

            val expected =
                exercises.filter {
                    it.material == equipment
                }.map {
                    it.id
                }.toSet()

            val related =
                repository.getRelatedExercises(
                    equipment
                )

            assertEquals(
                expected,
                related.map {
                    it.id
                }.toSet()
            )

            assertEquals(
                related.size,
                repository.getRelatedExerciseCount(
                    equipment
                )
            )

            assertEquals(
                related.map {
                    it.name
                }.sorted(),
                related.map {
                    it.name
                }
            )
        }

        assertEquals(
            10,
            repository.getRelatedExerciseCount(
                ExerciseMaterial.NONE
            )
        )

        assertEquals(
            7,
            repository.getRelatedExerciseCount(
                ExerciseMaterial.DUMBBELLS
            )
        )

        assertEquals(
            4,
            repository.getRelatedExerciseCount(
                ExerciseMaterial.BARBELL
            )
        )

        assertEquals(
            2,
            repository.getRelatedExerciseCount(
                ExerciseMaterial.BANDS
            )
        )

        assertEquals(
            1,
            repository.getRelatedExerciseCount(
                ExerciseMaterial.KETTLEBELL
            )
        )

        assertEquals(
            1,
            repository.getRelatedExerciseCount(
                ExerciseMaterial.PULL_UP_BAR
            )
        )

        val withoutEquipment =
            repository.getExercisesWithoutEquipment()

        assertEquals(
            10,
            withoutEquipment.size
        )

        assertTrue(
            withoutEquipment.all {
                it.material == ExerciseMaterial.NONE &&
                        !it.requiresEquipment
            }
        )

        assertEquals(
            exercises.filter {
                it.material == ExerciseMaterial.NONE
            }.map {
                it.id
            }.toSet(),
            withoutEquipment.map {
                it.id
            }.toSet()
        )
    }

    @Test
    fun repository_removesDuplicateReferences() {

        val dumbbellExercise = requireNotNull(
            exerciseRepository.getById(
                "dumbbell_bicep_curl"
            )
        )

        val noEquipmentExercise = requireNotNull(
            exerciseRepository.getById(
                "pushups"
            )
        )

        val fakeRepository =
            object : ExerciseRepository
            by exerciseRepository {

                override fun getAll():
                        List<Exercise> {

                    return listOf(
                        dumbbellExercise,
                        dumbbellExercise,
                        noEquipmentExercise,
                        noEquipmentExercise
                    )
                }
            }

        val fakeEquipmentRepository =
            EquipmentRepositoryImpl(
                fakeRepository
            )

        assertEquals(
            listOf("dumbbell_bicep_curl"),
            fakeEquipmentRepository
                .getRelatedExercises(
                    ExerciseMaterial.DUMBBELLS
                ).map {
                    it.id
                }
        )

        assertEquals(
            listOf("pushups"),
            fakeEquipmentRepository
                .getExercisesWithoutEquipment()
                .map {
                    it.id
                }
        )
    }

    @Test
    fun uiState_combinesSearchAndCategoryFilters() {

        val state =
            createReadyState()

        assertEquals(
            5,
            state.filteredCount
        )

        assertFalse(
            state.hasActiveFilters
        )

        val search = state.copy(
            searchQuery = "  MANCUERNA  "
        )

        assertEquals(
            1,
            search.filteredCount
        )

        assertEquals(
            ExerciseMaterial.DUMBBELLS,
            search.filteredMaterials
                .first().equipment
        )

        val matching = search.copy(
            selectedCategory =
                EquipmentCategory.FREE_WEIGHT
        )

        assertEquals(
            1,
            matching.filteredCount
        )

        val incompatible = search.copy(
            selectedCategory =
                EquipmentCategory.ACCESSORY
        )

        assertTrue(
            incompatible.isFilterEmpty
        )

        assertTrue(
            incompatible.hasActiveFilters
        )

        assertFalse(
            incompatible.isEmpty
        )
    }

    @Test
    fun uiState_handlesMaterialAndReferenceDetails() {

        val state =
            createReadyState()

        val dumbbells = state.copy(
            selectedEquipment =
                ExerciseMaterial.DUMBBELLS
        )

        assertTrue(dumbbells.isDetailOpen)

        assertEquals(
            "Mancuernas",
            dumbbells.selectedEquipmentInfo?.title
        )

        assertEquals(
            7,
            dumbbells.relatedExerciseCount
        )

        assertNotNull(
            dumbbells.findRelatedExercise(
                "dumbbell_bicep_curl"
            )
        )

        assertNull(
            dumbbells.findRelatedExercise(
                "unknown"
            )
        )

        val emptyRelated = dumbbells.copy(
            exercisesByEquipment = emptyMap()
        )

        assertTrue(
            emptyRelated.isRelatedExercisesEmpty
        )

        val withoutEquipment = state.copy(
            showWithoutEquipment = true
        )

        assertTrue(
            withoutEquipment.isWithoutEquipmentOpen
        )

        assertFalse(
            withoutEquipment.isDetailOpen
        )

        assertEquals(
            10,
            withoutEquipment.relatedExerciseCount
        )

        assertTrue(
            withoutEquipment.relatedExercises.all {
                it.material == ExerciseMaterial.NONE &&
                        !it.requiresEquipment
            }
        )
    }

    @Test
    fun uiState_handlesLoadingEmptyAndErrorStates() {

        val loading =
            EquipmentUiState()

        assertFalse(loading.isReady)

        assertTrue(
            loading.filteredMaterials.isEmpty()
        )

        assertFalse(loading.canRetry)

        val empty = EquipmentUiState(
            isLoading = false
        )

        assertTrue(empty.isReady)

        assertTrue(empty.isEmpty)

        val error = createReadyState().copy(
            loadError = "Error simulado",
            selectedEquipment =
                ExerciseMaterial.DUMBBELLS
        )

        assertTrue(error.hasError)

        assertTrue(error.canRetry)

        assertFalse(error.isReady)

        assertNull(
            error.selectedEquipmentInfo
        )

        assertTrue(
            error.relatedExercises.isEmpty()
        )

        assertEquals(
            0,
            error.withoutEquipmentCount
        )
    }

    private fun createReadyState():
            EquipmentUiState {

        val materials =
            EquipmentCatalog.getAll()

        return EquipmentUiState(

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

            isLoading = false
        )
    }

    private fun assertInvalid(
        action: () -> Unit
    ) {

        val result = runCatching {
            action()
        }

        assertTrue(
            result.exceptionOrNull()
                    is IllegalArgumentException
        )
    }
}
