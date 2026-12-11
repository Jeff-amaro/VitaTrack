package com.amaro.vitatrack

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.data.local.entity.WellbeingEntity
import com.amaro.vitatrack.data.repository.ActivityRepositoryImpl
import com.amaro.vitatrack.data.repository.CalendarRepositoryImpl
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.data.repository.SessionRepositoryImpl
import com.amaro.vitatrack.data.repository.WellbeingRepositoryImpl
import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ActivityType
import com.amaro.vitatrack.domain.model.CalendarEntry
import com.amaro.vitatrack.domain.model.ExerciseSession
import com.amaro.vitatrack.domain.model.WellbeingRecord
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CalendarRepositoryTest {

    private lateinit var database:
            VitaTrackDatabase

    private lateinit var activityRepository:
            ActivityRepositoryImpl

    private lateinit var sessionRepository:
            SessionRepositoryImpl

    private lateinit var wellbeingRepository:
            WellbeingRepositoryImpl

    private lateinit var calendarRepository:
            CalendarRepositoryImpl

    @Before
    fun setUp() {

        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        database = Room.inMemoryDatabaseBuilder(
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

        calendarRepository =
            CalendarRepositoryImpl(
                activityRepository,
                sessionRepository,
                wellbeingRepository
            )
    }

    @After
    fun tearDown() {

        if (::database.isInitialized) {

            database.close()
        }
    }

    @Test
    fun repository_returnsEmptyCalendar() {

        runBlocking {

            withTimeout(10000L) {

                val entries =
                    calendarRepository
                        .observeAll()
                        .first()

                assertTrue(entries.isEmpty())
            }
        }
    }

    @Test
    fun repository_combinesAndOrdersAllTypes() {

        runBlocking {

            withTimeout(10000L) {

                val activityId =
                    activityRepository.insert(
                        sampleActivity(1000L)
                    )

                val secondActivityId =
                    activityRepository.insert(
                        sampleActivity(3000L)
                    )

                val sessionId =
                    sessionRepository.insert(
                        sampleSession(3000L)
                    )

                val wellbeingId =
                    wellbeingRepository.insert(
                        sampleWellbeing(2000L)
                    )

                val entries =
                    calendarRepository
                        .observeAll()
                        .first()

                assertEquals(4, entries.size)

                assertEquals(
                    listOf(
                        "ACTIVITY:$secondActivityId",
                        "SESSION:$sessionId",
                        "WELLBEING:$wellbeingId",
                        "ACTIVITY:$activityId"
                    ),
                    entries.map { it.key }
                )

                assertEquals(
                    listOf(
                        3000L,
                        3000L,
                        2000L,
                        1000L
                    ),
                    entries.map {
                        it.recordedAtMillis
                    }
                )

                assertEquals(
                    4,
                    entries.map {
                        it.key
                    }.toSet().size
                )
            }
        }
    }

    @Test
    fun repository_observesInsertUpdateAndDelete() {

        runBlocking {

            withTimeout(15000L) {

                val updates =
                    Channel<List<CalendarEntry>>(
                        Channel.UNLIMITED
                    )

                val observationJob = launch {

                    calendarRepository
                        .observeAll()
                        .collect { entries ->

                            updates.send(entries)
                        }
                }

                suspend fun awaitEntries(
                    predicate:
                        (List<CalendarEntry>) -> Boolean
                ): List<CalendarEntry> {

                    while (true) {

                        val entries =
                            updates.receive()

                        if (predicate(entries)) {

                            return entries
                        }
                    }
                }

                try {

                    awaitEntries {
                        it.isEmpty()
                    }

                    val original =
                        sampleActivity(1000L)

                    val activityId =
                        activityRepository.insert(
                            original
                        )

                    val sessionId =
                        sessionRepository.insert(
                            sampleSession(2000L)
                        )

                    val wellbeingId =
                        wellbeingRepository.insert(
                            sampleWellbeing(3000L)
                        )

                    val created = awaitEntries {

                        it.size == 3
                    }

                    assertEquals(
                        "WELLBEING:$wellbeingId",
                        created.first().key
                    )

                    activityRepository.update(
                        original.copy(
                            id = activityId,
                            title =
                                "Actividad corregida"
                        )
                    )

                    val updated = awaitEntries {

                        it.any { entry ->

                            entry.key ==
                                    "ACTIVITY:$activityId" &&
                                    entry.title ==
                                    "Actividad corregida"
                        }
                    }

                    assertEquals(3, updated.size)

                    sessionRepository.deleteById(
                        sessionId
                    )

                    val deleted = awaitEntries {

                        it.size == 2 &&
                                it.none { entry ->

                                    entry.key ==
                                            "SESSION:$sessionId"
                                }
                    }

                    assertTrue(
                        deleted.any {
                            it.key ==
                                    "ACTIVITY:$activityId"
                        }
                    )

                    assertTrue(
                        deleted.any {
                            it.key ==
                                    "WELLBEING:$wellbeingId"
                        }
                    )

                } finally {

                    observationJob.cancelAndJoin()

                    updates.close()
                }
            }
        }
    }

    @Test
    fun repository_propagatesInvalidStoredData() {

        runBlocking {

            database.wellbeingDao().insert(

                WellbeingEntity(
                    mood = "INVALID_MOOD",
                    notes = "Registro de prueba",
                    recordedAtMillis = 1000L
                )
            )

            val result = runCatching {

                withTimeout(10000L) {

                    calendarRepository
                        .observeAll()
                        .first()
                }
            }

            assertTrue(
                result.exceptionOrNull()
                        is IllegalStateException
            )
        }
    }

    private fun sampleActivity(
        timestamp: Long
    ): ActivityRecord {

        return ActivityRecord(
            title = "Actividad de prueba",
            type = ActivityType.WALKING,
            recordedAtMillis = timestamp
        )
    }

    private fun sampleSession(
        timestamp: Long
    ): ExerciseSession {

        return ExerciseSession(
            title = "Sesión de prueba",
            exerciseIds = listOf(
                "mobility_001"
            ),
            recordedAtMillis = timestamp
        )
    }

    private fun sampleWellbeing(
        timestamp: Long
    ): WellbeingRecord {

        return WellbeingRecord(
            notes = "Observación temporal",
            recordedAtMillis = timestamp
        )
    }
}