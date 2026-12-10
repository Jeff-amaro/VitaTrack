package com.amaro.vitatrack.feature.sessions

import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.model.ExerciseRoutine
import com.amaro.vitatrack.domain.model.ExerciseSession
import com.amaro.vitatrack.domain.validation.SessionValidator

data class SessionUiState(

    val sessions: List<ExerciseSession> = emptyList(),

    val routines: List<ExerciseRoutine> = emptyList(),

    val availableExercises: List<Exercise> = emptyList(),

    val title: String = "",

    val notes: String = "",

    val durationInput: String = "",

    val sourceRoutine: ExerciseRoutine? = null,

    val selectedExerciseIds: List<String> = emptyList(),

    val recordedAtMillis: Long = 0L,

    val pendingSession: ExerciseSession? = null,

    val lastSavedSessionId: Long? = null,

    val isFormOpen: Boolean = false,

    val isLoading: Boolean = true,

    val isRoutinesLoading: Boolean = true,

    val isCatalogLoading: Boolean = true,

    val isSaving: Boolean = false,

    val loadError: String? = null,

    val routinesError: String? = null,

    val catalogError: String? = null,

    val saveError: String? = null,

    val successMessage: String? = null

) {

    val totalSessions: Int
        get() = sessions.size

    val selectedExerciseCount: Int
        get() = selectedExerciseIds.size

    val isSummaryOpen: Boolean
        get() = pendingSession != null

    val sourceRoutineId: Long?
        get() = sourceRoutine?.id

    val isEmpty: Boolean
        get() = !isLoading &&
                loadError == null &&
                sessions.isEmpty()

    val catalogAvailable: Boolean
        get() = !isCatalogLoading &&
                catalogError == null

    val canStartSession: Boolean
        get() = !isFormOpen &&
                !isSaving &&
                catalogAvailable &&
                availableExercises.isNotEmpty()

    val formEnabled: Boolean
        get() = isFormOpen &&
                !isSaving &&
                !isSummaryOpen

    val hasDraft: Boolean
        get() = title.isNotBlank() ||
                notes.isNotBlank() ||
                durationInput.isNotBlank() ||
                selectedExerciseIds.isNotEmpty() ||
                sourceRoutine != null

    val durationMinutes: Int?
        get() = durationInput.trim().toIntOrNull()

    val titleError: String?
        get() = SessionValidator.validateTitle(title)

    val notesError: String?
        get() = SessionValidator.validateNotes(notes)

    val durationError: String?
        get() {

            if (durationInput.isBlank()) {
                return null
            }

            val duration = durationMinutes
                ?: return "Ingresa una duración válida"

            return SessionValidator.validateDuration(
                duration
            )
        }

    val exercisesError: String?
        get() {

            val validationError =
                SessionValidator.validateExercises(
                    selectedExerciseIds
                )

            if (validationError != null) {
                return validationError
            }

            if (!catalogAvailable) return null

            val availableIds =
                availableExercises.map {
                    it.id
                }.toSet()

            return if (
                selectedExerciseIds.any {
                    it !in availableIds
                }
            ) {

                "Hay ejercicios que no están disponibles"

            } else {

                null
            }
        }

    val validationError: String?
        get() = titleError ?:
        notesError ?:
        durationError ?:
        exercisesError

    val canReview: Boolean
        get() = formEnabled &&
                catalogAvailable &&
                recordedAtMillis > 0L &&
                validationError == null

    val canSave: Boolean
        get() = isFormOpen &&
                pendingSession != null &&
                !isSaving

    val selectedExercises: List<Exercise>
        get() {

            val exercisesById =
                availableExercises.associateBy {
                    it.id
                }

            return selectedExerciseIds.mapNotNull {
                exercisesById[it]
            }
        }

    val selectableExercises: List<Exercise>
        get() {

            val routineIds =
                sourceRoutine?.exerciseIds
                    ?: return availableExercises

            val exercisesById =
                availableExercises.associateBy {
                    it.id
                }

            val routineExercises =
                routineIds.mapNotNull {
                    exercisesById[it]
                }

            val otherExercises =
                availableExercises.filterNot {
                    it.id in routineIds
                }

            return routineExercises + otherExercises
        }

    fun isExerciseSelected(
        exerciseId: String
    ): Boolean {

        return exerciseId in selectedExerciseIds
    }
}