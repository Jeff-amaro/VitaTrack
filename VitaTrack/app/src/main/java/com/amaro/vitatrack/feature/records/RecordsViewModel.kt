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

    fun onTitleChange(value: String) {

        _uiState.update {
            it.copy(
                title = value,
                saveError = null
            )
        }
    }

    fun onTypeChange(value: ActivityType) {

        _uiState.update {
            it.copy(type = value)
        }
    }

    fun onNotesChange(value: String) {

        _uiState.update {
            it.copy(notes = value)
        }
    }

    fun saveActivity() {

        val state = _uiState.value

        if (state.isSaving) return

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
                saveError = null
            )
        }

        viewModelScope.launch {

            try {

                val activity = ActivityRecord(
                    title = state.title.trim(),
                    type = state.type,
                    notes = state.notes.trim()
                )

                repository.insert(activity)

                _uiState.update {
                    it.copy(
                        title = "",
                        type = ActivityType.OTHER,
                        notes = "",
                        saveError = null
                    )
                }

            } catch (exception: CancellationException) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {
                    it.copy(
                        saveError =
                            "No se pudo guardar la actividad"
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(isSaving = false)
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