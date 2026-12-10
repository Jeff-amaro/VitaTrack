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
            state.isSaving ||
            state.loadError == null
        ) return

        observeSessions()
    }

    fun retryRoutines() {

        val state = _uiState.value

        if (state.isRoutinesLoading ||
            state.isSaving ||
            state.routinesError == null
        ) return

        observeRoutines()
    }

    fun retryCatalog() {

        val state = _uiState.value

        if (state.isCatalogLoading ||
            state.isSaving ||
            state.catalogError == null
        ) return

        loadExercises()
    }

    fun startCreating() {

        openForm(null)
    }

    fun startFromRoutine(
        routineId: Long
    ) {

        val state = _uiState.value

        if (!state.canStartSession ||
            state.isRoutinesLoading ||
            state.routinesError != null
        ) return

        val routine = state.routines
            .firstOrNull {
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
                pendingSession = null,
                lastSavedSessionId = null,
                isFormOpen = true,
                saveError = null,
                successMessage = null
            )
        }
    }

    fun onRoutineChange(
        routineId: Long?
    ) {

        val state = _uiState.value

        if (!state.formEnabled) return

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

        val previousRoutineName =
            state.sourceRoutine?.name

        val updatedTitle = if (
            state.title.isBlank() ||
            state.title == previousRoutineName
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

    fun onTitleChange(
        value: String
    ) {

        if (!_uiState.value.formEnabled) return

        _uiState.update {

            it.copy(
                title = value,
                saveError = null
            )
        }
    }

    fun onNotesChange(
        value: String
    ) {

        if (!_uiState.value.formEnabled) return

        _uiState.update {

            it.copy(
                notes = value,
                saveError = null
            )
        }
    }

    fun onDurationChange(
        value: String
    ) {

        if (!_uiState.value.formEnabled) return

        _uiState.update {

            it.copy(
                durationInput = value,
                saveError = null
            )
        }
    }

    fun toggleExercise(
        exerciseId: String
    ) {

        val state = _uiState.value

        if (!state.formEnabled) return

        val isSelected =
            state.isExerciseSelected(exerciseId)

        if (!isSelected &&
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

                it.selectedExerciseIds +
                        exerciseId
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

                it.copy(
                    saveError = validationError
                )
            }

            return
        }

        if (!state.canReview) return

        val session = ExerciseSession(

            title = state.title.trim(),

            sourceRoutineId =
                state.sourceRoutineId,

            exerciseIds =
                state.selectedExerciseIds.toList(),

            recordedAtMillis =
                state.recordedAtMillis,

            durationMinutes =
                state.durationMinutes,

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

        if (state.isSaving ||
            !state.isSummaryOpen
        ) return

        _uiState.update {

            it.copy(
                pendingSession = null,
                saveError = null
            )
        }
    }

    fun cancelSession() {

        val state = _uiState.value

        if (state.isSaving ||
            !state.isFormOpen
        ) return

        _uiState.update {

            it.copy(
                title = "",
                notes = "",
                durationInput = "",
                sourceRoutine = null,
                selectedExerciseIds = emptyList(),
                recordedAtMillis = 0L,
                pendingSession = null,
                isFormOpen = false,
                saveError = null
            )
        }
    }

    fun saveSession() {

        val state = _uiState.value

        if (!state.canSave) return

        val session =
            state.pendingSession ?: return

        _uiState.update {

            it.copy(
                isSaving = true,
                saveError = null,
                successMessage = null
            )
        }

        viewModelScope.launch {

            try {

                val sessionId =
                    sessionRepository.insert(
                        session
                    )

                _uiState.update {

                    it.copy(
                        title = "",
                        notes = "",
                        durationInput = "",
                        sourceRoutine = null,
                        selectedExerciseIds = emptyList(),
                        recordedAtMillis = 0L,
                        pendingSession = null,
                        lastSavedSessionId = sessionId,
                        isFormOpen = false,
                        saveError = null,
                        successMessage =
                            "Sesión registrada correctamente"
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

                    it.copy(
                        isSaving = false
                    )
                }
            }
        }
    }

    fun clearSuccessMessage() {

        _uiState.update {

            it.copy(
                successMessage = null
            )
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