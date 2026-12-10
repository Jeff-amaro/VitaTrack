package com.amaro.vitatrack

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.local.preferences.FavoriteExercisePreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class FavoriteExercisePreferencesTest {

    @Test
    fun favorites_persistAfterReopeningDataStore() {

        runBlocking {

            val context = InstrumentationRegistry
                .getInstrumentation()
                .targetContext

            val directory = File(
                context.cacheDir,
                "favorites_test_${UUID.randomUUID()}"
            )

            check(directory.mkdirs())

            val file = File(
                directory,
                "favorites.preferences_pb"
            )

            try {

                val firstJob =
                    SupervisorJob()

                try {

                    val firstStore =
                        PreferenceDataStoreFactory.create(
                            scope = CoroutineScope(
                                Dispatchers.IO + firstJob
                            ),
                            produceFile = {
                                file
                            }
                        )

                    val firstRepository =
                        FavoriteExercisePreferences(
                            firstStore
                        )

                    withTimeout(5000L) {

                        assertTrue(
                            firstRepository
                                .observeFavorites()
                                .first()
                                .isEmpty()
                        )

                        firstRepository.toggleFavorite(
                            "strength_001"
                        )

                        firstRepository.toggleFavorite(
                            "mobility_001"
                        )

                        assertEquals(
                            setOf(
                                "strength_001",
                                "mobility_001"
                            ),
                            firstRepository
                                .observeFavorites()
                                .first()
                        )
                    }

                } finally {

                    firstJob.cancelAndJoin()
                }

                val secondJob =
                    SupervisorJob()

                try {

                    val secondStore =
                        PreferenceDataStoreFactory.create(
                            scope = CoroutineScope(
                                Dispatchers.IO + secondJob
                            ),
                            produceFile = {
                                file
                            }
                        )

                    val secondRepository =
                        FavoriteExercisePreferences(
                            secondStore
                        )

                    withTimeout(5000L) {

                        val savedFavorites =
                            secondRepository
                                .observeFavorites()
                                .first()

                        assertEquals(
                            2,
                            savedFavorites.size
                        )

                        assertTrue(
                            "strength_001" in savedFavorites
                        )

                        assertTrue(
                            "mobility_001" in savedFavorites
                        )

                        secondRepository.toggleFavorite(
                            "strength_001"
                        )

                        val updatedFavorites =
                            secondRepository
                                .observeFavorites()
                                .first()

                        assertFalse(
                            "strength_001" in updatedFavorites
                        )

                        assertEquals(
                            setOf("mobility_001"),
                            updatedFavorites
                        )
                    }

                } finally {

                    secondJob.cancelAndJoin()
                }

            } finally {

                directory.deleteRecursively()
            }
        }
    }
}