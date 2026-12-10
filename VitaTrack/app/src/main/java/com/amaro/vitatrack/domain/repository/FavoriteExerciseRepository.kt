package com.amaro.vitatrack.domain.repository

import kotlinx.coroutines.flow.Flow

interface FavoriteExerciseRepository {

    fun observeFavorites(): Flow<Set<String>>

    suspend fun toggleFavorite(
        exerciseId: String
    ): Set<String>
}