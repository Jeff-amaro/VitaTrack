package com.amaro.vitatrack.data.repository

import com.amaro.vitatrack.data.local.preferences.ProfilePreferences
import com.amaro.vitatrack.domain.model.LocalProfile
import com.amaro.vitatrack.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow

class ProfileRepositoryImpl(
    private val preferences: ProfilePreferences
) : ProfileRepository {

    override fun observeProfile(): Flow<LocalProfile> {

        return preferences.observeProfile()
    }

    override suspend fun saveProfile(
        profile: LocalProfile
    ) {

        preferences.saveProfile(
            profile
        )
    }

    override suspend fun clearProfile() {

        preferences.clearProfile()
    }
}