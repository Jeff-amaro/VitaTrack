package com.amaro.vitatrack

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.repository.AnalyticsRepositoryImpl
import com.amaro.vitatrack.domain.model.*
import com.amaro.vitatrack.domain.repository.CalendarRepository
import com.amaro.vitatrack.feature.analytics.AnalyticsUiState
import com.amaro.vitatrack.feature.analytics.AnalyticsViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.GregorianCalendar
import java.util.TimeZone
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

@RunWith(AndroidJUnit4::class)
class AnalyticsViewModelTest {

    private val store =
        ViewModelStore()

    private val owner =
        object : ViewModelStoreOwner {

            override val viewModelStore:
                    ViewModelStore
                get() = store
        }

    private val utc =
        TimeZone.getTimeZone("UTC")

    private val currentTime =
        AtomicLong(
            timestamp(
                month = 12,
                day = 11
            )
        )

    private lateinit var repository:
            FakeCalendarRepository

    private lateinit var viewModel:
            AnalyticsViewModel

    private fun onMainThread(
        action: () -> Unit
    ) {

        InstrumentationRegistry
            .getInstrumentation()
            .runOnMainSync {

                action()
            }
    }

    private fun createViewModel(
        entries: List<CalendarEntry> =
            emptyList(),
        failLoading: Boolean = false
    ) {

        onMainThread {

            repository =
                FakeCalendarRepository(
                    entries,
                    failLoading
                )

            val analyticsRepository =
                AnalyticsRepositoryImpl(
                    repository
                )

            val factory = viewModelFactory {

                initializer {

                    AnalyticsViewModel(
                        repository =
                            analyticsRepository,
                        timeZone = utc,
                        nowMillis = {
                            currentTime.get()
                        }
                    )
                }
            }

            viewModel =
                ViewModelProvider(
                    owner,
                    factory
                )[AnalyticsViewModel::class.java]
        }
    }

    private fun awaitState(
        predicate:
            (AnalyticsUiState) -> Boolean
    ): AnalyticsUiState {

        return runBlocking {

            withTimeout(10000L) {

                viewModel.uiState.first {

                    predicate(it)
                }
            }
        }
    }

    private fun awaitReady():
            AnalyticsUiState {

        return awaitState {

            it.isReady && !it.hasError
        }
    }

    @After
    fun tearDown() {

        onMainThread {

            store.clear()
        }
    }

    @Test
    fun viewModel_loadsCurrentMonthByDefault() {

        createViewModel(
            entries = sampleEntries()
        )

        val state = awaitReady()

        assertEquals(
            CalendarDate(2026, 12, 11),
            state.today
        )

        assertEquals(
            AnalyticsPeriod.THIS_MONTH,
            state.selectedPeriod
        )

        assertEquals(
            CalendarDate(2026, 12, 1),
            state.dateRange.startDate
        )

        assertEquals(
            3L,
            state.totalRecords
        )

        assertFalse(state.isLoading)

        assertTrue(state.hasRecords)
    }

    @Test
    fun viewModel_updatesSummaryWhenPeriodChanges() {

        createViewModel(
            entries = sampleEntries()
        )

        awaitReady()

        onMainThread {

            viewModel.onPeriodChange(
                AnalyticsPeriod.LAST_7_DAYS
            )
        }

        val week = awaitState {

            it.isReady &&
                    it.selectedPeriod ==
                    AnalyticsPeriod.LAST_7_DAYS
        }

        assertEquals(
            2L,
            week.totalRecords
        )

        assertEquals(
            CalendarDate(2026, 12, 5),
            week.dateRange.startDate
        )

        onMainThread {

            viewModel.onPeriodChange(
                AnalyticsPeriod.LAST_30_DAYS
            )
        }

        val month = awaitState {

            it.isReady &&
                    it.selectedPeriod ==
                    AnalyticsPeriod.LAST_30_DAYS
        }

        assertEquals(
            4L,
            month.totalRecords
        )
    }

    @Test
    fun viewModel_handlesRapidPeriodChanges() {

        createViewModel(
            entries = sampleEntries()
        )

        awaitReady()

        onMainThread {

            viewModel.onPeriodChange(
                AnalyticsPeriod.LAST_7_DAYS
            )

            viewModel.onPeriodChange(
                AnalyticsPeriod.THIS_MONTH
            )

            viewModel.onPeriodChange(
                AnalyticsPeriod.LAST_30_DAYS
            )
        }

        val state = awaitState {

            it.isReady &&
                    it.selectedPeriod ==
                    AnalyticsPeriod.LAST_30_DAYS
        }

        assertEquals(
            state.dateRange,
            state.currentSummary?.dateRange
        )

        assertEquals(
            4L,
            state.totalRecords
        )
    }

    @Test
    fun viewModel_refreshesDateAndPreservesPeriod() {

        createViewModel(
            entries = sampleEntries()
        )

        awaitReady()

        onMainThread {

            viewModel.onPeriodChange(
                AnalyticsPeriod.LAST_7_DAYS
            )
        }

        awaitState {

            it.isReady &&
                    it.selectedPeriod ==
                    AnalyticsPeriod.LAST_7_DAYS
        }

        onMainThread {

            currentTime.set(
                timestamp(
                    month = 12,
                    day = 15
                )
            )

            viewModel.refreshToday()
        }

        val refreshed = awaitState {

            it.isReady &&
                    it.today ==
                    CalendarDate(2026, 12, 15)
        }

        assertEquals(
            AnalyticsPeriod.LAST_7_DAYS,
            refreshed.selectedPeriod
        )

        assertEquals(
            CalendarDate(2026, 12, 9),
            refreshed.dateRange.startDate
        )

        assertEquals(
            1L,
            refreshed.totalRecords
        )
    }

    @Test
    fun viewModel_observesRecordsAndEmptyStates() {

        createViewModel()

        val initial = awaitReady()

        assertTrue(initial.isEmpty)

        repository.replaceEntries(
            sampleEntries()
        )

        val loaded = awaitState {

            it.isReady &&
                    it.totalRecords == 3L
        }

        assertTrue(loaded.hasRecords)

        assertEquals(
            1,
            loaded.countFor(
                CalendarEntryType.WELLBEING
            )
        )

        repository.replaceEntries(
            emptyList()
        )

        val empty = awaitState {

            it.isReady && it.isEmpty
        }

        assertFalse(empty.isLoading)

        assertEquals(
            0L,
            empty.totalRecords
        )
    }

    @Test
    fun viewModel_recoversFromLoadingError() {

        createViewModel(
            entries = sampleEntries(),
            failLoading = true
        )

        val error = awaitState {

            it.hasError
        }

        assertTrue(error.canRetry)

        assertNull(error.currentSummary)

        onMainThread {

            viewModel.onPeriodChange(
                AnalyticsPeriod.LAST_7_DAYS
            )

            viewModel.retryLoading()
        }

        val recovered = awaitReady()

        assertFalse(recovered.hasError)

        assertEquals(
            AnalyticsPeriod.LAST_7_DAYS,
            recovered.selectedPeriod
        )

        assertEquals(
            2L,
            recovered.totalRecords
        )
    }

    private fun sampleEntries():
            List<CalendarEntry> {

        return listOf(

            CalendarEntry.Activity(
                ActivityRecord(
                    id = 1L,
                    title = "Actividad de prueba",
                    type = ActivityType.OTHER,
                    recordedAtMillis =
                        timestamp(12, 2)
                )
            ),

            CalendarEntry.Session(
                ExerciseSession(
                    id = 1L,
                    title = "Sesión de prueba",
                    exerciseIds = listOf(
                        "mobility_001"
                    ),
                    recordedAtMillis =
                        timestamp(12, 8)
                )
            ),

            CalendarEntry.Wellbeing(
                WellbeingRecord(
                    id = 1L,
                    notes = "Observación temporal",
                    recordedAtMillis =
                        timestamp(12, 11)
                )
            ),

            CalendarEntry.Wellbeing(
                WellbeingRecord(
                    id = 2L,
                    notes = "Registro anterior",
                    recordedAtMillis =
                        timestamp(11, 20)
                )
            )
        )
    }

    private fun timestamp(
        month: Int,
        day: Int
    ): Long {

        return GregorianCalendar(utc).apply {

            clear()

            set(
                2026,
                month - 1,
                day,
                12,
                0,
                0
            )
        }.timeInMillis
    }

    private class FakeCalendarRepository(
        initialEntries: List<CalendarEntry>,
        failLoading: Boolean
    ) : CalendarRepository {

        private val entries =
            MutableStateFlow(initialEntries)

        private val failNextLoad =
            AtomicBoolean(failLoading)

        override fun observeAll():
                Flow<List<CalendarEntry>> = flow {

            if (
                failNextLoad.getAndSet(false)
            ) {

                error(
                    "Error de lectura simulado"
                )
            }

            emitAll(entries)
        }

        fun replaceEntries(
            newEntries: List<CalendarEntry>
        ) {

            entries.value = newEntries
        }
    }
}