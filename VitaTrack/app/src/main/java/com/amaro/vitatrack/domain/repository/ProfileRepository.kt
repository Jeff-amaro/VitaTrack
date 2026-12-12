package com.amaro.vitatrack.domain.repository

import com.amaro.vitatrack.domain.model.LocalProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {

    fun observeProfile(): Flow<LocalProfile>

    suspend fun saveProfile(
        profile: LocalProfile
    )

    suspend fun clearProfile()
}