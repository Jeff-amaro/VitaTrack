package com.amaro.vitatrack.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.amaro.vitatrack.domain.model.ReminderSettings
import com.amaro.vitatrack.domain.validation.ReminderValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.reminderDataStore by preferencesDataStore(
    name = "vitatrack_reminders"
)

class ReminderPreferences(
    private val dataStore: DataStore<Preferences>
) {

    constructor(context: Context) : this(
        context.applicationContext.reminderDataStore
    )

    companion object {

        private val REMINDER_ENABLED =
            booleanPreferencesKey(
                "reminder_enabled"
            )

        private val REMINDER_HOUR =
            intPreferencesKey(
                "reminder_hour"
            )

        private val REMINDER_MINUTE =
            intPreferencesKey(
                "reminder_minute"
            )

        private val WEIGHT_REMINDER_ENABLED =
            booleanPreferencesKey(
                "weight_reminder_enabled"
            )
    }

    fun observeSettings():
            Flow<ReminderSettings> {

        return dataStore.data.map { preferences ->

            val enabled =
                preferences[REMINDER_ENABLED]
                    ?: false

            val hour =
                preferences[REMINDER_HOUR]
                    ?: ReminderSettings.DEFAULT_HOUR

            val minute =
                preferences[REMINDER_MINUTE]
                    ?: ReminderSettings.DEFAULT_MINUTE

            val weightReminderEnabled =
                preferences[WEIGHT_REMINDER_ENABLED]
                    ?: false

            if (
                ReminderValidator.isValid(
                    hour,
                    minute
                )
            ) {

                ReminderSettings(

                    enabled = enabled,

                    hour = hour,

                    minute = minute,

                    weightReminderEnabled =
                        weightReminderEnabled
                )

            } else {

                ReminderSettings
                    .default()
                    .withWeightReminderEnabled(
                        weightReminderEnabled
                    )
            }

        }.distinctUntilChanged()
    }

    suspend fun saveSettings(
        settings: ReminderSettings
    ) {

        dataStore.edit { preferences ->

            preferences[REMINDER_ENABLED] =
                settings.enabled

            preferences[REMINDER_HOUR] =
                settings.hour

            preferences[REMINDER_MINUTE] =
                settings.minute

            preferences[WEIGHT_REMINDER_ENABLED] =
                settings.weightReminderEnabled
        }
    }

    suspend fun resetSettings() {

        dataStore.edit { preferences ->

            preferences.remove(
                REMINDER_ENABLED
            )

            preferences.remove(
                REMINDER_HOUR
            )

            preferences.remove(
                REMINDER_MINUTE
            )

            preferences.remove(
                WEIGHT_REMINDER_ENABLED
            )
        }
    }
}