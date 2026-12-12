package com.amaro.vitatrack.feature.equipment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.amaro.vitatrack.domain.model.EquipmentCategory
import com.amaro.vitatrack.domain.model.ExerciseEquipment
import com.amaro.vitatrack.domain.repository.EquipmentRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class EquipmentViewModel(

    private val repository:
    EquipmentRepository

) : ViewModel() {

    private val _uiState =
        MutableStateFlow(
            EquipmentUiState()
        )

    val uiState =
        _uiState.asStateFlow()

    init {

        loadContent()
    }

    private fun loadContent() {

        _uiState.update {

            it.copy(
                isLoading = true,
                loadError = null
            )
        }

        try {

            val materials =
                repository.getAll()
                    .distinctBy {

                        it.equipment
                    }

            val exercisesByEquipment =
                materials.associate { info ->

                    info.equipment to
                            repository
                                .getRelatedExercises(
                                    info.equipment
                                )
                }

            val withoutEquipment =
                repository
                    .getExercisesWithoutEquipment()

            _uiState.update { state ->

                val validSelection =
                    state.selectedEquipment
                        ?.takeIf { equipment ->

                            materials.any {

                                it.equipment ==
                                        equipment
                            }
                        }

                state.copy(

                    materials =
                        materials,

                    exercisesByEquipment =
                        exercisesByEquipment,

                    exercisesWithoutEquipment =
                        withoutEquipment,

                    selectedEquipment =
                        if (
                            state.showWithoutEquipment
                        ) {

                            null

                        } else {

                            validSelection
                        },

                    isLoading = false,

                    loadError = null
                )
            }

        } catch (
            exception: CancellationException
        ) {

            throw exception

        } catch (_: Exception) {

            _uiState.update {

                it.copy(

                    materials =
                        emptyList(),

                    exercisesByEquipment =
                        emptyMap(),

                    exercisesWithoutEquipment =
                        emptyList(),

                    isLoading = false,

                    loadError =
                        "No se pudo cargar el catálogo de materiales."
                )
            }
        }
    }

    fun onSearchChange(
        query: String
    ) {

        _uiState.update {

            it.copy(
                searchQuery = query
            )
        }
    }

    fun onCategoryChange(
        category: EquipmentCategory?
    ) {

        _uiState.update {

            it.copy(
                selectedCategory =
                    category
            )
        }
    }

    fun clearFilters() {

        _uiState.update {

            it.copy(

                searchQuery = "",

                selectedCategory = null
            )
        }
    }

    fun openEquipment(
        equipment: ExerciseEquipment
    ) {

        val state =
            _uiState.value

        if (!state.isReady) {

            return
        }

        val exists =
            state.materials.any {

                it.equipment ==
                        equipment
            }

        if (!exists) {

            return
        }

        _uiState.update {

            it.copy(

                selectedEquipment =
                    equipment,

                showWithoutEquipment =
                    false
            )
        }
    }

    fun openWithoutEquipment() {

        if (!_uiState.value.isReady) {

            return
        }

        _uiState.update {

            it.copy(

                selectedEquipment =
                    null,

                showWithoutEquipment =
                    true
            )
        }
    }

    fun closeDetail() {

        _uiState.update {

            it.copy(

                selectedEquipment =
                    null,

                showWithoutEquipment =
                    false
            )
        }
    }

    fun retryLoading() {

        if (!_uiState.value.canRetry) {

            return
        }

        loadContent()
    }

    companion object {

        fun factory(
            repository: EquipmentRepository
        ): ViewModelProvider.Factory =

            viewModelFactory {

                initializer {

                    EquipmentViewModel(
                        repository = repository
                    )
                }
            }
    }
}