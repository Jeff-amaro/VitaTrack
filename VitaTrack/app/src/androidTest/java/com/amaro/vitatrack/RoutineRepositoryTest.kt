package com.amaro.vitatrack

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.data.repository.ExerciseRepositoryImpl
import com.amaro.vitatrack.data.repository.RoutineRepositoryImpl
import com.amaro.vitatrack.domain.model.ExerciseRoutine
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
class RoutineRepositoryTest {

    private lateinit var database:
            VitaTrackDatabase

    private lateinit var repository:
            RoutineRepositoryImpl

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

        repository = RoutineRepositoryImpl(
            routineDao = database.routineDao(),
            exerciseRepository =
                ExerciseRepositoryImpl()
        )
    }

    @After
    fun tearDown() {

        database.close()
    }

    private fun sampleRoutine(
        name: String = "Rutina de prueba"
    ): ExerciseRoutine {

        return ExerciseRoutine(
            name = name,
            description = "Datos temporales",
            exercises = listOf(
                "mobility_001",
                "mobility_002",
                "mobility_003"
            ).map { exerciseId ->

                RoutineExercise(
                    exerciseId = exerciseId
                )
            },
            createdAtMillis = 1000L,
            updatedAtMillis = 1000L
        )
    }

    @Test
    fun repository_createsAndUpdatesRoutine() {

        runBlocking {

            withTimeout(10000L) {

                val original = sampleRoutine()

                val id = repository.insert(
                    original
                )

                assertTrue(id > 0L)

                val saved = repository
                    .observeById(id)
                    .first()

                assertNotNull(saved)

                assertEquals(
                    original.exerciseIds,
                    saved?.exerciseIds
                )

                val updated = original.copy(
                    id = id,
                    name = "Rutina modificada",
                    exercises =
                        original.exercises.reversed(),
                    updatedAtMillis = 2000L
                )

                repository.update(updated)

                assertEquals(
                    updated,
                    repository
                        .observeById(id)
                        .first()
                )

                assertEquals(
                    1,
                    repository.observeAll()
                        .first().size
                )
            }
        }
    }

    @Test
    fun repository_rejectsUnknownExerciseIds() {

        runBlocking {

            withTimeout(10000L) {

                val invalid = sampleRoutine().copy(
                    exercises = listOf(
                        RoutineExercise(
                            exerciseId = "unknown_id"
                        )
                    )
                )

                try {

                    repository.insert(invalid)

                    fail(
                        "Debió rechazar el ejercicio inexistente"
                    )

                } catch (_: IllegalArgumentException) {

                    assertTrue(
                        repository.observeAll()
                            .first()
                            .isEmpty()
                    )
                }
            }
        }
    }

    @Test
    fun repository_deletesRoutineAndAssociations() {

        runBlocking {

            withTimeout(10000L) {

                val firstId =
                    repository.insert(
                        sampleRoutine("Primera rutina")
                    )

                val secondId =
                    repository.insert(
                        sampleRoutine("Segunda rutina")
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

                assertEquals(
                    1,
                    repository.observeAll()
                        .first().size
                )

                database.openHelper
                    .readableDatabase
                    .query(
                        """
                        SELECT COUNT(*)
                        FROM routine_exercises
                        WHERE routine_id = ?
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
    fun repository_preservesOrderAfterReopeningDatabase() {

        runBlocking {

            val databaseName =
                "routine_test_${UUID.randomUUID()}.db"

            val original = sampleRoutine().copy(
                exercises = listOf(
                    "mobility_003",
                    "mobility_001",
                    "mobility_002"
                ).map { exerciseId ->

                    RoutineExercise(
                        exerciseId = exerciseId
                    )
                }
            )

            try {

                val firstDatabase =
                    Room.databaseBuilder(
                        context,
                        VitaTrackDatabase::class.java,
                        databaseName
                    ).build()

                val routineId = try {

                    val firstRepository =
                        RoutineRepositoryImpl(
                            firstDatabase.routineDao(),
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
                        RoutineRepositoryImpl(
                            reopenedDatabase.routineDao(),
                            ExerciseRepositoryImpl()
                        )

                    withTimeout(10000L) {

                        val restored =
                            reopenedRepository
                                .observeById(routineId)
                                .first()

                        assertNotNull(restored)

                        assertEquals(
                            original.exerciseIds,
                            restored?.exerciseIds
                        )

                        assertEquals(
                            original.name,
                            restored?.name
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