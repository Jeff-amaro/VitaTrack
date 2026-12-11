package com.amaro.vitatrack

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ActivityType
import com.amaro.vitatrack.domain.model.CalendarDate
import com.amaro.vitatrack.domain.model.CalendarEntry
import com.amaro.vitatrack.domain.model.CalendarEntryType
import com.amaro.vitatrack.domain.model.CalendarMonth
import com.amaro.vitatrack.domain.model.ExerciseSession
import com.amaro.vitatrack.domain.model.WellbeingRecord
import com.amaro.vitatrack.domain.repository.CalendarRepository
import com.amaro.vitatrack.feature.calendar.CalendarUiState
import com.amaro.vitatrack.feature.calendar.CalendarViewModel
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
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

@RunWith(AndroidJUnit4::class)
class CalendarViewModelTest {

    private val store =
        ViewModelStore()

    private val owner =
        object : ViewModelStoreOwner {

            override val viewModelStore:
                    ViewModelStore
                get() = store
        }

    private lateinit var repository:
            FakeCalendarRepository

    private lateinit var viewModel:
            CalendarViewModel

    private val currentTime =
        AtomicLong(
            utcMillis(
                day = 11,
                hour = 15
            )
        )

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
        initialEntries: List<CalendarEntry> =
            emptyList(),
        failLoading: Boolean = false
    ) {

        onMainThread {

            repository =
                FakeCalendarRepository(
                    initialEntries,
                    failLoading
                )

            val factory =
                viewModelFactory {

                    initializer {

                        CalendarViewModel(
                            repository = repository,
                            timeZone =
                                TimeZone.getTimeZone(
                                    "America/Lima"
                                ),
                            nowMillis = {
                                currentTime.get()
                            }
                        )
                    }
                }

            viewModel = ViewModelProvider(
                owner,
                factory
            )[CalendarViewModel::class.java]
        }
    }

    private fun awaitState(
        predicate: (CalendarUiState) -> Boolean
    ): CalendarUiState {

        return runBlocking {

            withTimeout(10000L) {

                viewModel.uiState.first {

                    predicate(it)
                }
            }
        }
    }

    private fun awaitReady(): CalendarUiState {

        return awaitState {

            !it.isLoading &&
                    it.loadError == null
        }
    }

    @After
    fun tearDown() {

        onMainThread {

            store.clear()
        }
    }

    @Test
    fun viewModel_groupsEntriesByLocalDate() {

        val beforeMidnight =
            CalendarEntry.Activity(

                ActivityRecord(
                    id = 1L,
                    title = "Actividad de prueba",
                    type = ActivityType.WALKING,
                    recordedAtMillis =
                        utcMillis(
                            day = 11,
                            hour = 4,
                            minute = 59
                        )
                )
            )

        val afterMidnight =
            CalendarEntry.Wellbeing(

                WellbeingRecord(
                    id = 1L,
                    notes = "Registro temporal",
                    recordedAtMillis =
                        utcMillis(
                            day = 11,
                            hour = 5
                        )
                )
            )

        createViewModel(
            initialEntries = listOf(
                afterMidnight,
                beforeMidnight
            )
        )

        val state = awaitReady()

        assertEquals(
            CalendarDate(2026, 12, 11),
            state.today
        )

        assertEquals(
            state.today,
            state.selectedDate
        )

        assertEquals(
            listOf(beforeMidnight),
            state.entriesForDate(
                CalendarDate(2026, 12, 10)
            )
        )

        assertEquals(
            listOf(afterMidnight),
            state.entriesForDate(
                CalendarDate(2026, 12, 11)
            )
        )
    }

    @Test
    fun viewModel_navigatesMonthsAndSelectsDates() {

        createViewModel()

        awaitReady()

        onMainThread {

            viewModel.nextMonth()
        }

        val next = viewModel.uiState.value

        assertEquals(
            CalendarMonth(2027, 1),
            next.visibleMonth
        )

        assertEquals(
            CalendarDate(2027, 1, 1),
            next.selectedDate
        )

        onMainThread {

            viewModel.selectDate(
                CalendarDate(2027, 1, 15)
            )
        }

        assertEquals(
            CalendarDate(2027, 1, 15),
            viewModel.uiState.value.selectedDate
        )

        onMainThread {

            viewModel.selectDate(
                CalendarDate(2026, 12, 11)
            )
        }

        assertEquals(
            CalendarDate(2027, 1, 15),
            viewModel.uiState.value.selectedDate
        )

        onMainThread {

            viewModel.previousMonth()
        }

        assertEquals(
            CalendarMonth(2026, 12),
            viewModel.uiState.value.visibleMonth
        )

        assertEquals(
            CalendarDate(2026, 12, 1),
            viewModel.uiState.value.selectedDate
        )
    }

    @Test
    fun viewModel_refreshesTodayWithoutLosingSelection() {

        createViewModel()

        awaitReady()

        onMainThread {

            viewModel.selectDate(
                CalendarDate(2026, 12, 5)
            )

            currentTime.set(
                utcMillis(
                    day = 12,
                    hour = 15
                )
            )

            viewModel.refreshToday()
        }

        val refreshed =
            viewModel.uiState.value

        assertEquals(
            CalendarDate(2026, 12, 12),
            refreshed.today
        )

        assertEquals(
            CalendarDate(2026, 12, 5),
            refreshed.selectedDate
        )

        onMainThread {

            viewModel.nextMonth()

            viewModel.goToToday()
        }

        val today =
            viewModel.uiState.value

        assertEquals(
            CalendarMonth(2026, 12),
            today.visibleMonth
        )

        assertEquals(
            CalendarDate(2026, 12, 12),
            today.selectedDate
        )

        assertTrue(today.isTodaySelected)
    }

    @Test
    fun viewModel_filtersRecordsWithoutChangingMarkers() {

        val entries = sampleEntries()

        createViewModel(
            initialEntries = entries
        )

        awaitReady()

        onMainThread {

            viewModel.onFilterChange(
                CalendarEntryType.SESSION
            )
        }

        val filtered =
            viewModel.uiState.value

        assertEquals(
            CalendarEntryType.SESSION,
            filtered.selectedType
        )

        assertEquals(
            listOf(entries[1]),
            filtered.filteredEntries
        )

        assertEquals(
            3,
            filtered.typesForDate(
                filtered.selectedDate
            ).size
        )

        onMainThread {

            viewModel.clearFilter()
        }

        val cleared =
            viewModel.uiState.value

        assertNull(cleared.selectedType)

        assertEquals(
            3,
            cleared.filteredEntries.size
        )

        onMainThread {

            viewModel.selectDate(
                CalendarDate(2026, 12, 15)
            )
        }

        assertTrue(
            viewModel.uiState.value
                .isSelectedDateEmpty
        )
    }

    @Test
    fun viewModel_observesChangesFromRepository() {

        createViewModel()

        val initial = awaitReady()

        assertTrue(
            initial.isSelectedDateEmpty
        )

        val entries = sampleEntries()

        repository.replaceEntries(entries)

        val loaded = awaitState {

            it.selectedDateEntries.size == 3
        }

        assertEquals(
            3,
            loaded.typesForDate(
                loaded.selectedDate
            ).size
        )

        val activity =
            entries.first() as CalendarEntry.Activity

        val updated =
            CalendarEntry.Activity(
                activity.record.copy(
                    title =
                        "Actividad corregida"
                )
            )

        repository.replaceEntries(

            listOf(
                updated,
                entries[1],
                entries[2]
            )
        )

        val changed = awaitState {

            it.selectedDateEntries.any { entry ->

                entry.title ==
                        "Actividad corregida"
            }
        }

        assertEquals(
            3,
            changed.selectedDateEntries.size
        )

        repository.replaceEntries(
            emptyList()
        )

        val cleared = awaitState {

            it.entriesAvailable &&
                    it.isSelectedDateEmpty
        }

        assertTrue(
            cleared.entriesByDate.isEmpty()
        )

        assertFalse(
            cleared.hasEntries(
                cleared.selectedDate
            )
        )
    }

    @Test
    fun viewModel_recoversFromLoadingError() {

        val entries = sampleEntries()

        createViewModel(
            initialEntries = entries,
            failLoading = true
        )

        val error = awaitState {

            !it.isLoading &&
                    it.loadError != null
        }

        assertFalse(error.entriesAvailable)

        assertTrue(
            error.filteredEntries.isEmpty()
        )

        onMainThread {

            viewModel.retryLoading()
        }

        val recovered = awaitReady()

        assertTrue(
            recovered.entriesAvailable
        )

        assertEquals(
            3,
            recovered.selectedDateEntries.size
        )

        assertNull(recovered.loadError)
    }

    private fun sampleEntries():
            List<CalendarEntry> {

        val timestamp =
            utcMillis(
                day = 11,
                hour = 15
            )

        return listOf(

            CalendarEntry.Activity(
                ActivityRecord(
                    id = 1L,
                    title = "Actividad de prueba",
                    type = ActivityType.WALKING,
                    recordedAtMillis = timestamp
                )
            ),

            CalendarEntry.Session(
                ExerciseSession(
                    id = 1L,
                    title = "Sesión de prueba",
                    exerciseIds = listOf(
                        "mobility_001"
                    ),
                    recordedAtMillis = timestamp
                )
            ),

            CalendarEntry.Wellbeing(
                WellbeingRecord(
                    id = 1L,
                    notes = "Observación temporal",
                    recordedAtMillis = timestamp
                )
            )
        )
    }

    private fun utcMillis(
        day: Int,
        hour: Int,
        minute: Int = 0
    ): Long {

        return GregorianCalendar(
            TimeZone.getTimeZone("UTC")
        ).apply {

            clear()

            set(
                2026,
                Calendar.DECEMBER,
                day,
                hour,
                minute,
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