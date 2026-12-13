package com.amaro.vitatrack

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.amaro.vitatrack.data.local.preferences.ReminderPreferences
import com.amaro.vitatrack.data.repository.ReminderRepositoryImpl
import com.amaro.vitatrack.domain.model.ReminderSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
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
class ReminderRepositoryTest {

    private lateinit var directory: File

    private lateinit var file: File

    @Before
    fun setUp() {

        val context =
            InstrumentationRegistry
                .getInstrumentation()
                .targetContext

        directory = File(
            context.cacheDir,
            "reminder_test_${UUID.randomUUID()}"
        )

        check(directory.mkdirs())

        file = File(
            directory,
            "reminder.preferences_pb"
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
            ReminderRepositoryImpl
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
                ReminderRepositoryImpl(
                    ReminderPreferences(store)
                )

            withTimeout(10000L) {

                block(store, repository)
            }

        } finally {

            job.cancelAndJoin()
        }
    }

    @Test
    fun repository_returnsDisabledDefaultSettings() {

        runBlocking {

            withStore { _, repository ->

                val settings =
                    repository.observeSettings()
                        .first()

                assertEquals(
                    ReminderSettings.default(),
                    settings
                )

                assertFalse(settings.enabled)
            }
        }
    }

    @Test
    fun repository_savesAndRestoresSettings() {

        runBlocking {

            val expected = ReminderSettings(
                enabled = true,
                hour = 8,
                minute = 45
            )

            withStore { _, repository ->

                repository.saveSettings(expected)

                assertEquals(
                    expected,
                    repository.observeSettings().first()
                )
            }

            withStore { _, repository ->

                assertEquals(
                    expected,
                    repository.observeSettings().first()
                )

                repository.saveSettings(
                    expected.withEnabled(false)
                )
            }

            withStore { _, repository ->

                val saved =
                    repository.observeSettings().first()

                assertFalse(saved.enabled)
                assertEquals(8, saved.hour)
                assertEquals(45, saved.minute)
            }
        }
    }

    @Test
    fun repository_resetsOnlyReminderPreferences() {

        runBlocking {

            withStore { store, repository ->

                val otherKey =
                    stringPreferencesKey(
                        "test_other_preference"
                    )

                store.edit {

                    it[otherKey] = "Conservar"
                }

                repository.saveSettings(
                    ReminderSettings(
                        enabled = true,
                        hour = 10,
                        minute = 15
                    )
                )

                repository.resetSettings()

                assertEquals(
                    ReminderSettings.default(),
                    repository.observeSettings().first()
                )

                val preferences =
                    store.data.first()

                assertEquals(
                    "Conservar",
                    preferences[otherKey]
                )

                assertNull(
                    preferences[
                        booleanPreferencesKey(
                            "reminder_enabled"
                        )
                    ]
                )

                assertNull(
                    preferences[
                        intPreferencesKey(
                            "reminder_hour"
                        )
                    ]
                )

                assertNull(
                    preferences[
                        intPreferencesKey(
                            "reminder_minute"
                        )
                    ]
                )
            }
        }
    }

    @Test
    fun repository_disablesInvalidStoredSettings() {

        runBlocking {

            withStore { store, repository ->

                store.edit { preferences ->

                    preferences[
                        booleanPreferencesKey(
                            "reminder_enabled"
                        )
                    ] = true

                    preferences[
                        intPreferencesKey(
                            "reminder_hour"
                        )
                    ] = 99

                    preferences[
                        intPreferencesKey(
                            "reminder_minute"
                        )
                    ] = 30
                }

                val settings =
                    repository.observeSettings().first()

                assertEquals(
                    ReminderSettings.default(),
                    settings
                )

                assertFalse(settings.enabled)
            }
        }
    }
}