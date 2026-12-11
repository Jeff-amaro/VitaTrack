package com.amaro.vitatrack.feature.bodymap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.amaro.vitatrack.domain.model.BodyMapView
import com.amaro.vitatrack.domain.model.BodyRegion
import com.amaro.vitatrack.domain.repository.BodyMapRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class BodyMapViewModel(

    private val repository:
    BodyMapRepository

) : ViewModel() {

    private val _uiState =
        MutableStateFlow(
            BodyMapUiState()
        )

    val uiState =
        _uiState.asStateFlow()

    init {

        loadContent()
    }

    private fun loadContent(

        view: BodyMapView =
            _uiState.value.selectedView,

        preferredRegion: BodyRegion? =
            _uiState.value.selectedRegion

    ) {

        _uiState.update {

            it.copy(
                selectedView = view,
                selectedRegion =
                    preferredRegion,
                regions = emptyList(),
                relatedExercises =
                    emptyList(),
                isLoading = true,
                loadError = null
            )
        }

        try {

            val regions =
                repository.getAll()

            val availableRegions =
                regions.filter { info ->

                    info.isVisibleIn(view)
                }

            val selectedInfo =
                availableRegions.firstOrNull {

                    it.region ==
                            preferredRegion

                } ?: availableRegions
                    .firstOrNull {

                        it.region ==
                                BodyRegion.FULL_BODY

                    } ?: availableRegions
                    .firstOrNull()

            val selectedRegion =
                selectedInfo?.region

            val relatedExercises =
                selectedRegion?.let { region ->

                    repository.getRelatedExercises(
                        region
                    )

                } ?: emptyList()

            _uiState.update {

                it.copy(
                    regions = regions,
                    selectedView = view,
                    selectedRegion =
                        selectedRegion,
                    relatedExercises =
                        relatedExercises,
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
                    regions = emptyList(),
                    relatedExercises =
                        emptyList(),
                    isLoading = false,
                    loadError =
                        "No se pudo cargar la información del mapa muscular."
                )
            }
        }
    }

    fun onViewChange(
        view: BodyMapView
    ) {

        val state = _uiState.value

        if (state.isLoading) {

            return
        }

        if (state.selectedView == view) {

            return
        }

        loadContent(
            view = view,
            preferredRegion =
                state.selectedRegion
        )
    }

    fun onRegionSelected(
        region: BodyRegion
    ) {

        val state = _uiState.value

        if (!state.isReady) {

            return
        }

        if (!state.isRegionAvailable(region)) {

            return
        }

        if (state.isRegionSelected(region)) {

            return
        }

        loadContent(
            view = state.selectedView,
            preferredRegion = region
        )
    }

    fun showFullBody() {

        onRegionSelected(
            BodyRegion.FULL_BODY
        )
    }

    fun resetSelection() {

        if (_uiState.value.isLoading) {

            return
        }

        loadContent(
            view = BodyMapView.FRONT,
            preferredRegion =
                BodyRegion.SHOULDERS
        )
    }

    fun retryLoading() {

        if (!_uiState.value.canRetry) {

            return
        }

        loadContent()
    }

    companion object {

        fun factory(
            repository: BodyMapRepository
        ): ViewModelProvider.Factory =

            viewModelFactory {

                initializer {

                    BodyMapViewModel(
                        repository = repository
                    )
                }
            }
    }
}