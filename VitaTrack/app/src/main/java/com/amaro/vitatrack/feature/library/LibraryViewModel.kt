package com.amaro.vitatrack.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.amaro.vitatrack.domain.model.ExerciseCategory
import com.amaro.vitatrack.domain.repository.ExerciseRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LibraryViewModel(
    private val repository: ExerciseRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(LibraryUiState())

    val uiState = _uiState.asStateFlow()

    init {

        loadExercises()
    }

    private fun loadExercises() {

        _uiState.update {

            it.copy(
                isLoading = true,
                error = null
            )
        }

        try {

            val exercises = repository.getAll()

            _uiState.update {

                it.copy(
                    exercises = exercises,
                    isLoading = false,
                    error = null
                )
            }

        } catch (exception: CancellationException) {

            throw exception

        } catch (_: Exception) {

            _uiState.update {

                it.copy(
                    isLoading = false,
                    error = "No se pudo cargar la biblioteca de ejercicios."
                )
            }
        }
    }

    fun onSearchChange(value: String) {

        _uiState.update {

            it.copy(
                searchQuery = value
            )
        }
    }

    fun onCategoryChange(
        category: ExerciseCategory?
    ) {

        _uiState.update {

            it.copy(
                selectedCategory = category
            )
        }
    }

    fun onEquipmentChange(
        equipment: LibraryEquipmentFilter
    ) {

        _uiState.update {

            it.copy(
                selectedEquipment = equipment
            )
        }
    }

    fun clearFilters() {

        _uiState.update {

            it.copy(
                searchQuery = "",
                selectedCategory = null,
                selectedEquipment =
                    LibraryEquipmentFilter.ALL
            )
        }
    }

    fun retryLoading() {

        val state = _uiState.value

        if (state.isLoading ||
            state.error == null
        ) return

        loadExercises()
    }

    companion object {

        fun factory(
            repository: ExerciseRepository
        ): ViewModelProvider.Factory =
            viewModelFactory {

                initializer {

                    LibraryViewModel(repository)
                }
            }
    }
}