package com.amaro.vitatrack

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.local.preferences.ProfilePreferences
import com.amaro.vitatrack.data.repository.ProfileRepositoryImpl
import com.amaro.vitatrack.domain.model.LocalProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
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
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class ProfileRepositoryTest {

    private lateinit var directory: File

    private lateinit var file: File

    @Before
    fun setUp() {

        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        directory = File(
            context.cacheDir,
            "profile_test_${UUID.randomUUID()}"
        )

        check(directory.mkdirs())

        file = File(
            directory,
            "profile.preferences_pb"
        )
    }

    @After
    fun tearDown() {

        if (::directory.isInitialized) {

            directory.deleteRecursively()
        }
    }

    private suspend fun withStore(
        block: suspend (
            DataStore<Preferences>,
            ProfileRepositoryImpl
        ) -> Unit
    ) {

        val job = SupervisorJob()

        try {

            val store =
                PreferenceDataStoreFactory.create(
                    scope = CoroutineScope(
                        Dispatchers.IO + job
                    ),
                    produceFile = { file }
                )

            val repository =
                ProfileRepositoryImpl(
                    ProfilePreferences(store)
                )

            withTimeout(10000L) {

                block(store, repository)
            }

        } finally {

            job.cancelAndJoin()
        }
    }

    @Test
    fun repository_returnsDefaultProfile() {

        runBlocking {

            withStore { _, repository ->

                val profile =
                    repository.observeProfile()
                        .first()

                assertEquals(
                    LocalProfile.empty(),
                    profile
                )

                assertFalse(profile.hasAlias)
            }
        }
    }

    @Test
    fun repository_observesProfileChanges() {

        runBlocking {

            withStore { _, repository ->

                val updates =
                    Channel<LocalProfile>(
                        Channel.UNLIMITED
                    )

                val observation = launch {

                    repository.observeProfile()
                        .collect { profile ->

                            updates.send(profile)
                        }
                }

                try {

                    assertEquals(
                        LocalProfile.empty(),
                        updates.receive()
                    )

                    val firstProfile =
                        LocalProfile.fromAlias("Alex")

                    repository.saveProfile(
                        firstProfile
                    )

                    assertEquals(
                        firstProfile,
                        updates.receive()
                    )

                    val updatedProfile =
                        LocalProfile.fromAlias("María")

                    repository.saveProfile(
                        updatedProfile
                    )

                    assertEquals(
                        updatedProfile,
                        updates.receive()
                    )

                    repository.clearProfile()

                    assertEquals(
                        LocalProfile.empty(),
                        updates.receive()
                    )

                } finally {

                    observation.cancelAndJoin()
                    updates.close()
                }
            }
        }
    }

    @Test
    fun repository_persistsAfterReopeningDataStore() {

        runBlocking {

            val expected =
                LocalProfile.fromAlias("Alex prueba")

            // Primera instancia.

            withStore { _, repository ->

                repository.saveProfile(expected)

                assertEquals(
                    expected,
                    repository.observeProfile().first()
                )
            }

            // Segunda instancia sobre el mismo archivo.

            withStore { _, repository ->

                assertEquals(
                    expected,
                    repository.observeProfile().first()
                )

                repository.clearProfile()
            }

            // Tercera instancia: comprobar eliminación.

            withStore { _, repository ->

                assertEquals(
                    LocalProfile.empty(),
                    repository.observeProfile().first()
                )
            }
        }
    }

    @Test
    fun repository_removesOnlyProfileAlias() {

        runBlocking {

            withStore { store, repository ->

                val otherKey =
                    stringPreferencesKey(
                        "test_other_preference"
                    )

                val aliasKey =
                    stringPreferencesKey(
                        "profile_alias"
                    )

                store.edit { preferences ->

                    preferences[otherKey] =
                        "Conservar"
                }

                repository.saveProfile(
                    LocalProfile.fromAlias("Alex")
                )

                repository.saveProfile(
                    LocalProfile.empty()
                )

                assertEquals(
                    LocalProfile.empty(),
                    repository.observeProfile().first()
                )

                assertNull(
                    store.data.first()[aliasKey]
                )

                repository.saveProfile(
                    LocalProfile.fromAlias("María")
                )

                repository.clearProfile()

                val preferences =
                    store.data.first()

                assertNull(
                    preferences[aliasKey]
                )

                assertEquals(
                    "Conservar",
                    preferences[otherKey]
                )
            }
        }
    }
}