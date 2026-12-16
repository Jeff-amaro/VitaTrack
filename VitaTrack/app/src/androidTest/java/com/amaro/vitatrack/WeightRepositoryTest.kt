package com.amaro.vitatrack

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.local.database.VitaTrackDatabase
import com.amaro.vitatrack.data.repository.WeightRepositoryImpl
import com.amaro.vitatrack.domain.model.WeightRecord
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeightRepositoryTest {

    private lateinit var database:
            VitaTrackDatabase

    private lateinit var repository:
            WeightRepositoryImpl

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

        repository = WeightRepositoryImpl(
            database.weightRecordDao()
        )
    }

    @After
    fun tearDown() {

        if (::database.isInitialized) {
            database.close()
        }
    }

    private fun sampleRecord(
        weightKg: Double = 70.2,
        recordedAtMillis: Long = 1000L
    ): WeightRecord {

        return WeightRecord(
            weightKg = weightKg,
            recordedAtMillis = recordedAtMillis,
            notes = "Registro temporal"
        )
    }

    @Test
    fun repository_createsAndOrdersRecords() {

        runBlocking {

            withTimeout(10000L) {

                val firstId =
                    repository.insert(sampleRecord())

                val secondId = repository.insert(
                    sampleRecord(
                        weightKg = 70.1,
                        recordedAtMillis = 2000L
                    )
                )

                assertEquals(
                    sampleRecord().copy(
                        id = firstId
                    ),
                    repository.observeById(firstId)
                        .first()
                )

                assertEquals(
                    listOf(secondId, firstId),
                    repository.observeAll()
                        .first()
                        .map { it.id }
                )
            }
        }
    }

    @Test
    fun repository_updatesAndDeletesRecords() {

        runBlocking {

            withTimeout(10000L) {

                val original = sampleRecord()

                val id = repository.insert(original)

                val updated = original.copy(
                    id = id,
                    weightKg = 69.9,
                    notes = "Peso corregido"
                )

                repository.update(updated)

                assertEquals(
                    updated,
                    repository.observeById(id)
                        .first()
                )

                repository.deleteById(id)

                assertNull(
                    repository.observeById(id)
                        .first()
                )

                assertTrue(
                    repository.observeAll()
                        .first()
                        .isEmpty()
                )
            }
        }
    }

    @Test
    fun repository_rejectsInvalidOperations() {

        runBlocking {

            withTimeout(10000L) {

                val record = sampleRecord()

                assertTrue(
                    runCatching {
                        repository.insert(
                            record.copy(id = 10L)
                        )
                    }.exceptionOrNull()
                            is IllegalArgumentException
                )

                assertTrue(
                    runCatching {
                        repository.update(record)
                    }.exceptionOrNull()
                            is IllegalArgumentException
                )

                assertTrue(
                    runCatching {
                        repository.deleteById(0L)
                    }.exceptionOrNull()
                            is IllegalArgumentException
                )
            }
        }
    }
}
