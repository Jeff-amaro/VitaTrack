package com.amaro.vitatrack.feature.weight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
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

    companion object {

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
