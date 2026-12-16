package com.amaro.vitatrack

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.local.database.DatabaseMigrations
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.data.local.entity.RoutineEntity
import com.amaro.vitatrack.data.local.entity.SessionEntity
import com.amaro.vitatrack.data.local.entity.WellbeingEntity
import com.amaro.vitatrack.domain.model.RoutineExercise
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class RoutineMigrationTest {

    private val context
        get() = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

    private fun createLegacyDatabase(
        databaseName: String,
        version: Int
    ) {

        require(version in 1..3)

        val database =
            context.openOrCreateDatabase(
                databaseName,
                Context.MODE_PRIVATE,
                null
            )

        try {

            database.execSQL(
                """
                CREATE TABLE activity_records (
                    id INTEGER PRIMARY KEY
                        AUTOINCREMENT NOT NULL,
                    title TEXT NOT NULL,
                    type TEXT NOT NULL,
                    recorded_at INTEGER NOT NULL,
                    duration_minutes INTEGER,
                    notes TEXT NOT NULL
                )
                """.trimIndent()
            )

            database.execSQL(
                """
                CREATE INDEX
                index_activity_records_recorded_at
                ON activity_records(recorded_at)
                """.trimIndent()
            )

            database.execSQL(
                """
                CREATE INDEX
                index_activity_records_type
                ON activity_records(type)
                """.trimIndent()
            )

            database.execSQL(
                """
                INSERT INTO activity_records (
                    id, title, type,
                    recorded_at,
                    duration_minutes, notes
                )
                VALUES (
                    1,
                    'Registro anterior',
                    'WALKING',
                    1000,
                    NULL,
                    'Prueba de migracion'
                )
                """.trimIndent()
            )

            if (version >= 2) {

                database.execSQL(
                    """
                    CREATE TABLE exercise_routines (
                        id INTEGER PRIMARY KEY
                            AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        description TEXT NOT NULL,
                        created_at INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                database.execSQL(
                    """
                    CREATE TABLE routine_exercises (
                        routine_id INTEGER NOT NULL,
                        exercise_id TEXT NOT NULL,
                        position INTEGER NOT NULL,

                        PRIMARY KEY(
                            routine_id,
                            exercise_id
                        ),

                        FOREIGN KEY(routine_id)
                            REFERENCES exercise_routines(id)
                            ON UPDATE NO ACTION
                            ON DELETE CASCADE
                    )
                    """.trimIndent()
                )

                database.execSQL(
                    """
                    CREATE UNIQUE INDEX
                    index_routine_exercises_routine_id_position
                    ON routine_exercises(
                        routine_id,
                        position
                    )
                    """.trimIndent()
                )

                database.execSQL(
                    """
                    INSERT INTO exercise_routines (
                        id, name, description,
                        created_at, updated_at
                    )
                    VALUES (
                        1,
                        'Rutina anterior',
                        'Datos temporales',
                        1000,
                        1000
                    )
                    """.trimIndent()
                )

                database.execSQL(
                    """
                    INSERT INTO routine_exercises (
                        routine_id,
                        exercise_id,
                        position
                    )
                    VALUES
                        (1, 'mobility_002', 0),
                        (1, 'mobility_001', 1)
                    """.trimIndent()
                )
            }

            if (version >= 3) {

                database.execSQL(
                    """
                    CREATE TABLE exercise_sessions (
                        id INTEGER PRIMARY KEY
                            AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        source_routine_id INTEGER,
                        recorded_at INTEGER NOT NULL,
                        duration_minutes INTEGER,
                        notes TEXT NOT NULL
                    )
                    """.trimIndent()
                )

                database.execSQL(
                    """
                    CREATE INDEX
                    index_exercise_sessions_recorded_at
                    ON exercise_sessions(recorded_at)
                    """.trimIndent()
                )

                database.execSQL(
                    """
                    CREATE TABLE session_exercises (
                        session_id INTEGER NOT NULL,
                        exercise_id TEXT NOT NULL,
                        position INTEGER NOT NULL,

                        PRIMARY KEY(
                            session_id,
                            exercise_id
                        ),

                        FOREIGN KEY(session_id)
                            REFERENCES exercise_sessions(id)
                            ON UPDATE NO ACTION
                            ON DELETE CASCADE
                    )
                    """.trimIndent()
                )

                database.execSQL(
                    """
                    CREATE UNIQUE INDEX
                    index_session_exercises_session_id_position
                    ON session_exercises(
                        session_id,
                        position
                    )
                    """.trimIndent()
                )

                database.execSQL(
                    """
                    INSERT INTO exercise_sessions (
                        id,
                        title,
                        source_routine_id,
                        recorded_at,
                        duration_minutes,
                        notes
                    )
                    VALUES (
                        1,
                        'Sesion anterior',
                        1,
                        2000,
                        NULL,
                        'Sesion de prueba'
                    )
                    """.trimIndent()
                )

                database.execSQL(
                    """
                    INSERT INTO session_exercises (
                        session_id,
                        exercise_id,
                        position
                    )
                    VALUES
                        (1, 'mobility_002', 0),
                        (1, 'mobility_001', 1)
                    """.trimIndent()
                )
            }

            database.version = version

        } finally {

            database.close()
        }
    }

    private fun openMigratedDatabase(
        databaseName: String
    ): VitaTrackDatabase {

        return Room.databaseBuilder(
            context,
            VitaTrackDatabase::class.java,
            databaseName
        )
            .addMigrations(
                DatabaseMigrations.MIGRATION_1_2,
                DatabaseMigrations.MIGRATION_2_3,
                DatabaseMigrations.MIGRATION_3_4,
                DatabaseMigrations.MIGRATION_4_5,
                DatabaseMigrations.MIGRATION_5_6
            )
            .build()
    }

    private fun withMigratedDatabase(
        version: Int,
        action: suspend (VitaTrackDatabase) -> Unit
    ) {

        runBlocking {

            val databaseName =
                "migration_v${version}_${UUID.randomUUID()}.db"

            try {

                createLegacyDatabase(
                    databaseName,
                    version
                )

                val database =
                    openMigratedDatabase(databaseName)

                try {

                    withTimeout(10000L) {
                        action(database)
                    }

                } finally {

                    database.close()
                }

            } finally {

                context.deleteDatabase(
                    databaseName
                )
            }
        }
    }

    @Test
    fun migration_preservesActivitiesAndCreatesRoutines() {

        withMigratedDatabase(1) { database ->

            val activity =
                database.activityDao()
                    .observeById(1L)
                    .first()

            assertEquals(
                "Registro anterior",
                activity?.title
            )

            assertEquals(
                "Prueba de migracion",
                activity?.notes
            )

            val routineDao =
                database.routineDao()

            val routineId =
                routineDao.insertWithExercises(
                    routine = RoutineEntity(
                        name = "Rutina de prueba",
                        description = "Datos temporales",
                        createdAtMillis = 1000L,
                        updatedAtMillis = 1000L
                    ),
                    exercises = listOf(
                        "mobility_002",
                        "mobility_001"
                    ).map { exerciseId ->

                        RoutineExercise(
                            exerciseId = exerciseId
                        )
                    }
                )

            val routine =
                routineDao.observeById(routineId)
                    .first()

            assertEquals(
                "Rutina de prueba",
                routine?.routine?.name
            )

            assertEquals(
                listOf(
                    "mobility_002",
                    "mobility_001"
                ),
                routine?.orderedExerciseIds
            )

            routineDao.deleteById(routineId)

            assertNull(
                routineDao.observeById(routineId)
                    .first()
            )

            assertNotNull(
                database.activityDao()
                    .observeById(1L)
                    .first()
            )

            assertTrue(
                database.sessionDao()
                    .observeAll()
                    .first()
                    .isEmpty()
            )

            assertTrue(
                database.wellbeingDao()
                    .observeAll()
                    .first()
                    .isEmpty()
            )
        }
    }

    @Test
    fun migration_preservesRoutinesAndCreatesSessions() {

        withMigratedDatabase(2) { database ->

            val activity =
                database.activityDao()
                    .observeById(1L)
                    .first()

            assertEquals(
                "Registro anterior",
                activity?.title
            )

            val routine =
                database.routineDao()
                    .observeById(1L)
                    .first()

            assertEquals(
                "Rutina anterior",
                routine?.routine?.name
            )

            assertEquals(
                listOf(
                    "mobility_002",
                    "mobility_001"
                ),
                routine?.orderedExerciseIds
            )

            assertEquals(
                3,
                routine?.orderedExercises
                    ?.first()?.sets
            )

            assertEquals(
                10,
                routine?.orderedExercises
                    ?.first()?.reps
            )

            val sessionDao =
                database.sessionDao()

            val sessionId =
                sessionDao.insertWithExercises(
                    session = SessionEntity(
                        title = "Sesión de prueba",
                        sourceRoutineId = 1L,
                        recordedAtMillis = 2000L,
                        notes = "Registro temporal"
                    ),
                    exerciseIds = listOf(
                        "mobility_002",
                        "mobility_001"
                    )
                )

            assertTrue(sessionId > 0L)

            val session =
                sessionDao.observeById(sessionId)
                    .first()

            assertEquals(
                "Sesión de prueba",
                session?.session?.title
            )

            assertEquals(
                listOf(
                    "mobility_002",
                    "mobility_001"
                ),
                session?.orderedExerciseIds
            )

            database.routineDao()
                .deleteById(1L)

            assertNull(
                database.routineDao()
                    .observeById(1L)
                    .first()
            )

            val preservedSession =
                sessionDao.observeById(sessionId)
                    .first()

            assertEquals(
                session,
                preservedSession
            )

            sessionDao.deleteById(sessionId)

            assertNull(
                sessionDao.observeById(sessionId)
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
                    arrayOf<Any?>(sessionId)
                ).use { cursor ->

                    assertTrue(cursor.moveToFirst())

                    assertEquals(
                        0,
                        cursor.getInt(0)
                    )
                }

            assertNotNull(
                database.activityDao()
                    .observeById(1L)
                    .first()
            )

            assertTrue(
                database.wellbeingDao()
                    .observeAll()
                    .first()
                    .isEmpty()
            )
        }
    }

    @Test
    fun migration_preservesSessionsAndCreatesWellbeing() {

        withMigratedDatabase(3) { database ->

            val activity =
                database.activityDao()
                    .observeById(1L)
                    .first()

            assertEquals(
                "Registro anterior",
                activity?.title
            )

            val routine =
                database.routineDao()
                    .observeById(1L)
                    .first()

            assertEquals(
                "Rutina anterior",
                routine?.routine?.name
            )

            assertEquals(
                listOf(
                    "mobility_002",
                    "mobility_001"
                ),
                routine?.orderedExerciseIds
            )

            assertEquals(
                3,
                routine?.orderedExercises
                    ?.first()?.sets
            )

            assertEquals(
                10,
                routine?.orderedExercises
                    ?.first()?.reps
            )

            val session =
                database.sessionDao()
                    .observeById(1L)
                    .first()

            assertEquals(
                "Sesion anterior",
                session?.session?.title
            )

            assertEquals(
                1L,
                session?.session?.sourceRoutineId
            )

            assertEquals(
                2000L,
                session?.session?.recordedAtMillis
            )

            assertEquals(
                "Sesion de prueba",
                session?.session?.notes
            )

            assertEquals(
                listOf(
                    "mobility_002",
                    "mobility_001"
                ),
                session?.orderedExerciseIds
            )

            val wellbeingDao =
                database.wellbeingDao()

            assertTrue(
                wellbeingDao.observeAll()
                    .first()
                    .isEmpty()
            )

            val record = WellbeingEntity(
                mood = "CALM",
                restQuality = null,
                notes = "Registro temporal",
                recordedAtMillis = 3000L
            )

            val recordId =
                wellbeingDao.insert(record)

            assertTrue(recordId > 0L)

            val saved =
                wellbeingDao.observeById(recordId)
                    .first()

            assertEquals(
                record.copy(id = recordId),
                saved
            )

            val updated = record.copy(
                id = recordId,
                notes = "Observación corregida"
            )

            assertEquals(
                1,
                wellbeingDao.update(updated)
            )

            assertEquals(
                updated,
                wellbeingDao.observeById(recordId)
                    .first()
            )

            assertEquals(
                1,
                wellbeingDao.deleteById(recordId)
            )

            assertNull(
                wellbeingDao.observeById(recordId)
                    .first()
            )

            assertEquals(
                activity,
                database.activityDao()
                    .observeById(1L)
                    .first()
            )

            assertEquals(
                routine,
                database.routineDao()
                    .observeById(1L)
                    .first()
            )

            assertEquals(
                session,
                database.sessionDao()
                    .observeById(1L)
                    .first()
            )
        }
    }
}