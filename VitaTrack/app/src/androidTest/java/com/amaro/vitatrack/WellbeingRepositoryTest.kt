package com.amaro.vitatrack

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.data.repository.WellbeingRepositoryImpl
import com.amaro.vitatrack.domain.model.MoodType
import com.amaro.vitatrack.domain.model.RestQuality
import com.amaro.vitatrack.domain.model.WellbeingRecord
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
class WellbeingRepositoryTest {

    private lateinit var database:
            VitaTrackDatabase

    private lateinit var repository:
            WellbeingRepositoryImpl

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

        repository = WellbeingRepositoryImpl(
            database.wellbeingDao()
        )
    }

    @After
    fun tearDown() {

        if (::database.isInitialized) {
            database.close()
        }
    }

    private fun sampleRecord(
        recordedAtMillis: Long = 1000L
    ): WellbeingRecord {

        return WellbeingRecord(
            mood = MoodType.CALM,
            restQuality = RestQuality.RESTED,
            notes = "Registro temporal",
            recordedAtMillis = recordedAtMillis
        )
    }

    @Test
    fun repository_createsAndOrdersRecords() {

        runBlocking {

            withTimeout(10000L) {

                val original = sampleRecord()

                val firstId =
                    repository.insert(original)

                assertTrue(firstId > 0L)

                assertEquals(
                    original.copy(id = firstId),
                    repository.observeById(firstId)
                        .first()
                )

                val secondId = repository.insert(
                    sampleRecord(
                        recordedAtMillis = 2000L
                    )
                )

                val thirdId = repository.insert(
                    WellbeingRecord(
                        notes = "Registro opcional",
                        recordedAtMillis = 2000L
                    )
                )

                val records =
                    repository.observeAll().first()

                assertEquals(
                    listOf(
                        thirdId,
                        secondId,
                        firstId
                    ),
                    records.map { it.id }
                )

                assertNull(records.first().mood)

                assertNull(
                    records.first().restQuality
                )
            }
        }
    }

    @Test
    fun repository_updatesWithoutDuplicating() {

        runBlocking {

            withTimeout(10000L) {

                val original = sampleRecord()

                val id =
                    repository.insert(original)

                val updated = original.copy(
                    id = id,
                    mood = MoodType.NEUTRAL,
                    restQuality = null,
                    notes = "Observación corregida"
                )

                repository.update(updated)

                val restored =
                    repository.observeById(id)
                        .first()

                assertEquals(updated, restored)

                assertEquals(
                    original.recordedAtMillis,
                    restored?.recordedAtMillis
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
    fun repository_deletesOnlySelectedRecord() {

        runBlocking {

            withTimeout(10000L) {

                val firstId =
                    repository.insert(
                        sampleRecord()
                    )

                val secondId =
                    repository.insert(
                        sampleRecord(2000L)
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
                    listOf(secondId),
                    repository.observeAll()
                        .first()
                        .map { it.id }
                )
            }
        }
    }

    @Test
    fun repository_rejectsInvalidOperations() {

        runBlocking {

            withTimeout(10000L) {

                val record = sampleRecord()

                val insertResult = runCatching {
                    repository.insert(
                        record.copy(id = 10L)
                    )
                }

                assertTrue(
                    insertResult.exceptionOrNull()
                            is IllegalArgumentException
                )

                val updateResult = runCatching {
                    repository.update(record)
                }

                assertTrue(
                    updateResult.exceptionOrNull()
                            is IllegalArgumentException
                )

                val missingUpdate = runCatching {
                    repository.update(
                        record.copy(id = 999L)
                    )
                }

                assertTrue(
                    missingUpdate.exceptionOrNull()
                            is IllegalStateException
                )

                val invalidDelete = runCatching {
                    repository.deleteById(0L)
                }

                assertTrue(
                    invalidDelete.exceptionOrNull()
                            is IllegalArgumentException
                )

                val missingDelete = runCatching {
                    repository.deleteById(999L)
                }

                assertTrue(
                    missingDelete.exceptionOrNull()
                            is IllegalStateException
                )

                assertTrue(
                    repository.observeAll()
                        .first().isEmpty()
                )
            }
        }
    }

    @Test
    fun repository_preservesRecordsAfterReopening() {

        runBlocking {

            val databaseName =
                "wellbeing_test_${UUID.randomUUID()}.db"

            val original = sampleRecord()

            try {

                val firstDatabase =
                    Room.databaseBuilder(
                        context,
                        VitaTrackDatabase::class.java,
                        databaseName
                    ).build()

                val recordId = try {

                    val firstRepository =
                        WellbeingRepositoryImpl(
                            firstDatabase.wellbeingDao()
                        )

                    withTimeout(10000L) {
                        firstRepository.insert(original)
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
                        WellbeingRepositoryImpl(
                            reopenedDatabase.wellbeingDao()
                        )

                    withTimeout(10000L) {

                        assertEquals(
                            original.copy(id = recordId),
                            reopenedRepository
                                .observeById(recordId)
                                .first()
                        )
                    }

                } finally {

                    reopenedDatabase.close()
                }

            } finally {

                context.deleteDatabase(databaseName)
            }
        }
    }
}