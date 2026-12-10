package com.amaro.vitatrack.feature.records

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ActivityType
import com.amaro.vitatrack.domain.repository.ActivityRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RecordsViewModel(
    private val repository: ActivityRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(RecordsUiState())

    val uiState = _uiState.asStateFlow()

    init {
        observeActivities()
    }

    private fun observeActivities() {

        viewModelScope.launch {

            repository.observeAll()
                .catch {
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            loadError =
                                "No se pudieron cargar las actividades"
                        )
                    }
                }
                .collect { activities ->

                    _uiState.update { state ->
                        state.copy(
                            activities = activities,
                            isLoading = false,
                            loadError = null
                        )
                    }
                }
        }
    }

    fun onSearchQueryChange(value: String) {

        _uiState.update {
            it.copy(searchQuery = value)
        }
    }

    fun onFilterChange(value: ActivityType?) {

        _uiState.update {
            it.copy(selectedFilter = value)
        }
    }

    fun clearFilters() {

        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedFilter = null
            )
        }
    }

    fun onTitleChange(value: String) {

        _uiState.update {
            it.copy(
                title = value,
                saveError = null,
                successMessage = null
            )
        }
    }

    fun onTypeChange(value: ActivityType) {

        _uiState.update {
            it.copy(
                type = value,
                successMessage = null
            )
        }
    }

    fun onNotesChange(value: String) {

        _uiState.update {
            it.copy(
                notes = value,
                successMessage = null
            )
        }
    }

    fun startEditing(activity: ActivityRecord) {

        val state = _uiState.value

        if (state.isBusy ||
            state.isEditing ||
            state.hasDraft ||
            state.activityToDelete != null
        ) return

        _uiState.update {
            it.copy(
                editingActivity = activity,
                title = activity.title,
                type = activity.type,
                notes = activity.notes,
                saveError = null,
                successMessage = null
            )
        }
    }

    fun cancelForm() {

        if (_uiState.value.isBusy) return

        _uiState.update {
            it.copy(
                editingActivity = null,
                title = "",
                type = ActivityType.OTHER,
                notes = "",
                saveError = null,
                successMessage = null
            )
        }
    }

    fun saveActivity() {

        val state = _uiState.value

        if (state.isBusy ||
            state.activityToDelete != null
        ) return

        if (state.title.isBlank()) {

            _uiState.update {
                it.copy(
                    saveError =
                        "Ingresa el nombre de la actividad"
                )
            }

            return
        }

        _uiState.update {
            it.copy(
                isSaving = true,
                saveError = null,
                successMessage = null
            )
        }

        viewModelScope.launch {

            try {

                val original = state.editingActivity

                if (original != null) {

                    val updatedActivity = original.copy(
                        title = state.title.trim(),
                        type = state.type,
                        notes = state.notes.trim()
                    )

                    repository.update(updatedActivity)

                } else {

                    val newActivity = ActivityRecord(
                        title = state.title.trim(),
                        type = state.type,
                        notes = state.notes.trim()
                    )

                    repository.insert(newActivity)
                }

                _uiState.update {
                    it.copy(
                        editingActivity = null,
                        title = "",
                        type = ActivityType.OTHER,
                        notes = "",
                        saveError = null,
                        searchQuery = "",
                        selectedFilter = null,
                        successMessage = if (state.isEditing) {
                            "Actividad actualizada correctamente"
                        } else {
                            "Actividad registrada correctamente"
                        }
                    )
                }

            } catch (exception: CancellationException) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {
                    it.copy(
                        saveError = if (state.isEditing) {
                            "No se pudo actualizar la actividad"
                        } else {
                            "No se pudo guardar la actividad"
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

    fun requestDelete(activity: ActivityRecord) {

        val state = _uiState.value

        if (state.isBusy ||
            state.isEditing ||
            state.activityToDelete != null
        ) return

        _uiState.update {
            it.copy(
                activityToDelete = activity,
                deleteError = null,
                successMessage = null
            )
        }
    }

    fun cancelDelete() {

        if (_uiState.value.isDeleting) return

        _uiState.update {
            it.copy(
                activityToDelete = null,
                deleteError = null
            )
        }
    }

    fun confirmDelete() {

        val state = _uiState.value

        if (state.isBusy) return

        val activity = state.activityToDelete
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

                repository.deleteById(activity.id)

                _uiState.update {
                    it.copy(
                        activityToDelete = null,
                        successMessage =
                            "Actividad eliminada correctamente"
                    )
                }

            } catch (exception: CancellationException) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {
                    it.copy(
                        deleteError =
                            "No se pudo eliminar la actividad. Inténtalo nuevamente."
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(isDeleting = false)
                }
            }
        }
    }

    companion object {

        fun factory(
            repository: ActivityRepository
        ): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    RecordsViewModel(repository)
                }
            }
    }
}