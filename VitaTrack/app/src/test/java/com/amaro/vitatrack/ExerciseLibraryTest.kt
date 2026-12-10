package com.amaro.vitatrack

import com.amaro.vitatrack.data.local.catalog.ExerciseCatalog
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.domain.model.ExerciseCategory
import com.amaro.vitatrack.domain.model.ExerciseEquipment
import com.amaro.vitatrack.feature.library.LibraryEquipmentFilter
import com.amaro.vitatrack.feature.library.LibraryUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseLibraryTest {

    private val exercises =
        ExerciseCatalog.getAll()

    @Test
    fun catalog_contains15UniqueExercises() {

        assertEquals(
            15,
            exercises.size
        )

        assertEquals(
            15,
            exercises.map { it.id }.toSet().size
        )

        assertTrue(
            exercises.all {
                it.name.isNotBlank() &&
                        it.description.isNotBlank() &&
                        it.safetyNote.isNotBlank()
            }
        )
    }

    @Test
    fun catalog_containsAllCategories() {

        ExerciseCategory.entries.forEach {
                category ->

            val results =
                ExerciseCatalog.getByCategory(
                    category
                )

            assertEquals(
                3,
                results.size
            )

            assertTrue(
                results.all {
                    it.category == category
                }
            )
        }
    }

    @Test
    fun repository_returnsCorrectExercise() {

        val repository =
            ExerciseRepositoryImpl()

        assertEquals(
            exercises,
            repository.getAll()
        )

        val exercise =
            repository.getById("strength_001")

        assertNotNull(exercise)

        assertEquals(
            "Flexiones en pared",
            exercise?.name
        )

        assertEquals(
            "Pared",
            exercise?.equipmentLabel
        )

        assertNull(
            repository.getById("unknown_id")
        )

        assertEquals(
            3,
            repository.getByCategory(
                ExerciseCategory.CARDIO
            ).size
        )
    }

    @Test
    fun search_ignoresCaseAccentsAndSpaces() {

        val state = LibraryUiState(
            exercises = exercises,
            searchQuery = "  ELEVACION  ",
            isLoading = false
        )

        assertEquals(
            1,
            state.filteredCount
        )

        assertEquals(
            "strength_003",
            state.filteredExercises.first().id
        )
    }

    @Test
    fun equipmentFilter_returnsMatchingExercises() {

        val state = LibraryUiState(
            exercises = exercises,
            selectedEquipment =
                LibraryEquipmentFilter.NONE
        )

        assertEquals(
            6,
            state.filteredCount
        )

        assertTrue(
            state.filteredExercises.all {
                it.equipment.isEmpty()
            }
        )

        val wallState = state.copy(
            selectedEquipment =
                LibraryEquipmentFilter.WALL
        )

        assertEquals(
            6,
            wallState.filteredCount
        )

        assertTrue(
            wallState.filteredExercises.all {
                ExerciseEquipment.WALL in it.equipment
            }
        )

        val matState = state.copy(
            selectedEquipment =
                LibraryEquipmentFilter.MAT
        )

        assertTrue(
            matState.filteredExercises.isEmpty()
        )
    }

    @Test
    fun filters_combineSearchCategoryAndEquipment() {

        val state = LibraryUiState(
            exercises = exercises,
            searchQuery = "movilidad",
            selectedCategory =
                ExerciseCategory.MOBILITY,
            selectedEquipment =
                LibraryEquipmentFilter.NONE
        )

        assertEquals(
            2,
            state.filteredCount
        )

        assertTrue(
            state.filteredExercises.all {
                it.category ==
                        ExerciseCategory.MOBILITY &&
                        it.equipment.isEmpty()
            }
        )

        assertEquals(
            15,
            state.totalExercises
        )

        assertTrue(
            state.hasActiveFilters
        )
    }

    @Test
    fun favoritesFilter_combinesWithOtherFilters() {

        val state = LibraryUiState(
            exercises = exercises,
            favoriteIds = setOf(
                "strength_001",
                "mobility_001",
                "unknown_id"
            ),
            showOnlyFavorites = true,
            favoritesLoading = false
        )

        assertEquals(
            2,
            state.favoriteCount
        )

        assertEquals(
            2,
            state.filteredCount
        )

        assertTrue(
            state.isFavorite("strength_001")
        )

        assertFalse(
            state.isFavorite("cardio_001")
        )

        val filteredState = state.copy(
            selectedCategory =
                ExerciseCategory.MOBILITY
        )

        assertEquals(
            1,
            filteredState.filteredCount
        )

        assertEquals(
            "mobility_001",
            filteredState.filteredExercises.first().id
        )
    }

    @Test
    fun state_handlesLoadingEmptyAndErrors() {

        val initial = LibraryUiState()

        assertTrue(initial.isLoading)

        assertFalse(initial.isEmpty)

        assertFalse(initial.canUpdateFavorites)

        val ready = initial.copy(
            isLoading = false,
            favoritesLoading = false
        )

        assertTrue(ready.isEmpty)

        assertTrue(ready.canUpdateFavorites)

        assertFalse(
            ready.copy(
                error = "Error simulado"
            ).isEmpty
        )

        assertFalse(
            ready.copy(
                isUpdatingFavorite = true
            ).canUpdateFavorites
        )

        assertFalse(
            ready.copy(
                favoritesReadError = "Error simulado"
            ).canUpdateFavorites
        )
    }
}