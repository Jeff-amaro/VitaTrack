package com.amaro.vitatrack.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.amaro.vitatrack.domain.model.ExerciseCategory
import com.amaro.vitatrack.domain.repository.ExerciseRepository
import com.amaro.vitatrack.domain.repository.FavoriteExerciseRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LibraryViewModel(
    private val repository: ExerciseRepository,
    private val favoritesRepository:
    FavoriteExerciseRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(LibraryUiState())

    val uiState = _uiState.asStateFlow()

    private var favoritesJob: Job? = null

    init {

        loadExercises()

        observeFavorites()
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

    private fun observeFavorites() {

        favoritesJob?.cancel()

        _uiState.update {

            it.copy(
                favoritesLoading = true,
                favoritesReadError = null
            )
        }

        favoritesJob = viewModelScope.launch {

            try {

                favoritesRepository
                    .observeFavorites()
                    .collect { favorites ->

                        _uiState.update {

                            it.copy(
                                favoriteIds = favorites,
                                favoritesLoading = false,
                                favoritesReadError = null
                            )
                        }
                    }

            } catch (exception: CancellationException) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {

                    it.copy(
                        favoritesLoading = false,
                        showOnlyFavorites = false,
                        favoritesReadError =
                            "No se pudieron cargar los favoritos."
                    )
                }
            }
        }
    }

    fun retryFavorites() {

        val state = _uiState.value

        if (state.favoritesLoading ||
            state.isUpdatingFavorite ||
            state.favoritesReadError == null
        ) return

        observeFavorites()
    }

    fun toggleFavorite(exerciseId: String) {

        val state = _uiState.value

        if (!state.canUpdateFavorites ||
            state.exercises.none {
                it.id == exerciseId
            }
        ) return

        _uiState.update {

            it.copy(
                isUpdatingFavorite = true,
                favoriteSaveError = null
            )
        }

        viewModelScope.launch {

            try {

                val favorites =
                    favoritesRepository.toggleFavorite(
                        exerciseId
                    )

                _uiState.update {

                    it.copy(
                        favoriteIds = favorites,
                        favoriteSaveError = null
                    )
                }

            } catch (exception: CancellationException) {

                throw exception

            } catch (_: Exception) {

                _uiState.update {

                    it.copy(
                        favoriteSaveError =
                            "No se pudo actualizar el favorito. Inténtalo nuevamente."
                    )
                }

            } finally {

                _uiState.update {

                    it.copy(
                        isUpdatingFavorite = false
                    )
                }
            }
        }
    }

    fun onFavoritesFilterChange(
        enabled: Boolean
    ) {

        if (enabled &&
            !_uiState.value.canUpdateFavorites
        ) return

        _uiState.update {

            it.copy(
                showOnlyFavorites = enabled
            )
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
                    LibraryEquipmentFilter.ALL,
                showOnlyFavorites = false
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
            repository: ExerciseRepository,
            favoritesRepository:
            FavoriteExerciseRepository
        ): ViewModelProvider.Factory =
            viewModelFactory {

                initializer {

                    LibraryViewModel(
                        repository = repository,
                        favoritesRepository =
                            favoritesRepository
                    )
                }
            }
    }
}