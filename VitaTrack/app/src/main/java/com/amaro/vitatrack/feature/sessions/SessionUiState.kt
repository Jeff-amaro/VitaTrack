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

    val editingSession: ExerciseSession? = null,
    val sessionToDelete: ExerciseSession? = null,
    val pendingSession: ExerciseSession? = null,
    val lastSavedSessionId: Long? = null,

    val isHistoryOpen: Boolean = false,
    val isFormOpen: Boolean = false,
    val isLoading: Boolean = true,
    val isRoutinesLoading: Boolean = true,
    val isCatalogLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,

    val loadError: String? = null,
    val routinesError: String? = null,
    val catalogError: String? = null,
    val saveError: String? = null,
    val deleteError: String? = null,
    val successMessage: String? = null
) {

    val totalSessions: Int
        get() = sessions.size

    val selectedExerciseCount: Int
        get() = selectedExerciseIds.size

    val isEditing: Boolean
        get() = editingSession != null

    val isBusy: Boolean
        get() = isSaving || isDeleting

    val isSummaryOpen: Boolean
        get() = pendingSession != null

    val sourceRoutineId: Long?
        get() {
            val original = editingSession

            return if (original != null) {
                original.sourceRoutineId
            } else {
                sourceRoutine?.id
            }
        }

    val isEmpty: Boolean
        get() = !isLoading &&
                loadError == null &&
                sessions.isEmpty()

    val catalogAvailable: Boolean
        get() = !isCatalogLoading &&
                catalogError == null

    val canManageSessions: Boolean
        get() = !isBusy &&
                !isFormOpen &&
                !isLoading &&
                loadError == null &&
                sessionToDelete == null

    val canStartSession: Boolean
        get() = !isFormOpen &&
                !isBusy &&
                sessionToDelete == null &&
                catalogAvailable &&
                availableExercises.isNotEmpty()

    val formEnabled: Boolean
        get() = isFormOpen &&
                !isBusy &&
                !isSummaryOpen &&
                sessionToDelete == null

    val hasDraft: Boolean
        get() {
            val original = editingSession

            return if (original != null) {
                title != original.title ||
                        notes != original.notes ||
                        durationInput !=
                        original.durationMinutes
                            ?.toString().orEmpty() ||
                        selectedExerciseIds !=
                        original.exerciseIds
            } else {
                title.isNotEmpty() ||
                        notes.isNotEmpty() ||
                        durationInput.isNotEmpty() ||
                        selectedExerciseIds.isNotEmpty() ||
                        sourceRoutine != null
            }
        }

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

    val newExerciseIds: List<String>
        get() {
            val originalIds =
                editingSession?.exerciseIds
                    .orEmpty().toSet()

            return selectedExerciseIds.filterNot {
                it in originalIds
            }
        }

    val unavailableSelectedIds: List<String>
        get() {
            val availableIds =
                availableExercises.map { it.id }.toSet()

            return selectedExerciseIds.filterNot {
                it in availableIds
            }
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

            if (newExerciseIds.isEmpty()) return null

            if (!catalogAvailable) {
                return "El catálogo no está disponible"
            }

            val availableIds =
                availableExercises.map { it.id }.toSet()

            return if (
                newExerciseIds.any {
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
                recordedAtMillis > 0L &&
                validationError == null &&
                (catalogAvailable ||
                        (isEditing && newExerciseIds.isEmpty()))

    val canSave: Boolean
        get() = isFormOpen &&
                pendingSession != null &&
                !isBusy

    val selectedExercises: List<Exercise>
        get() {
            val exercisesById =
                availableExercises.associateBy { it.id }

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
                availableExercises.associateBy { it.id }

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