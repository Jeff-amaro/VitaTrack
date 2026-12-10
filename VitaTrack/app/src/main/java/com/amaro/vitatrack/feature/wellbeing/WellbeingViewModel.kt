package com.amaro.vitatrack.feature.wellbeing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.amaro.vitatrack.domain.model.MoodType
import com.amaro.vitatrack.domain.model.RestQuality
import com.amaro.vitatrack.domain.model.WellbeingRecord
import com.amaro.vitatrack.domain.repository.WellbeingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WellbeingViewModel(

    private val repository: WellbeingRepository

) : ViewModel() {

    private val _uiState =
        MutableStateFlow(WellbeingUiState())

    val uiState = _uiState.asStateFlow()

    private var observationJob: Job? = null

    init {

        observeRecords()
    }

    private fun observeRecords() {

        observationJob?.cancel()

        _uiState.update {

            it.copy(
                isLoading = true,
                loadError = null
            )
        }

        observationJob = viewModelScope.launch {

            try {

                repository.observeAll()
                    .collect { records ->

                        _uiState.update {

                            it.copy(
                                records = records,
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
                            "No se pudieron cargar los registros de bienestar."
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

        observeRecords()
    }

    fun startCreating() {

        val state = _uiState.value

        if (!state.canStartRecord) return

        _uiState.update {

            it.copy(
                mood = null,
                restQuality = null,
                notes = "",
                recordedAtMillis =
                    System.currentTimeMillis(),
                lastSavedRecordId = null,
                isFormOpen = true,
                saveError = null,
                successMessage = null
            )
        }
    }

    fun onMoodChange(
        value: MoodType?
    ) {

        if (!_uiState.value.formEnabled) return

        _uiState.update {

            it.copy(
                mood = value,
                saveError = null
            )
        }
    }

    fun onRestQualityChange(
        value: RestQuality?
    ) {

        if (!_uiState.value.formEnabled) return

        _uiState.update {

            it.copy(
                restQuality = value,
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

    fun clearForm() {

        if (!_uiState.value.formEnabled) return

        _uiState.update {

            it.copy(
                mood = null,
                restQuality = null,
                notes = "",
                saveError = null
            )
        }
    }

    fun cancelForm() {

        if (!_uiState.value.formEnabled) return

        _uiState.update {

            resetForm(it)
        }
    }

    private fun resetForm(
        state: WellbeingUiState
    ): WellbeingUiState {

        return state.copy(

            mood = null,

            restQuality = null,

            notes = "",

            recordedAtMillis = 0L,

            isFormOpen = false,

            saveError = null
        )
    }

    fun saveRecord() {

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

        if (!state.canSave) return

        val record = WellbeingRecord(

            mood = state.mood,

            restQuality = state.restQuality,

            notes = state.notes.trim(),

            recordedAtMillis =
                state.recordedAtMillis
        )

        _uiState.update {

            it.copy(
                isSaving = true,
                saveError = null,
                successMessage = null
            )
        }

        viewModelScope.launch {

            try {

                val recordId =
                    repository.insert(record)

                _uiState.update {

                    resetForm(it).copy(

                        lastSavedRecordId =
                            recordId,

                        successMessage =
                            "Registro de bienestar guardado correctamente"
                    )
                }

            } catch (exception: CancellationException) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {

                    it.copy(
                        saveError =
                            "No se pudo guardar el registro. Inténtalo nuevamente."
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
            repository: WellbeingRepository
        ): ViewModelProvider.Factory =
            viewModelFactory {

                initializer {

                    WellbeingViewModel(
                        repository = repository
                    )
                }
            }
    }
}