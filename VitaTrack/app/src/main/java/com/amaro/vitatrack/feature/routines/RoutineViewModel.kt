package com.amaro.vitatrack.feature.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.amaro.vitatrack.domain.model.ExerciseRoutine
import com.amaro.vitatrack.domain.model.RoutineExercise
import com.amaro.vitatrack.domain.repository.ExerciseRepository
import com.amaro.vitatrack.domain.repository.RoutineRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RoutineViewModel(
    private val routineRepository: RoutineRepository,
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(RoutineUiState())

    val uiState = _uiState.asStateFlow()

    private var observationJob: Job? = null

    init {
        loadExercises()
        observeRoutines()
    }

    private fun loadExercises() {

        _uiState.update {
            it.copy(
                isCatalogLoading = true,
                catalogError = null
            )
        }

        try {

            val exercises =
                exerciseRepository.getAll()

            _uiState.update {
                it.copy(
                    availableExercises = exercises,
                    isCatalogLoading = false,
                    catalogError = null
                )
            }

        } catch (exception: CancellationException) {

            throw exception

        } catch (_: Exception) {

            _uiState.update {
                it.copy(
                    isCatalogLoading = false,
                    catalogError =
                        "No se pudo cargar el catálogo de ejercicios."
                )
            }
        }
    }

    private fun observeRoutines() {

        observationJob?.cancel()

        _uiState.update {
            it.copy(
                isLoading = true,
                loadError = null
            )
        }

        observationJob = viewModelScope.launch {

            try {

                routineRepository.observeAll()
                    .collect { routines ->

                        _uiState.update {
                            it.copy(
                                routines = routines,
                                isLoading = false,
                                loadError = null
                            )
                        }
                    }

            } catch (exception: CancellationException) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadError =
                            "No se pudieron cargar las rutinas."
                    )
                }
            }
        }
    }

    fun retryLoading() {

        val state = _uiState.value

        if (state.isLoading ||
            state.isBusy ||
            state.loadError == null
        ) return

        observeRoutines()
    }

    fun retryCatalog() {

        val state = _uiState.value

        if (state.isCatalogLoading ||
            state.isBusy ||
            state.catalogError == null
        ) return

        loadExercises()
    }

    fun startCreating() {

        val state = _uiState.value

        if (!state.canManageRoutines) return

        _uiState.update {
            it.copy(
                isFormOpen = true,
                editingRoutine = null,
                name = "",
                description = "",
                selectedExerciseIds = emptyList(),
                exerciseConfigs = emptyMap(),
                saveError = null,
                successMessage = null
            )
        }
    }

    fun startEditing(routineId: Long) {

        val state = _uiState.value

        if (!state.canManageRoutines) return

        val routine = state.routines
            .firstOrNull {
                it.id == routineId
            } ?: return

        _uiState.update {
            it.copy(
                isFormOpen = true,
                editingRoutine = routine,
                name = routine.name,
                description = routine.description,
                selectedExerciseIds =
                    routine.exerciseIds.toList(),
                exerciseConfigs =
                    routine.exercises.associateBy {
                        it.exerciseId
                    },
                saveError = null,
                successMessage = null
            )
        }
    }

    fun onNameChange(value: String) {

        if (!_uiState.value.formEnabled) return

        _uiState.update {
            it.copy(
                name = value,
                saveError = null
            )
        }
    }

    fun onDescriptionChange(value: String) {

        if (!_uiState.value.formEnabled) return

        _uiState.update {
            it.copy(
                description = value,
                saveError = null
            )
        }
    }

    fun updateExerciseConfig(
        exerciseId: String,
        sets: Int,
        reps: Int
    ) {

        val state = _uiState.value

        if (!state.formEnabled) return

        if (!state.isExerciseSelected(exerciseId)) return

        if (sets !in RoutineExercise.MIN_SETS..
                RoutineExercise.MAX_SETS
        ) return

        if (reps !in RoutineExercise.MIN_REPS..
                RoutineExercise.MAX_REPS
        ) return

        _uiState.update {
            it.copy(
                exerciseConfigs =
                    it.exerciseConfigs + (
                            exerciseId to
                                    RoutineExercise(
                                        exerciseId = exerciseId,
                                        sets = sets,
                                        reps = reps
                                    )
                            ),
                saveError = null
            )
        }
    }

    fun toggleExercise(exerciseId: String) {

        val state = _uiState.value

        if (!state.formEnabled) return

        val isSelected =
            state.isExerciseSelected(exerciseId)

        if (!isSelected &&
            (
                    state.isCatalogLoading ||
                            state.catalogError != null ||
                            state.availableExercises.none {
                                it.id == exerciseId
                            }
                    )
        ) return

        _uiState.update {

            val updatedIds =
                if (exerciseId in it.selectedExerciseIds) {

                    it.selectedExerciseIds.filterNot {
                            id -> id == exerciseId
                    }

                } else {

                    it.selectedExerciseIds + exerciseId
                }

            val updatedConfigs =
                if (exerciseId in it.exerciseConfigs) {

                    it.exerciseConfigs

                } else {

                    it.exerciseConfigs + (
                            exerciseId to
                                    RoutineExercise(
                                        exerciseId = exerciseId
                                    )
                            )
                }

            it.copy(
                selectedExerciseIds = updatedIds,
                exerciseConfigs = updatedConfigs,
                saveError = null
            )
        }
    }

    fun moveExerciseUp(exerciseId: String) {

        moveExercise(
            exerciseId = exerciseId,
            direction = -1
        )
    }

    fun moveExerciseDown(exerciseId: String) {

        moveExercise(
            exerciseId = exerciseId,
            direction = 1
        )
    }

    private fun moveExercise(
        exerciseId: String,
        direction: Int
    ) {

        if (direction != -1 &&
            direction != 1
        ) return

        _uiState.update { state ->

            if (!state.formEnabled) {
                return@update state
            }

            val currentIndex =
                state.selectedExerciseIds
                    .indexOf(exerciseId)

            if (currentIndex == -1) {
                return@update state
            }

            val targetIndex =
                currentIndex + direction

            if (
                targetIndex !in
                state.selectedExerciseIds.indices
            ) {
                return@update state
            }

            val reorderedIds =
                state.selectedExerciseIds
                    .toMutableList()

            val movedExercise =
                reorderedIds.removeAt(currentIndex)

            reorderedIds.add(
                targetIndex,
                movedExercise
            )

            state.copy(
                selectedExerciseIds =
                    reorderedIds.toList(),
                saveError = null
            )
        }
    }

    fun clearSelectedExercises() {

        if (!_uiState.value.formEnabled) return

        _uiState.update {
            it.copy(
                selectedExerciseIds = emptyList(),
                exerciseConfigs = emptyMap(),
                saveError = null
            )
        }
    }

    fun cancelForm() {

        if (!_uiState.value.formEnabled) return

        _uiState.update {
            it.copy(
                isFormOpen = false,
                editingRoutine = null,
                name = "",
                description = "",
                selectedExerciseIds = emptyList(),
                exerciseConfigs = emptyMap(),
                saveError = null
            )
        }
    }

    fun saveRoutine() {

        val state = _uiState.value

        if (!state.formEnabled) return

        val validationError =
            state.nameError ?:
            state.descriptionError ?:
            state.exercisesError

        if (validationError != null) {

            _uiState.update {
                it.copy(saveError = validationError)
            }

            return
        }

        if (!state.canSave) return

        _uiState.update {
            it.copy(
                isSaving = true,
                saveError = null,
                successMessage = null
            )
        }

        viewModelScope.launch {

            try {

                val original = state.editingRoutine

                if (original != null) {

                    val exercises =
                        state.selectedRoutineExercises

                    val updatedRoutine = original.copy(
                        name = state.name.trim(),
                        description =
                            state.description.trim(),
                        exercises = exercises,
                        updatedAtMillis = maxOf(
                            System.currentTimeMillis(),
                            original.updatedAtMillis
                        )
                    )

                    routineRepository.update(
                        updatedRoutine
                    )

                } else {

                    val newRoutine = ExerciseRoutine(
                        name = state.name.trim(),
                        description =
                            state.description.trim(),
                        exercises =
                            state.selectedRoutineExercises
                    )

                    routineRepository.insert(newRoutine)
                }

                _uiState.update {
                    it.copy(
                        isFormOpen = false,
                        editingRoutine = null,
                        name = "",
                        description = "",
                        selectedExerciseIds = emptyList(),
                        exerciseConfigs = emptyMap(),
                        saveError = null,
                        successMessage =
                            if (state.isEditing) {
                                "Rutina actualizada correctamente"
                            } else {
                                "Rutina creada correctamente"
                            }
                    )
                }

            } catch (exception: CancellationException) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {
                    it.copy(
                        saveError =
                            if (state.isEditing) {
                                "No se pudo actualizar la rutina. Inténtalo nuevamente."
                            } else {
                                "No se pudo guardar la rutina. Inténtalo nuevamente."
                            }
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(isSaving = false)
                }
            }
        }
    }

    fun requestDelete(routineId: Long) {

        val state = _uiState.value

        if (!state.canManageRoutines) return

        val routine = state.routines
            .firstOrNull {
                it.id == routineId
            } ?: return

        _uiState.update {
            it.copy(
                routineToDelete = routine,
                deleteError = null,
                successMessage = null
            )
        }
    }

    fun cancelDelete() {

        if (_uiState.value.isDeleting) return

        _uiState.update {
            it.copy(
                routineToDelete = null,
                deleteError = null
            )
        }
    }

    fun confirmDelete() {

        val state = _uiState.value

        if (state.isBusy ||
            state.isFormOpen
        ) return

        val routine = state.routineToDelete
            ?: return

        _uiState.update {
            it.copy(
                isDeleting = true,
                deleteError = null,
                successMessage = null
            )
        }

        viewModelScope.launch {

            try {

                routineRepository.deleteById(
                    routine.id
                )

                _uiState.update {
                    it.copy(
                        routineToDelete = null,
                        deleteError = null,
                        successMessage =
                            "Rutina eliminada correctamente"
                    )
                }

            } catch (exception: CancellationException) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {
                    it.copy(
                        deleteError =
                            "No se pudo eliminar la rutina. Inténtalo nuevamente."
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(isDeleting = false)
                }
            }
        }
    }

    fun clearSuccessMessage() {

        _uiState.update {
            it.copy(successMessage = null)
        }
    }

    companion object {

        fun factory(
            routineRepository: RoutineRepository,
            exerciseRepository: ExerciseRepository
        ): ViewModelProvider.Factory =
            viewModelFactory {

                initializer {

                    RoutineViewModel(
                        routineRepository = routineRepository,
                        exerciseRepository = exerciseRepository
                    )
                }
            }
    }
}