package com.amaro.vitatrack

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.data.local.entity.RoutineEntity
import com.amaro.vitatrack.data.local.entity.SessionEntity
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.data.repository.SessionRepositoryImpl
import com.amaro.vitatrack.domain.model.ExerciseSession
import com.amaro.vitatrack.domain.model.RoutineExercise
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class SessionRepositoryTest {

    private lateinit var database:
            VitaTrackDatabase

    private lateinit var repository:
            SessionRepositoryImpl

    private val context
        get() = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

    @Before
    fun setUp() {

        database = Room.inMemoryDatabaseBuilder(
            context,
            VitaTrackDatabase::class.java
        ).build()

        repository = SessionRepositoryImpl(
            sessionDao = database.sessionDao(),
            exerciseRepository =
                ExerciseRepositoryImpl()
        )
    }

    @After
    fun tearDown() {

        if (::database.isInitialized) {
            database.close()
        }
    }

    private fun sampleSession(
        title: String = "Sesión de prueba",
        recordedAtMillis: Long = 1000L
    ): ExerciseSession {

        return ExerciseSession(
            title = title,
            exerciseIds = listOf(
                "mobility_001",
                "mobility_002"
            ),
            recordedAtMillis = recordedAtMillis,
            notes = "Registro temporal"
        )
    }

    @Test
    fun repository_createsUpdatesAndOrdersSessions() {

        runBlocking {

            withTimeout(10000L) {

                val original = sampleSession()

                val firstId =
                    repository.insert(original)

                assertTrue(firstId > 0L)

                val saved =
                    repository.observeById(firstId)
                        .first()

                assertEquals(
                    original.copy(id = firstId),
                    saved
                )

                val updated = original.copy(
                    id = firstId,
                    title = "Sesión corregida",
                    exerciseIds =
                        original.exerciseIds.reversed(),
                    notes = "Observación actualizada"
                )

                repository.update(updated)

                assertEquals(
                    updated,
                    repository.observeById(firstId)
                        .first()
                )

                val secondId =
                    repository.insert(
                        sampleSession(
                            title = "Registro reciente",
                            recordedAtMillis = 2000L
                        )
                    )

                val allSessions =
                    repository.observeAll().first()

                assertEquals(
                    listOf(secondId, firstId),
                    allSessions.map { it.id }
                )

                assertEquals(
                    2,
                    allSessions.size
                )
            }
        }
    }

    @Test
    fun repository_rejectsUnknownExercises() {

        runBlocking {

            withTimeout(10000L) {

                val invalid =
                    sampleSession().copy(
                        exerciseIds =
                            listOf("unknown_id")
                    )

                try {

                    repository.insert(invalid)

                    fail(
                        "Debió rechazar el ejercicio inexistente"
                    )

                } catch (_: IllegalArgumentException) {

                    assertTrue(
                        repository.observeAll()
                            .first().isEmpty()
                    )
                }
            }
        }
    }

    @Test
    fun repository_preservesHistoricalExerciseIds() {

        runBlocking {

            withTimeout(10000L) {

                val sessionId =
                    database.sessionDao()
                        .insertWithExercises(
                            session = SessionEntity(
                                title = "Registro histórico",
                                sourceRoutineId = 99L,
                                recordedAtMillis = 1000L
                            ),
                            exerciseIds = listOf(
                                "legacy_exercise"
                            )
                        )

                val original =
                    repository.observeById(sessionId)
                        .first()
                        ?: error("Sesión no encontrada")

                val updated = original.copy(
                    notes = "Observación corregida",
                    exerciseIds = listOf(
                        "legacy_exercise",
                        "mobility_001"
                    )
                )

                repository.update(updated)

                assertEquals(
                    updated,
                    repository.observeById(sessionId)
                        .first()
                )

                try {

                    repository.update(
                        updated.copy(
                            exerciseIds =
                                updated.exerciseIds +
                                        "unknown_id"
                        )
                    )

                    fail(
                        "Debió rechazar la referencia nueva inválida"
                    )

                } catch (_: IllegalArgumentException) {

                    assertEquals(
                        updated,
                        repository.observeById(sessionId)
                            .first()
                    )
                }
            }
        }
    }

    @Test
    fun repository_deletesOnlySelectedSession() {

        runBlocking {

            withTimeout(10000L) {

                val routineId =
                    database.routineDao()
                        .insertWithExercises(
                            routine = RoutineEntity(
                                name = "Rutina temporal",
                                description = "",
                                createdAtMillis = 1000L,
                                updatedAtMillis = 1000L
                            ),
                            exercises = listOf(
                                "mobility_001",
                                "mobility_002"
                            ).map { exerciseId ->

                                RoutineExercise(
                                    exerciseId = exerciseId
                                )
                            }
                        )

                val firstId =
                    repository.insert(
                        sampleSession().copy(
                            sourceRoutineId = routineId
                        )
                    )

                val secondId =
                    repository.insert(
                        sampleSession(
                            title = "Otro registro"
                        )
                    )

                repository.deleteById(firstId)

                assertNull(
                    repository.observeById(firstId)
                        .first()
                )

                assertNotNull(
                    repository.observeById(secondId)
                        .first()
                )

                assertNotNull(
                    database.routineDao()
                        .observeById(routineId)
                        .first()
                )

                database.openHelper
                    .readableDatabase
                    .query(
                        """
                        SELECT COUNT(*)
                        FROM session_exercises
                        WHERE session_id = ?
                        """.trimIndent(),
                        arrayOf<Any?>(firstId)
                    ).use { cursor ->

                        assertTrue(
                            cursor.moveToFirst()
                        )

                        assertEquals(
                            0,
                            cursor.getInt(0)
                        )
                    }
            }
        }
    }

    @Test
    fun repository_preservesSessionAfterReopening() {

        runBlocking {

            val databaseName =
                "session_test_${UUID.randomUUID()}.db"

            val original = sampleSession().copy(
                sourceRoutineId = 99L,
                exerciseIds = listOf(
                    "mobility_003",
                    "mobility_001",
                    "mobility_002"
                )
            )

            try {

                val firstDatabase =
                    Room.databaseBuilder(
                        context,
                        VitaTrackDatabase::class.java,
                        databaseName
                    ).build()

                val sessionId = try {

                    val firstRepository =
                        SessionRepositoryImpl(
                            firstDatabase.sessionDao(),
                            ExerciseRepositoryImpl()
                        )

                    withTimeout(10000L) {

                        firstRepository.insert(
                            original
                        )
                    }

                } finally {

                    firstDatabase.close()
                }

                val reopenedDatabase =
                    Room.databaseBuilder(
                        context,
                        VitaTrackDatabase::class.java,
                        databaseName
                    ).build()

                try {

                    val reopenedRepository =
                        SessionRepositoryImpl(
                            reopenedDatabase.sessionDao(),
                            ExerciseRepositoryImpl()
                        )

                    withTimeout(10000L) {

                        val restored =
                            reopenedRepository
                                .observeById(sessionId)
                                .first()

                        assertEquals(
                            original.copy(id = sessionId),
                            restored
                        )
                    }

                } finally {

                    reopenedDatabase.close()
                }

            } finally {

                context.deleteDatabase(
                    databaseName
                )
            }
        }
    }
}