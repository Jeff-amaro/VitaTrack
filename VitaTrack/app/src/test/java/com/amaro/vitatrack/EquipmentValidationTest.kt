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
    fun catalog_containsAllEquipmentAndCategories() {

        val materials =
            repository.getAll()

        assertEquals(3, materials.size)

        assertEquals(
            ExerciseEquipment.entries.toSet(),
            materials.map {
                it.equipment
            }.toSet()
        )

        EquipmentCategory.entries.forEach { category ->

            val filtered =
                repository.getByCategory(category)

            assertEquals(1, filtered.size)

            assertEquals(
                category,
                filtered.first().category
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
        }
    }

    @Test
    fun equipmentInfo_rejectsInvalidRequiredFields() {

        val info = requireNotNull(
            repository.getByEquipment(
                ExerciseEquipment.WALL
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
                ExerciseEquipment.CHAIR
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
                    "Estructura firme",
                    "Estructura firme"
                )
            )
        }
    }

    @Test
    fun repository_returnsExactEquipmentRelationships() {

        val exercises =
            exerciseRepository.getAll()

        ExerciseEquipment.entries.forEach { equipment ->

            val expected =
                exercises.filter {
                    equipment in it.equipment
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
            6,
            repository.getRelatedExerciseCount(
                ExerciseEquipment.WALL
            )
        )

        assertEquals(
            3,
            repository.getRelatedExerciseCount(
                ExerciseEquipment.CHAIR
            )
        )

        assertEquals(
            0,
            repository.getRelatedExerciseCount(
                ExerciseEquipment.MAT
            )
        )

        val withoutEquipment =
            repository.getExercisesWithoutEquipment()

        assertEquals(
            6,
            withoutEquipment.size
        )

        assertTrue(
            withoutEquipment.all {
                it.equipment.isEmpty()
            }
        )

        assertEquals(
            exercises.filter {
                it.equipment.isEmpty()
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

        val wallExercise = requireNotNull(
            exerciseRepository.getById(
                "strength_001"
            )
        )

        val noEquipmentExercise = requireNotNull(
            exerciseRepository.getById(
                "cardio_001"
            )
        )

        val fakeRepository =
            object : ExerciseRepository
            by exerciseRepository {

                override fun getAll():
                        List<Exercise> {

                    return listOf(
                        wallExercise,
                        wallExercise,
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
            listOf("strength_001"),
            fakeEquipmentRepository
                .getRelatedExercises(
                    ExerciseEquipment.WALL
                ).map {
                    it.id
                }
        )

        assertEquals(
            listOf("cardio_001"),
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
            3,
            state.filteredCount
        )

        assertFalse(
            state.hasActiveFilters
        )

        val search = state.copy(
            searchQuery = "  SÍLLA  "
        )

        assertEquals(
            1,
            search.filteredCount
        )

        assertEquals(
            ExerciseEquipment.CHAIR,
            search.filteredMaterials
                .first().equipment
        )

        val matching = search.copy(
            selectedCategory =
                EquipmentCategory.HOUSEHOLD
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

        val wall = state.copy(
            selectedEquipment =
                ExerciseEquipment.WALL
        )

        assertTrue(wall.isDetailOpen)

        assertEquals(
            "Pared",
            wall.selectedEquipmentInfo?.title
        )

        assertEquals(
            6,
            wall.relatedExerciseCount
        )

        assertNotNull(
            wall.findRelatedExercise(
                "strength_001"
            )
        )

        assertNull(
            wall.findRelatedExercise(
                "unknown"
            )
        )

        val mat = state.copy(
            selectedEquipment =
                ExerciseEquipment.MAT
        )

        assertTrue(mat.isDetailOpen)

        assertTrue(
            mat.isRelatedExercisesEmpty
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
            6,
            withoutEquipment.relatedExerciseCount
        )

        assertTrue(
            withoutEquipment.relatedExercises.all {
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
                ExerciseEquipment.WALL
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