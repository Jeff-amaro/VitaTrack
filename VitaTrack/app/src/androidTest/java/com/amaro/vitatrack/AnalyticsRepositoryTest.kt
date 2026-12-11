package com.amaro.vitatrack

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.data.local.entity.WellbeingEntity
import com.amaro.vitatrack.data.repository.*
import com.amaro.vitatrack.domain.model.*
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.GregorianCalendar
import java.util.TimeZone

@RunWith(AndroidJUnit4::class)
class AnalyticsRepositoryTest {

    private lateinit var database:
            VitaTrackDatabase

    private lateinit var activityRepository:
            ActivityRepositoryImpl

    private lateinit var sessionRepository:
            SessionRepositoryImpl

    private lateinit var wellbeingRepository:
            WellbeingRepositoryImpl

    private lateinit var repository:
            AnalyticsRepositoryImpl

    private val utc =
        TimeZone.getTimeZone("UTC")

    private val today =
        CalendarDate(2026, 12, 11)

    @Before
    fun setUp() {

        val context =
            InstrumentationRegistry
                .getInstrumentation()
                .targetContext

        database =
            Room.inMemoryDatabaseBuilder(
                context,
                VitaTrackDatabase::class.java
            ).build()

        activityRepository =
            ActivityRepositoryImpl(
                database.activityDao()
            )

        sessionRepository =
            SessionRepositoryImpl(
                database.sessionDao(),
                ExerciseRepositoryImpl()
            )

        wellbeingRepository =
            WellbeingRepositoryImpl(
                database.wellbeingDao()
            )

        val calendarRepository =
            CalendarRepositoryImpl(
                activityRepository,
                sessionRepository,
                wellbeingRepository
            )

        repository =
            AnalyticsRepositoryImpl(
                calendarRepository
            )
    }

    @After
    fun tearDown() {

        if (::database.isInitialized) {

            database.close()
        }
    }

    @Test
    fun repository_returnsEmptySummary() {

        runBlocking {

            withTimeout(10000L) {

                val range =
                    AnalyticsPeriod.THIS_MONTH
                        .dateRange(today)

                val summary =
                    repository.observeSummary(
                        dateRanges = flowOf(range),
                        timeZone = utc
                    ).first()

                assertEquals(
                    range,
                    summary.dateRange
                )

                assertTrue(summary.isEmpty)

                assertEquals(
                    0L,
                    summary.totalRecords
                )
            }
        }
    }

    @Test
    fun repository_combinesAllStoredRecordTypes() {

        runBlocking {

            withTimeout(10000L) {

                activityRepository.insert(
                    sampleActivity(4)
                )

                activityRepository.insert(
                    sampleActivity(5)
                )

                sessionRepository.insert(

                    ExerciseSession(
                        title = "Sesión de prueba",
                        exerciseIds = listOf(
                            "mobility_001"
                        ),
                        recordedAtMillis =
                            timestamp(8)
                    )
                )

                wellbeingRepository.insert(

                    WellbeingRecord(
                        notes = "Registro temporal",
                        recordedAtMillis =
                            timestamp(11)
                    )
                )

                val range =
                    AnalyticsPeriod.LAST_7_DAYS
                        .dateRange(today)

                val summary =
                    repository.observeSummary(
                        dateRanges = flowOf(range),
                        timeZone = utc
                    ).first()

                assertEquals(
                    1,
                    summary.activityCount
                )

                assertEquals(
                    1,
                    summary.sessionCount
                )

                assertEquals(
                    1,
                    summary.wellbeingCount
                )

                assertEquals(
                    3L,
                    summary.totalRecords
                )
            }
        }
    }

    @Test
    fun repository_reactsToRangesAndDatabaseChanges() {

        runBlocking {

            withTimeout(15000L) {

                val month =
                    AnalyticsPeriod.THIS_MONTH
                        .dateRange(today)

                val week =
                    AnalyticsPeriod.LAST_7_DAYS
                        .dateRange(today)

                val ranges =
                    MutableStateFlow(month)

                val updates =
                    Channel<AnalyticsSummary>(
                        Channel.UNLIMITED
                    )

                val observation = launch {

                    repository.observeSummary(
                        dateRanges = ranges,
                        timeZone = utc
                    ).collect { summary ->

                        updates.send(summary)
                    }
                }

                suspend fun awaitSummary(
                    predicate:
                        (AnalyticsSummary) -> Boolean
                ): AnalyticsSummary {

                    while (true) {

                        val summary =
                            updates.receive()

                        if (predicate(summary)) {

                            return summary
                        }
                    }
                }

                try {

                    awaitSummary {

                        it.dateRange == month &&
                                it.isEmpty
                    }

                    val original =
                        sampleActivity(2)

                    val activityId =
                        activityRepository.insert(
                            original
                        )

                    awaitSummary {

                        it.dateRange == month &&
                                it.activityCount == 1
                    }

                    ranges.value = week

                    awaitSummary {

                        it.dateRange == week &&
                                it.isEmpty
                    }

                    activityRepository.update(

                        original.copy(
                            id = activityId,
                            recordedAtMillis =
                                timestamp(8)
                        )
                    )

                    val updated =
                        awaitSummary {

                            it.dateRange == week &&
                                    it.activityCount == 1
                        }

                    assertEquals(
                        1L,
                        updated.totalRecords
                    )

                    val wellbeingId =
                        wellbeingRepository.insert(

                            WellbeingRecord(
                                notes =
                                    "Observación temporal",
                                recordedAtMillis =
                                    timestamp(11)
                            )
                        )

                    awaitSummary {

                        it.dateRange == week &&
                                it.totalRecords == 2L
                    }

                    activityRepository.deleteById(
                        activityId
                    )

                    val remaining =
                        awaitSummary {

                            it.dateRange == week &&
                                    it.totalRecords == 1L
                        }

                    assertEquals(
                        1,
                        remaining.wellbeingCount
                    )

                    wellbeingRepository.deleteById(
                        wellbeingId
                    )

                    awaitSummary {

                        it.dateRange == week &&
                                it.isEmpty
                    }

                } finally {

                    observation.cancelAndJoin()

                    updates.close()
                }
            }
        }
    }

    @Test
    fun repository_propagatesInvalidStoredData() {

        runBlocking {

            withTimeout(10000L) {

                database.wellbeingDao().insert(

                    WellbeingEntity(
                        mood = "INVALID_MOOD",
                        notes = "Registro temporal",
                        recordedAtMillis =
                            timestamp(11)
                    )
                )

                val range =
                    AnalyticsPeriod.THIS_MONTH
                        .dateRange(today)

                val result = runCatching {

                    repository.observeSummary(
                        dateRanges = flowOf(range),
                        timeZone = utc
                    ).first()
                }

                assertTrue(
                    result.exceptionOrNull()
                            is IllegalStateException
                )
            }
        }
    }

    private fun sampleActivity(
        day: Int
    ): ActivityRecord {

        return ActivityRecord(
            title = "Actividad de prueba",
            type = ActivityType.OTHER,
            recordedAtMillis = timestamp(day)
        )
    }

    private fun timestamp(
        day: Int
    ): Long {

        return GregorianCalendar(utc).apply {

            clear()

            set(
                2026,
                11,
                day,
                12,
                0,
                0
            )
        }.timeInMillis
    }
}