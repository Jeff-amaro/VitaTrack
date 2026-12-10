package com.amaro.vitatrack.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.amaro.vitatrack.domain.repository.FavoriteExerciseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.favoritesDataStore by preferencesDataStore(
    name = "vitatrack_favorites"
)

class FavoriteExercisePreferences(
    private val dataStore: DataStore<Preferences>
) : FavoriteExerciseRepository {

    constructor(context: Context) : this(
        context.applicationContext.favoritesDataStore
    )

    companion object {

        private val FAVORITE_IDS =
            stringSetPreferencesKey(
                "favorite_exercise_ids"
            )
    }

    override fun observeFavorites():
            Flow<Set<String>> {

        return dataStore.data.map { preferences ->

            preferences[FAVORITE_IDS]
                ?.toSet()
                ?: emptySet()
        }
    }

    override suspend fun toggleFavorite(
        exerciseId: String
    ): Set<String> {

        require(exerciseId.isNotBlank())

        val updatedPreferences =
            dataStore.edit { preferences ->

                val favorites = (
                        preferences[FAVORITE_IDS]
                            ?: emptySet()
                        ).toMutableSet()

                if (exerciseId in favorites) {

                    favorites.remove(exerciseId)

                } else {

                    favorites.add(exerciseId)
                }

                preferences[FAVORITE_IDS] =
                    favorites.toSet()
            }

        return updatedPreferences[FAVORITE_IDS]
            ?.toSet()
            ?: emptySet()
    }
}