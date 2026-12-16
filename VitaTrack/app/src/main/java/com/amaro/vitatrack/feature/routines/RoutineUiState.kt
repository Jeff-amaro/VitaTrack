package com.amaro.vitatrack.feature.routines

import com.amaro.vitatrack.domain.model.Exercise
import com.amaro.vitatrack.domain.model.ExerciseRoutine
import com.amaro.vitatrack.domain.model.RoutineExercise
import com.amaro.vitatrack.domain.validation.RoutineValidator

data class RoutineUiState(
    val routines: List<ExerciseRoutine> = emptyList(),
    val availableExercises: List<Exercise> = emptyList(),
    val name: String = "",
    val description: String = "",
    val selectedExerciseIds: List<String> = emptyList(),
    val exerciseConfigs: Map<String, RoutineExercise> = emptyMap(),
    val editingRoutine: ExerciseRoutine? = null,
    val routineToDelete: ExerciseRoutine? = null,
    val isFormOpen: Boolean = false,
    val isLoading: Boolean = true,
    val isCatalogLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val loadError: String? = null,
    val catalogError: String? = null,
    val saveError: String? = null,
    val deleteError: String? = null,
    val successMessage: String? = null
) {

    val totalRoutines: Int
        get() = routines.size

    val selectedExerciseCount: Int
        get() = selectedExerciseIds.size

    val isEditing: Boolean
        get() = editingRoutine != null

    val isBusy: Boolean
        get() = isSaving || isDeleting

    val canManageRoutines: Boolean
        get() = !isBusy &&
                !isFormOpen &&
                !isLoading &&
                loadError == null &&
                routineToDelete == null

    val isEmpty: Boolean
        get() = !isLoading &&
                loadError == null &&
                routines.isEmpty()

    val formEnabled: Boolean
        get() = isFormOpen &&
                !isBusy &&
                routineToDelete == null

    val selectedRoutineExercises: List<RoutineExercise>
        get() = selectedExerciseIds.map { exerciseId ->

            exerciseConfigs[exerciseId]
                ?.takeIf {
                    it.exerciseId == exerciseId
                }
                ?: RoutineExercise(exerciseId)
        }

    val hasDraft: Boolean
        get() {

            val original = editingRoutine

            return if (original != null) {

                name != original.name ||
                        description != original.description ||
                        selectedExerciseIds !=
                        original.exerciseIds ||
                        selectedRoutineExercises !=
                        original.exercises

            } else {

                name.isNotEmpty() ||
                        description.isNotEmpty() ||
                        selectedExerciseIds.isNotEmpty()
            }
        }

    val nameError: String?
        get() = RoutineValidator.validateName(name)

    val descriptionError: String?
        get() = RoutineValidator.validateDescription(
            description
        )

    val exercisesError: String?
        get() {

            val validationError =
                RoutineValidator.validateExerciseEntries(
                    selectedRoutineExercises
                )

            if (validationError != null) {
                return validationError
            }

            if (isCatalogLoading ||
                catalogError != null
            ) return null

            val availableIds =
                availableExercises.map {
                    it.id
                }.toSet()

            return if (
                selectedExerciseIds.any {
                    it !in availableIds
                }
            ) {

                "Hay ejercicios que ya no están disponibles"

            } else {

                null
            }
        }

    val canSave: Boolean
        get() = formEnabled &&
                !isLoading &&
                loadError == null &&
                !isCatalogLoading &&
                catalogError == null &&
                nameError == null &&
                descriptionError == null &&
                exercisesError == null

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

    fun isExerciseSelected(
        exerciseId: String
    ): Boolean {

        return exerciseId in selectedExerciseIds
    }
}