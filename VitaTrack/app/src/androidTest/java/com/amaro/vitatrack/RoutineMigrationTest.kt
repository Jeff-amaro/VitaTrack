package com.amaro.vitatrack

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.local.database.DatabaseMigrations
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.data.local.entity.RoutineEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class RoutineMigrationTest {

    @Test
    fun migration_preservesActivitiesAndCreatesRoutines() {

        runBlocking {

            val context = InstrumentationRegistry
                .getInstrumentation()
                .targetContext

            val databaseName =
                "migration_test_${UUID.randomUUID()}.db"

            try {

                val oldDatabase =
                    context.openOrCreateDatabase(
                        databaseName,
                        Context.MODE_PRIVATE,
                        null
                    )

                try {

                    oldDatabase.execSQL(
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

                    oldDatabase.execSQL(
                        """
                        CREATE INDEX
                        index_activity_records_recorded_at

                        ON activity_records(recorded_at)
                        """.trimIndent()
                    )

                    oldDatabase.execSQL(
                        """
                        CREATE INDEX
                        index_activity_records_type

                        ON activity_records(type)
                        """.trimIndent()
                    )

                    oldDatabase.execSQL(
                        """
                        INSERT INTO activity_records (
                            id,
                            title,
                            type,
                            recorded_at,
                            duration_minutes,
                            notes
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

                    oldDatabase.version = 1

                } finally {

                    oldDatabase.close()
                }

                val database =
                    Room.databaseBuilder(
                        context,
                        VitaTrackDatabase::class.java,
                        databaseName
                    )
                        .addMigrations(
                            DatabaseMigrations.MIGRATION_1_2
                        )
                        .build()

                try {

                    withTimeout(10000L) {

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

                                exerciseIds = listOf(
                                    "mobility_002",
                                    "mobility_001"
                                )
                            )

                        val routine =
                            routineDao
                                .observeById(routineId)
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

                        routineDao.deleteById(
                            routineId
                        )

                        assertNull(
                            routineDao
                                .observeById(routineId)
                                .first()
                        )

                        val previousActivity =
                            database.activityDao()
                                .observeById(1L)
                                .first()

                        assertEquals(
                            "Registro anterior",
                            previousActivity?.title
                        )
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
}