package com.amaro.vitatrack.domain.repository

import com.amaro.vitatrack.domain.model.ExerciseSession
import kotlinx.coroutines.flow.Flow

interface SessionRepository {

    fun observeAll():
            Flow<List<ExerciseSession>>

    fun observeById(
        id: Long
    ): Flow<ExerciseSession?>

    suspend fun insert(
        session: ExerciseSession
    ): Long

    suspend fun update(
        session: ExerciseSession
    )

    suspend fun deleteById(
        id: Long
    )
}