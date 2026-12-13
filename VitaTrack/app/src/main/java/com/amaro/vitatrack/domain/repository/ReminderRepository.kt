package com.amaro.vitatrack.domain.repository

import com.amaro.vitatrack.domain.model.ReminderSettings
import kotlinx.coroutines.flow.Flow

interface ReminderRepository {

    fun observeSettings():
            Flow<ReminderSettings>

    suspend fun saveSettings(
        settings: ReminderSettings
    )

    suspend fun resetSettings()
}