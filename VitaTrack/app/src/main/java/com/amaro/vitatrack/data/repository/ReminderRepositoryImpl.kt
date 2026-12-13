package com.amaro.vitatrack.data.repository

import com.amaro.vitatrack.data.local.preferences.ReminderPreferences
import com.amaro.vitatrack.domain.model.ReminderSettings
import com.amaro.vitatrack.domain.repository.ReminderRepository
import kotlinx.coroutines.flow.Flow

class ReminderRepositoryImpl(
    private val preferences: ReminderPreferences
) : ReminderRepository {

    override fun observeSettings():
            Flow<ReminderSettings> {

        return preferences.observeSettings()
    }

    override suspend fun saveSettings(
        settings: ReminderSettings
    ) {

        preferences.saveSettings(
            settings
        )
    }

    override suspend fun resetSettings() {

        preferences.resetSettings()
    }
}