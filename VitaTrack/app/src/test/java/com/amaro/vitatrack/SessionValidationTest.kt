package com.amaro.vitatrack

import com.amaro.vitatrack.data.local.entity.SessionEntity
import com.amaro.vitatrack.data.local.entity.SessionExerciseEntity
import com.amaro.vitatrack.data.local.relation.SessionWithExercises
import com.amaro.vitatrack.data.mapper.toDomain
import com.amaro.vitatrack.data.mapper.toEntity
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.domain.model.ExerciseSession
import com.amaro.vitatrack.domain.validation.SessionValidator
import com.amaro.vitatrack.feature.sessions.SessionUiState
import org.junit.Assert.*
import org.junit.Test

class SessionValidationTest {

    @Test
    fun validator_checksTitle() {

        assertNotNull(
            SessionValidator.validateTitle("")
        )

        assertNotNull(
            SessionValidator.validateTitle("   ")
        )

        assertNull(
            SessionValidator.validateTitle(
                "a".repeat(80)
            )
        )

        assertNotNull(
            SessionValidator.validateTitle(
                "a".repeat(81)
            )
        )
    }

    @Test
    fun validator_checksNotes() {

        assertNull(
            SessionValidator.validateNotes("")
        )

        assertNull(
            SessionValidator.validateNotes(
                "a".repeat(500)
            )
        )

        assertNotNull(
            SessionValidator.validateNotes(
                "a".repeat(501)
            )
        )
    }

    @Test
    fun validator_checksOptionalDuration() {

        assertNull(
            SessionValidator.validateDuration(null)
        )

        assertNull(
            SessionValidator.validateDuration(15)
        )

        assertNotNull(
            SessionValidator.validateDuration(0)
        )

        assertNotNull(
            SessionValidator.validateDuration(-1)
        )
    }

    @Test
    fun validator_rejectsInvalidExerciseIds() {

        assertNotNull(
            SessionValidator.validateExercises(
                emptyList()
            )
        )

        assertNotNull(
            SessionValidator.validateExercises(
                listOf("")
            )
        )

        assertNotNull(
            SessionValidator.validateExercises(
                listOf(
                    "mobility_001",
                    "mobility_001"
                )
            )
        )

        assertNull(
            SessionValidator.validateExercises(
                listOf(
                    "mobility_001",
                    "mobility_002"
                )
            )
        )
    }

    @Test
    fun model_rejectsInvalidMetadata() {

        val session = ExerciseSession(
            title = "Sesión temporal",
            exerciseIds =
                listOf("mobility_001"),
            recordedAtMillis = 1000L
        )

        val invalidCases = listOf<() -> Unit>(
            {
                session.copy(id = -1L)
            },
            {
                session.copy(sourceRoutineId = 0L)
            },
            {
                session.copy(recordedAtMillis = 0L)
            },
            {
                session.copy(exerciseIds = emptyList())
            }
        )

        invalidCases.forEach { invalidCase ->

            try {

                invalidCase()

                fail(
                    "El modelo debió rechazar los datos inválidos"
                )

            } catch (_: IllegalArgumentException) {

                // Resultado esperado.
            }
        }

        assertFalse(session.hasRoutine)

        assertEquals(
            1,
            session.exerciseCount
        )
    }

    @Test
    fun state_validatesFormAndHistoricalExercises() {

        val catalog =
            ExerciseRepositoryImpl().getAll()

        val initial = SessionUiState(
            availableExercises = catalog,
            isFormOpen = true,
            isLoading = false,
            isCatalogLoading = false,
            recordedAtMillis = 1000L
        )

        assertFalse(initial.canReview)

        val valid = initial.copy(
            title = "Sesión de prueba",
            selectedExerciseIds =
                listOf("mobility_001")
        )

        assertTrue(valid.canReview)

        assertNull(valid.durationMinutes)

        assertFalse(
            valid.copy(
                durationInput = "abc"
            ).canReview
        )

        assertFalse(
            valid.copy(
                durationInput = "0"
            ).canReview
        )

        assertFalse(
            valid.copy(
                isSaving = true
            ).canReview
        )

        assertFalse(
            valid.copy(
                selectedExerciseIds =
                    listOf("unknown_id")
            ).canReview
        )

        val historicalSession =
            ExerciseSession(
                id = 1L,
                title = "Registro anterior",
                sourceRoutineId = 99L,
                exerciseIds =
                    listOf("legacy_exercise"),
                recordedAtMillis = 1000L
            )

        val editing = initial.copy(
            title = historicalSession.title,
            editingSession = historicalSession,
            selectedExerciseIds =
                historicalSession.exerciseIds
        )

        assertTrue(editing.isEditing)

        assertTrue(editing.canReview)

        assertFalse(editing.hasDraft)

        assertEquals(
            99L,
            editing.sourceRoutineId
        )

        assertTrue(
            editing.copy(
                notes = "Observación corregida"
            ).hasDraft
        )

        assertFalse(
            editing.copy(
                selectedExerciseIds =
                    listOf(
                        "legacy_exercise",
                        "unknown_id"
                    )
            ).canReview
        )
    }

    @Test
    fun mapper_preservesSessionFieldsAndOrder() {

        val entity = SessionEntity(
            id = 1L,
            title = "Sesión temporal",
            sourceRoutineId = 2L,
            recordedAtMillis = 1000L,
            durationMinutes = null,
            notes = "Observación de prueba"
        )

        val relation = SessionWithExercises(
            session = entity,
            exercises = listOf(
                SessionExerciseEntity(
                    sessionId = 1L,
                    exerciseId = "mobility_002",
                    position = 1
                ),
                SessionExerciseEntity(
                    sessionId = 1L,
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

        assertTrue(domain.hasRoutine)

        assertNull(domain.durationMinutes)

        assertEquals(
            2,
            domain.exerciseCount
        )
    }
}