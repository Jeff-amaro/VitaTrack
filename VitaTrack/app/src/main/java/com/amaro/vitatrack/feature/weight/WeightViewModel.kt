package com.amaro.vitatrack.feature.weight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.amaro.vitatrack.domain.model.WeightRecord
import com.amaro.vitatrack.domain.repository.WeightRepository
import com.amaro.vitatrack.domain.weight.WeightAnalytics
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WeightViewModel(

    private val repository: WeightRepository

) : ViewModel() {

    private val _uiState =
        MutableStateFlow(WeightUiState())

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
                                summary =
                                    WeightAnalytics.summarize(
                                        records = records
                                    ),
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
                            "No se pudieron cargar los registros de peso."
                    )
                }
            }
        }
    }

    fun retryLoading() {

        val state = _uiState.value

        if (state.isLoading ||
            state.loadError == null
        ) return

        observeRecords()
    }

    fun startCreating() {

        val state = _uiState.value

        if (state.isFormOpen ||
            state.isSaving ||
            state.isDeleting
        ) return

        val latestWeight = state.records
            .firstOrNull()
            ?.weightKg
            ?: DEFAULT_WEIGHT_KG

        _uiState.update {
            it.copy(
                isFormOpen = true,
                editingRecord = null,
                weightInput =
                    WeightDateUtils.formatWeight(
                        latestWeight
                    ),
                selectedDateMillis =
                    WeightDateUtils.startOfDay(
                        System.currentTimeMillis()
                    ),
                notes = "",
                saveError = null,
                deleteError = null,
                successMessage = null
            )
        }
    }

    fun startEditing(
        record: WeightRecord
    ) {

        val state = _uiState.value

        if (state.isSaving ||
            state.isDeleting
        ) return

        _uiState.update {
            it.copy(
                isFormOpen = true,
                editingRecord = record,
                weightInput =
                    WeightDateUtils.formatWeight(
                        record.weightKg
                    ),
                selectedDateMillis =
                    WeightDateUtils.startOfDay(
                        record.recordedAtMillis
                    ),
                notes = record.notes,
                saveError = null,
                deleteError = null,
                successMessage = null
            )
        }
    }

    fun updateWeightInput(
        value: String
    ) {

        val filtered = value
            .filter { character ->

                character.isDigit() ||
                        character == '.' ||
                        character == ','
            }
            .take(MAX_WEIGHT_INPUT_LENGTH)

        _uiState.update {
            it.copy(
                weightInput = filtered,
                saveError = null
            )
        }
    }

    fun stepWeight(
        deltaKg: Double
    ) {

        val state = _uiState.value

        if (!state.formEnabled) return

        val current = state.weightValue
            ?: DEFAULT_WEIGHT_KG

        val next = WeightAnalytics
            .roundToTenths(current + deltaKg)
            .coerceIn(
                WeightRecord.MIN_WEIGHT_KG,
                WeightRecord.MAX_WEIGHT_KG
            )

        _uiState.update {
            it.copy(
                weightInput =
                    WeightDateUtils.formatWeight(next),
                saveError = null
            )
        }
    }

    fun updateSelectedDate(
        dayMillis: Long
    ) {

        if (!_uiState.value.formEnabled) return

        _uiState.update {
            it.copy(
                selectedDateMillis =
                    WeightDateUtils.startOfDay(dayMillis),
                saveError = null
            )
        }
    }

    fun updateNotes(
        value: String
    ) {

        if (!_uiState.value.formEnabled) return

        _uiState.update {
            it.copy(
                notes = value.take(
                    WeightRecord.MAX_NOTES_LENGTH + 1
                ),
                saveError = null
            )
        }
    }

    fun cancelForm() {

        val state = _uiState.value

        if (state.isSaving ||
            state.isDeleting
        ) return

        _uiState.update {
            it.copy(
                isFormOpen = false,
                editingRecord = null,
                weightInput = "",
                selectedDateMillis = 0L,
                notes = "",
                saveError = null,
                deleteError = null
            )
        }
    }

    fun save() {

        val state = _uiState.value

        if (!state.canSave) return

        val weight = state.weightValue ?: return
        val editingRecord = state.editingRecord
        val selectedDate = state.selectedDateMillis

        val now = System.currentTimeMillis()

        val recordedAt = WeightDateUtils
            .combineDateWithTime(
                dateMillis = selectedDate,
                timeSourceMillis = editingRecord
                    ?.recordedAtMillis
                    ?: now
            )

        val record = WeightRecord(
            id = editingRecord?.id ?: 0L,
            weightKg = weight,
            recordedAtMillis = recordedAt,
            notes = state.notes.trim()
        )

        _uiState.update {
            it.copy(
                isSaving = true,
                saveError = null
            )
        }

        viewModelScope.launch {

            try {

                if (editingRecord == null) {

                    repository.insert(record)

                } else {

                    repository.update(record)
                }

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        isFormOpen = false,
                        editingRecord = null,
                        weightInput = "",
                        selectedDateMillis = 0L,
                        notes = "",
                        saveError = null,
                        successMessage =
                            if (editingRecord == null) {

                                "Peso registrado correctamente."

                            } else {

                                "Peso actualizado correctamente."
                            }
                    )
                }

            } catch (exception: CancellationException) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        saveError =
                            "No se pudo guardar el registro. Inténtalo nuevamente."
                    )
                }
            }
        }
    }

    fun requestDeleteEditing() {

        val state = _uiState.value

        if (!state.formEnabled) return

        val record = state.editingRecord
            ?: return

        _uiState.update {
            it.copy(
                recordToDelete = record,
                deleteError = null
            )
        }
    }

    fun cancelDelete() {

        if (_uiState.value.isDeleting) return

        _uiState.update {
            it.copy(
                recordToDelete = null,
                deleteError = null
            )
        }
    }

    fun confirmDelete() {

        val state = _uiState.value
        val record = state.recordToDelete
            ?: return

        if (state.isDeleting) return

        _uiState.update {
            it.copy(
                isDeleting = true,
                deleteError = null
            )
        }

        viewModelScope.launch {

            try {

                repository.deleteById(record.id)

                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        isFormOpen = false,
                        editingRecord = null,
                        weightInput = "",
                        selectedDateMillis = 0L,
                        notes = "",
                        recordToDelete = null,
                        deleteError = null,
                        successMessage =
                            "Registro eliminado correctamente."
                    )
                }

            } catch (exception: CancellationException) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        deleteError =
                            "No se pudo eliminar el registro. Inténtalo nuevamente."
                    )
                }
            }
        }
    }

    fun dismissSuccessMessage() {

        _uiState.update {
            it.copy(successMessage = null)
        }
    }

    companion object {

        private const val DEFAULT_WEIGHT_KG =
            70.0

        private const val MAX_WEIGHT_INPUT_LENGTH =
            6

        fun factory(
            repository: WeightRepository
        ): ViewModelProvider.Factory =
            viewModelFactory {

                initializer {

                    WeightViewModel(
                        repository = repository
                    )
                }
            }
    }
}
