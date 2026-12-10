package com.amaro.vitatrack.feature.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.amaro.vitatrack.domain.model.ExerciseRoutine
import com.amaro.vitatrack.domain.model.ExerciseSession
import com.amaro.vitatrack.domain.repository.ExerciseRepository
import com.amaro.vitatrack.domain.repository.RoutineRepository
import com.amaro.vitatrack.domain.repository.SessionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SessionViewModel(
    private val sessionRepository: SessionRepository,
    private val routineRepository: RoutineRepository,
    private val exerciseRepository: ExerciseRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(SessionUiState())

    val uiState = _uiState.asStateFlow()

    private var sessionsJob: Job? = null
    private var routinesJob: Job? = null

    init {
        loadExercises()
        observeSessions()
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

    private fun observeSessions() {

        sessionsJob?.cancel()

        _uiState.update {
            it.copy(
                isLoading = true,
                loadError = null
            )
        }

        sessionsJob = viewModelScope.launch {

            try {

                sessionRepository.observeAll()
                    .collect { sessions ->

                        _uiState.update {
                            it.copy(
                                sessions = sessions,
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
                            "No se pudieron cargar las sesiones."
                    )
                }
            }
        }
    }

    private fun observeRoutines() {

        routinesJob?.cancel()

        _uiState.update {
            it.copy(
                isRoutinesLoading = true,
                routinesError = null
            )
        }

        routinesJob = viewModelScope.launch {

            try {

                routineRepository.observeAll()
                    .collect { routines ->

                        _uiState.update {
                            it.copy(
                                routines = routines,
                                isRoutinesLoading = false,
                                routinesError = null
                            )
                        }
                    }

            } catch (exception: CancellationException) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {
                    it.copy(
                        isRoutinesLoading = false,
                        routinesError =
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

        observeSessions()
    }

    fun retryRoutines() {

        val state = _uiState.value

        if (state.isRoutinesLoading ||
            state.isBusy ||
            state.routinesError == null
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

    fun openHistory() {

        val state = _uiState.value

        if (state.isBusy ||
            state.isFormOpen ||
            state.sessionToDelete != null
        ) return

        _uiState.update {
            it.copy(isHistoryOpen = true)
        }
    }

    fun closeHistory() {

        val state = _uiState.value

        if (state.isBusy ||
            state.isFormOpen ||
            state.sessionToDelete != null
        ) return

        _uiState.update {
            it.copy(isHistoryOpen = false)
        }
    }

    fun startCreating() {

        openForm(null)
    }

    fun startFromRoutine(routineId: Long) {

        val state = _uiState.value

        if (!state.canStartSession ||
            state.isRoutinesLoading ||
            state.routinesError != null
        ) return

        val routine = state.routines.firstOrNull {
            it.id == routineId
        } ?: return

        openForm(routine)
    }

    private fun openForm(
        routine: ExerciseRoutine?
    ) {

        if (!_uiState.value.canStartSession) return

        _uiState.update {
            it.copy(
                title = routine?.name.orEmpty(),
                notes = "",
                durationInput = "",
                sourceRoutine = routine,
                selectedExerciseIds = emptyList(),
                recordedAtMillis =
                    System.currentTimeMillis(),
                editingSession = null,
                pendingSession = null,
                lastSavedSessionId = null,
                isHistoryOpen = false,
                isFormOpen = true,
                saveError = null,
                successMessage = null
            )
        }
    }

    fun startEditing(sessionId: Long) {

        val state = _uiState.value

        if (!state.canManageSessions) return

        val session = state.sessions.firstOrNull {
            it.id == sessionId
        } ?: return

        val routine = state.routines.firstOrNull {
            it.id == session.sourceRoutineId
        }

        _uiState.update {
            it.copy(
                title = session.title,
                notes = session.notes,
                durationInput =
                    session.durationMinutes
                        ?.toString().orEmpty(),
                sourceRoutine = routine,
                selectedExerciseIds =
                    session.exerciseIds.toList(),
                recordedAtMillis =
                    session.recordedAtMillis,
                editingSession = session,
                pendingSession = null,
                lastSavedSessionId = null,
                isHistoryOpen = true,
                isFormOpen = true,
                saveError = null,
                successMessage = null
            )
        }
    }

    fun onRoutineChange(routineId: Long?) {

        val state = _uiState.value

        if (!state.formEnabled ||
            state.isEditing
        ) return

        if (routineId == state.sourceRoutineId) return

        val routine = if (routineId == null) {

            null

        } else {

            if (state.isRoutinesLoading ||
                state.routinesError != null
            ) return

            state.routines.firstOrNull {
                it.id == routineId
            } ?: return
        }

        val updatedTitle = if (
            state.title.isBlank() ||
            state.title == state.sourceRoutine?.name
        ) {
            routine?.name.orEmpty()
        } else {
            state.title
        }

        _uiState.update {
            it.copy(
                sourceRoutine = routine,
                title = updatedTitle,
                saveError = null
            )
        }
    }

    fun onTitleChange(value: String) {

        if (!_uiState.value.formEnabled) return

        _uiState.update {
            it.copy(
                title = value,
                saveError = null
            )
        }
    }

    fun onNotesChange(value: String) {

        if (!_uiState.value.formEnabled) return

        _uiState.update {
            it.copy(
                notes = value,
                saveError = null
            )
        }
    }

    fun onDurationChange(value: String) {

        if (!_uiState.value.formEnabled) return

        _uiState.update {
            it.copy(
                durationInput = value,
                saveError = null
            )
        }
    }

    fun toggleExercise(exerciseId: String) {

        val state = _uiState.value

        if (!state.formEnabled) return

        val isSelected =
            state.isExerciseSelected(exerciseId)

        val isHistorical =
            state.editingSession?.containsExercise(
                exerciseId
            ) == true

        if (!isSelected &&
            !isHistorical &&
            (
                    !state.catalogAvailable ||
                            state.availableExercises.none {
                                it.id == exerciseId
                            }
                    )
        ) return

        _uiState.update {

            val updatedIds = if (
                exerciseId in it.selectedExerciseIds
            ) {
                it.selectedExerciseIds.filterNot {
                        id -> id == exerciseId
                }
            } else {
                it.selectedExerciseIds + exerciseId
            }

            it.copy(
                selectedExerciseIds = updatedIds,
                saveError = null
            )
        }
    }

    fun clearSelectedExercises() {

        if (!_uiState.value.formEnabled) return

        _uiState.update {
            it.copy(
                selectedExerciseIds = emptyList(),
                saveError = null
            )
        }
    }

    fun reviewSession() {

        val state = _uiState.value

        if (!state.formEnabled) return

        val validationError =
            state.validationError

        if (validationError != null) {

            _uiState.update {
                it.copy(saveError = validationError)
            }

            return
        }

        if (!state.canReview) return

        val session = ExerciseSession(
            id = state.editingSession?.id ?: 0L,
            title = state.title.trim(),
            sourceRoutineId = state.sourceRoutineId,
            exerciseIds =
                state.selectedExerciseIds.toList(),
            recordedAtMillis =
                state.recordedAtMillis,
            durationMinutes = state.durationMinutes,
            notes = state.notes.trim()
        )

        _uiState.update {
            it.copy(
                pendingSession = session,
                saveError = null
            )
        }
    }

    fun backToForm() {

        val state = _uiState.value

        if (state.isBusy ||
            !state.isSummaryOpen
        ) return

        _uiState.update {
            it.copy(
                pendingSession = null,
                saveError = null
            )
        }
    }

    private fun resetForm(
        state: SessionUiState
    ): SessionUiState {

        return state.copy(
            title = "",
            notes = "",
            durationInput = "",
            sourceRoutine = null,
            selectedExerciseIds = emptyList(),
            recordedAtMillis = 0L,
            editingSession = null,
            pendingSession = null,
            isFormOpen = false,
            saveError = null
        )
    }

    fun cancelSession() {

        val state = _uiState.value

        if (state.isBusy ||
            !state.isFormOpen
        ) return

        _uiState.update {
            resetForm(it)
        }
    }

    fun saveSession() {

        val state = _uiState.value

        if (!state.canSave) return

        val session = state.pendingSession ?: return

        _uiState.update {
            it.copy(
                isSaving = true,
                saveError = null,
                successMessage = null
            )
        }

        viewModelScope.launch {

            try {

                val sessionId = if (state.isEditing) {

                    sessionRepository.update(session)

                    session.id

                } else {

                    sessionRepository.insert(session)
                }

                _uiState.update {

                    resetForm(it).copy(
                        lastSavedSessionId = sessionId,
                        isHistoryOpen = state.isEditing,
                        successMessage =
                            if (state.isEditing) {
                                "Sesión actualizada correctamente"
                            } else {
                                "Sesión registrada correctamente"
                            }
                    )
                }

            } catch (exception: CancellationException) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {
                    it.copy(
                        saveError =
                            "No se pudo guardar la sesión. Inténtalo nuevamente."
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(isSaving = false)
                }
            }
        }
    }

    fun requestDelete(sessionId: Long) {

        val state = _uiState.value

        if (!state.canManageSessions) return

        val session = state.sessions.firstOrNull {
            it.id == sessionId
        } ?: return

        _uiState.update {
            it.copy(
                sessionToDelete = session,
                deleteError = null,
                successMessage = null
            )
        }
    }

    fun cancelDelete() {

        if (_uiState.value.isDeleting) return

        _uiState.update {
            it.copy(
                sessionToDelete = null,
                deleteError = null
            )
        }
    }

    fun confirmDelete() {

        val state = _uiState.value

        if (state.isBusy ||
            state.isFormOpen
        ) return

        val session =
            state.sessionToDelete ?: return

        _uiState.update {
            it.copy(
                isDeleting = true,
                deleteError = null,
                successMessage = null
            )
        }

        viewModelScope.launch {

            try {

                sessionRepository.deleteById(
                    session.id
                )

                _uiState.update {
                    it.copy(
                        sessionToDelete = null,
                        deleteError = null,
                        lastSavedSessionId =
                            if (
                                it.lastSavedSessionId ==
                                session.id
                            ) {
                                null
                            } else {
                                it.lastSavedSessionId
                            },
                        successMessage =
                            "Sesión eliminada correctamente"
                    )
                }

            } catch (exception: CancellationException) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {
                    it.copy(
                        deleteError =
                            "No se pudo eliminar la sesión. Inténtalo nuevamente."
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
            sessionRepository: SessionRepository,
            routineRepository: RoutineRepository,
            exerciseRepository: ExerciseRepository
        ): ViewModelProvider.Factory =
            viewModelFactory {

                initializer {

                    SessionViewModel(
                        sessionRepository =
                            sessionRepository,
                        routineRepository =
                            routineRepository,
                        exerciseRepository =
                            exerciseRepository
                    )
                }
            }
    }
}