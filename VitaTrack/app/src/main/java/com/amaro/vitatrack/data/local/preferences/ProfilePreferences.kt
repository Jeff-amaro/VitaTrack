package com.amaro.vitatrack.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.amaro.vitatrack.domain.model.LocalProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.profileDataStore by preferencesDataStore(
    name = "vitatrack_profile"
)

class ProfilePreferences(
    private val dataStore: DataStore<Preferences>
) {

    constructor(context: Context) : this(
        context.applicationContext.profileDataStore
    )

    companion object {

        private val PROFILE_ALIAS =
            stringPreferencesKey(
                "profile_alias"
            )
    }

    fun observeProfile(): Flow<LocalProfile> {

        return dataStore.data.map { preferences ->

            val alias =
                preferences[PROFILE_ALIAS].orEmpty()

            LocalProfile.fromAlias(alias)

        }.distinctUntilChanged()
    }

    suspend fun saveProfile(
        profile: LocalProfile
    ) {

        dataStore.edit { preferences ->

            if (profile.hasAlias) {

                preferences[PROFILE_ALIAS] =
                    profile.alias

            } else {

                preferences.remove(
                    PROFILE_ALIAS
                )
            }
        }
    }

    suspend fun clearProfile() {

        dataStore.edit { preferences ->

            preferences.remove(
                PROFILE_ALIAS
            )
        }
    }
}