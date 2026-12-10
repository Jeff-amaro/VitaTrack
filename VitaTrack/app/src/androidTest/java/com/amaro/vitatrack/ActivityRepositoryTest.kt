package com.amaro.vitatrack

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.data.repository.ActivityRepositoryImpl
import com.amaro.vitatrack.domain.model.ActivityRecord
import com.amaro.vitatrack.domain.model.ActivityType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class ActivityRepositoryTest {

    private lateinit var context: Context

    private lateinit var database: VitaTrackDatabase

    private lateinit var repository: ActivityRepositoryImpl

    @Before
    fun setup() {

        context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            VitaTrackDatabase::class.java
        ).build()

        repository = ActivityRepositoryImpl(
            database.activityDao()
        )
    }

    @After
    fun tearDown() {

        database.close()
    }

    @Test
    fun repository_insertsAndReadsActivity() {

        runBlocking {

            val activity = ActivityRecord(
                title = "Caminata de prueba",
                type = ActivityType.WALKING,
                recordedAtMillis = 1000L,
                notes = "Prueba de insercion"
            )

            val id = repository.insert(activity)

            assertTrue(id > 0)

            val result = repository
                .observeById(id)
                .first()

            assertEquals(
                activity.copy(id = id),
                result
            )

            val activities = repository
                .observeAll()
                .first()

            assertEquals(1, activities.size)
        }
    }

    @Test
    fun repository_returnsNewestActivitiesFirst() {

        runBlocking {

            repository.insert(
                ActivityRecord(
                    title = "Actividad anterior",
                    type = ActivityType.OTHER,
                    recordedAtMillis = 1000L
                )
            )

            repository.insert(
                ActivityRecord(
                    title = "Actividad reciente",
                    type = ActivityType.OTHER,
                    recordedAtMillis = 2000L
                )
            )

            val activities = repository
                .observeAll()
                .first()

            assertEquals(
                "Actividad reciente",
                activities.first().title
            )

            assertEquals(
                "Actividad anterior",
                activities.last().title
            )
        }
    }

    @Test
    fun repository_updatesAndDeletesActivity() {

        runBlocking {

            val activity = ActivityRecord(
                title = "Actividad original",
                type = ActivityType.OTHER,
                recordedAtMillis = 1000L
            )

            val id = repository.insert(activity)

            val updatedActivity = activity.copy(
                id = id,
                title = "Actividad actualizada",
                notes = "Registro modificado"
            )

            repository.update(updatedActivity)

            val result = repository
                .observeById(id)
                .first()

            assertEquals(
                updatedActivity,
                result
            )

            repository.deleteById(id)

            assertNull(
                repository.observeById(id).first()
            )

            assertTrue(
                repository.observeAll()
                    .first()
                    .isEmpty()
            )
        }
    }

    @Test
    fun database_preservesDataAfterReopening() {

        runBlocking {

            val databaseName =
                "vitatrack_test_${UUID.randomUUID()}.db"

            val activity = ActivityRecord(
                title = "Prueba de persistencia",
                type = ActivityType.OTHER,
                recordedAtMillis = 1000L,
                notes = "Registro temporal"
            )

            try {

                val firstDatabase = Room.databaseBuilder(
                    context,
                    VitaTrackDatabase::class.java,
                    databaseName
                ).build()

                val id = try {

                    val firstRepository =
                        ActivityRepositoryImpl(
                            firstDatabase.activityDao()
                        )

                    firstRepository.insert(activity)

                } finally {

                    firstDatabase.close()
                }

                val reopenedDatabase = Room.databaseBuilder(
                    context,
                    VitaTrackDatabase::class.java,
                    databaseName
                ).build()

                try {

                    val reopenedRepository =
                        ActivityRepositoryImpl(
                            reopenedDatabase.activityDao()
                        )

                    val result = reopenedRepository
                        .observeById(id)
                        .first()

                    assertEquals(
                        activity.copy(id = id),
                        result
                    )

                } finally {

                    reopenedDatabase.close()
                }

            } finally {

                context.deleteDatabase(databaseName)
            }
        }
    }
}