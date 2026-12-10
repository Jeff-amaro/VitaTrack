package com.amaro.vitatrack

import com.amaro.vitatrack.data.local.catalog.ExerciseCatalog
import com.amaro.vitatrack.data.local.entity.RoutineEntity
import com.amaro.vitatrack.data.local.entity.RoutineExerciseEntity
import com.amaro.vitatrack.data.local.relation.RoutineWithExercises
import com.amaro.vitatrack.data.mapper.toDomain
import com.amaro.vitatrack.data.mapper.toEntity
import com.amaro.vitatrack.domain.model.ExerciseRoutine
import com.amaro.vitatrack.domain.validation.RoutineValidator
import com.amaro.vitatrack.feature.routines.RoutineUiState
import org.junit.Assert.*
import org.junit.Test

class RoutineValidationTest {

    @Test
    fun validator_checksRoutineName() {

        assertNotNull(
            RoutineValidator.validateName("")
        )

        assertNotNull(
            RoutineValidator.validateName("   ")
        )

        assertNull(
            RoutineValidator.validateName(
                "a".repeat(80)
            )
        )

        assertNotNull(
            RoutineValidator.validateName(
                "a".repeat(81)
            )
        )
    }

    @Test
    fun validator_checksDescriptionLength() {

        assertNull(
            RoutineValidator.validateDescription("")
        )

        assertNull(
            RoutineValidator.validateDescription(
                "a".repeat(500)
            )
        )

        assertNotNull(
            RoutineValidator.validateDescription(
                "a".repeat(501)
            )
        )
    }

    @Test
    fun validator_rejectsInvalidExerciseSelections() {

        assertNotNull(
            RoutineValidator.validateExercises(
                emptyList()
            )
        )

        assertNotNull(
            RoutineValidator.validateExercises(
                listOf("")
            )
        )

        assertNotNull(
            RoutineValidator.validateExercises(
                listOf(
                    "mobility_001",
                    "mobility_001"
                )
            )
        )

        assertNull(
            RoutineValidator.validateExercises(
                listOf(
                    "mobility_001",
                    "mobility_002"
                )
            )
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun model_rejectsInvalidRoutine() {

        ExerciseRoutine(
            name = "Rutina inválida",
            exerciseIds = emptyList()
        )
    }

    @Test
    fun state_onlyAllowsSavingValidForm() {

        val initial = RoutineUiState(
            availableExercises =
                ExerciseCatalog.getAll(),
            isLoading = false,
            isCatalogLoading = false,
            isFormOpen = true
        )

        assertFalse(initial.canSave)

        val valid = initial.copy(
            name = "Rutina de prueba",
            selectedExerciseIds =
                listOf("mobility_001")
        )

        assertTrue(valid.canSave)

        assertFalse(
            valid.copy(
                selectedExerciseIds =
                    listOf("unknown_id")
            ).canSave
        )

        assertFalse(
            valid.copy(
                isSaving = true
            ).canSave
        )

        assertFalse(
            valid.copy(
                isDeleting = true
            ).canSave
        )

        assertFalse(
            valid.copy(
                catalogError = "Error simulado"
            ).canSave
        )
    }

    @Test
    fun state_detectsChangesInExerciseOrder() {

        val routine = ExerciseRoutine(
            id = 1L,
            name = "Rutina de prueba",
            exerciseIds = listOf(
                "mobility_001",
                "mobility_002"
            )
        )

        val state = RoutineUiState(
            name = routine.name,
            description = routine.description,
            editingRoutine = routine,
            isFormOpen = true,
            selectedExerciseIds =
                routine.exerciseIds
        )

        assertFalse(state.hasDraft)

        val reordered = state.copy(
            selectedExerciseIds =
                routine.exerciseIds.reversed()
        )

        assertTrue(reordered.hasDraft)

        assertEquals(
            2,
            reordered.selectedExerciseCount
        )
    }

    @Test
    fun mapper_preservesExerciseOrder() {

        val entity = RoutineEntity(
            id = 1L,
            name = "Rutina de prueba",
            description = "Descripción",
            createdAtMillis = 1000L,
            updatedAtMillis = 2000L
        )

        val relation = RoutineWithExercises(
            routine = entity,
            exercises = listOf(
                RoutineExerciseEntity(
                    routineId = 1L,
                    exerciseId = "mobility_002",
                    position = 1
                ),
                RoutineExerciseEntity(
                    routineId = 1L,
                    exerciseId = "mobility_001",
                    position = 0
                )
            )
        )

        val domain = relation.toDomain()

        assertEquals(
            listOf(
                "mobility_001",
                "mobility_002"
            ),
            domain.exerciseIds
        )

        assertEquals(
            entity,
            domain.toEntity()
        )

        assertEquals(
            2,
            domain.exerciseCount
        )

        assertTrue(
            domain.containsExercise(
                "mobility_001"
            )
        )
    }
}