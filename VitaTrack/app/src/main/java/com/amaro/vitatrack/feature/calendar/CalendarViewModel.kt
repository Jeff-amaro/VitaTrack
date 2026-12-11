package com.amaro.vitatrack.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.amaro.vitatrack.domain.calendar.CalendarDateUtils
import com.amaro.vitatrack.domain.model.CalendarDate
import com.amaro.vitatrack.domain.model.CalendarEntryType
import com.amaro.vitatrack.domain.model.CalendarMonth
import com.amaro.vitatrack.domain.repository.CalendarRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.TimeZone

class CalendarViewModel(

    private val repository: CalendarRepository,

    timeZone: TimeZone = TimeZone.getDefault(),

    private val nowMillis: () -> Long = {
        System.currentTimeMillis()
    }

) : ViewModel() {

    private val calendarTimeZone =
        timeZone.clone() as TimeZone

    private val initialDate =
        CalendarDateUtils.dateOf(
            timestamp = nowMillis(),
            timeZone = calendarTimeZone
        )

    private val _uiState =
        MutableStateFlow(
            CalendarUiState(
                today = initialDate,
                selectedDate = initialDate,
                visibleMonth =
                    initialDate.calendarMonth
            )
        )

    val uiState = _uiState.asStateFlow()

    private var observationJob: Job? = null

    init {

        observeEntries()
    }

    private fun observeEntries() {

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
                    .map { entries ->

                        entries.groupBy { entry ->

                            CalendarDateUtils.dateOf(
                                timestamp =
                                    entry.recordedAtMillis,
                                timeZone =
                                    calendarTimeZone
                            )
                        }
                    }
                    .flowOn(Dispatchers.Default)
                    .collect { groupedEntries ->

                        _uiState.update {

                            it.copy(
                                entriesByDate =
                                    groupedEntries,
                                isLoading = false,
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
                        entriesByDate = emptyMap(),
                        isLoading = false,
                        loadError =
                            "No se pudieron cargar los registros del calendario."
                    )
                }
            }
        }
    }

    fun retryLoading() {

        val state = _uiState.value

        if (
            state.isLoading ||
            state.loadError == null
        ) return

        observeEntries()
    }

    fun previousMonth() {

        val previous =
            _uiState.value.visibleMonth
                .previousMonth()
                ?: return

        selectMonth(previous)
    }

    fun nextMonth() {

        val next =
            _uiState.value.visibleMonth
                .nextMonth()
                ?: return

        selectMonth(next)
    }

    private fun selectMonth(
        month: CalendarMonth
    ) {

        val firstDate = CalendarDate(
            year = month.year,
            month = month.month,
            day = 1
        )

        _uiState.update {

            it.copy(
                visibleMonth = month,
                selectedDate = firstDate
            )
        }
    }

    fun selectDate(
        date: CalendarDate
    ) {

        _uiState.update { state ->

            if (!state.visibleMonth.contains(date)) {

                state

            } else {

                state.copy(
                    selectedDate = date
                )
            }
        }
    }

    fun refreshToday() {

        val currentDate =
            CalendarDateUtils.dateOf(
                timestamp = nowMillis(),
                timeZone = calendarTimeZone
            )

        _uiState.update {

            it.copy(
                today = currentDate
            )
        }
    }

    fun goToToday() {

        val currentDate =
            CalendarDateUtils.dateOf(
                timestamp = nowMillis(),
                timeZone = calendarTimeZone
            )

        _uiState.update {

            it.copy(
                today = currentDate,
                selectedDate = currentDate,
                visibleMonth =
                    currentDate.calendarMonth
            )
        }
    }

    fun onFilterChange(
        type: CalendarEntryType?
    ) {

        _uiState.update {

            it.copy(
                selectedType = type
            )
        }
    }

    fun clearFilter() {

        onFilterChange(null)
    }

    companion object {

        fun factory(
            repository: CalendarRepository
        ): ViewModelProvider.Factory =
            viewModelFactory {

                initializer {

                    CalendarViewModel(
                        repository = repository
                    )
                }
            }
    }
}