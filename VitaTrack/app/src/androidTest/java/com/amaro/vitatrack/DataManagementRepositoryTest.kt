package com.amaro.vitatrack

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.export.ExportFileGenerator
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.data.local.entity.*
import com.amaro.vitatrack.data.repository.*
import com.amaro.vitatrack.domain.model.*
import com.amaro.vitatrack.domain.repository.DataInventoryChangedException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DataManagementRepositoryTest {

    private lateinit var database: VitaTrackDatabase

    private lateinit var managementRepository:
            DataManagementRepositoryImpl

    private lateinit var exportRepository:
            ExportRepositoryImpl

    private val timestamp = 1797156000000L

    private val exerciseIds =
        listOf("exercise_test_1", "exercise_test_2")

    @Before
    fun setUp() {

        val context =
            InstrumentationRegistry
                .getInstrumentation()
                .targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            VitaTrackDatabase::class.java
        ).build()

        val exerciseRepository =
            ExerciseRepositoryImpl()

        managementRepository =
            DataManagementRepositoryImpl(database)

        exportRepository = ExportRepositoryImpl(
            activityRepository =
                ActivityRepositoryImpl(
                    database.activityDao()
                ),
            sessionRepository =
                SessionRepositoryImpl(
                    database.sessionDao(),
                    exerciseRepository
                ),
            wellbeingRepository =
                WellbeingRepositoryImpl(
                    database.wellbeingDao()
                ),
            weightRepository =
                WeightRepositoryImpl(
                    database.weightRecordDao()
                ),
            routineRepository =
                RoutineRepositoryImpl(
                    database.routineDao(),
                    exerciseRepository
                ),
            nowProvider = { timestamp }
        )
    }

    @After
    fun tearDown() {

        if (::database.isInitialized) {
            database.close()
        }
    }

    private suspend fun insertTestRecords() {

        database.activityDao().insert(
            ActivityEntity(
                title = "Registro anterior",
                type = "WALKING",
                recordedAtMillis = timestamp - 1000L,
                notes = "Nota ficticia anterior"
            )
        )

        database.activityDao().insert(
            ActivityEntity(
                title = "Registro reciente",
                type = "REST",
                recordedAtMillis = timestamp,
                notes = "Nota ficticia reciente"
            )
        )

        val routineId =
            database.routineDao().insertWithExercises(
                routine = RoutineEntity(
                    name = "Rutina de prueba",
                    description = "Descripción ficticia",
                    createdAtMillis = timestamp,
                    updatedAtMillis = timestamp
                ),
                exercises = exerciseIds.map {
                        exerciseId ->

                    RoutineExercise(
                        exerciseId = exerciseId
                    )
                }
            )

        database.sessionDao().insertWithExercises(
            session = SessionEntity(
                title = "Sesión ficticia",
                sourceRoutineId = routineId,
                recordedAtMillis = timestamp,
                notes = "Nota de sesión"
            ),
            exerciseIds = exerciseIds
        )

        database.wellbeingDao().insert(
            WellbeingEntity(
                mood = "CALM",
                restQuality = "RESTED",
                notes = "Nota de bienestar",
                recordedAtMillis = timestamp
            )
        )
    }

    @Test
    fun repository_countsStoredRecords() {

        runBlocking {
            withTimeout(10000L) {

                assertTrue(
                    managementRepository
                        .getInventory().isEmpty
                )

                insertTestRecords()

                val inventory =
                    managementRepository.getInventory()

                assertEquals(2, inventory.activityCount)
                assertEquals(1, inventory.sessionCount)
                assertEquals(1, inventory.wellbeingCount)
                assertEquals(1, inventory.routineCount)
                assertEquals(5, inventory.totalRecords)
            }
        }
    }

    @Test
    fun export_collectsSelectedRecordsWithoutNotes() {

        runBlocking {
            withTimeout(10000L) {

                insertTestRecords()

                val snapshot =
                    exportRepository.collectRecords(
                        ExportRequest(
                            categories = setOf(
                                ExportCategory.ACTIVITIES
                            )
                        )
                    )

                assertEquals(2, snapshot.totalRecords)
                assertTrue(snapshot.sessions.isEmpty())
                assertTrue(snapshot.wellbeing.isEmpty())
                assertTrue(snapshot.routines.isEmpty())

                assertEquals(
                    "Registro reciente",
                    snapshot.activities.first().title
                )

                assertTrue(
                    snapshot.activities.all {
                        it.notes == null
                    }
                )

                assertEquals(
                    5,
                    managementRepository
                        .getInventory().totalRecords
                )
            }
        }
    }

    @Test
    fun export_jsonPreservesSelectedFieldsAndNotes() {

        runBlocking {
            withTimeout(10000L) {

                insertTestRecords()

                val request = ExportRequest.default()
                    .selectAll()
                    .withFormat(ExportFormat.JSON)
                    .withNotes(true)

                val snapshot =
                    exportRepository.collectRecords(request)

                val document =
                    ExportFileGenerator().generate(snapshot)

                val json = JSONObject(document.content)

                val metadata =
                    json.getJSONObject("metadata")

                val records =
                    json.getJSONObject("records")

                assertEquals(
                    "VitaTrack",
                    metadata.getString("application")
                )

                assertEquals(
                    5,
                    metadata.getInt("totalRecords")
                )

                assertTrue(
                    metadata.getBoolean("includeNotes")
                )

                val activity =
                    records.getJSONArray("activities")
                        .getJSONObject(0)

                assertEquals(
                    "Nota ficticia reciente",
                    activity.getString("notes")
                )

                val session =
                    records.getJSONArray("sessions")
                        .getJSONObject(0)

                assertEquals(
                    2,
                    session.getJSONArray("exerciseIds")
                        .length()
                )

                val routine =
                    records.getJSONArray("routines")
                        .getJSONObject(0)

                assertEquals(
                    "Descripción ficticia",
                    routine.getString("description")
                )

                val privateSnapshot =
                    exportRepository.collectRecords(
                        request.withNotes(false)
                    )

                val privateJson = JSONObject(
                    ExportFileGenerator()
                        .generate(privateSnapshot).content
                ).getJSONObject("records")

                assertFalse(
                    privateJson.getJSONArray("activities")
                        .getJSONObject(0).has("notes")
                )

                assertFalse(
                    privateJson.getJSONArray("routines")
                        .getJSONObject(0).has("description")
                )

                assertEquals(
                    "application/json",
                    document.mimeType
                )
            }
        }
    }

    @Test
    fun deletion_rejectsUnconfirmedRequests() {

        runBlocking {
            withTimeout(10000L) {

                insertTestRecords()

                val inventory =
                    managementRepository.getInventory()

                val request = DataDeletionRequest(
                    categories = setOf(
                        ExportCategory.ACTIVITIES
                    ),
                    expectedCounts = inventory
                )

                val result = runCatching {
                    managementRepository.deleteRecords(
                        request
                    )
                }

                assertTrue(
                    result.exceptionOrNull()
                            is IllegalArgumentException
                )

                assertEquals(
                    inventory,
                    managementRepository.getInventory()
                )
            }
        }
    }

    @Test
    fun deletion_rejectsChangedInventory() {

        runBlocking {
            withTimeout(10000L) {

                insertTestRecords()

                val inventory =
                    managementRepository.getInventory()

                database.activityDao().insert(
                    ActivityEntity(
                        title = "Registro nuevo",
                        type = "OTHER",
                        recordedAtMillis = timestamp
                    )
                )

                val result = runCatching {

                    managementRepository.deleteRecords(
                        DataDeletionRequest(
                            categories = setOf(
                                ExportCategory.ACTIVITIES
                            ),
                            expectedCounts = inventory,
                            confirmed = true
                        )
                    )
                }

                assertTrue(
                    result.exceptionOrNull()
                            is DataInventoryChangedException
                )

                assertEquals(
                    3,
                    managementRepository
                        .getInventory().activityCount
                )

                assertEquals(
                    6,
                    managementRepository
                        .getInventory().totalRecords
                )
            }
        }
    }

    @Test
    fun deletion_preservesUnselectedRecordsAndCascades() {

        runBlocking {
            withTimeout(10000L) {

                insertTestRecords()

                val initial =
                    managementRepository.getInventory()

                val result =
                    managementRepository.deleteRecords(
                        DataDeletionRequest(
                            categories = setOf(
                                ExportCategory.ROUTINES,
                                ExportCategory.ACTIVITIES
                            ),
                            expectedCounts = initial,
                            confirmed = true
                        )
                    )

                assertEquals(3, result.totalDeleted)

                val remaining =
                    managementRepository.getInventory()

                assertEquals(0, remaining.routineCount)
                assertEquals(0, remaining.activityCount)
                assertEquals(1, remaining.sessionCount)
                assertEquals(1, remaining.wellbeingCount)

                assertEquals(
                    0,
                    countRows("routine_exercises")
                )

                val sessions =
                    database.sessionDao()
                        .observeAll().first()

                assertEquals(1, sessions.size)

                assertEquals(
                    2,
                    countRows("session_exercises")
                )

                val sessionDeletion =
                    managementRepository.deleteRecords(
                        DataDeletionRequest(
                            categories = setOf(
                                ExportCategory.SESSIONS
                            ),
                            expectedCounts = remaining,
                            confirmed = true
                        )
                    )

                assertEquals(
                    1,
                    sessionDeletion.totalDeleted
                )

                assertEquals(
                    0,
                    countRows("session_exercises")
                )

                assertEquals(
                    1,
                    managementRepository
                        .getInventory().wellbeingCount
                )
            }
        }
    }

    @Test
    fun weightExportAndDeletion_areScopedToWeightData() {

        runBlocking {
            withTimeout(10000L) {

                insertTestRecords()

                val weightId =
                    database.weightRecordDao().insert(
                        WeightRecordEntity(
                            weightKg = 70.2,
                            recordedAtMillis =
                                timestamp,
                            notes = "Peso ficticio"
                        )
                    )

                val inventory =
                    managementRepository.getInventory()

                assertEquals(1, inventory.weightCount)
                assertEquals(6, inventory.totalRecords)

                val snapshot =
                    exportRepository.collectRecords(
                        ExportRequest(
                            categories = setOf(
                                ExportCategory.WEIGHT
                            ),
                            includeNotes = true
                        )
                    )

                assertEquals(1, snapshot.weightCount)
                assertEquals(1, snapshot.totalRecords)

                val exported =
                    snapshot.weights.single()

                assertEquals(weightId, exported.id)
                assertEquals(
                    70.2,
                    exported.weightKg,
                    0.0
                )

                assertEquals(
                    "Peso ficticio",
                    exported.notes
                )

                assertTrue(snapshot.activities.isEmpty())
                assertTrue(snapshot.sessions.isEmpty())
                assertTrue(snapshot.wellbeing.isEmpty())
                assertTrue(snapshot.routines.isEmpty())

                val deletion =
                    managementRepository.deleteRecords(
                        DataDeletionRequest(
                            categories = setOf(
                                ExportCategory.WEIGHT
                            ),
                            expectedCounts = inventory,
                            confirmed = true
                        )
                    )

                assertEquals(
                    1,
                    deletion.deletedCounts.weightCount
                )

                assertEquals(
                    0,
                    deletion.deletedCounts
                        .activityCount
                )

                val remaining =
                    managementRepository.getInventory()

                assertEquals(0, remaining.weightCount)
                assertEquals(2, remaining.activityCount)
                assertEquals(1, remaining.sessionCount)
                assertEquals(1, remaining.wellbeingCount)
                assertEquals(1, remaining.routineCount)
                assertEquals(5, remaining.totalRecords)
            }
        }
    }

    private fun countRows(
        table: String
    ): Int {

        return database.openHelper
            .readableDatabase
            .query("SELECT COUNT(*) FROM $table")
            .use { cursor ->

                check(cursor.moveToFirst())

                cursor.getInt(0)
            }
    }
}