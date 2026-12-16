package com.amaro.vitatrack

import com.amaro.vitatrack.data.local.catalog.ExerciseCatalog
import com.amaro.vitatrack.data.local.entity.RoutineEntity
import com.amaro.vitatrack.data.local.entity.RoutineExerciseEntity
import com.amaro.vitatrack.data.local.relation.RoutineWithExercises
import com.amaro.vitatrack.data.mapper.toDomain
import com.amaro.vitatrack.data.mapper.toEntity
import com.amaro.vitatrack.domain.model.ExerciseRoutine
import com.amaro.vitatrack.domain.model.RoutineExercise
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
                    "pushups",
                    "pushups"
                )
            )
        )

        assertNull(
            RoutineValidator.validateExercises(
                listOf(
                    "pushups",
                    "plank"
                )
            )
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun model_rejectsInvalidRoutine() {

        ExerciseRoutine(
            name = "Rutina inválida",
            exercises = emptyList()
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
                listOf("pushups")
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
            exercises = listOf(
                "pushups",
                "plank"
            ).map { exerciseId ->

                RoutineExercise(
                    exerciseId = exerciseId
                )
            }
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
    fun state_tracksExerciseConfigs() {

        val routine = ExerciseRoutine(
            id = 1L,
            name = "Rutina de prueba",
            exercises = listOf(
                RoutineExercise(
                    exerciseId = "pushups",
                    sets = 3,
                    reps = 10
                ),
                RoutineExercise(
                    exerciseId = "plank",
                    sets = 4,
                    reps = 12
                )
            )
        )

        val state = RoutineUiState(
            name = routine.name,
            description = routine.description,
            editingRoutine = routine,
            isFormOpen = true,
            selectedExerciseIds =
                routine.exerciseIds,
            exerciseConfigs =
                routine.exercises.associateBy {
                    it.exerciseId
                }
        )

        assertFalse(state.hasDraft)

        assertEquals(
            routine.exercises,
            state.selectedRoutineExercises
        )

        val updated = state.copy(
            exerciseConfigs =
                state.exerciseConfigs + (
                        "pushups" to
                                RoutineExercise(
                                    exerciseId = "pushups",
                                    sets = 5,
                                    reps = 15
                                )
                        )
        )

        assertTrue(updated.hasDraft)

        assertEquals(
            "5 × 15",
            updated.selectedRoutineExercises
                .first()
                .summary
        )

        assertNull(updated.exercisesError)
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
                    exerciseId = "plank",
                    position = 1,
                    sets = 4,
                    reps = 12
                ),
                RoutineExerciseEntity(
                    routineId = 1L,
                    exerciseId = "pushups",
                    position = 0,
                    sets = 3,
                    reps = 8
                )
            )
        )

        val domain = relation.toDomain()

        assertEquals(
            listOf(
                "pushups",
                "plank"
            ),
            domain.exerciseIds
        )

        assertEquals(
            listOf(
                RoutineExercise(
                    exerciseId = "pushups",
                    sets = 3,
                    reps = 8
                ),
                RoutineExercise(
                    exerciseId = "plank",
                    sets = 4,
                    reps = 12
                )
            ),
            domain.exercises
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
                "pushups"
            )
        )
    }
}