package com.amaro.vitatrack

import com.amaro.vitatrack.data.local.catalog.ExerciseCatalog
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.domain.model.BodyRegion
import com.amaro.vitatrack.domain.model.ExerciseCategory
import com.amaro.vitatrack.domain.model.ExerciseLevel
import com.amaro.vitatrack.domain.model.ExerciseMaterial
import com.amaro.vitatrack.domain.model.MuscleGroup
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
    fun catalog_contains25UniqueExercises() {

        assertEquals(
            25,
            exercises.size
        )

        assertEquals(
            25,
            exercises.map { it.id }.toSet().size
        )

        assertEquals(
            setOf(
                "pushups",
                "incline_push_up",
                "bodyweight_squat",
                "bodyweight_walking_lunge",
                "butt_lift_bridge",
                "plank",
                "crunches",
                "bench_dips",
                "mountain_climbers",
                "dead_bug",
                "dumbbell_bicep_curl",
                "hammer_curls",
                "bent_over_two_dumbbell_row",
                "dumbbell_squat",
                "dumbbell_lunges",
                "side_lateral_raise",
                "seated_dumbbell_press",
                "barbell_curl",
                "bent_over_barbell_row",
                "barbell_squat",
                "standing_military_press",
                "band_pull_apart",
                "squats_with_bands",
                "goblet_squat",
                "pullups"
            ),
            exercises.map { it.id }.toSet()
        )

        assertTrue(
            exercises.all {
                it.name.isNotBlank() &&
                        it.description.isNotBlank() &&
                        it.steps.size >= 3 &&
                        it.steps.all { step -> step.isNotBlank() } &&
                        it.safetyNote.isNotBlank()
            }
        )
    }

    @Test
    fun catalog_coversMaterialsMuscleGroupsAndLevels() {

        assertEquals(
            ExerciseMaterial.entries.toSet(),
            exercises.map { it.material }.toSet()
        )

        assertEquals(
            MuscleGroup.entries.toSet(),
            exercises.map { it.muscleGroup }.toSet()
        )

        assertEquals(
            ExerciseLevel.entries.toSet(),
            exercises.map { it.level }.toSet()
        )
    }

    @Test
    fun catalog_buildsImageNamesFromId() {

        val exercise =
            requireNotNull(
                ExerciseCatalog.getById("pushups")
            )

        assertEquals(
            "ex_pushups_1",
            exercise.initialImageName
        )

        assertEquals(
            "ex_pushups_2",
            exercise.finalImageName
        )
    }

    @Test
    fun repository_returnsCorrectExercise() {

        val repository =
            ExerciseRepositoryImpl()

        assertEquals(
            exercises,
            repository.getAll()
        )

        val pushups =
            repository.getById("pushups")

        assertNotNull(pushups)

        assertEquals(
            "Flexiones",
            pushups?.name
        )

        assertEquals(
            ExerciseMaterial.NONE,
            pushups?.material
        )

        assertEquals(
            "Sin equipo",
            pushups?.equipmentLabel
        )

        assertTrue(
            pushups?.requiresEquipment == false
        )

        val gobletSquat =
            repository.getById("goblet_squat")

        assertNotNull(gobletSquat)

        assertEquals(
            ExerciseMaterial.KETTLEBELL,
            gobletSquat?.material
        )

        assertEquals(
            "Pesa rusa",
            gobletSquat?.equipmentLabel
        )

        assertEquals(
            MuscleGroup.LEGS,
            gobletSquat?.muscleGroup
        )

        assertEquals(
            ExerciseLevel.INTERMEDIATE,
            gobletSquat?.level
        )

        assertTrue(
            gobletSquat?.bodyRegions?.containsAll(
                listOf(
                    BodyRegion.LEGS,
                    BodyRegion.HIPS
                )
            ) == true
        )

        assertNull(
            repository.getById("unknown_id")
        )

        assertEquals(
            listOf("mountain_climbers"),
            repository.getByCategory(
                ExerciseCategory.CARDIO
            ).map { it.id }
        )

        assertEquals(
            24,
            repository.getByCategory(
                ExerciseCategory.STRENGTH
            ).size
        )

        assertTrue(
            repository.getByCategory(
                ExerciseCategory.MOBILITY
            ).isEmpty()
        )
    }

    @Test
    fun search_ignoresCaseAccentsAndSpaces() {

        val state = LibraryUiState(
            exercises = exercises,
            searchQuery = "  SENTADILLA GOBLET ",
            isLoading = false
        )

        assertEquals(
            1,
            state.filteredCount
        )

        assertEquals(
            "goblet_squat",
            state.filteredExercises.first().id
        )
    }

    @Test
    fun materialFilter_returnsMatchingExercises() {

        val state = LibraryUiState(
            exercises = exercises,
            selectedEquipment =
                LibraryEquipmentFilter.NONE
        )

        assertEquals(
            10,
            state.filteredCount
        )

        assertTrue(
            state.filteredExercises.all {
                it.material == ExerciseMaterial.NONE &&
                        !it.requiresEquipment
            }
        )

        val dumbbellState = state.copy(
            selectedEquipment =
                LibraryEquipmentFilter.DUMBBELLS
        )

        assertEquals(
            7,
            dumbbellState.filteredCount
        )

        assertTrue(
            dumbbellState.filteredExercises.all {
                it.material == ExerciseMaterial.DUMBBELLS
            }
        )

        val barbellState = state.copy(
            selectedEquipment =
                LibraryEquipmentFilter.BARBELL
        )

        assertEquals(
            4,
            barbellState.filteredCount
        )

        val bandsState = state.copy(
            selectedEquipment =
                LibraryEquipmentFilter.BANDS
        )

        assertEquals(
            2,
            bandsState.filteredCount
        )

        val kettlebellState = state.copy(
            selectedEquipment =
                LibraryEquipmentFilter.KETTLEBELL
        )

        assertEquals(
            1,
            kettlebellState.filteredCount
        )

        val pullUpState = state.copy(
            selectedEquipment =
                LibraryEquipmentFilter.PULL_UP_BAR
        )

        assertEquals(
            1,
            pullUpState.filteredCount
        )

        assertEquals(
            "pullups",
            pullUpState.filteredExercises.first().id
        )

        val allState = state.copy(
            selectedEquipment =
                LibraryEquipmentFilter.ALL
        )

        assertEquals(
            25,
            allState.filteredCount
        )
    }

    @Test
    fun filters_combineSearchCategoryAndMaterial() {

        val state = LibraryUiState(
            exercises = exercises,
            searchQuery = "sentadilla",
            selectedCategory =
                ExerciseCategory.STRENGTH,
            selectedEquipment =
                LibraryEquipmentFilter.DUMBBELLS
        )

        assertEquals(
            1,
            state.filteredCount
        )

        assertEquals(
            "dumbbell_squat",
            state.filteredExercises.first().id
        )

        assertEquals(
            25,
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
                "pushups",
                "mountain_climbers",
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
            state.isFavorite("pushups")
        )

        assertFalse(
            state.isFavorite("plank")
        )

        val filteredState = state.copy(
            selectedCategory =
                ExerciseCategory.CARDIO
        )

        assertEquals(
            1,
            filteredState.filteredCount
        )

        assertEquals(
            "mountain_climbers",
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
