package com.amaro.vitatrack.feature.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.amaro.vitatrack.domain.calendar.CalendarDateUtils
import com.amaro.vitatrack.domain.model.AnalyticsPeriod
import com.amaro.vitatrack.domain.repository.AnalyticsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.TimeZone

class AnalyticsViewModel(

    private val repository:
    AnalyticsRepository,

    timeZone: TimeZone =
        TimeZone.getDefault(),

    private val nowMillis: () -> Long = {

        System.currentTimeMillis()
    }

) : ViewModel() {

    private val analyticsTimeZone =
        timeZone.clone() as TimeZone

    private val initialDate =
        CalendarDateUtils.dateOf(
            timestamp = nowMillis(),
            timeZone = analyticsTimeZone
        )

    private val _uiState =
        MutableStateFlow(
            AnalyticsUiState(
                today = initialDate
            )
        )

    val uiState =
        _uiState.asStateFlow()

    private val dateRanges =
        _uiState
            .map { state ->

                state.dateRange
            }
            .distinctUntilChanged()

    private var observationJob: Job? = null

    init {

        observeSummary()
    }

    private fun observeSummary() {

        observationJob?.cancel()

        _uiState.update {

            it.copy(
                summary = null,
                loadError = null
            )
        }

        observationJob =
            viewModelScope.launch {

                try {

                    repository.observeSummary(

                        dateRanges = dateRanges,

                        timeZone =
                            analyticsTimeZone

                    ).collect { summary ->

                        _uiState.update {

                            it.copy(
                                summary = summary,
                                loadError = null
                            )
                        }
                    }

                } catch (
                    exception: CancellationException
                ) {

                    throw exception

                } catch (_: Exception) {

                    _uiState.update {

                        it.copy(

                            summary = null,

                            loadError =
                                "No se pudo cargar el análisis personal. Inténtalo nuevamente."
                        )
                    }
                }
            }
    }

    fun onPeriodChange(
        period: AnalyticsPeriod
    ) {

        val currentDate =
            CalendarDateUtils.dateOf(

                timestamp = nowMillis(),

                timeZone = analyticsTimeZone
            )

        _uiState.update {

            it.copy(

                selectedPeriod = period,

                today = currentDate
            )
        }
    }

    fun refreshToday() {

        val currentDate =
            CalendarDateUtils.dateOf(

                timestamp = nowMillis(),

                timeZone = analyticsTimeZone
            )

        _uiState.update {

            it.copy(
                today = currentDate
            )
        }
    }

    fun retryLoading() {

        if (!_uiState.value.canRetry) {

            return
        }

        observeSummary()
    }

    companion object {

        fun factory(
            repository: AnalyticsRepository
        ): ViewModelProvider.Factory =

            viewModelFactory {

                initializer {

                    AnalyticsViewModel(
                        repository = repository
                    )
                }
            }
    }
}